package com.gmusic.app

import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom

@CapacitorPlugin(name = "GMusicGoogleAuth")
class GMusicGoogleAuthPlugin : Plugin() {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val DRIVE_SCOPE = "https://www.googleapis.com/auth/drive.readonly"
        private const val REDIRECT_URI = "com.gmusic.app:/oauth2redirect"

        @Volatile
        private var pendingCustomTabCall: PluginCall? = null
        @Volatile
        private var pendingCodeVerifier: String? = null
        @Volatile
        private var pendingClientId: String? = null

        fun handleOAuthRedirect(uri: Uri?) {
            val call = pendingCustomTabCall ?: return
            val clientId = pendingClientId ?: ""
            val verifier = pendingCodeVerifier ?: ""
            pendingCustomTabCall = null
            pendingCodeVerifier = null
            pendingClientId = null

            if (uri == null) {
                call.reject("Accesso Google annullato")
                return
            }

            val err = uri.getQueryParameter("error")
            if (!err.isNullOrBlank()) {
                call.reject("Accesso Google negato: $err")
                return
            }

            val code = uri.getQueryParameter("code")
            if (!code.isNullOrBlank() && clientId.isNotBlank() && verifier.isNotBlank()) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val tokenObj = exchangeCodeForToken(code, clientId, verifier)
                        if (tokenObj != null && tokenObj.has("access_token")) {
                            call.resolve(
                                JSObject()
                                    .put("accessToken", tokenObj.getString("access_token"))
                                    .put("expiresIn", tokenObj.optInt("expires_in", 3500))
                                    .put("method", "custom_tab")
                            )
                        } else {
                            call.reject(tokenObj?.optString("error_description") ?: "Token exchange fallito")
                        }
                    } catch (t: Throwable) {
                        call.reject("Errore scambio token: ${t.message}")
                    }
                }
                return
            }

            // Fallback fragment implicit token check
            val fragment = uri.fragment ?: ""
            val params = parseUrlParams(fragment)
            val accessToken = params["access_token"]
            if (!accessToken.isNullOrBlank()) {
                val expires = params["expires_in"]?.toIntOrNull() ?: 3500
                call.resolve(
                    JSObject()
                        .put("accessToken", accessToken)
                        .put("expiresIn", expires)
                        .put("method", "custom_tab_implicit")
                )
            } else {
                call.reject("Risposta OAuth priva di token")
            }
        }

        private fun exchangeCodeForToken(code: String, clientId: String, verifier: String): JSONObject? {
            val body = listOf(
                "client_id" to clientId,
                "code" to code,
                "code_verifier" to verifier,
                "grant_type" to "authorization_code",
                "redirect_uri" to REDIRECT_URI
            ).joinToString("&") { (k, v) ->
                "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
            }

            val conn = (URL("https://oauth2.googleapis.com/token").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            }
            return try {
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body) }
                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val txt = stream?.bufferedReader()?.readText() ?: "{}"
                JSONObject(txt)
            } finally {
                conn.disconnect()
            }
        }

        private fun parseUrlParams(raw: String): Map<String, String> {
            val out = HashMap<String, String>()
            if (raw.isBlank()) return out
            for (part in raw.split("&")) {
                val eq = part.indexOf('=')
                if (eq > 0) {
                    out[part.substring(0, eq)] = Uri.decode(part.substring(eq + 1))
                }
            }
            return out
        }
    }

    @PluginMethod
    fun getAppSignatureSha1(call: PluginCall) {
        try {
            val pkgName = context.packageName
            val pm = context.packageManager
            @Suppress("DEPRECATION")
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNING_CERTIFICATES)
                val si = info.signingInfo
                if (si == null) emptyArray()
                else if (si.hasMultipleSigners()) si.apkContentsSigners
                else si.signingCertificateHistory
            } else {
                val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNATURES)
                info.signatures ?: emptyArray()
            }

            val firstSig = signatures.firstOrNull()?.toByteArray()
            val sha1 = if (firstSig != null) fingerprint(firstSig, "SHA-1") else ""
            val sha256 = if (firstSig != null) fingerprint(firstSig, "SHA-256") else ""
            call.resolve(
                JSObject()
                    .put("packageName", pkgName)
                    .put("sha1", sha1)
                    .put("sha256", sha256)
            )
        } catch (t: Throwable) {
            call.reject("Impossibile leggere SHA-1: ${t.message}")
        }
    }

    @PluginMethod
    fun authorizeDrive(call: PluginCall) {
        val act = activity
        if (act == null) {
            call.reject("Activity non disponibile")
            return
        }
        val interactive = call.getBoolean("interactive", true) ?: true

        try {
            val authRequest = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DRIVE_SCOPE)))
                .build()

            val client = Identity.getAuthorizationClient(act)
            client.authorize(authRequest)
                .addOnSuccessListener { authResult ->
                    val token = authResult.accessToken
                    if (!token.isNullOrBlank()) {
                        call.resolve(
                            JSObject()
                                .put("accessToken", token)
                                .put("expiresIn", 3500)
                                .put("method", "native_gms")
                        )
                        return@addOnSuccessListener
                    }

                    if (authResult.hasResolution() && interactive && act is MainActivity) {
                        val pendingIntent = authResult.pendingIntent
                        if (pendingIntent == null) {
                            call.reject("PendingIntent Google Auth non disponibile")
                            return@addOnSuccessListener
                        }
                        act.launchIntentSender(pendingIntent.intentSender) { result ->
                            try {
                                val resolved = Identity.getAuthorizationClient(act)
                                    .getAuthorizationResultFromIntent(result.data)
                                val resolvedToken = resolved.accessToken
                                if (result.resultCode == Activity.RESULT_OK && !resolvedToken.isNullOrBlank()) {
                                    call.resolve(
                                        JSObject()
                                            .put("accessToken", resolvedToken)
                                            .put("expiresIn", 3500)
                                            .put("method", "native_gms")
                                    )
                                } else {
                                    call.resolve(
                                        JSObject()
                                            .put("cancelled", true)
                                            .put("error", "popup_closed")
                                    )
                                }
                            } catch (t: Throwable) {
                                call.resolve(
                                    JSObject()
                                        .put("needsSha1Setup", true)
                                        .put("error", t.message ?: "auth_resolution_failed")
                                )
                            }
                        }
                    } else {
                        call.resolve(
                            JSObject()
                                .put("needsInteraction", true)
                                .put("error", "interaction_required")
                        )
                    }
                }
                .addOnFailureListener { exc ->
                    call.resolve(
                        JSObject()
                            .put("needsSha1Setup", true)
                            .put("error", exc.message ?: "gms_auth_failed")
                    )
                }
        } catch (t: Throwable) {
            call.resolve(
                JSObject()
                    .put("needsSha1Setup", true)
                    .put("error", t.message ?: "exception")
            )
        }
    }

    @PluginMethod
    fun authorizeDriveCustomTab(call: PluginCall) {
        val act = activity
        val clientId = call.getString("clientId")?.trim() ?: ""
        if (act == null) {
            call.reject("Activity non disponibile")
            return
        }
        if (clientId.isBlank()) {
            call.reject("Inserisci un Google Client ID valido")
            return
        }

        val verifier = generateCodeVerifier()
        val challenge = generateCodeChallenge(verifier)
        pendingCustomTabCall = call
        pendingCodeVerifier = verifier
        pendingClientId = clientId

        val authUri = Uri.parse("https://accounts.google.com/o/oauth2/v2/auth").buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("scope", DRIVE_SCOPE)
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("prompt", "select_account")
            .build()

        act.runOnUiThread {
            try {
                val customTabs = CustomTabsIntent.Builder().setShowTitle(true).build()
                customTabs.launchUrl(act, authUri)
            } catch (t: Throwable) {
                pendingCustomTabCall = null
                call.reject("Impossibile aprire Chrome Custom Tab: ${t.message}")
            }
        }
    }

    private fun generateCodeVerifier(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun generateCodeChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun fingerprint(bytes: ByteArray, algorithm: String): String {
        val digest = MessageDigest.getInstance(algorithm).digest(bytes)
        return digest.joinToString(":") { "%02X".format(it) }
    }
}
