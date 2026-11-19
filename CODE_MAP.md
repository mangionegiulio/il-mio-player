# CODE_MAP: Guida Architetturale e Mappa dei Settori per Sviluppatori & AI

> **Mappa di riferimento rapido per l'assistente AI e gli sviluppatori del progetto Player.**  
> Questa mappa consente di localizzare all'istante qualsiasi funzione, stile o componente all'interno della codebase monolitica (`index.html` + `sw.js`), evitando di dover leggere o scansionare 15.000+ righe di codice a ogni intervento.

---

## 📌 Regola Fondamentale di Sviluppo (Strict Boundary Constraint)

```
╔═══════════════════════════════════════════════════════════════════════════════════╗
║ SENZA MODIFICARE NULLA SUL CODICE SE NON L'ELEMENTO SPECIFICO DA MODIFICARE:       ║
║ Ogni settore è rigorosamente isolato e demarcato da banner ASCII univoci.         ║
║ Per qualsiasi modifica o correzione:                                              ║
║ 1. Consulta la tabella sottostante e individua il SETTORE di competenza.           ║
║ 2. Intervieni ESCLUSIVAMENTE all'interno di quel settore.                         ║
║ 3. NON toccare, spostare o rifattorizzare codice appartenente ad altri settori.   ║
║ 4. Verifica sempre la sintassi JS con `node -c` prima di salvare.                 ║
╚═══════════════════════════════════════════════════════════════════════════════════╝
```

---

## 🗺️ Mappa dei Settori

### 🌐 Settori HTML (`index.html`)

| Settore | Identificatore Banner | Descrizione e Responsabilità |
|---|---|---|
| **HTML 01** | `SETTORE HTML 01: HEAD, METADATA PWA & RISORSE ESTERNE` | Tag `<head>`, meta tag viewport/PWA, link `manifest.json`, icone iOS/Android e script esterni (`jsmediatags`). |
| **HTML 02** | `SETTORE HTML 02: HEADER (.unified-header) & TITOLO APPLICAZIONE` | Intestazione principale `<header>`, contenitore `.unified-header`, Dynamic Island pill, titolo libreria e contatore brani. |
| **HTML 03** | `SETTORE HTML 03: CONTAINER PRINCIPALE (#main) & BARRA UTILITY TABS (.tabs)` | Contenitore dinamico delle viste `<main id="main">` e barra di navigazione inferiore `.tabs` con pulsanti schede (`Feed`, `Playlist`, `Coda`, `Ascolti`, e scheda compatta `AI` a destra). |
| **HTML 04** | `SETTORE HTML 04: STRUTTURA UNIFIED LIVING PLAYER (#np-bar)` | Nodo DOM unico `#np-bar`: copertina `.np-cover-box`, metadati titolo/artista, seekbar rettangolare, controlli Play/Skip/Shuf/Rep, barra secondaria `#player-sub-bar`, cassetto testi sincronizzati `#np-lyrics-wrap`, stage lampada a lava originale `.np-lava-wrap` con blob SVG goo filter `.np-lava-goo-stage`. |
| **HTML 05** | `SETTORE HTML 05: OVERLAY SHEET, TOAST NOTIFICHE & ELEMENTO AUDIO` | Elementi globali di supporto: overlay bottom-sheet (`#sheet`), contenitore notifiche (`#toast`), elemento audio nativo (`<audio id="au">`). |

---

### 🎨 Settori CSS (`<style>`)

| Settore | Identificatore Banner | Descrizione e Responsabilità |
|---|---|---|
| **CSS 01** | `SETTORE CSS 01: RESET GLOBALE, BOX-SIZING & TIPOGRAFIA BASE` | Reset CSS universale `*`, `body`, `html`, touch-action manipulation, font di sistema iOS/Android, safe-area insets. |
| **CSS 02** | `SETTORE CSS 02: VARIABILI ROOT & SISTEMA DEI TEMI (DARK & LIGHT TOKENS)` | Token CSS globali `:root`: tema scuro di default e tema chiaro `:root[data-theme=light]`, colori d'accento, variabili liquid glass. |
| **CSS 03** | `SETTORE CSS 03: BARRA DI NAVIGAZIONE INFERIORE (.tabs) & INDICATORE SCORREVOLE` | Stile barra `.tabs`, pulsanti di navigazione inclusa scheda compatta `.tab-ai`, indicatore fluttuante scorrevole dinamico `.tabs-indicator`. |
| **CSS 04** | `SETTORE CSS 04: HEADER UNIFICATO, ISOLA DINAMICA & GESTIONE NOTCH / CAMERE` | Barra superiore `.unified-header`, pillola isola dinamica `header.header-scrolled`, transizioni di distacco e riattacco (`islandReattach`), gestione notch/telecamere, regola di occultamento totale quando il player è a schermo intero (`body.np-locked-scroll header`, `body.np-full-active header`). |
| **CSS 05** | `SETTORE CSS 05: LISTA BRANI, RIGHE (.row, .row-track), STATO ATTIVO & SWIPE` | Rendering tracce audio: `.row`, `.row-track`, brano attivo `.row.cur` (colorato con le variabili della copertina `--np-c1` e `--np-avg` sia in tema chiaro che scuro), bottoni swipe per accodare (`.act-queue`) o eliminare (`.act-delete`), drag & drop. |
| **CSS 06** | `SETTORE CSS 06: SCHEDE SPECIALI (PLAYLIST, ALBUM, ARTISTI, GENERI, MIX)` | Layout schede e v196 Unified Deck/Dock: `.lib-command-deck`, `.lib-filter-dock` (`Mood` \| `Generi`), carosello orizzontale playlist `.pl-card`, copertine a mosaico 2x2 `.pl-mosaic`, chip generi musicali, pillole mood e vista Studio `.ai-view`. |
| **CSS 07** | `SETTORE CSS 07: SCHERMATA TESTI SINCRONIZZATI (LYRICS) & KARAOKE ENGINE` | Visualizzazione testi karaoke: `.lyrics-line`, riga attiva evidenziata, scroll morbido e layout adattivo. |
| **CSS 08** | `SETTORE CSS 08: UNIFIED LIVING PLAYER (#np-bar) - MINI BARRA, EXPANDED & SCHERMO INTERO` | Stili del Living Player `#np-bar`: modalità collassata (`np-state-mini`), modalità laterale iPad/Desktop (`np-state-sidebar`), modalità estesa a schermo intero (`np-state-full`), controlli Liquid Glass, zen mode, lampada a lava classica `.np-lava-wrap` con keyframe organici `npBlobMorph1..5` e blend mode. |

---

### ⚙️ Settori JavaScript (`<script>`)

| Settore | Identificatore Banner | Descrizione, Funzioni Chiave & Variabili |
|---|---|---|
| **JS 01** | `SETTORE JS 01: COSTANTI, STATO GLOBALE, ICONE SVG & SELETTORI HELPER` | Helper `$`, costanti icone `SVG_*` (incluse `SVG_BACK`, `SVG_BACKUP`, `SVG_CAMERA_SM`, `SVG_PAUSE_SM`, `SVG_SAVE_PL`), stato libreria (`songs`, `curIdx`, `queue`, `pls`, `uq`, `cur()`, `curPl`, `ctx.sourceKey`, `activeTempCol`), sincronizzazione Play/Pausa `toggleFeedCollectionPlay()`/`syncFeedPlayButtons()`, raccolte playlist automatiche (`SYS_PL_KEYS`, `isSystemPl()`, `getPlaylistSongs()`, `getAllDeduplicatedSongs()`, `getVisibleSystemPlaylists()`), cover mosaico `renderCoversMosaicHtml()`/`renderPlaylistCover()`, persistenza scheda `saveLastTab()`, stato e telemetria shuffle (`shuffle`, `shuffleStats`, `syncQueueWithDestination()`), rilevamento `isIOS`. |
| **JS 02** | `SETTORE JS 02: INDEXEDDB ENGINE (DATABASE LOCALE, AUDIO, COVER & HANDLE CACHE)` | Gestione database locale & cache audio RAM: `openDbInstance()`, `ensureDb()`, transazioni `tx()`, `txAudio()`, `txHandles()`, `txCover()`, gestione memoria `audioUrlCache` + `audioBlobCache` (max 4 tracce complete), `evictAudioUrl()`, `mintFreshAudioUrlFromBlobCache()`, `pruneUnusedAudioMemory()`, salvataggio handle cartelle locali. |
| **JS 03** | `SETTORE JS 03: MOTORE TESTI SINCRONIZZATI (LRCLIB & KARAOKE PRELOAD)` | Caricamento prioritario testi: `fetchLyricsForSong()`, `prioritizedLyricsLoad()`, `syncLyricsView()`, `updateLyricsProgress()`, `getEffectiveLyricTime()`, integrazione LRCLIB e caching in memoria. |
| **JS 04** | `SETTORE JS 04: MOTORE STREAMING & GESTIONE GOOGLE DRIVE` | Streaming in memoria per Google Drive (zero spazio su disco): buffer di anteprima a livelli `drivePreviewCache` (max 50 brani in RAM con pulizia fuori viewport), handoff fluido `seamlessAudioHandoff()` con eviction della preview, `ensureDriveToken()`, `requestGisTokenOnce()` con `login_hint`, `setupDriveAutoConnectOnGesture()`, `kickoffStartupDriveAuth()`, `getTrackAudioUrl()`, `downloadDriveTrackOfflineSilent()`, risoluzione ID file pubblici. |
| **JS 05** | `SETTORE JS 05: INIZIALIZZAZIONE APP (init) & RIPRISTINO HANDLE LIBRERIA` | Avvio applicazione: `init()` (con autenticazione Google Drive parallela a 0ms tramite `kickoffStartupDriveAuth()`), caricamento dati da IndexedDB, ripristino cartella locale con `restoreDirHandle()`, selezione cartella locale con `pickLocalDirectory()`. |
| **JS 06** | `SETTORE JS 06: PARSER TAG ID3, METADATA & TASSONOMIA GENERI/ARTISTI` | Estrazione metadati: `readTagsSmart()`, parser raw `readId3Raw()`, tassonomia generi canonici `canonGenre()`, `genreTokens()`, `splitArtists()`. |
| **JS 07** | `SETTORE JS 07: TOAST NOTIFICHE & MOTORE FEEDBACK APTICO (HAPTICS)` | Feedback utente: `toast()`, `hideToast()`, motore aptico iOS Safari `initIOSTaptic()`, `triggerIOSTaptic()`, `playHapticTick()`, `hapticFeedback()`. |
| **JS 08** | `SETTORE JS 08: DATA MODEL LIBRERIA, RICERCA, FILTRI & ORDINAMENTI` | Modello dati, ordinamento e Smart Shuffle Engine (`v194`/`v196`/`v201`): `sorted()`, `rows()`, `backgroundScanMissingTags()`, `songMatchesMood()`, `moodCount()`, `mixComponents()`, `makeGenrePredicate()`, `shuffleArray()`, `getTrackArtistKeys()`, `getPrimaryArtistInfo()`, `getCanonicalAlbumInfo()` (`FEED_JUNK_ALBUM` + chiave `artista:::album`), `getTrackAlbumKey()`, `getGenreMoodBuckets()`, `computeSmartShuffleWeight()`, `smartShuffleIds()`, filtri ricerca e deduplicazione copie. |
| **JS 09** | `SETTORE JS 09: RENDERING DELLA LIBRERIA, FILTRI & VISTE TABS` | Rendering UI: `render()` (`Feed` personalizzato v201 in `tab === 'lib'` con sfondo calmo animato `.feed-ambient-bg` / `renderFeedAmbientBgHtml()`, hero pulito senza sottotitolo ridondante con prompt conversazionali borderless `.feed-vibe-prompt`, 12 statistiche a rotazione `buildFeedStatsPool()` — 1–2 per refresh, struttura partizionata proporzionale a 5 atti e finita con defer scroll `_feedDeferredActsHtml` / `#feed-more-sentinel`, playlist temporanea `openFeedTempCollection()` / `renderTempCollectionHtml()`, playlist con toolbar a icone e raccolte di sistema, `#btn-reshuffle-auto-q` e tab `ai`), `getTimeSlotProfile()`, `pickFeedVibePrompt()`, `buildPersonalizedFeedData()`, `renderFeedStatCardHtml()`, `renderFeedExtendedRowHtml()`, `renderFeedSearchResultsHtml()`, `renderPersonalizedFeedHtml()`, `applySongFilters()`, `filterSystemPlaylistView()`, `renderLibFilterRightHtml()`, `renderDriveAuthBannerHtml()`, `updateDriveAuthBannerUI()`, `syncTabsIndicator()`, `renderTabSkeletonHtml()`, `switchTab()`, `setupTabsDrag()`, `setupRowSwipeEngine()`. |
| **JS 10** | `SETTORE JS 10: AUDIO ENGINE, RIPRODUZIONE, DISSOLVENZE & GESTIONE CODE` | Motore audio nativo: `playOne()`, `play()`, `next()` (con telemetria skip/completamento e rimescolamento Smart Shuffle al wrap Repeat-All), `pause()`, `smoothNext()`, `smoothPrev()`, dissolvenze volume `fadeVol()`, `clearFade()`, `recoverLockscreenAudio()`, `bindMediaSessionActions()`, `updateMediaSessionMetadata()`, gestione fine traccia `handleTrackEnd()`, `tick()`. |
| **JS 11** | `SETTORE JS 11: UNIFIED LIVING PLAYER (#np-bar) - MACCHINA A STATI & GESTURE` | Macchina a stati del player vivente: `npState` (`none` \| `mini` \| `sidebar` \| `full`), `setNpState()`, `expandNpBar()`, `collapseNpBar()`, morph interattivi 1:1 al dito su iPad compatibili con barra mobile destra/sinistra (`npInteractiveCtrl`, `npMorphMiniToSidebar`, `npMorphSidebarToMini`, `npMorphSidebarToFull`, `npMorphFullToSidebar`), `setupNpGestures()` (scrub 1:1 mini↔sidebar e sidebar↔full su iPad), `setupNpSidebarDock()` (presa centrata sul cursore), `locateCurrentSong()` (attivata toccando il titolo `#np-title-text`), `updateNpControls()`, `toggleNpShuffle()`, sync karaoke `startLyricsRafLoop()`/`stopLyricsRafLoop()` & `scrollToActiveLyricLine()`, ricerca artista/album `searchFromNowPlaying()`, `triggerMetaLinkSearch()`, `findClosestMetaLink()`, motore lampada a lava originale `setupInteractiveLavaLamp()`, reattività alle basse frequenze `setupNpLavaBass()`. |
| **JS 12** | `SETTORE JS 12: MOTORE ESTRAZIONE COLORI COPERTINA & PALETTE DINAMICA (GRAYSCALE/LAVA)` | Estrazione cromatica copertina: `applyLavaCoverColors()`, `setLavaVars()`, `getSongFallbackColors()`, `computeReadableAccentPair()`, `parseCssColorToRgb()`, `rgbToHsl()`, `hslToRgb()`, `contrastRatio()`. Include rilevamento automatico copertine monocromatiche/in bianco e nero, calcolo delle variabili ad alto contrasto WCAG `--np-title-dark`/`--np-title-light` (`--np-title-safe`) per evitare titoli illeggibili in tema chiaro o scuro, e propagazione variabili a `document.documentElement`. |
| **JS 13** | `SETTORE JS 13: CASSETTI IMPORT (GOOGLE DRIVE & SPOTIFY), BACKUP & MENU CONTESTUALI` | Finestre e cassetti modali: `googleDriveImportModal()`, `spotifyImportModal()`, `backupMenu()`, animazione coda singola `animateTitleToQueue()`, menu contestuale riga `menu()`. |
| **JS 14** | `SETTORE JS 14: EQUALIZZATORE 10-BANDE, EFFETTI AUDIO & SLEEP TIMER` | DSP Web Audio: `eqInit()` (disabilitato su `isIOS`), `eqApply()`, equalizzatore a 10 bande con filtri biquad, timer spegnimento `setSleep()`, `sleepMenu()`. |
| **JS 15** | `SETTORE JS 15: GESTURE SCROLL, INERZIA, INTERAZIONI GLOBALI & SERVICE WORKER` | Fisica dello scorrimento e PWA: `handleStandUpScroll()`, `updateScrollVelocity()`, registrazione Service Worker (`sw.js?v=201`), splash screen dismiss. |
| **JS 16** | `SETTORE JS 16: ORGANIZZATORE LIBRERIA AI (BYOK MULTI-CHIAVE & METADATI)` | Organizzazione AI 100% client-side ultra-compatta (-75% token) con chiavi locali/sessione (`Gemini`, `Groq`, `OpenRouter`, `Custom`), rotazione automatica su 429 e Modalità Manuale Copia/Incolla Zero-API: `loadAiConfig()`, `saveAiConfig()`, `clearAiKeys()`, `parseAiKeys()`, `buildAiPrompts()`, `parseAiBatchResponse()`, `applyAiTrackResult()`, `applyBatchItemsToSongs()`, `generateManualAiPrompt()`, `applyManualAiResponse()`, `undoLastAiRun()`, `callAiBatchWithKeyRotation()`, `testAiConnection()`, `runAiLibraryOrganizer()`, `renderAiTabHtml()`, `bindAiTabEvents()`. |

---

## 🛠️ Come Lavorare su un Elemento Specifico

### Esempio 1: Modificare il comportamento dei Colori Copertina
1. Apri `CODE_MAP.md` e cerca "Colori Copertina".
2. Troverai: **SETTORE JS 12: MOTORE ESTRAZIONE COLORI COPERTINA & PALETTE DINAMICA**.
3. Cerca nel file `index.html` la stringa:
   `// SETTORE JS 12: MOTORE ESTRAZIONE COLORI COPERTINA`
4. Modifica unicamente le funzioni in quel blocco (`applyLavaCoverColors`, `setLavaVars`).

### Esempio 2: Modificare l'Header o l'Isola Dinamica
1. Cerca "Header" in `CODE_MAP.md`.
2. Troverai: **SETTORE CSS 04: HEADER UNIFICATO, ISOLA DINAMICA & GESTIONE NOTCH / CAMERE** e **SETTORE HTML 02**.
3. Intervieni all'interno del blocco CSS o HTML corrispondente.

### Esempio 3: Aggiornare o Aggiungere un'impostazione Audio
1. Troverai: **SETTORE JS 10** (Audio Engine) o **SETTORE JS 14** (Equalizzatore & DSP).

---

## 🚀 Note di Distribuzione e Cache PWA
- Il file `sw.js` controlla la cache offline tramite la costante `CACHE_NAME`.
- Ad ogni modifica a `index.html` o agli asset, incrementare la versione sia in `sw.js` (es. `gmusic-v201`) sia nella query string di registrazione in `index.html` (`sw.js?v=201`).
