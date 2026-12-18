# G MUSIC — Core Architecture & Code Map

> Unified developer reference merging architectural invariants, coding guidelines, and the exact HTML/CSS/JS sector map for `index.html`, `sw.js`, and `api/spotify.js`.

---

## 1. Strict Engineering Invariants

1. **Minimal Diffs & Sector Isolation:**
   - All core styles, markup, and client logic live inside clearly labeled ASCII sector banners (`SETTORE CSS`, `SETTORE HTML`, `SETTORE JS`) in `index.html`.
   - Locate the responsible sector before editing and keep changes scoped to that sector.
2. **Syntax Verification Mandatory:**
   - After every edit, verify syntax with `node -c` on `sw.js`, `api/spotify.js`, and all extracted inline `<script>` blocks of `index.html`.
3. **PWA Cache Synchronization:**
   - Any change to `index.html`, `manifest.json`, icons, or `sw.js` **must** increment `CACHE_NAME` in `sw.js` (e.g. `gmusic-v235` -> `gmusic-v235`) and update every `?v=XXX` query string in both `sw.js` and `index.html`.
4. **Cross-Device Layout Integrity:**
   - `html, body` use `overflow-x: clip !important` (never `overflow-x: hidden`) so iOS Safari (`iPhone 12+`) maintains sticky headers and fixed bottom navigation without scrolling detaches.
   - `#song-rows` must not set `overflow: hidden` because vertical drag-reordering (`translateY` + shadow) depends on overflow visibility.
   - `.tabs` and `.tabs-lit-layer` must keep identical flex/padding/gap/font rules across all breakpoints so partial bubble illumination aligns 1:1.
5. **Legal & Security Baseline:**
   - Never use unofficial HTML scraping (`__NEXT_DATA__`, embed token extraction) or third-party CORS bypass proxies (`corsproxy.io`, `allorigins.win`, etc.).
   - Never hardcode OAuth secrets, API keys, or personal emails/tokens in source files.

---

## 2. Repository File Layout

| File | Purpose |
| :--- | :--- |
| `index.html` | Monolithic PWA shell: CSS design system, DOM views, Living Player, Web Audio engine, IndexedDB vault, Auto-Mix DJ engine, AI organizer |
| `sw.js` | Service Worker (`gmusic-v235`) handling offline shell/assets and network-first HTML updates |
| `api/spotify.js` | Optional Vercel Serverless endpoint querying official Spotify Web API (`/v1/playlists`, `/v1/albums`) via `SPOTIFY_CLIENT_ID` & `SPOTIFY_CLIENT_SECRET` env vars |
| `manifest.json` | Web App Manifest for iOS / Android / Desktop PWA installation |
| `vercel.json` | Vercel routing and strict `no-store` / header rules |
| `jsmediatags.min.js` | Local copy of ID3/MP4/FLAC metadata parser (`jsmediatags`) |
| `.cursorrules` | Mandatory AI/contributor engineering & pre-push legal checklist |

---

## 3. HTML, CSS & JS Sector Map (`index.html`)

### HTML & CSS Sectors

| Sector | Banner Identifier | Approx. Start Line | Responsibility |
|---|---|---|---|
| **CSS 01** | Global Reset & Typography | ~35 | `html, body` (`overflow-x: clip`), `:root` base tokens, touch-action defaults |
| **CSS 02** | `SETTORE CSS 02: VARIABILI ROOT & SISTEMA DEI TEMI` | ~130 | Dark/Light theme variables, safe title accent tokens, glass cards |
| **CSS 03** | `SETTORE CSS 03: HEADER UNIFICATO, ISOLA DINAMICA & GESTIONE NOTCH / CAMERE` | ~356 | Sticky header, scrolled Dynamic Island pill, Floating `.tabs`, `.tabs-indicator`, `.tabs-lit-layer` |
| **CSS 05** | `SETTORE CSS 05: LISTA BRANI, RIGHE (.row, .row-track), STATO ATTIVO & SWIPE` | ~2161 | Track/playlist rows, swipe left/right fill overlays, search input deck |
| **CSS 06** | `SETTORE CSS 06: SCHEDE SPECIALI (PLAYLIST, ALBUM, ARTISTI, GENERI, MIX)` | ~2358 | Command decks, filter docks, feed carousels, quick tiles, AI studio & Analytics views |
| **CSS 08** | `SETTORE CSS 08: SCHERMATA TESTI SINCRONIZZATI (LYRICS) & KARAOKE ENGINE` | ~3798 | Synced karaoke typography, highlight lines, scroll-back pill, Liquid Glass button deformation |
| **CSS 07** | `SETTORE CSS 07: UNIFIED LIVING PLAYER (#np-bar) - MINI BARRA, EXPANDED & SCHERMO INTERO` | ~5456 | `:root` responsive width tokens (`--content-max-w`, `--tabs-max-w`, `--mini-max-w`, `--np-side-w`), `#np-bar` states (`mini`, `sidebar`, `full`), opaque morph layers, DJ Auto-Mix cards, `@media (min-width: 900px)` desktop grids |
| **HTML 03** | `SETTORE HTML 03: CONTAINER PRINCIPALE (#main) & BARRA UTILITY TABS (.tabs)` | ~10567 | `#main`, file/folder pickers, `.tabs`, SVG lava goo defs, `#np-bar`, `#sheet`, `#toast`, `<audio>` decks (`#au`, `#au2`) |

### JavaScript Sectors

| Sector | Banner Identifier | Approx. Start Line | Key Symbols |
|---|---|---|---|
| **JS 01–02** | Inline Bootstrap, Globals & IndexedDB Engine | ~10738 | `songs`, `pls`, `uq`, `openDbInstance`, `tx`, `txAudio`, `txHandles`, `txCover`, `pruneUnusedAudioMemory` |
| **JS 09 (Lyrics)** | `SETTORE JS 09: MOTORE TESTI SINCRONIZZATI` | ~11736 | `fetchLyricsForSong`, `prioritizedLyricsLoad`, LRCLIB / `lyrics.ovh` integration |
| **JS 03 (Drive)** | `SETTORE JS 03: MOTORE STREAMING & GESTIONE GOOGLE DRIVE` | ~11790 | `ensureDriveToken`, `requestGisTokenOnce`, `getTrackAudioUrl`, `fetchFullDriveAudioBlob`, official Drive API v3 helpers |
| **JS 14 (Init)** | `SETTORE JS 14: INIZIALIZZAZIONE APP (init)` | ~13101 | `init()`, `restoreDirHandle()`, `pickLocalDirectory()`, startup IDB cursor hydration |
| **JS 04 (Tags)** | `SETTORE JS 04: PARSER TAG ID3, METADATA & TASSONOMIA` | ~13500 | `readTagsSmart`, `readId3Raw`, `canonGenre`, `genreTokens`, `splitArtists` |
| **JS 05 (UX)** | `SETTORE JS 05: TOAST NOTIFICHE & FEEDBACK APTICO` | ~13615 | `toast`, `hideToast`, `hapticFeedback`, `setupToastGestures` |
| **JS 06 (Data)** | `SETTORE JS 06: DATA MODEL LIBRERIA, RICERCA, FILTRI & ORDINAMENTI` | ~13843 | `sorted`, `rows`, `songMatchesMood`, `smartShuffleIds`, `getCanonicalAlbumInfo`, `getGenreMoodBuckets` |
| **JS 07 (Render)** | `SETTORE JS 07: RENDERING DELLA LIBRERIA & VISTE TABS` | ~14646 | `render`, `renderPersonalizedFeedHtml`, `renderTabSkeletonHtml`, `switchTab`, `navigateViewWithSkeleton`, `setupTabsDrag` (with `ResizeObserver`), `setupRowSwipeEngine` |
| **JS 08 (Audio)** | `SETTORE JS 08: AUDIO ENGINE, RIPRODUZIONE, DISSOLVENZE & CODE` | ~20652 | `load`, `playOne`, `play`, `next`, `smoothNext`, `tick`, `handleTrackEnd`, MediaSession sync |
| **JS 10–11 (Player)** | `SETTORE JS 11` & `SETTORE JS 10` (Living Player & Cover Colors) | ~22100 | `applyLavaCoverColors`, `npBeginMorph`, `npCleanupMorph`, `expandNpBar`, `collapseNpBar`, `npMorphMiniToSidebar`, `npMorphSidebarToMini`, `npMorphSidebarToFull`, `npMorphFullToSidebar`, `setupNpGestures`, `locateCurrentSong`, `AppBackNavigation` |
| **JS 13 (Modals)** | `SETTORE JS 13: CASSETTI IMPORT, BACKUP & MENU` | ~26368 | `fetchSpotifyPlaylistData`, `fetchGoogleDriveFolder`, `openNativeDriveBrowser`, `googleDriveImportModal`, `spotifyImportModal`, `backupMenu`, `menu` |
| **JS 15 (DSP)** | `SETTORE JS 15: EQUALIZZATORE 10-BANDE, EFFETTI & SLEEP TIMER` | ~27248 | `eqInit`, `eqApply`, `eqMixBus`, `ensureDeckWebAudioNode`, `setSleep`, `sleepMenu` |
| **JS 17 (Auto-Mix)** | `SETTORE JS 17: MOTORE AUTO-MIX DJ LOOP-MATCH` | ~27859 | `extractDjSegmentBank`, `findBestDjLoopMatch`, `computeMixCompatibility`, `buildSeamlessDjLoopBuffer`, `analyzeTrackWindow`, `prepareAutoMixForCurrentTrack`, `executeAutoMixTransition`, `startDesktopOutroTailPlayer`, `startIosOutroTailBridge` |
| **JS 16 (AI)** | `SETTORE JS 16: ORGANIZZATORE LIBRERIA AI` | ~30408 | `runAiLibraryOrganizer`, `generateManualAiPrompt`, `applyManualAiResponse`, `renderAiTabHtml` |
| **Bootstrap Tail** | Final `<script>` block | ~31660 | Service Worker registration (`sw.js?v=235`), `initTouchAura`, `initIosFixedBottomGuard` (`visualViewport`) |
