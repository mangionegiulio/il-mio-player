# G MUSIC — Native Android APK (`branch: apk`)

Questo progetto (cartella `il-mio-player-apk`, branch Git `apk`) trasforma **G MUSIC** in una vera app Android nativa basata su **Capacitor 7 + plugin Kotlin nativi**, mantenendo il branch `main` (`il-mio-player`) dedicato alla Web App / Vercel.

---

## 1. Architettura Dual-Branch

| Branch | Cartella Locale | Destinazione | Aggiornamenti |
|---|---|---|---|
| `main` | `il-mio-player` | Web App & PWA (Vercel + `/api/spotify.js`) | Deploy automatico su Vercel ad ogni push su `main` |
| `apk` | `il-mio-player-apk` | App Android Nativa `.apk` (Capacitor 7 + Kotlin) | Build `.apk` automatica su GitHub Actions + OTA & APK self-updater dentro l'app dal branch `apk` |

Per portare le nuove funzioni della web app su Android:
```powershell
cd c:\Users\giuli\Desktop\Player\il-mio-player-apk
git merge main
npm.cmd run cap:sync
npm.cmd run verify
git add -A && git commit -m "Sync web updates from main" && git push origin apk
```

---

## 2. Funzioni Native Android Sbloccate (Kotlin)

1. **`GMusicLocalLibraryPlugin` + `GMusicLocalStreamServer`**
   - Selezione diretta di cartelle musicali Android con permessi persistenti (`ACTION_OPEN_DOCUMENT_TREE` / Storage Access Framework).
   - Scansione dell'intera libreria musicale del dispositivo tramite `MediaStore.Audio.Media` (`READ_MEDIA_AUDIO`).
   - Estrazione tag ID3v2/MP4/FLAC e copertine via `MediaMetadataRetriever`.
   - Streaming HTTP/1.1 locale su loopback `127.0.0.1` protetto da token casuale di sessione con supporto `Accept-Ranges: bytes` (`206 Partial Content`): zero duplicazione di file in IndexedDB, seek istantaneo, equalizzatore a 10 bande e Auto-Mix pienamente compatibili.

2. **`GMusicPlaybackService` + `GMusicMediaSessionPlugin`**
   - Servizio Android in foreground (`foregroundServiceType="mediaPlayback"`) con `MediaSessionCompat` e notifica `MediaStyle` in lockscreen con copertina e controlli.
   - Gestione nativa `AudioFocus` (abbassa automaticamente il volume su notifiche/navigazione con `duck/unduck`, mette in pausa durante telefonate) + `ACTION_AUDIO_BECOMING_NOISY` (pausa automatica se si scollegano cuffie/Bluetooth) + `PARTIAL_WAKE_LOCK` a schermo spento.

3. **`GMusicSystemUiPlugin`**
   - Rendering davvero edge-to-edge dietro fotocamera frontale e barra gesture (`WindowCompat.setDecorFitsSystemWindows(false)`, `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`) con cambio automatico icone chiare/scure in base al tema e alla copertina.

4. **`GMusicGoogleAuthPlugin`**
   - Accesso nativo Google via Google Play Services `AuthorizationClient` (`https://www.googleapis.com/auth/drive.readonly`) con fallback `Chrome Custom Tabs + PKCE` (`com.gmusic.app:/oauth2redirect`), senza popup web bloccati dalla WebView.
   - Esposizione diretta dell'impronta `SHA-1` dell'APK dentro l'app (scheda **Google Drive -> Account Google**) per configurare il Client ID Android in 1 minuto.

5. **`GMusicUpdaterPlugin` (Auto-Update dal branch `apk`)**
   - **Aggiornamento rapido OTA (JS/HTML/CSS):** legge `www/ota-manifest.json` dal branch `apk` di GitHub, verifica gli hash `SHA-256` di ogni file e applica l'aggiornamento con rollback automatico se un avvio fallisce 2 volte (`boot_fail_count`).
   - **Aggiornamento APK nativo:** controlla la release GitHub rolling `apk-latest`, scarica `G-MUSIC-Android.apk` con barra di avanzamento e avvia il package installer Android tramite `FileProvider`.
   - **Supporto Repository Privata:** se `il-mio-player` su GitHub è privata, inserisci una sola volta in **Ricerca Aggiornamenti -> Accesso Repo Privata** un Fine-Grained PAT (`Contents: Read-only` su `il-mio-player`), oppure imposta la repository come pubblica.

6. **Integrazioni Capacitor**
   - `@capacitor/haptics`: feedback aptico nativo reale.
   - `@capacitor/app`: tasto Indietro Android intelligente + minimizzazione in background senza interrompere la musica.
   - `@capacitor/filesystem` + `@capacitor/share`: esportazione nativa dei backup `.json` / report `.txt` in `Documenti/GMusic/` e condivisione di sistema.

---

## 3. Configurazione Google Drive OAuth per Android (1 minuto)

Puoi usare **una delle due modalità** (anche insieme):

### Opzione A (Consigliata — riusa il tuo Client ID Web esistente)
1. Apri [Google Cloud Console](https://console.cloud.google.com/) -> **API e servizi -> Credenziali**.
2. Apri il tuo **ID client OAuth Web** già usato per la web app.
3. Sotto **URI di reindirizzamento autorizzati**, aggiungi:
   `http://localhost:48271/oauth2callback`
4. Salva. Funziona su Chrome Custom Tabs anche se aggiorni l'APK debug senza keystore!

### Opzione B (1-Tap Nativo Google Play Services senza aprire Chrome)
1. Apri **Credenziali -> Crea credenziali -> ID client OAuth -> Android**.
2. Inserisci nome pacchetto: `com.gmusic.app`.
3. Inserisci l'impronta **SHA-1** mostrata direttamente dentro l'app (scheda **Google Drive -> Account Google -> Copia SHA-1**) oppure nel riepilogo della GitHub Action.

---

## 4. Opzionale: Firma Release Persistente (Keystore su GitHub Secrets)

Per mantenere la **stessa identità e firma SHA-1** su ogni build generata da GitHub Actions (consigliato per aggiornare l'APK sopra una vecchia versione senza disinstallare e senza dover aggiornare lo SHA-1 su Google Cloud):

1. Genera una keystore locale (su qualunque PC con JDK o Cloud Shell):
   ```bash
   keytool -genkey -v -keystore gmusic-release.keystore -alias gmusic -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Convertila in Base64 e aggiungi questi 4 **Repository Secrets** su GitHub (`Settings -> Secrets and variables -> Actions`):
   - `ANDROID_KEYSTORE_BASE64`
   - `ANDROID_KEYSTORE_PASSWORD`
   - `ANDROID_KEY_ALIAS` (`gmusic`)
   - `ANDROID_KEY_PASSWORD`

Senza questi 4 secret, il workflow compila comunque in automatico un `.apk` debug pronto da installare ad ogni push su `apk`.
