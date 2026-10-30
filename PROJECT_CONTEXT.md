# G MUSIC — Project Context

> Documento di contesto e architettura del progetto **G MUSIC** (`il-mio-player`).

---

## 1. Panoramica del Progetto

**G MUSIC** è una Progressive Web App (PWA) client-side ad alte prestazioni per la riproduzione, gestione e catalogazione di file audio e musica. È progettata con un'interfaccia ultra-moderna ispirata al design **Liquid Glass** (glassmorfismo tridimensionale con riflessi speculari, rifrazione ottica, sfocature di sfondo dinamiche e illuminazione d'accento reattiva ai colori delle copertine).

L'applicazione funziona completamente nel browser e offline grazie a Service Worker e IndexedDB, con supporto completo a gesture mobili native (swipe su brani per coda/eliminazione con riempimento cromatico dinamico, scorrimento fluido tra tab, chiusura del player a fusione con il mini player e swipe orizzontale privo di scatti tra i brani).

---

## 2. Stack Tecnologico & Architettura

| Componente | Tecnologia | Ruolo |
| :--- | :--- | :--- |
| **Frontend Core** | Vanilla JavaScript (ES6+), HTML5, CSS3 Custom Properties | UI reattiva monolitica ad altissima velocità senza framework esterni pesanti |
| **Audio Engine** | HTML5 `<audio>` API & Web Audio API | Riproduzione audio, equalizzatore multibanda, spatializer 3D, bass boost, visualizzatore FFT su Canvas |
| **PWA & Offline** | Service Worker (`sw.js`, cache `gmusic-v89`) & Web App Manifest (`manifest.json`) | Installabilità nativa su iOS/Android/Desktop, caching delle risorse e funzionamento offline |
| **Metadati Audio** | `jsmediatags.min.js` | Estrazione locale di tag ID3 (titolo, artista, album, genere, anno) e copertine incorporate (estratte come Blob URL) |
| **Persistenza** | IndexedDB & LocalStorage | Salvataggio persistente dei file audio nella libreria, cronologia ascolti, playlist personalizzate, preferiti e impostazioni |
| **Backend API** | Vercel Serverless Function (`api/spotify.js`) | Estrazione metadati da URL Spotify (album/playlist) tramite scraping dell'embed per importazione tracce |
| **Hosting & Deploy** | Vercel (`vercel.json`) | Routing SPA, regole di no-cache per sviluppo e deployment globale |

---

## 3. Motore Fisico & Design System: Liquid Glass Motion Engine

Il design system unisce l'estetica **Liquid Glass** (vetro satinato ad alta rifrazione) a un motore di animazioni fluide a 120 FPS studiato appositamente per dispositivi touch (iPhone, iPad) e desktop.

1. **Illuminazione & Riflessi Dinamici**:
   - `var(--glass)` e `var(--card-grad)`: gradienti semi-trasparenti combinati con `backdrop-filter: blur(24px) saturate(190%)`.
   - Bordo superiore evidenziato con riflesso speculare (`border-top: 1.5px solid var(--border-highlight)`).
   - Accento cromatico dinamico estratto in tempo reale dalle copertine tramite Canvas (`colThm`) applicato a glow, pulsanti primari e indicatori.
2. **Curve di Transizione Organiche**:
   - Tutte le animazioni e i ritorni elastici utilizzano curve cinematiche morbide prive di rimbalzi stridenti: `cubic-bezier(0.22, 1, 0.36, 1)`, `cubic-bezier(0.2, 0.9, 0.3, 1)` e `cubic-bezier(0.18, 1, 0.32, 1)`.
3. **Merge Fade del Tema (Dark / Light)**:
   - Il passaggio tra modalità scura e chiara non avviene mai a scatto: sfrutta `document.startViewTransition` nativo oppure la classe CSS `.theme-cross-fading` per applicare una morbida dissolvenza incrociata di ~240ms su colori, sfondi, bordi e riflessi.
4. **Navigazione a Schede Morbida**:
   - Il passaggio tra le schede (`Brani`, `Playlist`, `Coda`, `Ascolti`) adotta uno scivolamento orizzontale a bassa escursione (18px) con leggera scala (0.995 -> 1) in 220ms per una risposta istantanea a latenza zero.

---

## 4. Mappa delle Funzionalità

### 4.1. Schede Principali (Tabs) & Azioni su Brani
- **Brani (Libreria)**:
  - Toolbar superiore con pulsante "Importa brani", selettore d'ordinamento (`Per nome`, `Per artista`, `Per album`), pulsanti Casuale e Preferiti.
  - Barra di ricerca a pillola Liquid Glass con icona lente e tasto di cancellazione rapida.
  - **Filtri a Chip Orizzontali & Mood Mix**: chip a scorrimento orizzontale con glassmorphism per tutti i generi musicali presenti nella libreria, più filtri speciali basati sul mood:
    - `⚡ Energia`: aggrega brani hip hop, rap, trap, rock, metal, electronic, dance, pop, edm, techno, house, punk, reggaeton, workout.
    - `☕ Chill`: aggrega brani lo-fi, chillout, acoustic, indie, r&b, soul, ambient, jazz, blues, lounge, downtempo, relax, piano.
  - **Gestione Featuring e Collaborazioni**: quando si ordina per artista, brani con più artisti (`feat.`, `ft.`, `featuring`, `with`, `&`, `,`, `/`) vengono suddivisi in modo da comparire sotto ogni singolo collaboratore (1°, 2°, n-esimo), preservando al contempo gruppi come gli `AC/DC`.
  - **Swipe su Riga con Riempimento Cromatico Dinamico**:
    - Swipe verso destra: rivela l'azione "Aggiungi alla coda" con l'area sottostante che si riempie gradualmente di un gradiente ciano dinamico brillante (`linear-gradient(90deg, ...)`) e bagliore reattivo all'estensione del tocco. La card del brano rimane pulita ed elegante.
    - Swipe verso sinistra: rivela l'azione "Elimina" con riempimento dinamico rosso vivo (`linear-gradient(270deg, ...)`).
- **Playlist**: Creazione, esportazione JSON, importazione e cover dinamiche a mosaico.
- **Coda (Queue)**: Gestione scaletta, riordinamento drag-and-drop e pulizia rapida.
- **Ascolti (Statistiche & Cronologia)**: Tracciamento brani più ascoltati, cronologia e tempo totale d'ascolto.

### 4.2. Full Player & Mini Player
- **Full Player**:
  - Copertina grande con luce ambientale reattiva e testi sincronizzati (LRC) con scorrimento fluido.
  - **Scorrimento Traccia Orizzontale Butter-Smooth (Zero Scatti, Zero Rotazione)**:
    - Scorrimento 1:1 hardware-accelerato (`translate3d`) ad altissima reattività (120 FPS) privo di rotazioni deformanti o clonazioni DOM superflue.
    - All'uscita, la traccia corrente scivola linearmente via in 160ms con curva `cubic-bezier(0.25, 1, 0.4, 1)`.
    - La nuova traccia subentra dal lato opposto partendo da ±65px e transita al centro in 240ms con curva `cubic-bezier(0.18, 1, 0.32, 1)`, assicurando un passaggio morbido e naturale sia con copertina che con testi visibili.
  - **Chiusura a Fusione con il Mini Player (Sheet Morphing)**:
    - Trascinando il lettore verso il basso (o premendo il tasto chiudi), il Full Player non si limita a scendere: calcola le coordinate esatte del Mini Player (`#mini`) e scala proporzionalmente verso di esso (`scale(~0.92)`), arrotondando gli angoli a 28px e dissolvendo progressivamente i controlli per fondersi visivamente nella barra in basso.
- **Mini Player**:
  - Barra flottante con backdrop blur satinato, barra di progresso zen, marquee del titolo e pulsanti di riproduzione essenziali.

### 4.3. Preview Apple (Schermata di Blocco & Centro di Controllo iOS/iPadOS)
- **Definizione**: Il termine **"Preview Apple"** designa la schermata multimediale con copertina d'album, barra di avanzamento e controlli remoti che compare quando un iPhone o un iPad è bloccato (Lock Screen), nel Centro di Controllo o nella Dynamic Island.
- **Controlli di Navigazione Traccia vs Salto Temporale**:
  - I pulsanti laterali mostrano **Skip Avanti (`>>`)** e **Skip Indietro (`<<`)** per saltare al brano successivo o precedente nella coda.
  - **Eliminazione dei tasti +10s / -10s**:
    1. Rimozione forzata (`null`) degli handler `seekforward` e `seekbackward`.
    2. Registrazione attiva e permanente di `nexttrack` (`smoothNext`) e `previoustrack` (`smoothPrev`).
    3. Calcolo della durata finita `getEffectiveDuration(s)` con passaggio immediato a `navigator.mediaSession.setPositionState`, impedendo a WebKit di trattare la musica come podcast o live stream.
    4. Re-binding dinamico degli action handlers tramite `bindMediaSessionActions()` ad ogni evento di riproduzione.

### 4.4. Isolamento Gesture iOS & Prevenzione Conflitti con l'App Switcher (Home Indicator)
- **Problema Risolto**: Evitare cambi traccia accidentali quando l'utente effettua lo swipe per cambiare app su iPhone o sfiora il bordo inferiore.
- **Soluzione Architetturale Implementata**:
  1. **Safe Zone di Sistema**: I tocchi che si originano negli 85px inferiori dello schermo (`t.clientY >= window.innerHeight - 85`) o entro 25px dai bordi laterali (`t.clientX <= 25 || t.clientX >= window.innerWidth - 25`) vengono bloccati immediatamente in `touchstart`.
  2. **Vincolo Contestuale per lo Skip**: Lo swipe orizzontale per cambiare brano è abilitato unicamente se il tocco si origina sulla copertina, sui metadati o sul container del testo (`fullCanHorizontalSkip`), e a distanza di sicurezza dai controlli inferiori (> 110px).
  3. **Interruzione al Multitasking (`touchcancel` & Background)**: Listener per `touchcancel`, `window.blur` e `visibilitychange` che invocano immediatamente `resetFullSwipe()`, annullando qualsiasi animazione o salto traccia pendente quando iOS passa all'App Switcher.

### 4.5. Motore di Ricerca & Sincronizzazione Testi ad Alta Precisione
- **Architettura di Matching Multi-Livello**:
  1. **Sanitizzazione & Estrazione Intelligente (`getSongSearchMeta`)**:
     - Preservazione dei nomi d'arte complessi con caratteri speciali (`AC/DC`, `Simon & Garfunkel`, `Earth, Wind & Fire`, `Lil Nas X`, `DMX`).
     - Estrazione automatica del pattern `Artista - Titolo` qualora il tag artista sia assente o generico.
     - Eliminazione chirurgica del rumore da video YouTube, festival e versioni speciali (`Sanremo`, `Videoclip Ufficiale`, `Testo Ufficiale`, `Visualizer`, `Remastered`).
  2. **Scoring Semantico a Parole Intere (`scoreLrcItem`)**:
     - Utilizzo del coefficiente Dice su insiemi di parole intere per evitare falsi positivi su titoli brevi ("One", "Stay").
     - Vincolo stringente sull'artista: se l'artista è noto e il candidato non vi corrisponde, viene penalizzato drasticamente (-80pt).
  3. **Tolleranza Temporale Rigida & Protezione da Fuori-Sincronia**:
     - Testi sincronizzati approvati con massima confidenza solo per scarti di durata $\le 3.5\text{s}$ (o $\le 6.0\text{s}$ con score elevatissimo).
     - Se lo scarto di durata supera $7.5\text{s}$, il testo viene servito in modalità plain-text (`lyricsSyncDisabled = true`) per evitare salti a strofe errate.
  4. **Fallback Multi-Provider & Modal di Selezione Alternativa**:
     - Query a cascata: `/api/get` esatto con durata -> `/api/get` flessibile -> `/api/search` strutturato -> query pulita senza parentesi -> fallback di emergenza plain-text su `lyrics.ovh`.
     - Nel modale "Cambia versione testo", badge visivi chiari per la corrispondenza esatta della durata (`⭐ Durata identica`, `⏱️ Durata compatibile`).

---

## 5. Struttura dei File

```
Player/
├── il-mio-player/
│   ├── index.html              # Core monolitico: markup, stili CSS e logica JS (PWA v89)
│   ├── index_optimized.html    # Versione snella ottimizzata ad alte prestazioni
│   ├── sw.js                   # Service Worker PWA (caching & offline manager, cache gmusic-v89)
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
├── project context.md          # Documento di contesto architetturale (root)
└── PROJECT_CONTEXT.md          # Mirror di contesto architetturale (root)
```

---

## 6. Regole di Sviluppo e Manutenzione

1. **Gestione Git**:
   - Tutte le operazioni Git (`commit`, `push`, `branch`, ecc.) sono gestite manualmente dall'utente. Nessun tool o agente automatico deve eseguire comandi git.
2. **Preview Apple & Media Session**:
   - Mantenere sempre attivi gli handler `nexttrack` e `previoustrack` ed escludere categoricamente `seekforward` e `seekbackward` per impedire la comparsa indesiderata dei tasti +10s / -10s sulla lockscreen di iOS.
3. **Fisica delle Animazioni**:
   - Mantenere rigorosamente l'approccio **Liquid Glass**: zero rimbalzi esagerati, zero rotazioni innaturali durante lo swipe tra brani. Privilegiare curve `cubic-bezier(0.22, 1, 0.36, 1)`, `cubic-bezier(0.2, 0.9, 0.3, 1)` e `cubic-bezier(0.18, 1, 0.32, 1)`.
4. **Gestione Cache Service Worker**:
   - Quando si effettuano aggiornamenti significativi su `index.html` o risorse statiche, incrementare il valore di `CACHE_NAME` in `sw.js` (es. `gmusic-v89`) e i parametri `?v=XX` nei tag `<link>` e `<script>` in `index.html`, in modo da forzare il refresh immediato nei client PWA installati.
5. **Preservazione Layout Monolitico**:
   - Tutte le funzionalità rimangono integrate nel file unico ad alte prestazioni senza frammentazione non necessaria in bundle build complessi.
6. **Gestione Fine Traccia & Crossfade Engine**:
   - Utilizzare sempre `clearFade()` per annullare i timer di dissolvenza residui prima di avviare un nuovo brano o durante lo scrubbing.
   - Quando la barra di avanzamento viene trascinata a fine corsa (`>= 99.2%`), attivare la transizione immediata a `next()` per evitare che il tag `<audio>` rimanga bloccato in stallo su EOF.
   - Ripristinare sempre il volume a 1 (`setAudioVol(1)`) all'inizio di ogni riproduzione per prevenire brani mutati in background.
7. **Isolamento Gesture & Home Bar iOS**:
   - Non rimuovere mai l'esclusione della Safe Zone inferiore (85px) e laterale (25px) dagli eventi touch di `#full`, `#main` e `#mini`.
   - Il cambio brano via swipe deve sempre richiedere l'origine sulla copertina o sui metadati e gestire il rollback immediato su `touchcancel`, `window.blur` e `visibilitychange`.
8. **Precisione Testi & Corrispondenza Temporale**:
   - Non associare mai testi sincronizzati a brani con scostamento di durata superiore a 7.5s rispetto al file audio reale.
   - Mantenere la bonifica dei metadati per non compromettere artisti con caratteri speciali e ripulire il rumore da video YouTube.
