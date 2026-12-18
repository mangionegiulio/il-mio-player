# G MUSIC — Project Context

> Clean technical and architectural overview of **G MUSIC** (`il-mio-player`), a client-first Progressive Web App audio player (PWA cache `gmusic-v235`).

---

## 1. Overview & Philosophy

**G MUSIC** is a serverless, offline-capable PWA audio player built in modular Vanilla HTML/CSS/JS with zero runtime framework overhead. It plays user-supplied local audio files, local folders (`FileSystemDirectoryHandle`), and user-authorized Google Drive libraries through an interactive **Liquid Glass** interface tailored for mobile (`iPhone` / `Android`), tablet (`iPad` landscape dockable sidebar), and desktop browsers.

- **User-Owned Media Model:** G MUSIC ships zero bundled audio files and does not provide any media downloading or piracy tooling. Users bring their own local tracks or private cloud libraries via official OAuth 2.0 / Google Drive API v3.
- **Iterative AI-Assisted Engineering:** The application evolved through hundreds of iterative prompts, architectural refinements, real-device tests (iOS Safari, Android Chrome/WebView, iPadOS, Desktop), and continuous debugging loops directed by the repository author.

---

## 2. Technology Stack

| Layer | Technology | Role |
| :--- | :--- | :--- |
| **Core App** | Monolithic SPA (`index.html`), Vanilla ES6+, CSS3 Custom Properties | Zero-build UI, Liquid Glass animations, GPU-composited player morphs |
| **Audio & DSP** | HTML5 `<audio>` + Web Audio API (`AudioContext`, `OfflineAudioContext`, `BiquadFilterNode`, `GainNode`, `AnalyserNode`) | Playback, 10-band EQ, 3D spatializer, bass boost, DJ Loop-Match Auto-Mix |
| **PWA & Offline** | Service Worker (`sw.js`, `gmusic-v235`) + Web App Manifest (`manifest.json`) | App-shell caching, installable standalone UI, offline playback |
| **Multi-Layer Caching** | `IndexedDB` (`audio`, `covers`, `handles`, songs) + Bounded LRU RAM Caches + `localStorage` | Instant startup, zero-copy local streaming, smart Drive chunk buffering, vault backups |
| **Metadata** | `jsmediatags.min.js` + raw ID3 fallback parser | Client-side tag & album artwork extraction |
| **Cloud & Integrations** | Google Drive API v3 (OAuth 2.0 GIS / API Key), Official Spotify Web API (`api/spotify.js`), LRCLIB / `lyrics.ovh` | Cloud playback, playlist matching via official APIs / CSV Exportify, synced lyrics |
| **Library Organizer** | Client-side BYOK (`Gemini`, `Groq`, `OpenRouter`, Custom OpenAI-compatible, or Manual Copy/Paste) | Local mood/genre tagging & duplicate cleanup without sharing user keys |

---

## 3. Core Systems

### 3.1 Multi-Layer Caching & Memory Architecture
1. **IndexedDB Stores:** Persistent local storage for track metadata, raw audio Blobs (`txAudio`), album cover Blobs (`txCover`), `FileSystemDirectoryHandle` permissions (`txHandles`), and listening statistics vault snapshots.
2. **Bounded LRU RAM Blob & URL Cache:** Keeps up to 4 decoded full audio Blobs (`audioBlobCache`) and bounded Object URLs (`audioUrlCache`), paired with `pruneUnusedAudioMemory()` to revoke stale `blob:` URLs and evict expired PCM outro buffers cleanly.
3. **Google Drive Preview Cache:** `drivePreviewCache` buffers only small initial/viewport ranges in RAM (`MAX_DRIVE_RAM_TRACKS`) for instant playback start and waveform/mix analysis without filling device storage.
4. **Mix Profile Cache (`gmusic_mix_profiles_v3`):** Stores up to 350 compact acoustic signatures (BPM, Chroma, 4-band timbre, RMS, 42-second intro/outro segment banks) in `localStorage` so Auto-Mix avoids redundant `OfflineAudioContext` decodes.
5. **Service Worker App-Shell Cache (`gmusic-v235`):** Network-first for `index.html` and core assets, bypassing API calls (`/api/*`, `googleapis.com`, `google.com`).

### 3.2 Web Audio DJ Loop-Match Auto-Mix
- Scans up to **42 seconds** of both the outgoing track's outro and candidate incoming tracks' intros, extracting compact beat/bar-aligned micro-segments (`extractDjSegmentBank`).
- Scores every `(outroSegment, introSegment)` pair across Camelot harmonic rotation (`+0/+7/+5/+3/+9`), 4-band spectral timbre + centroid, onset groove autocorrelation, loudness continuity, and loop-seam smoothness (`findBestDjLoopMatch`).
- Builds a zero-crossing-aligned, 22ms equal-power crossfaded Web Audio `AudioBuffer` (`buildSeamlessDjLoopBuffer`) and loops the matched outgoing snippet seamlessly through a sweeping DJ high-pass filter while cueing the incoming track directly on its matched entry point.
- **85+ DJ Mode:** Uncapped catalog scan (`AUTOMIX_DJ85_MAX_SCAN = Infinity`) assembling multi-track `>= 85%` harmonic/tempo chains.

### 3.3 Responsive UI & Liquid Glass Physics
- **Single-Element Living Player (`#np-bar`):** Morphs continuously across `mini`, `sidebar` (1/3 width dockable left/right on `>= 820px`), and `full` states via WAAPI `clip-path`, GPU `transform` cover flight, and solid opaque `.np-mini-bg` / `.np-exp-bg` crossfades.
- **Bottom Utility Bar (`.tabs`):** Liquid Glass pill with press expansion, velocity skew/stretch, subtle bounce, partial label illumination (`.tabs-lit-layer` flexbox mirror + `ResizeObserver`), and iOS `visualViewport` bottom anchor (`initIosFixedBottomGuard`).
- **Adaptive Landscape Grids:** CSS `--content-max-w` / `--tabs-max-w` / `--mini-max-w` tokens scale from mobile up to 4K monitors, turning Feed recommendations, playlists (`.pl-rows-grid`), and Analytics into balanced multi-column grids.
