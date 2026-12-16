import { createHash } from 'node:crypto';
import { execSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const ROOT = path.resolve(__dirname, '..');
const WWW_DIR = path.join(ROOT, 'www');

const TEXT_EXTS = new Set(['.html', '.js', '.css', '.json', '.svg']);

const WEB_ASSETS = [
  'index.html',
  'native-bridge.js',
  'native-android.css',
  'jsmediatags.min.js',
  'manifest.json',
  'icon.svg',
  'icon-192.png',
  'icon-512.png',
  'apple-touch-icon.png',
  'favicon.png'
];

function getCommitSha() {
  try {
    return execSync('git rev-parse --short HEAD', { cwd: ROOT, stdio: ['ignore', 'pipe', 'ignore'] })
      .toString()
      .trim() || 'local';
  } catch {
    return 'local';
  }
}

function main() {
  const pkgPath = path.join(ROOT, 'package.json');
  const pkg = JSON.parse(fs.readFileSync(pkgPath, 'utf8'));
  const webVersion = String(pkg.version || '2.30.0');

  fs.rmSync(WWW_DIR, { recursive: true, force: true });
  fs.mkdirSync(WWW_DIR, { recursive: true });

  const files = [];
  for (const rel of WEB_ASSETS) {
    const src = path.join(ROOT, rel);
    if (!fs.existsSync(src)) {
      throw new Error(`Missing required web asset: ${rel}`);
    }
    const dst = path.join(WWW_DIR, rel);
    fs.mkdirSync(path.dirname(dst), { recursive: true });
    let buf;
    if (TEXT_EXTS.has(path.extname(rel).toLowerCase())) {
      const normalized = fs.readFileSync(src, 'utf8').replace(/\r\n/g, '\n');
      buf = Buffer.from(normalized, 'utf8');
      fs.writeFileSync(dst, buf);
    } else {
      fs.copyFileSync(src, dst);
      buf = fs.readFileSync(dst);
    }
    const sha256 = createHash('sha256').update(buf).digest('hex');
    files.push({
      path: rel.replace(/\\/g, '/'),
      sha256,
      size: buf.length
    });
  }

  const bundleSource = [...files]
    .sort((a, b) => a.path.localeCompare(b.path))
    .map(f => `${f.path}:${f.sha256}`)
    .join('\n');
  const bundleHash = createHash('sha256').update(bundleSource).digest('hex').slice(0, 16);

  const manifest = {
    schemaVersion: 1,
    branch: 'apk',
    webVersion,
    commitSha: getCommitSha(),
    bundleHash,
    builtAt: new Date().toISOString(),
    minNativeVersionCode: 100,
    files
  };

  fs.writeFileSync(
    path.join(WWW_DIR, 'ota-manifest.json'),
    JSON.stringify(manifest, null, 2) + '\n',
    'utf8'
  );

  console.log(`Synced ${files.length} assets into www/ (version ${webVersion}, commit ${manifest.commitSha}).`);
}

main();
