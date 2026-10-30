# G MUSIC — Project Context

> Documento di contesto e architettura del progetto **G MUSIC** (`il-mio-player`).

---

## 1. Panoramica del Progetto

**G MUSIC** è una Progressive Web App (PWA) client-side ad alte prestazioni per la riproduzione, gestione e catalogazione di file audio e musica. È progettata con un'interfaccia ultra-moderna ispirata al design **Liquid Glass** (glassmorfismo tridimensionale con riflessi speculari, rifrazione ottica, sfocature di sfondo dinamiche e illuminazione d'accento reattiva ai colori delle copertine).

L'applicazione funziona completamente nel browser e offline grazie a Service Worker e IndexedDB, con supporto completo a gesture mobili native (swipe su brani per coda/eliminazione, scorrimento tra tab, chiusura gestuale del lettore).

---

## 2. Stack Tecnologico & Architettura

| Componente | Tecnologia | Ruolo |
| :--- | :--- | :--- |
| **Frontend Core** | Vanilla JavaScript (ES6+), HTML5, CSS3 Custom Properties | UI reattiva monolitica ad altissima velocità senza framework esterni pesanti |
| **Audio Engine** | HTML5 `<audio>` API & Web Audio API | Riproduzione audio, equalizzatore multibanda, spatializer 3D, bass boost, visualizzatore FFT su Canvas |
| **PWA & Offline** | Service Worker (`sw.js`) & Web App Manifest (`manifest.json`) | Installabilità nativa su iOS/Android/Desktop, caching delle risorse e funzionamento offline |
| **Metadati Audio** | `jsmediatags.min.js` | Estrazione locale di tag ID3 (titolo, artista, album, genere, anno) e copertine incorporate (estratte come Blob URL) |
| **Persistenza** | IndexedDB & LocalStorage | Salvataggio persistente dei file audio nella libreria, cronologia ascolti, playlist personalizzate, preferiti e impostazioni |
| **Backend API** | Vercel Serverless Function (`api/spotify.js`) | Estrazione metadati da URL Spotify (album/playlist) tramite scraping dell'embed per importazione tracce |
| **Hosting & Deploy** | Vercel (`vercel.json`) | Routing SPA, regole di no-cache per sviluppo e deployment globale |

---

## 3. Motore Fisico & Design System: Liquid Glass Motion Engine

Il lettore adotta una filosofia visiva e cinetica chiamata **Liquid Glass**:
- **Trasparenza & Luce Speculare**: Bordi superiori con highlight luminoso (`border-top: 1.5px solid var(--border-highlight)`), riflessi interni (`inset 0 1px 1.5px rgba(255, 255, 255, 0.45)`), e sfocature profonde multi-livello (`backdrop-filter: blur(28px) saturate(210%)`).
- **Doppio Tema Nativo**:
  - *Dark Mode*: Deep Navy / Midnight Black con accenti Cyan (`#00f0ff`), Cobalt e Sky Blue.
  - *Light Mode*: Crisp Frosted Glass con sfumature celesti ad alta leggibilità.
- **Dinamica dei Movimenti (No Bouncy / Fluid Glass)**:
  - **Zero rimbalzi gommosi**: eliminati gli overshoot elastici tipici degli spring aggressivi (curve tipo `1.56` o `1.35`), sostituiti da curve di decelerazione fluida e ammortizzata.
  - **Curve Standard del Sistema**:
    - `--fluid-glass: cubic-bezier(0.22, 1, 0.36, 1)` / `cubic-bezier(0.18, 1, 0.32, 1)`: Movimento standard fluidissimo per transizioni di sistema e carosello tracce.
    - `--fluid-smooth: cubic-bezier(0.16, 1, 0.3, 1)`: Scorrimento fluido per indicatori, sheet modali e notifiche toast.
    - `--fluid-press: cubic-bezier(0.25, 1, 0.5, 1)`: Compressione tattile immediata ma morbida.
    - `--fluid-release: cubic-bezier(0.2, 0.95, 0.3, 1)`: Ritorno rilassato senza rimbalzo.
    - `--fluid-float: cubic-bezier(0.42, 0, 0.58, 1)`: Galleggiamento sinuoso e organico per la copertina e il pulsante Play.
  - **Feedback al Tocco**:
    - Compressione sottile e calibrata (`scale(0.955)` per pulsanti generali, `scale(0.94)` per il tasto Play, `scale(0.985)` per le righe brano).
    - Leggero incremento di luminosità refrattiva (`filter: brightness(1.08)` o glow speculare) per simulare la pressione su una superficie di vetro illuminato.

---

## 4. Mappa delle Funzionalità

### 4.1. Schede Principali (Tabs)
1. **Brani (Libreria)**:
   - Elenco tracce con copertina, titolo, artista, album e durata.
   - Ricerca istantanea full-text con highlight.
   - Ordinamento: Alfabetico, Artista, Album, Data aggiunta, Più ascoltati, Preferiti.
   - Importazione locale di file singoli o intere cartelle con mantenimento metadati.
   - Importatore Spotify integrato (tramite API backend).
   - Swipe gestures su ogni riga:
     - **Swipe verso destra**: rivela pulsante o aggiunge direttamente il brano in coda di riproduzione.
     - **Swipe verso sinistra**: rivela pulsante o avvia conferma rimozione/eliminazione del brano.
2. **Playlist**:
   - Creazione, rinomina, ordinamento e cancellazione di playlist personalizzate.
   - Aggiunta ed estrazione rapida di tracce.
3. **Coda (Queue)**:
   - Visualizzazione della coda dinamica e brani successivi.
   - Riordinamento tramite drag-and-drop con drag handle.
   - Pulizia e gestione on-the-fly.
4. **Ascolti (History)**:
   - Tracciamento automatico dei brani ascoltati con timestamp e conteggio ascolti.

### 4.2. Full Player & Mini Player
- **Full Player**:
  - Copertina grande con effetto float a sospensione liquida e luce ambientale reattiva (`cov-ambient`).
  - Scrubber temporale fluido con thumbnail e indicatore touch ingrandito morbido.
  - Testi sincronizzati (LRC) con scorrimento automatico, sfocatura alto/basso e focus lenticolare sulla strofa corrente.
  - Controlli: Shuffle, Repeat (Tutti / Singolo brano), Crossfade regolabile (0-12s), Sleep Timer, Regolazione Pitch/Velocità.
  - Chiusura gestuale tramite drag verso il basso con ritorno fluido.
  - **Liquid Glass Track Carousel**:
    - Scorrimento orizzontale 1:1 con deformazione ottica refrattiva (inclinazione dinamica `rotate`, compressione di scala `scale` e parallasse sui metadati).
    - Transizione a carosello continua: il brano uscente continua a scivolare fluidamente fuori dallo schermo nella direzione dello swipe tramite un clone fantasma temporaneo, mentre il nuovo brano entra dal lato opposto con decelerazione morbida `cubic-bezier(0.18, 1, 0.32, 1)`.
    - Riconoscimento della velocità di flick per transizioni immediate con sfioramento rapido.
    - Supporto bidirezionale fluido sia in modalità copertina sia in modalità testi sincronizzati.
- **Mini Player**:
  - Barra flottante con backdrop blur, sottile barra di avanzamento superiore, copertina, titolo scorrevole (marquee zen) e controlli essenziali Play/Pausa e Successivo.

### 4.3. Preview Apple (Schermata di Blocco & Centro di Controllo iOS/iPadOS)
- **Definizione**: Il termine **"Preview Apple"** designa la schermata multimediale con copertina d'album, barra di avanzamento e controlli remoti che compare quando un iPhone o un iPad è bloccato (Lock Screen), nel Centro di Controllo o nella Dynamic Island.
- **Controlli di Navigazione Traccia vs Salto Temporale**:
  - I pulsanti laterali mostrano **Skip Avanti (`>>`)** e **Skip Indietro (`<<`)** per saltare al brano successivo o precedente nella coda.
  - **Eliminazione dei tasti +10s / -10s**: Su iOS WebKit, i tasti +10s / -10s (o +15s) vengono mostrati se sono registrati handler di seeking temporale (`seekforward` / `seekbackward`) o se la durata del brano non è determinata (es. `Infinity` nei Blob URL).
  - **Soluzione Architetturale Implementata**:
    1. Rimozione forzata (`null`) degli handler `seekforward` e `seekbackward`.
    2. Registrazione attiva e permanente di `nexttrack` (`smoothNext`) e `previoustrack` (`smoothPrev`).
    3. Calcolo della durata finita `getEffectiveDuration(s)` con passaggio immediato a `navigator.mediaSession.setPositionState`, impedendo a WebKit di trattare la musica come podcast o live stream.
    4. Re-binding dinamico degli action handlers tramite `bindMediaSessionActions()` ad ogni evento di riproduzione (`play`, `playing`, `loadedmetadata` e cambio traccia).

### 4.4. Isolamento Gesture iOS & Prevenzione Conflitti con l'App Switcher (Home Indicator)
- **Problema Risolto**: Su iPhone, lo scorrimento orizzontale sulla barra inferiore (Home Indicator) serve per passare istantaneamente da un'app all'altra. L'engine gestuale del Full Player intercettava tale movimento scambiandolo per il gesto di cambio brano (`smoothNext()` / `smoothPrev()`), causando cambi traccia involontari durante il multitasking.
- **Soluzione Architetturale Implementata**:
  1. **Safe Zone di Sistema**: I tocchi che si originano negli 85px inferiori dello schermo (`t.clientY >= window.innerHeight - 85`) o entro 25px dai bordi laterali (`t.clientX <= 25 || t.clientX >= window.innerWidth - 25`) vengono bloccati immediatamente in `touchstart`.
  2. **Vincolo Contestuale per lo Skip**: Lo swipe orizzontale per cambiare brano è abilitato unicamente se il tocco si origina sulla copertina, sui metadati o sul container del testo (`fullCanHorizontalSkip`), e a distanza di sicurezza dai controlli inferiori.
  3. **Soglia Intenzionale Aumentata**: La soglia di attivazione dello swipe orizzontale è elevata a 65px (o 35px con flick rapido) per impedire trigger accidentali.
  4. **Interruzione al Multitasking (`touchcancel` & Background)**: Aggiunta di listener per `touchcancel`, `window.blur` e `visibilitychange` che invocano immediatamente `resetFullSwipe()`, annullando qualsiasi animazione o salto traccia pendente quando iOS passa all'App Switcher o l'app perde visibilità.

### 4.5. Motore di Ricerca & Sincronizzazione Testi ad Alta Precisione
- **Problema Risolto**: Brani con titoli brevi o comuni (es. "One", "Stay", "Hold On") o scaricati da YouTube/video con diciture accessorie ricevevano testi errati o completamente fuori sincronia temporale (>10s di sfasamento).
- **Architettura di Matching Multi-Livello**:
  1. **Sanitizzazione & Estrazione Intelligente (`getSongSearchMeta`)**:
     - Preservazione dei nomi d'arte complessi con caratteri speciali (`AC/DC`, `Simon & Garfunkel`, `Earth, Wind & Fire`, `Lil Nas X`, `DMX`).
     - Estrazione automatica del pattern `Artista - Titolo` qualora il tag artista sia assente o "Artista sconosciuto".
     - Eliminazione chirurgica del rumore da video YouTube, festival e versioni speciali (`Sanremo`, `Videoclip Ufficiale`, `Testo Ufficiale`, `Visualizer`, `Remastered`).
  2. **Scoring Semantico a Parole Intere (`scoreLrcItem`)**:
     - Utilizzo del coefficiente Dice su insiemi di parole intere anziché banali inclusioni di sottostringhe, impedendo a parole come "Love" di abbinare brani non correlati.
     - Vincolo stringente sull'artista: se l'artista è noto e il candidato non vi corrisponde, viene penalizzato drasticamente (-80pt) escludendolo dalla selezione.
  3. **Tolleranza Temporale Rigida & Protezione da Fuori-Sincronia**:
     - Testi sincronizzati approvati con massima confidenza solo per scarti di durata $\le 3.5	ext{s}$ (o $\le 6.0	ext{s}$ con score elevatissimo).
     - Se lo scarto di durata supera $7.5	ext{s}$, il testo viene servito in modalità plain-text (`lyricsSyncDisabled = true`) per evitare che il player salti a strofe sbagliate durante l'ascolto.
  4. **Fallback Multi-Provider & Modal di Selezione Alternativa**:
     - Query a cascata: `/api/get` esatto con durata -> `/api/get` flessibile -> `/api/search` strutturato -> query pulita senza parentesi -> fallback di emergenza plain-text su `lyrics.ovh`.
     - Nel modale "Cambia versione testo", badge visivi chiari per la corrispondenza esatta della durata (`⭐ Durata identica`, `⏱️ Durata compatibile`).

---

## 5. Struttura dei File

```
Player/
├── il-mio-player/
│   ├── index.html              # Core monolitico: markup, stili CSS e logica JS
│   ├── sw.js                   # Service Worker PWA (caching & offline manager)
│   ├── manifest.json           # Configurazione PWA (icone, temi, display standalone)
│   ├── vercel.json             # Regole di routing e intestazioni HTTP no-cache per Vercel
│   ├── jsmediatags.min.js      # Libreria locale estrazione ID3 / cover art
│   ├── api/
│   │   └── spotify.js          # Serverless function Vercel per scraping tracce Spotify
│   ├── icon.svg                # Icona vettoriale primaria G MUSIC
│   ├── favicon.png             # Favicon browser 32x32
│   ├── icon-192.png            # Icona PWA 192x192
│   ├── icon-512.png            # Icona PWA 512x512
│   └── apple-touch-icon.png    # Icona per iOS Safari Homescreen
└── project context.md          # Questo documento di contesto architetturale
```

---

## 6. Regole di Sviluppo e Manutenzione

1. **Gestione Git**:
   - Tutte le operazioni Git (`commit`, `push`, `branch`, ecc.) sono gestite manualmente dall'utente. Nessun tool o agente automatico deve eseguire comandi git.
2. **Preview Apple & Media Session**:
   - Mantenere sempre attivi gli handler `nexttrack` e `previoustrack` ed escludere categoricamente `seekforward` e `seekbackward` per impedire la comparsa indesiderata dei tasti +10s / -10s sulla lockscreen di iOS.
3. **Fisica delle Animazioni**:
   - Mantenere rigorosamente l'approccio **Liquid Glass**: zero rimbalzi esagerati, zero curve con overshoot superiore a 1.0 (evitare `1.56`, `1.35`, ecc.). Privilegiare curve `cubic-bezier(0.22, 1, 0.36, 1)` e `cubic-bezier(0.18, 1, 0.32, 1)`.
4. **Gestione Cache Service Worker**:
   - Quando si effettuano aggiornamenti significativi su `index.html` o risorse statiche, incrementare il valore di `CACHE_NAME` in `sw.js` (es. `gmusic-v88`) e i parametri `?v=XX` nei tag `<link>` in `index.html`, in modo da forzare il refresh immediato nei client PWA installati.
5. **Preservazione Layout Monolitico**:
   - Tutte le funzionalità rimangono integrate nel file unico ad alte prestazioni senza frammentazione non necessaria in bundle build complessi.
6. **Gestione Fine Traccia & Crossfade Engine**:
   - Utilizzare sempre `clearFade()` per annullare i timer di dissolvenza residui prima di avviare un nuovo brano o durante lo scrubbing.
   - Quando la barra di avanzamento viene trascinata a fine corsa (`>= 99.2%`), attivare la transizione immediata a `next()` per evitare che il tag `<audio>` rimanga bloccato in stallo su EOF senza emettere eventi.
   - Ripristinare sempre il volume a 1 (`setAudioVol(1)`) all'inizio di ogni riproduzione per prevenire brani mutati in background.
7. **Isolamento Gesture & Home Bar iOS**:
   - Non rimuovere mai l'esclusione della Safe Zone inferiore (85px) e laterale (25px) dagli eventi touch di `#full`, `#main` e `#mini`.
   - Il cambio brano via swipe deve sempre richiedere l'origine sulla copertina o sui metadati e gestire il rollback immediato su `touchcancel`, `window.blur` e `visibilitychange`.
8. **Precisione Testi & Corrispondenza Temporale**:
   - Non associare mai testi sincronizzati a brani con scostamento di durata superiore a 7.5s rispetto al file audio reale.
   - Mantenere la bonifica dei metadati per non compromettere artisti con caratteri speciali e ripulire il rumore da video YouTube.
