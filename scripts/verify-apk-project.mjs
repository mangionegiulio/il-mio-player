import { createHash } from 'node:crypto';
import { execSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import vm from 'node:vm';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const ROOT = path.resolve(__dirname, '..');

let failures = 0;

function pass(msg) {
  console.log(`[PASS] ${msg}`);
}

function fail(msg) {
  failures++;
  console.error(`[FAIL] ${msg}`);
}

function checkJson(relPath) {
  const full = path.join(ROOT, relPath);
  if (!fs.existsSync(full)) {
    fail(`Missing JSON file: ${relPath}`);
    return null;
  }
  try {
    const parsed = JSON.parse(fs.readFileSync(full, 'utf8'));
    pass(`Valid JSON: ${relPath}`);
    return parsed;
  } catch (err) {
    fail(`Invalid JSON in ${relPath}: ${err.message}`);
    return null;
  }
}

function checkJsSyntax(relPath) {
  const full = path.join(ROOT, relPath);
  if (!fs.existsSync(full)) {
    fail(`Missing JS file: ${relPath}`);
    return;
  }
  try {
    execSync(`node -c "${full}"`, { stdio: 'pipe' });
    pass(`Valid JS syntax: ${relPath}`);
  } catch (err) {
    fail(`JS syntax error in ${relPath}: ${err.stderr?.toString() || err.message}`);
  }
}

function checkHtmlScripts(relPath) {
  const full = path.join(ROOT, relPath);
  if (!fs.existsSync(full)) {
    fail(`Missing HTML file: ${relPath}`);
    return;
  }
  const html = fs.readFileSync(full, 'utf8');
  const scriptRe = /<script(?![^>]*\bsrc=)[^>]*>([\s\S]*?)<\/script>/gi;
  let idx = 0;
  let m;
  while ((m = scriptRe.exec(html)) !== null) {
    idx++;
    const code = m[1];
    if (!code.trim()) continue;
    try {
      new vm.Script(code, { filename: `${relPath}#script${idx}` });
    } catch (err) {
      fail(`Inline <script> #${idx} syntax error in ${relPath}: ${err.message}`);
      return;
    }
  }
  if (idx === 0) {
    fail(`No inline <script> blocks found in ${relPath}`);
  } else {
    pass(`Parsed all ${idx} inline <script> blocks cleanly in ${relPath}`);
  }
}

function main() {
  checkJson('package.json');
  checkJson('capacitor.config.json');
  const ota = checkJson('www/ota-manifest.json');

  if (ota && Array.isArray(ota.files)) {
    const textExts = new Set(['.html', '.js', '.css', '.json', '.svg']);
    let hashOk = 0;
    let lfOk = 0;
    let textCount = 0;
    for (const entry of ota.files) {
      const fPath = path.join(ROOT, 'www', entry.path);
      if (!fs.existsSync(fPath)) {
        fail(`OTA manifest references missing file www/${entry.path}`);
        continue;
      }
      const rawBuf = fs.readFileSync(fPath);
      if (textExts.has(path.extname(entry.path).toLowerCase())) {
        textCount++;
        if (rawBuf.indexOf(Buffer.from('\r\n')) !== -1) {
          fail(`CRLF line endings detected in www/${entry.path}`);
        } else {
          lfOk++;
        }
      }
      const actualSha = createHash('sha256').update(rawBuf).digest('hex');
      if (actualSha !== entry.sha256) {
        fail(`SHA-256 mismatch for www/${entry.path}`);
      } else {
        hashOk++;
      }
    }
    if (lfOk === textCount) {
      pass(`Verified LF-only line endings for all ${lfOk} text files in www/`);
    }
    if (hashOk === ota.files.length) {
      pass(`Verified SHA-256 hashes for all ${hashOk} OTA files in www/`);
    }
  }

  checkJsSyntax('native-bridge.js');
  checkJsSyntax('scripts/sync-www.mjs');
  checkJsSyntax('scripts/verify-apk-project.mjs');
  checkHtmlScripts('index.html');
  checkHtmlScripts('www/index.html');

  // Verify Kotlin files & Capacitor plugin consistency
  const javaRoot = path.join(ROOT, 'android/app/src/main/java/com/gmusic/app');
  if (fs.existsSync(path.join(javaRoot, 'MainActivity.java'))) {
    fail('Template MainActivity.java still exists (should be replaced by MainActivity.kt)');
  } else {
    pass('Template MainActivity.java removed');
  }

  const expectedKt = [
    'MainActivity.kt',
    'GMusicLocalStreamServer.kt',
    'GMusicSystemUiPlugin.kt',
    'GMusicLocalLibraryPlugin.kt',
    'GMusicPlaybackService.kt',
    'GMusicMediaSessionPlugin.kt',
    'GMusicGoogleAuthPlugin.kt',
    'GMusicUpdaterPlugin.kt'
  ];
  for (const kt of expectedKt) {
    if (!fs.existsSync(path.join(javaRoot, kt))) {
      fail(`Missing Kotlin module: ${kt}`);
    }
  }
  pass(`All ${expectedKt.length} Kotlin native files present`);

  const mainActivitySrc = fs.readFileSync(path.join(javaRoot, 'MainActivity.kt'), 'utf8');
  const bridgeSrc = fs.readFileSync(path.join(ROOT, 'native-bridge.js'), 'utf8');
  const pluginClasses = [
    { cls: 'GMusicSystemUiPlugin', name: 'GMusicSystemUi' },
    { cls: 'GMusicLocalLibraryPlugin', name: 'GMusicLocalLibrary' },
    { cls: 'GMusicMediaSessionPlugin', name: 'GMusicMediaSession' },
    { cls: 'GMusicGoogleAuthPlugin', name: 'GMusicGoogleAuth' },
    { cls: 'GMusicUpdaterPlugin', name: 'GMusicUpdater' }
  ];
  for (const p of pluginClasses) {
    if (!mainActivitySrc.includes(`registerPlugin(${p.cls}::class.java)`)) {
      fail(`MainActivity.kt does not register ${p.cls}`);
    }
    const pluginKtSrc = fs.readFileSync(path.join(javaRoot, `${p.cls}.kt`), 'utf8');
    if (!pluginKtSrc.includes(`name = "${p.name}"`)) {
      fail(`${p.cls}.kt @CapacitorPlugin name mismatch (expected ${p.name})`);
    }
    if (!bridgeSrc.includes(`P.${p.name}`)) {
      fail(`native-bridge.js does not reference P.${p.name}`);
    }
  }
  pass('All 5 custom Capacitor plugins match across Kotlin annotations, MainActivity.kt, and native-bridge.js');

  // Verify AndroidManifest.xml
  const manifestXml = fs.readFileSync(path.join(ROOT, 'android/app/src/main/AndroidManifest.xml'), 'utf8');
  const requiredManifestTokens = [
    'android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK',
    'android.permission.READ_MEDIA_AUDIO',
    'android.permission.REQUEST_INSTALL_PACKAGES',
    'android.permission.POST_NOTIFICATIONS',
    'android:name=".GMusicPlaybackService"',
    'android:foregroundServiceType="mediaPlayback"',
    'android:networkSecurityConfig="@xml/network_security_config"',
    'android:scheme="com.gmusic.app"',
    'androidx.core.content.FileProvider'
  ];
  for (const tok of requiredManifestTokens) {
    if (!manifestXml.includes(tok)) {
      fail(`AndroidManifest.xml missing token: ${tok}`);
    }
  }
  pass('AndroidManifest.xml contains all required permissions, service, FileProvider, network config, and OAuth deep link');

  // Verify permanent debug keystore & build.gradle signing config
  const dbgKsPath = path.join(ROOT, 'android/app/debug.keystore');
  if (!fs.existsSync(dbgKsPath) || fs.statSync(dbgKsPath).size <= 500) {
    fail('Missing or invalid permanent debug signing keystore: android/app/debug.keystore');
  } else {
    pass('Permanent debug signing keystore present');
  }

  const appGradlePath = path.join(ROOT, 'android/app/build.gradle');
  if (!fs.existsSync(appGradlePath) || !fs.readFileSync(appGradlePath, 'utf8').includes("file('debug.keystore')")) {
    fail("android/app/build.gradle is not configured with file('debug.keystore')");
  } else {
    pass('build.gradle configured with permanent debug keystore');
  }

  // Verify CI Workflow YAML basics (no tabs, required branches/tags)
  const wfPath = path.join(ROOT, '.github/workflows/build-android-apk.yml');
  if (!fs.existsSync(wfPath)) {
    fail('Missing .github/workflows/build-android-apk.yml');
  } else {
    const wf = fs.readFileSync(wfPath, 'utf8');
    if (wf.includes('\t')) fail('Workflow YAML contains tab indentation');
    if (!wf.includes('branches:\n      - apk') || !wf.includes('apk-latest')) {
      fail('Workflow YAML missing branch `apk` trigger or `apk-latest` release tag');
    } else {
      pass('GitHub Actions workflow YAML structure validated');
    }
  }

  if (failures > 0) {
    console.error(`\nVerification FAILED with ${failures} error(s).`);
    process.exit(1);
  }
  console.log('\nALL APK PROJECT VERIFICATIONS PASSED.');
}

main();
