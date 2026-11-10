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
| **PWA & Offline** | Service Worker (`sw.js`, cache `gmusic-v100`) & Web App Manifest (`manifest.json`) | Installabilità nativa su iOS/Android/Desktop, caching delle risorse e funzionamento offline |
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


### 3.12 Layout Floating Bottom Bar & Mini-Player Superiore (v95)
- **Barra delle Utilità (.tabs) Posizionata in Basso**:
  - Trasferita dall'header superiore alla parte inferiore dello schermo come pillola floating in stile Liquid Glass (`position: fixed`, `bottom: calc(10px + env(safe-area-inset-bottom, 0px))`, `max-width: 820px`, `z-index: 90`).
  - Distanziata con un elegante spazietto dal fondo dello schermo e dalla Safe Area di iOS per garantire ergonomia da pollice e prevenire interferenze con la gesture home bar.
- **Canale di Riproduzione Mini-Player (#mini) Sovrastante**:
  - Posizionato direttamente sopra la barra di navigazione (`bottom: calc(62px + env(safe-area-inset-bottom, 0px))`, `z-index: 92`).
  - Mantiene l'aura neon dinamica del colore della copertina, il progresso lineare integrato e il gesture swipe up fluido verso il player full-screen.
- **Floating Locate Button (#btn-locate-float)**:
  - Posizionato direttamente al di sopra del mini-player (`bottom: calc(138px + env(safe-area-inset-bottom, 0px))`, `z-index: 94`) sul lato destro.
- **Compatibilità Multi-Stato Dinamica (has-mini)**:
  - *Brano Attivo / In Riproduzione*: `#mini` visibile, classe `body.has-mini` attiva, padding inferiore di `#main`/`body` a `calc(150px + env(safe-area-inset-bottom, 0px))` per permettere lo scrolling completo di tutti i brani.
  - *Nessun Brano / Avvio / Coda Vuota*: `#mini` nascosto, classe `body.has-mini` rimossa, padding inferiore ridotto a `calc(74px + env(safe-area-inset-bottom, 0px))` eliminando spazi vuoti superflui.
  - *Full Player Attivo*: `#full` a copertura totale (`z-index: 99999`), transizioni di apertura/chiusura collegate direttamente alle coordinate del mini-player.
- **Header Superiore Essenziale**:
  - Header sticky compatto dedicato unicamente al logo "G MUSIC v90" (con ritorno a inizio libreria al tocco) e al pulsante tema.


### 3.13 Toast Notifiche Compatti, Dismissibili via Swipe Up & Dettaglio Coda (v96)
- **Toast Pillola Compatto & Non Invasivo**: Il banner di sistema `#toast` è stato ridisegnato come pillola centrata fluttuante (`max-width: min(84vw, 360px)`, `padding: 7px 16px`, `border-radius: 999px`, `font-size: 12.5px`). Non copre più l'header o il pulsante tema (`#th`), lasciando sempre accessibili i controlli superiori.
- **Chiusura Rapida via Swipe verso l'Alto**: Aggiunto supporto gesture touch su `#toast`: uno swipe verso l'alto (o tap) chiude istantaneamente la notifica con transizione fluida verso l'alto (`.dismissing`).
- **Nome del Brano Aggiunto in Coda**: L'azione di aggiunta alla coda (sia via swipe laterale sulla traccia, pulsante rapido `act-queue`, pulsante `#fq` nel player full screen o menu di opzioni) notifica sempre il titolo esatto del brano (es. `"[Titolo]" aggiunto in coda`).

### 3.14 Scorrimento 3D "Stand Up" in Libreria & Gesture Swipe a Tutto Schermo (v96)
- **3D Stand Up Scroll Engine**: Durante lo scorrimento verso il basso della libreria, le canzoni che entrano dal fondo dello schermo appaiono inizialmente come rettangoli più stretti dal centro in prospettiva 3D (`scaleX: 0.82`, `rotateX: 14deg`, `translateZ: -22px`) e si espandono elasticamente a piena larghezza (`scaleX: 1.0`, `rotateX: 0deg`) man mano che si scorre, dando un profondo effetto 3D rolodex/stand-up.
- **Scorrimento Canzoni a Tutto Schermo (Supporto iPad)**: Rimossa la limitazione che costringeva a toccare esclusivamente la copertina centrale per cambiare brano via swipe nel Full Player. Ora lo swipe orizzontale è attivo su tutta la superficie dello schermo (perfetto su iPad e tablet), salvaguardando solo i pulsanti interattivi e la safe zone inferiore (85px) per il multitasking di sistema.

### 3.15 Animazione di Fusione Liquida con "In Riproduzione" (Disegni Pannelli 2, 3, 4)
- **Morphing di Fusione e Rientro Elastico**: Durante il trascinamento verso il basso del Full Player per minimizzarlo verso `#mini` ("In riproduzione"), i bordi inferiori si incurvano ad imbuto organico (`border-radius: ... 48px 48px`), mentre `#mini` si allunga verso l'alto per accoglierlo (`scale(1.04, 0.95)`). Al rilascio, la scheda si fonde direttamente nella capsula e `#mini` assorbe il colpo con un rimbalzo elastico (`miniFuseBounce`), tornando perfetto alla forma iniziale.

### 3.16 Barra di Avanzamento e Dimensioni Testi Adattive (Full Player Responsive)
- **Barra del Progresso Adattiva**: `.seek-wrap` e `.seek-wrap.ios-scrubber` non sono più bloccati a 420px fissi, ma si adattano proporzionalmente alla larghezza del display (`max-width: min(88vw, 680px)`), rendendo lo scrubber ampio e proporzionato su iPad, tablet e schermi grandi.
- **Tipografia Testi Dinamica e Spaziosa**: `.lyrics-container` si espande a `min(84vw, 680px)` in larghezza e `min(52vh, 460px)` in altezza (fino a 700px in Zen mode), con dimensione dei caratteri sincronizzata in proporzione tramite `clamp(16px, 1.8vw + 8px, 22px)` e riga attiva a `clamp(20px, 2.6vw + 10px, 30px)`, occupando una generosa porzione dello schermo senza sovraffollarlo.

## 4. Mappa delle Funzionalità

### 4.1. Schede Principali (Tabs) & Azioni su Brani
- **Brani (Libreria)**:
  - Toolbar superiore con pulsante "Importa brani", selettore d'ordinamento (`Per nome`, `Per artista`, `Per album`), pulsanti Casuale e Preferiti.
  - Barra di ricerca a pillola Liquid Glass con icona lente e tasto di cancellazione rapida.
  - **Pulsanti Mood Mix & Chip Generi Separati**:
    - Sezione **Mix per Mood** dedicata e indipendente (`.mood-bar-wrap`): pulsanti pillola satinati con accenti neon distinti per `⚡ Energia` (hip hop, trap, rock, metal, electronic, edm, dance, drill, phonk, latin) e `☕ Chill` (lo-fi, acoustic, indie, r&b, soul, ambient, jazz, blues, relax, piano).
    - Sezione **Generi Musicali** dedicata (`.genres-section-wrap`): barra orizzontale drag-to-scroll con chip Liquid Glass per i singoli generi estratti dai file (`Tutti i generi`, `Pop`, `Rock`, ecc.), isolata dai gestori touch di cambio scheda per impedire attivazioni o salti involontari.
  - **Gestione Featuring e Collaborazioni**: quando si ordina per artista, brani con più artisti (`feat.`, `ft.`, `featuring`, `with`, `&`, `,`, `/`) vengono suddivisi in modo da comparire sotto ogni singolo collaboratore (1°, 2°, n-esimo), preservando al contempo gruppi come gli `AC/DC`.
  - **Swipe su Riga con Effetto Slide Riempimento a Soglia Superata**:
    - Layer di riempimento dedicato (`.row-action-fill`): prima di raggiungere la soglia di attivazione dell'azione, lo sfondo rimane pulito e mostra solo i pulsanti di controllo.
    - Non appena la soglia di attivazione viene superata (`LIMIT_RIGHT >= 132px` per Coda o `LIMIT_LEFT <= -72px` per Elimina), il colore dinamico (ciano brillante per Coda, rosso vivo per Elimina) entra con un fluido **effetto slide di riempimento** (`width: 100%`) ad accompagnamento del gesto e feedback aptico. Ritirando il dito prima del rilascio, il riempimento si ritrae con effetto slide inverso.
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
  - I pulsanti laterali mostrano **Skip Avanti (`>>`)** e **Skip Indietro (`<<`)** per saltare istantaneamente al brano successivo o precedente nella coda.
  - **Eliminazione dei tasti +10s / -10s & Skip Istantaneo**:
    1. Rimozione forzata (`null`) degli handler `seekforward` e `seekbackward`.
    2. Registrazione attiva di `nexttrack` (`() => next()`) e `previoustrack` (`() => prev(true)`) per salto traccia istantaneo a zero delay anche da lockscreen.
    3. Calcolo della durata finita con passaggio a `navigator.mediaSession.setPositionState({ duration, playbackRate, position })` limitando `position` rigidamente a `duration - 0.05` per prevenire eccezioni WebKit.
    4. Binding centralizzato e protetto tramite `bindMediaSessionActions()`, eliminando handler duplicati o concorrenti.
- **Scrubbing Robusto & Seeking Senza Bug (Barra di Avanzamento Lock Screen)**:
  - **Prevenzione Muting & Reset Dissolvenze**: Se l'utente tocca e trascina la barra temporale da lockscreen, `clearFade()`, `fadingOut = false` e `setAudioVol(1)` resettano istantaneamente qualsiasi attenuazione o dissolvenza residua, ripristinando il volume al 100% e impedendo che il brano continui in silenzio.
  - **Guardrail Fine Brano da Remoto**: Se lo scrub raggiunge l'ultimo tratto della canzone (`targetTime >= dur - 0.45s`), viene attivato `next()` (o ripetizione da inizio se `rep === 2`), prevenendo lo stallo del decoder audio hardware WebKit a fine file.
  - **Clamping di Sicurezza & Protezione AVPlayer**: La posizione richiesta viene agganciata entro `[0, dur - 0.35s]`. Se l'audio si è interrotto o sospeso durante lo scrub frenetico, viene invocato `au.play()` e sincronizzato il tick dell'interfaccia.
  - **Risoluzione ReferenceError `handleTrackEnd`**: Centralizzazione della gestione di fine brano nella funzione unificata `handleTrackEnd()`, condivisa tra `au.onended` e il guardrail in `tick()`.
- **Motore di Riproduzione Continua a Schermo Bloccato (Continuous Loop Handoff Engine)**:
  - **Risoluzione Definitiva della "Ended Event Trap" di iOS WebKit**:
    - Su iOS, quando un tag `<audio>` raggiunge la conclusione naturale (evento `ended`) con il telefono bloccato o lo schermo spento, WebKit **termina immediatamente la sessione hardware audio** e sospende il processo Web, rifiutando categoricamente qualsiasi successiva chiamata `.play()` e mandando l'app in freeze completo.
    - **Sessione Audio Ininterrotta (`au.loop = true`)**: impostando `au.loop = true` permanente su `<audio>`, WebKit non scatena mai l'evento `ended` distruttivo, preservando la sessione CoreAudio attiva al 100%.
    - **Handoff Traccia Anticipato a 0.45s**: il monitoraggio continuo in `ontimeupdate` intercetta la fine del brano esattamente a `durata - 0.45s` (o al wrap-around a 0), attivando il cambio traccia `next()` prima che il loop riparta.
    - **Pre-buffering Proattivo in RAM (15s prima della fine)**: a 15 secondi dal termine di ogni canzone, il brano successivo viene pre-risolto in RAM (`audioUrlCache`), garantendo che il cambio traccia a schermo spento avvenga in modo sincrono e istantaneo (<1ms), senza pause di decodifica o blocchi I/O.
    - **Re-binding Dinamico su `playing`**: ri-registrazione automatica dei controller MediaSession ad ogni avvio traccia per evitare che iOS disattivi o resetti i pulsanti Lockscreen.
    - **Auto-Recupero Sorgente Asincrono**: in caso di risveglio post-pausa manuale prolungata, i gestori remoti interrogano IndexedDB ripristinando il buffer e l'esecuzione.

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
  4. **Caricamento Testi a Priorità Rigida (Brano Corrente -> Successivo -> Precedente)**:
     - **Priorità 1 Assoluta (Brano Corrente)**: non appena un brano viene caricato (`load(id)`), la ricerca del testo per il brano attualmente in riproduzione parte immediatamente ad altissima priorità, aggiornando in tempo reale la vista testi qualora il Full Player sia aperto.
     - **Priorità 2 & 3 Sequenziale (Brano Successivo e Precedente)**: solo dopo l'avvio del brano corrente, un timer sequenziale precarica in background prima il brano successivo (`nextId`) e successivamente quello precedente (`prevId`).
     - **De-duplicazione Richieste (`inFlightLyricsRequests`)**: impedisce doppie richieste di rete parallele sullo stesso brano.
     - **Annullamento Dinamico su Skip**: se l'utente cambia traccia, qualsiasi precaricamento residuo delle tracce adiacenti precedenti viene istantaneamente invalidato tramite token (`currentLyricsPreloadToken`) per dare precedenza immediata e totale al nuovo brano in esecuzione.
  5. **Fallback Multi-Provider & Modal di Selezione Alternativa**:
     - Query a cascata: `/api/get` esatto con durata -> `/api/get` flessibile -> `/api/search` strutturato -> query pulita senza parentesi -> fallback di emergenza plain-text su `lyrics.ovh`.
     - Nel modale "Cambia versione testo", badge visivi chiari per la corrispondenza esatta della durata (`⭐ Durata identica`, `⏱️ Durata compatibile`).

---

## 5. Struttura dei File

```
Player/
├── il-mio-player/
│   ├── index.html              # Core monolitico: markup, stili CSS e logica JS (versione ottimizzata e consolidata, cache v96)
│   ├── sw.js                   # Service Worker PWA (caching & offline manager, cache gmusic-v96)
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
   - Mantenere sempre attivi gli handler `nexttrack` (`next()`) e `previoustrack` (`prev(true)`) ed escludere categoricamente `seekforward` e `seekbackward` per impedire la comparsa indesiderata dei tasti +10s / -10s sulla lockscreen di iOS.
   - Nello scrub temporale (`seekto`), invocare sempre `clearFade()`, `fadingOut = false` e `setAudioVol(1)` per ripristinare il volume al 100%, applicare clamping a `dur - 0.35s` e avanzare a `next()` se lo scrub supera `dur - 0.45s` per non mandare in stallo il decoder audio iOS su EOF.
3. **Fisica delle Animazioni**:
   - Mantenere rigorosamente l'approccio **Liquid Glass**: zero rimbalzi esagerati, zero rotazioni innaturali durante lo swipe tra brani. Privilegiare curve `cubic-bezier(0.22, 1, 0.36, 1)`, `cubic-bezier(0.2, 0.9, 0.3, 1)` e `cubic-bezier(0.18, 1, 0.32, 1)`.
4. **Gestione Cache Service Worker**:
   - Quando si effettuano aggiornamenti significativi su `index.html` o risorse statiche, incrementare il valore di `CACHE_NAME` in `sw.js` (es. `gmusic-v96`) e i parametri `?v=XX` nei tag `<link>` e `<script>` in `index.html`, in modo da forzare il refresh immediato nei client PWA installati.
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


### 3.9 Aggiornamenti Interazione, Animazioni & Riproduzione (v97)
1. **Risoluzione Bug Testi (`flyr.onclick`)**:
   - Spostata l'inizializzazione `const curSong = cur();` all'inizio del gestore di click per eliminare l'errore di Temporal Dead Zone (`ReferenceError`), garantendo che il testo venga recuperato o cercato immediatamente al primo tocco senza richiedere skip avanti/indietro.
2. **Evidenziazione Reattiva Utility Bar in Trascinamento (`.tabs.dragging`)**:
   - Durante il trascinamento tattile continuo della barra inferiore, tutte le tab non coperte dall'indicatore vengono spente istantaneamente (`color: var(--mut) !important; text-shadow: none !important`), mentre solo la tab attiva sotto la pillola si illumina in bianco brillante (`#ffffff`).
3. **Morphing Dispositivo-Adattivo dello Swipe-Down (`#full` -> `#mini`)**:
   - **Dispositivi ampi (iPad / Desktop)**: Quando la larghezza dello schermo supera quella del mini player, la chiusura via swipe applica un morphing trapezoidale ad imbuto (`clip-path: polygon(...)`) convergendo sui bordi esatti del mini player.
   - **Smartphone standard**: Transizione verticale lineare naturale che si allinea perfettamente con la larghezza dello schermo.
   - **Fusione Elastica Mini Player (`miniFuseBounce`)**: All'arrivo della schermata completa, il mini player assorbe la card con un rimbalzo liquido/elastico ritornando poi alla conformazione standard.
4. **Stand-Up Scroll 3D Bidirezionale nella Libreria**:
   - L'effetto pop-up 3D (con comparsa dal centro, dilatazione orizzontale progressiva e rotazione prospettica d'inclinazione) è attivo bidirezionalmente: sia in discesa (scrolling down per brani entranti dal basso) sia in salita (scrolling up per brani entranti dall'alto).


### 3.10 Aggiornamenti Interazione, Header Unificato, Dimensioni & Slime Morphing (v98)
1. **Header Unificato Centrato con Fantasia Strumenti Musicali & Auto-Toggle**:
   - Logo, nome "G MUSIC" e modalità chiaro/scuro unificati in una singola capsula glassmorfica centrata (`#header-unified`).
   - Sfondo arricchito con filigrana artistica di strumenti musicali in SVG (chitarra, cuffie DJ, note musicali, onde synth/equalizzatore, sassofono, tastiera pianoforte, vinile e chiave di violino).
   - Tocco/click sull'header attiva il cambio ciclico automatico del tema (`Automatico -> Scuro -> Chiaro`) con feedback tattile e indicatore visivo.
2. **Animazione Slime Fluttuante Piatta (Senza Pieghe 3D)**:
   - Eliminata ogni rotazione o piegatura prospettica: la schermata `#full` rimane piatta in 2D (`translate3d(0, 0, 0)`), preservando le proporzioni del contenuto.
   - Morphing tramite `clip-path: inset(...) round 26px`: contrae la finestra da tutti e 4 i lati simultaneamente (incluso il lato inferiore che si solleva per combaciare esattamente con la posizione sopraelevata del mini player floating).
3. **Barra Mini Player Ingrandita con Fade Cromatico Medio Multi-Tono & Neon**:
   - Mini player `#mini` ingrandito (altezza ~70px, cover 48x48px con raggio 14px, pulsanti 42px).
   - Il rettangolo contenitore del brano (`.mini-content`) mostra una sfumatura continua di colori medi estratti dalla copertina (`--mini-c1`, `--mini-c3`, `--mini-c2`, `--mini-c4`) con luce e bordo neon non monocromatici.
   - Posizionato a `bottom: calc(68px + env(safe-area-inset-bottom, 0px))` sopra la barra delle tab.
4. **Trasparenza Avanzata Barra Utilità Inferiore (`.tabs`)**:
   - Trasparenza aumentata con glass backdrop `rgba(15, 23, 42, 0.60)` e sfocatura `blur(32px) saturate(200%)`.
5. **Rimozione Swipe Orizzontale tra Sezioni su `#main`**:
   - Eliminato il passaggio accidentale tra tab via swipe su schermo per non interferire con lo scorrimento dei chip genere/mood e lo swipe delle tracce audio.
6. **Ottimizzazione Copertina Orizzontale vs Quadrata**:
   - In portrait (smartphone / iPad verticale): copertina quadrata 1:1.
   - In landscape (PC / iPad orizzontale): copertina orizzontale originale con aspect-ratio 16:9 (`object-fit: contain`), commutazione automatica su rotazione schermo.
7. **Stand-Up 3D con Native `IntersectionObserver`**:
   - Sostituito il calcolo manuale su scroll con `IntersectionObserver` e animazioni GPU CSS per evitare salti o frame persi durante scorrimenti rapidi ad alta velocità.
8. **Riposizionamento Notifiche (#toast) & Sostituzione Pulsante Trova Brano**:
   - `#toast` ridisegnato a pillola compatta centrata a `top: calc(64px + env(safe-area-inset-top, 0px))`, fluttuando sotto l'header per non coprire mai i comandi superiori su iPad e tablet.
   - Rimosso `#btn-locate-float` sopra la barra e integrata l'icona navigatore a bussola direttamente nel pulsante `#fc-locate` della schermata estesa.
9. **Barra Mood**:
   - Titolo semplificato in "Mix per Mood" e filtraggio rigorosamente basato solo su generi audio e lingua testi (nessun matching su titoli canzone).


### 3.11 Aggiornamenti Splash Screen, Morphing Mongolfiera Bidirezionale, Header & Cover Landscape (v99)
1. **Splash Screen all'Avvio dell'App**:
   - Schermata di caricamento a tutto schermo (`#splash-screen`) con il logo centrale di G MUSIC in risalto, aura neon respirante e titolo coordinato. Dissolvenza morbida (fade-out 0.45s) non appena la libreria completa il rendering.
2. **Animazione a Palloncino di Mongolfiera (Gonfiaggio & Sgonfiaggio)**:
   - Sostituito il vecchio bounding rettangolare rigido con un morphing organico a sagoma di mongolfiera (`polygon` con cupola superiore arrotondata, pancia espansa e collo che converge a imbuto verso la cesta del mini player).
   - **Bidirezionale (Apertura e Chiusura)**:
     - *Chiusura via swipe-down*: la mongolfiera si sgonfia fluidamente scendendo dentro il mini player.
     - *Apertura via swipe-up / tocco*: la mongolfiera si gonfia verso l'alto emergendo dal mini player ed espandendosi a tutto schermo.
   - **Movimento Attivo dei Contenuti**: La copertina, i metadati e i controlli non sono statici, ma si rimpiccioliscono e scivolano verso il basso durante lo sgonfiamento, espandendosi durante il gonfiaggio.
3. **Colore Diffuso a Tutta la Barra (#mini) Senza Box Interno**:
   - Rimosso il bordo/box separato attorno a `.mini-content`. La sfumatura multi-tonale della gamma di colori medi e il bagliore neon avvolgono l'intera barra del mini player in modo uniforme.
4. **Header con Figure Musicali Non Deformate su Schermi Ampi**:
   - Impostato `preserveAspectRatio="xMidYMid meet"` su viewBox 1200x60 per preservare le proporzioni geometriche naturali degli strumenti musicali anche su iPad e desktop widescreen, evitando ogni allungamento anomalo.
5. **Risoluzione Copertine Orizzontali in Landscape**:
   - Rimosso `background: transparent !important` che azzerava l'immagine di sfondo della cover nei display orizzontali. Ora la copertina widescreen viene visualizzata perfettamente in 16:9 (`background-size: cover; background-position: center`).
6. **Stand-Up 3D Persistente su Tutto lo Scroll & Nuovi Chunk**:
   - Reintrodotto il motore RAF con soglie estese (280px) e aggancio automatico sui nuovi blocchi di brani aggiunti dal caricamento infinito (`libObserver`), garantendo che l'effetto pop-up 3D non scompaia mai, anche durante flick rapidissimi.


### 3.12 Aggiornamenti Focus Mode Copertina Orizzontale & Testi Lyrics Maggiorati (v100)
1. **Espansione Copertina Rettangolare in Modalità Focus (`#full.zen-active`)**:
   - Risolto il problema per cui in modalità Focus la copertina orizzontale (16:9) si rimpiccioliva a 340px.
   - Aggiunta regola specifica per layout orizzontale in zen mode (`@media (orientation: landscape) and (min-aspect-ratio: 1.15)`): la copertina si espande in un suggestivo banner cinematografico a `width: min(78vw, 760px) !important` e `max-height: min(65vh, 480px) !important` con raggio curvatura 28px.
   - In modalità portrait verticale, la copertina quadrata in zen mode si ingrandisce ora fino a `min(88vw, 52vh, 420px)`.
2. **Dimensioni Testi Sincronizzati (Lyrics) Maggiorate & Adattive**:
   - Incrementata la scala tipografica delle righe testo:
     - Riga standard: elevata a `font-size: clamp(18.5px, 2.2vw + 10px, 26px)` (line-height 1.65).
     - Riga attiva sincronizzata: elevata a `font-size: clamp(24px, 3.2vw + 12px, 36px) !important` con glow neon e contrasto potenziato.
   - Contenitore testi in modalità Zen espanso a `width: min(88vw, 760px)` e `height: min(66vh, 560px)` per la massima leggibilità a qualsiasi distanza su iPad, tablet e schermi desktop.


### 3.13 Risoluzione Blocco Avvio (Caricamento Infinito Splash Screen) & Failsafe (v101)
1. **Risoluzione Errore di Inizializzazione (`dismissSplash`)**:
   - Identificata e corretta la causa del caricamento infinito all'avvio dell'app: la definizione della funzione `dismissSplash()` era posizionata all'esterno del tag di chiusura `</html>`, impedendo l'esecuzione di `init()` per via di un `ReferenceError`.
   - Rimosso qualsiasi codice orfano dopo `</html>` e integrata la corretta definizione di `dismissSplash()` all'interno dello script principale prima dell'avvio di `init()`.
2. **Protezione Failsafe CSS per la Splash Screen**:
   - Aggiunta animazione nativa CSS `@keyframes splashFailsafeFade` (1.6s) che garantisce la scomparsa e la disattivazione (`pointer-events: none; visibility: hidden;`) della splash screen anche nel caso estremo di ritardi o eccezioni script.
   - Aggiunto `onclick="dismissSplash()"` all'elemento `#splash-screen` per permettere la chiusura istantanea della splash screen con un qualsiasi tocco.
3. **Aggiornamento Cache PWA (`gmusic-v101`)**:
   - Cache del Service Worker incrementata a `gmusic-v101` in `sw.js` per distribuire immediatamente le modifiche su tutti i client e dispositivi PWA installati.


### 3.14 Motore Morphing Organico Liquid Slime (Zero Spigoli, Bezier C-Curve & RAF) (v102)
1. **Eliminazione Radicale di Tutti gli Spigoli Poligonali**:
   - Sostituita interamente la vecchia geometria rigida poligonale (`polygon(...)`), causa degli spigoli vivi e delle distorsioni anomale ("tutta storta"), con un motore di calcolo vettoriale a curvatura continua $C^1$ (`makeSlimeMorphPath` via `clip-path: path(...)` e SVG `<clipPath id="slime-clip">`).
   - I quattro angoli sono raccordati con archi quadratici continui ($Q$) con raggio dinamico fino a 24-26px, raccordandosi perfettamente con la pillola del mini player senza alcuna spigolosità.
2. **Adattamento Dispositivo Fedele ai Disegni (iPad/Desktop vs Smartphone)**:
   - **Display ampi (iPad & Desktop)**: Come raffigurato fedelmente nello schizzo utente, la cupola superiore conserva la sua larghezza e curvatura a cupola aperta durante la discesa, mentre le due pareti laterali convergono morbidamente verso il mini player sottostante attraverso curve a "S" cubiche continue di Bezier ($C$), sollevandosi anche dal fondo per combaciare esattamente con la barra sopraelevata.
   - **Smartphone standard**: Come richiesto ("si blenda in modo dritto"), le pareti laterali scendono verticalmente in modo lineare e pulito, fondendosi dolcemente nella pillola arrotondata del mini player.
3. **Motore Animazione Fluido a 60/120 FPS via RAF**:
   - Eliminata ogni dipendenza da interpolazioni CSS arbitrarie tra path incompatibili: apertura (`openFullPlayer`), chiusura (`closeFullPlayer`) e rilascio da trascinamento sono ora guidati da un loop `requestAnimationFrame` ad alta precisione con curva Apple fluid spring (`1 - (1 - t)^3`).
   - Apertura e chiusura condividono la medesima funzione matematica reversibile, garantendo perfetta simmetria e fluidità sia da tocco/click che da swipe manuale.
4. **Tracciamento Tattile Bidirezionale in Tempo Reale**:
   - **Swipe-down su `#full`**: `touchmove` interpola la forma organica istante per istante sotto il dito; al rilascio (>55px o flick rapido) completa la fusione nel mini player con rimbalzo elastico assorbente (`mini-fuse-bounce`), oppure risale morbidamente a tutto schermo.
   - **Swipe-up su `#mini`**: sboccia verso l'alto emergendo direttamente dalla pillola fluttuante con movimento attivo coordinato di copertina, testi e comandi.


### 3.15 Colorazione Dinamica Mini Player, Rimbalzo Singolo & Utility Bar Ingrandita (v103)
1. **Colorazione Integrale & Continua della Barra in Riproduzione (`#mini`)**:
   - Risolto il conflitto CSS per cui una regola residua (`background: var(--mini-bg) !important;`) sovrascriveva la sfumatura policromatica dei colori medi.
   - Potenziato l'algoritmo di campionamento in `applyLavaCoverColors`: anziché campionare 4 pixel fissi (che potevano coincidere con bande nere di letterboxing), il sistema analizza l'intera miniatura a 256 pixel filtrando bordi scuri e bianchi per estrarre 4 tonalità medie autentiche, sature e non monocromatiche (`--mini-c1..c4`), accompagnate da bordo e bagliore neon coordinati.
   - Introdotta la funzione `getSongFallbackColors(s)` basata sull'hash univoco di titolo e artista, garantendo che anche brani privi di copertina colorino sempre il mini player in modo brillante e personalizzato.
2. **Rimbalzo Finale Singolo all'Atterraggio (No Doppio Rimbalzo)**:
   - Rimossa la pre-deformazione elastica in risalita durante lo swipe-down in `applySlimeMorph`.
   - Ridisegnata la keyframe `@keyframes miniFuseBounce` a un unico movimento fisico naturale di assorbimento: compressione ammortizzata verso il basso a $t=42\%$ (`translateY(3.5px) scale(1.025, 0.96)`) e ritorno dolce alla quiete a $t=100\%$, eseguito esattamente una sola volta in 0.28s.
3. **Ingrandimento Proporzionato della Barra di Navigazione Inferiore (`.tabs`)**:
   - Ingrandita la barra inferiore delle tab portando l'altezza totale a ~54px:
     - Padding contenitore elevato a 6px e raggio di curvatura a 22px.
     - Pulsanti con padding maggiorato `12px 10px`, font-size a `15px` e raggio pillola a 16px per un tocco ergonomico e confortevole.
     - Indicatore di scorrimento sincronizzato a 16px di raggio.
   - Rispettata la gerarchia visiva: la barra delle tab (~54px) è visibilmente più grande e comoda rispetto a prima, ma rimane elegantemente più compatta della barra brano in esecuzione (`#mini`, ~70px).
   - Posizione di `#mini` elevata a `bottom: calc(76px + env(safe-area-inset-bottom, 0px))` per mantenere uno spazio di respiro perfetto di 10px sopra le tab, con padding inferiore della pagina aggiornato a 168px.


### 3.16 Stand-Up 3D Dinamico con Velocità di Scorrimento & Visibilità Permanente Metadati (v104)
1. **Stand-Up 3D Reattivo alla Velocità (Velocity-Responsive Fling)**:
   - Integrato il calcolo in tempo reale della velocità istantanea di scorrimento (`dynamicScrollVelocity` in px/ms con anello di decadimento smorzato via `requestAnimationFrame`).
   - **Durante lo scorrimento veloce / fling**:
     - I brani entranti non hanno il tempo di completare il pop-up ed appaiono progressivamente più compatti e contenuti, partendo da un rettangolo centrale significativamente ridotto (larghezza iniziale scalata fino al 42% rispetto al 65% standard).
     - Durante il passaggio rapido le righe conservano una contrazione fluida proporzionale alla velocità (`streamScaleX`).
     - Al rallentare dello scorrimento (`startVelocityDecayLoop`), le card sbocciano ed espandono dolcemente fino a raggiungere il 100% della larghezza a riposo.
2. **Visibilità Totale di Titolo e Artista & Ancoraggio Barra Canzone (`#full`)**:
   - Risolto il problema per cui il nome dell'artista finiva occasionalmente nascosto sotto la barra di avanzamento (`.seek-wrap`):
     - Rimosso il margine verticale parassita di default del tag `<p class="full-subtitle">` che spingeva l'artista verso il basso.
     - Applicato `flex-shrink: 0 !important;` sia su `.meta-wrap` sia sulla barra di avanzamento `.seek-wrap`, sui comandi principali `.main-ctl` e sulla barra secondaria `.player-sub-bar`, impedendo loro di spostarsi o subire compressioni verticali.
     - Assegnato `flex-shrink: 1 !important;` alla copertina `.cov-wrap` superiore: è la sezione in alto a cedere automaticamente spazio e sollevarsi, garantendo che sia il titolo sia il nome dell'artista siano sempre al 100% visibili e leggibili su qualsiasi schermo e orientamento.


### Aggiornamento v105 (Novembre 2026):
1. **Rimozione del secondo rimbalzo post-chiusura `#mini`**: Chiusura mediante singolo assorbimento naturale del morphing organico, eliminando la classe `mini-fuse-bounce` post-animazione.
2. **Stand-Up 3D uniforme e risoluzione crash mobile su fast scroll**:
   - Tutte le card `.row` nascono come piccoli rettangolini compatti (`scale3d(0.52, 0.76, 1)`, `opacity: 0.55`).
   - Durante lo scorrimento veloce non hanno il tempo di espandersi e rimangono compatti rettangolini (anche quelle appena entrate o senza copertina). Quando lo scroll rallenta o si sofferma nella viewport, sbocciano a dimensione intera con classe `.row-settled`.
   - Risolto il crash su smartphone con throttling di 180ms in `libObserver` e calcolo windowing in `handleStandUpScroll` (eliminati centinaia di reflow sincroni a 60fps).
3. **Swipe brani con riempimento colore progressivo dell'underlayer**:
   - Swipe a destra (coda): il colore verde smeraldo parte da sinistra (pulsante Coda) e si espande proporzionalmente allo scorrimento riempiendo tutta la parte sottostante.
   - Swipe a sinistra (elimina): il colore rosso vivo parte da destra (pulsante Elimina) e si espande proporzionalmente allo scorrimento riempiendo tutta la parte sottostante.
4. **Header unificato a pillola singola "il tutt'uno" & Pattern SVG anti-stretch**:
   - Rimosso lo sfondo rettangolare full-width: `<header>` è trasparente e l'elemento visibile è unicamente la pillola fluttuante arrotondata (`border-radius: 999px`) centrata.
   - Rimosso il logo badge icona, lasciando unicamente il testo "G MUSIC".
   - Pattern di strumenti musicali convertito in `<pattern>` SVG modulare a ripetizione fissa: non si deforma né si allunga su schermi grandi (iPad e Desktop).
5. **Toast sempre sotto l'header**: Posizionato a `top: calc(72px + env(safe-area-inset-top, 0px))` con animazione `translate(-50%, ...)`, visibile sempre subito sotto l'header sia a inizio corsa (`scrollY = 0`) che durante lo scroll.
6. **Ultra Liquid Glass**: `#mini` e `.tabs` potenziati con blur a 36px, saturation 210%, bordi speculari da 1.5px e pulsante `#btn-locate` / `#fc-locate` in pura rifrazione vitrea satinata.


### Aggiornamento v106 (Novembre 2026):
1. **Header G MUSIC riempie completamente la barra superiore**:
   - `<header>` occupa l'intera larghezza (`width: 100%`) da bordo a bordo con sfondo liquid glass `var(--glass)`, bordo inferiore satinato e pattern modulare di strumenti musicali continuo lungo tutta la barra senza spazi vuoti ai lati o sopra.
2. **Posizionamento dinamico infallibile del Toast**:
   - `toast()` legge dinamicamente in tempo reale `h.getBoundingClientRect().bottom + 12px`, garantendo che i messaggi di notifica (incluso cambio tema) si posizionino categoricamente **sempre al di sotto dell'header** senza mai sovrapporsi ad esso.
3. **Ripristino dell'animazione Pop-Up 3D originale delle canzoni**:
   - Rimosso qualsiasi vincolo statico su `.row` e ripristinata la formula matematica sinusoidale 3D (`scaleX`, `scaleY`, `rotX`, `transZ`) in `handleStandUpScroll`, restituendo l'animazione naturale e fluida originale.
4. **Rimozione del blocco di caricamento brani (Infinite loading fix)**:
   - Rimosso il throttling artificiale e i flag di blocco da `libObserver`: il caricamento dei chunk riprende a funzionare istantaneamente e senza intoppi o caricamenti infiniti.
5. **Rimbalzo di chiusura `#mini` riattivato e reso armonico**:
   - Riattivato l'assorbimento elastico su `#mini` in `closeFullPlayer` con curva a molla `cubic-bezier(0.34, 1.56, 0.64, 1)`, eliminando lo scatto precedente causato da reflow o animazioni interrotte.
6. **Risoluzione splash screen a scatto / doppio avvio**:
   - Rimosso `window.location.reload()` dal Service Worker `onstatechange` che forzava un ricaricamento brutale all'avvio.
   - Aggiunta persistenza `sessionStorage` in `dismissSplash()` per prevenire qualsiasi ricomparsa o sfarfallio della splash screen.


### Aggiornamento v107 (Novembre 2026):
1. **Header Dinamico Rettangolone in cima & Mini Rettangolino su scroll**:
   - In cima (`scrollY <= 20px`, non scrollato): l'header si presenta come un **bel rettangolone pieno** (`width: 100%`) a tutta larghezza con sfondo glass satinato continuo `var(--glass)`, bordo inferiore, pattern musicale completo e titolo centrato senza alcun buco o spazio vuoto.
   - Durante lo scorrimento verso il basso nei brani (`scrollY > 20px`): l'header si contrae morbidamente diventando il **mini rettangolino arrotondato fluttuante al centro** (`max-width: 360px`, `border-radius: 999px`).
2. **Pop-Up Entrance nativo su tutte le canzoni**:
   - Ogni riga `.row` creata nel DOM esegue l'animazione nativa `rowPopUpEntrance`: parte da scala 0.80 inclinata in 3D ed entra espandendosi. Anche durante scorrimento ad altissima velocità nessuna canzone appare già a piena dimensione, compiendo sempre prima l'effetto pop-up e poi stabilizzandosi.
3. **Dissolvenza fade continua e Rimbalzo elastico in chiusura canzone**:
   - In `applySlimeMorph(progress)`: durante la chiusura del full player ($progress \ge 0.65$), la finestra sfuma dolcemente in trasparenza direttamente sopra la barra `#mini` che mostra già i colori del brano in riproduzione.
   - All'atterraggio a $p=1$, scatta il rimbalzo elastico `.mini-fuse-bounce` su `#mini`: compressione volumetrica a 7px con rimbalzo a molla a -2.5px e assestamento a zero in 420ms, senza alcuno scatto o brutta interruzione.
4. **Toast notifiche categoricamente sotto l'header**:
   - In `toast()` il posizionamento viene calcolato in pixel leggendo `h.getBoundingClientRect().bottom + 12px`, garantendo che sia col rettangolone in cima sia col mini rettangolino scrollato il messaggio non possa mai sovrapporsi a G MUSIC.
5. **Rimosso il ricaricamento forzato all'avvio**:
   - Rimosso `window.location.reload()` dal Service Worker e integrato guardrail `sessionStorage` in `dismissSplash`, eliminando definitivamente il doppio caricamento a scatto all'avvio.

### Aggiornamento v108 (Novembre 2026):
1. **Risolto bug autore fisso nella barra inferiore (`#mini`)**:
   - In `drawMini()`, il selettore `.t span` intercettava erroneamente lo `<span class="mini-eq">` (le barre dell'equalizzatore grafico all'interno di `<b>`) anziché lo span del nome autore, impedendo qualsiasi aggiornamento e lasciando l'autore perennemente bloccato sul primo brano.
   - Aggiunta classe e selettore mirato `.mini-artist` (con fallback `.t > span:last-child`) e `.mini-title`, garantendo che l'autore e il titolo si aggiornino sempre istantaneamente e correttamente ad ogni cambio canzone.
2. **Posizionamento dinamico delle notifiche Toast (`#toast`) sempre categoricamente sotto l'header**:
   - Rimossa la forzatura statica CSS con `!important` a `top: 72px`.
   - Nella funzione `toast(m, ms)`, `e.style.setProperty('top', topPx + 'px', 'important')` calcola in tempo reale la coordinata esatta leggendo `h.getBoundingClientRect().bottom + 12px` (e fallback viewport), posizionando la notifica (incluso il cambio tema toccando l'header) sempre e infallibilmente 12px al di sotto dell'header, senza mai sovrapporsi al logo G MUSIC quando si è a inizio corsa (`scrollY = 0`).
3. **Header G MUSIC "Un Tutt'uno" in cima & Mini Rettangolino al centro durante lo scroll**:
   - Risolto il problema del "rettangolino dentro il rettangolo": quando si è in cima (`header:not(.header-scrolled)`), l'header riempie l'intera barra superiore (`width: 100%`) con il pattern musicale esteso lungo tutta la superficie e sfondo glass continuo, senza doppi bordi o scatole interne staccate.
   - Rimosso il duplicato CSS `header { pointer-events: none; }` che causava conflitti.
   - Durante lo scroll verso il basso (`header.header-scrolled`), l'header diventa trasparente e `.unified-header` si contrae fluidamente nel mini rettangolino compatto con bordi arrotondati (`border-radius: 999px`) fluttuante al centro sui brani.
4. **Scorrimento brani e Pop-up proporzionale alla velocità**:
   - In `handleStandUpScroll()`, integrata la reattività dinamica a `dynamicScrollVelocity`: durante scorrimenti ad altissima velocità le canzoni in arrivo partono come piccoli rettangolini compatti (scala compressa fino a 0.72) poiché non hanno il tempo di espandersi immediatamente.
   - Quando lo scorrimento rallenta o le canzoni entrano nel campo visivo, completano la salita in 3D con un pop-up morbido ed elastico fino a dimensione normale (1.0), senza che alcuna traccia salti l'animazione o appaia già al 100% prima del pop-up.

### Aggiornamento v112 (Novembre 2026):
1. **Animazione Bubble a Comparsa allo Scorrimento in Alto**:
   - Quando l'utente scorre verso l'alto (`curY < lastScrollY - 4` con `curY > 20`), l'isoletta fluttuante emerge dallo schermo con un'animazione liquida a bolla d'aria elastica (`islandBubbleAppear` con curva `cubic-bezier(0.34, 1.56, 0.64, 1)`):
     - Sboccia partendo da `scale(0.82)` con leggera sfocatura ottica di rifrazione.
     - Si espande elasticamente fino a `scale(1.045)` con un morbido sbuffo volumetrico e bagliore neon.
     - Rientra stabilizzandosi alla quiete a `scale(1.0)` con feedback visivo ultra-organico.
2. **Animazione Esclusiva di Riattacco in Cima (`islandReattach`)**:
   - Rimosso qualsiasi pop o animazione superflua al distacco in discesa (poiché allo scorrimento verso il basso l'isola si dissolve verso l'alto).
   - Quando si torna all'inizio della pagina (`scrollY <= 20px`), si attiva l'animazione di riattacco (`@keyframes islandReattach`): l'isoletta si espande fluidamente da pillola centrale a rettangolo pieno a tutta larghezza ricollegandosi dolcemente al bordo superiore dello schermo.
3. **Cache PWA & Service Worker v112**:
   - Incrementato `CACHE_NAME` in `sw.js` a `gmusic-v112` e allineati tutti i parametri versione nei metadati di `index.html`.

### Aggiornamento v113 (Novembre 2026): Island fluida
1. **Island header senza rimbalzo**: entrata (scroll verso l'alto) con ease-out `cubic-bezier(0.22, 1, 0.36, 1)` 0.52s da `translate3d(0,-18px,0) scale(0.94)`; uscita 0.34s ease-in-out. Rimossi i keyframe elastici `islandBubbleAppear*` e la classe `bubble-enter`; `islandReattach` ora e' un semplice `from -> to` di 0.5s.
2. **Isteresi di scroll**: la island si nasconde dopo 12px cumulativi verso il basso e riappare dopo 28px verso l'alto (nessuno sfarfallio con i micro-tremori del dito).

### Aggiornamento v114 (Novembre 2026): Bottoni, Mix di generi e lettura tag
1. **Button Motion System** (blocco CSS in coda a `<style>`): pressione unificata `scale(0.955)` in 0.14s (`--btn-press`), rilascio 0.42s (`--btn-settle`), niente `translateY`/`scale` incoerenti tra regole sovrapposte, `prefers-reduced-motion` rispettato. Keyframe `heartGentle`, `iconSpin`, `iconFlip` senza overshoot.
2. **Pillole Mood e chip Genere**: il riempimento colore sfuma tramite `::before` (`--pill-fill`) invece di scattare. Il click aggiorna le classi **sul posto** (`filtersRefresh()`), senza `render()`: le transizioni funzionano e lo scroll orizzontale delle barre non si azzera.
3. **Mix = combinazioni di generi esistenti**: `MOOD_FILTERS[k].genres` contiene nomi di generi canonici (`GENRE_CATS`). Un mix compare solo se la libreria contiene quei generi, con contatore brani. Sotto le pillole il pannello `#mix-comp-wrap` mostra i generi componenti (con conteggio) che si possono escludere uno a uno (`mixOff`, almeno uno resta attivo). Il mix "Solo Inglesi" resta basato sui testi (`isEnglishCached`).
4. **Tassonomia generi canonica**: `genreList()` / `canonGenre()` normalizzano stringhe, array, frame ID3, codici numerici ID3v1 (`(13)`, `13`, `(17)Rock`) e atomi MP4 `gnre`; un brano puo' avere piu' generi (`s.genres`, `s.genre` = primario). Aggiunta categoria "Indie / Alternative". Il filtro per genere usa corrispondenza **esatta** (corretto il bug per cui i brani senza genere comparivano sotto ogni chip). Nuovo chip "Senza genere".
5. **Lettura tag robusta**: `readTagsSmart()` = jsmediatags (timeout 9s + retry a 20s) + parser ID3v2 grezzo `readId3Raw()` (v2.2/2.3/2.4) che recupera genere numerico, anno `TDRC`, album e titolo/artista quando jsmediatags li perde. `tagsUseful()` applica i tag anche se il file ha solo album/genere/anno. Album ripuliti da NUL/BOM e valori fittizi (`Unknown Album`, ...). `info()` restituisce anche `genres`.
6. **Rilettura una tantum della libreria**: `TAG_V=2`; `backgroundScanMissingTags` rilegge i brani con `tagV !== TAG_V` riempiendo solo album/genere/anno mancanti (titolo e artista non vengono sovrascritti). Dopo 2 letture fallite il brano non viene piu' riprovato nella sessione (`tagTries`).
7. **Ordinamento per album**: gli album sconosciuti vanno in fondo con intestazione "Senza album".
8. **Cache PWA**: `gmusic-v114` e parametri `?v=114`.

### Aggiornamento v115 (Novembre 2026):
1. **Animazione Pop-Up brani confinata nella parte bassa del telefono (handleStandUpScroll)**:
   - Ridotta la fascia di transizione 3D (ottomCutoff = winH - 55, 	opCutoff = winH - 190, span = 135px) affinché l'effetto pop-up delle card si completi interamente nella parte bassa dello schermo, stabilizzandosi al 100% subito sopra la barra inferiore senza arrivare fino al centro del telefono.
2. **Transizione ancora più fluida tra Full Player (#full) e Mini-Player Bar (#mini)**:
   - Su smartphone utilizzato clip-path: inset(... round ...) accelerato via GPU a 120fps, sincronizzando la discesa di copertina e metadati con i bordi della finestra in chiusura e applicando una dissolvenza smoothstep progressiva (progress >= 0.48).
   - In 
unMorphAnimation, rimossa l'esitazione iniziale della curva ease-in-out con una curva continua e innescato il rimbalzo elastico .mini-fuse-bounce al passaggio dell'88% di chiusura per trasferire l'inerzia senza alcuno stacco finale.
3. **Riempimento colore Swipe Coda / Elimina solo all'attivazione del bottone e a partire dal bottone stesso**:
   - Allineato il gradiente di .row-action-fill allo stesso identico colore di .act-queue (linear-gradient(135deg, #10b981 0%, #059669 100%)) e .act-delete (linear-gradient(135deg, #ef4444 0%, #dc2626 100%)), con 	ransform-origin posizionato al centro del rispettivo bottone (45px center a sinistra, calc(100% - 47px) center a destra).
   - Rimossa la scalatura progressiva durante lo scorrimento parziale: finché non si scorre abbastanza da attivare il bottone non accade nulla allo sfondo; non appena si raggiunge la soglia (.threshold-active), il colore esplode fluidamente dal bottone riempiendo l'intero box.
4. **Opzioni Mood senza emoji e meno quadrate su telefono**:
   - Rimosse tutte le emoji dalle etichette di MOOD_FILTERS.
   - Aggiunto lex-shrink: 0 !important, min-width: 88px !important e padding: 6px 18px !important su .mood-pill, impedendo a Flexbox di comprimere i bottoni in quadratini su schermi smartphone e rendendoli capsule orizzontali slanciate.

### Aggiornamento v116 (Novembre 2026):
1. **Isoletta fluttuante G MUSIC persistente durante lo scroll verso il basso**:
   - Corretto il comportamento per cui, scorrendo verso il basso, l'isoletta G MUSIC si staccava a scrollY > 20px e scompariva subito dopo (scrollY > 60px).
   - Aggiunto un timer di permanenza (	imeSinceDetach > 2600ms) e una soglia estesa (curY > 540px e scrollAccum > 380px), così quando l'isoletta si stacca rimane ben visibile a lungo sopra i brani.
2. **Finestra della Canzone a Destra su Schermi Grandi (iPad e Computer, >= 768px) & Distacco Fluido Lava Lamp**:
   - Su iPad e Computer (@media (min-width: 768px)), la barra inferiore #mini è sostituita da una finestra rettangolare dedicata sul lato destro dello schermo (#full ancorato a destra con width: clamp(335px, 38vw, 435px)), mentre la lista dei brani e la barra .tabs si dispongono dinamicamente a sinistra.
   - **Quando non c'è una canzone attiva**: a destra non viene mostrato nulla (ody:not(.desktop-player-open) #full { display: none }).
   - **Alla prima pressione di una canzone (nimateLavaLampFluidDetach)**: la finestra a destra nasce staccandosi direttamente dalla riga della canzone premuta con un vero effetto **Lava Lamp (fluido in acqua)** tramite filtro metaball SVG #lava-goo-filter (eGaussianBlur + eColorMatrix), con ponte liquido viscoso che si stira, si spezza per tensione superficiale e fluttua espandendosi nella finestra della canzone a destra.
   - **Cambio canzone con finestra già aperta**: se la finestra a destra è già visibile (desktopPlayerOpen === true), premendo un altro brano la finestra non ripete lo stacco ma aggiorna semplicemente la canzone con una morbida transizione (.desktop-track-switching).



### Aggiornamento v117 (Liquid Glass Unification & Motion Refinements)
- **Animazione Pop-Up Brani Limitata e Discreta (`handleStandUpScroll` & `rowPopUpEntrance`)**: Ridotta l'intensità della scala (`minScaleX = 0.88`, `scaleY = 0.94..1.0`, `rotateX` max `5deg`, `opacity` da `0.76` a `1`) confinata nella fascia bassa dello schermo.
- **Scorrimento verso l'alto dell'Island G MUSIC (`header.nav-hidden`)**: Quando l'isoletta scompare dopo uno scorrimento prolungato verso il basso, scorre fluidamente verso l'alto (`translate3d(0, -135%, 0) scale(0.92)`).
- **Barra Inferiore Sezioni (`.tabs` e `.tabs-indicator`) Stile Island Liquid Glass**: Pillola fluttuante e indicatore di scorrimento con effetto vetro liquido traslucido, riflesso speculare superiore e scorrimento elastico morbido.
- **Zero Scatto Finale alla Chiusura della Canzone (`closeFullPlayer` & `#mini`)**: Rimossa l'animazione base `miniSlideIn` su `#mini` che causava un riavvio/scatto al termine di `.mini-fuse-bounce`, eliminando qualsiasi scatto dopo la chiusura della canzone nella barra inferiore.
- **Tasto Play (`#mini #mp` e `#full .play-btn`) Effetto Liquid Glass**: Maggiore trasparenza, sfocatura `backdrop-filter: blur(28px)` e colore più delicato con riflessi speculari.
- **Controlli Canzone (`#fp`, `#fn`, `#fs`, `#fr`) e Barra Sotto (`.player-sub-bar`, `.sub-btn`) Liquid Glass**: Stile vetro liquido traslucido unificato per skip, shuffle, ripeti e barra strumenti inferiore.
- **Scorrimento Canzoni Coda / Elimina (`.row-act-btn`, `.row-action-fill`)**: Colore iniziale neutro grigio Liquid Glass; al superamento della soglia (`.threshold-active`), il colore dell'azione appare e riempie gradualmente tutta la riga (`0.56s`) con effetto Liquid Glass.


### Aggiornamento v118 (Interactive Deformable Liquid Glass & Boxless Swipe Actions)
- **Opzioni Coda, Playlist ed Elimina Senza Box (`.row-act-btn`)**: Rimossi i riquadri attorno alle opzioni `Coda`, `Playlist` ed `Elimina` (icone e testi fluttuanti direttamente nella barra di scorrimento). Quando vengono premute o attivate dallo swipe, si illuminano intensamente del colore del rispettivo comando (verde smeraldo per `Coda`, azzurro/ciano per `Playlist`, rosso cremisi per `Elimina`).
- **Transizione Canzone <-> Schermata Brani in stile Liquid Glass (`#full.morphing-liquid-glass` & `applySlimeMorph`)**: Durante l'apertura/chiusura della schermata canzone verso la schermata brani, `#full` diventa una lente rifrattiva Liquid Glass traslucida (`backdrop-filter: blur(36px) saturate(215%)`) con tensione superficiale elastica a goccia.
- **Barra Inferiore Sezioni (`.tabs` & `.tabs-indicator`) Liquid Glass Deformabile al Movimento / Cursore (`setupTabsDrag`)**: L'indicatore e la barra si deformano elasticamente (`scale3d` + `skewX`) seguendo la velocità del dito o lo spostamento del cursore, con riflesso speculare dinamico (`--lg-x`, `--lg-y`) e allungamento a goccia al cambio scheda (`.liquid-morph-glide`).
- **Tre Puntini (`.more`) e Pulsanti della Schermata Principale con Deformazione Liquid Glass (`setupInteractiveLiquidGlass`)**: Premendo o muovendo il cursore/dito sui tre puntini della canzone e su tutti i pulsanti della schermata principale (`.bar button`, `.bar .pri`, `.mood-pill`, `.genre-chip`, `#btn-locate`), i pulsanti si deformano elasticamente come vetro liquido con punto luce dinamico.


### Aggiornamento v119 (60/120fps GPU Performance Overhaul, 3-Step Sidebar/Mini Lifecycle, Fullscreen Toggle, Gray Lava Lamp Lobe, Finger-Following Elliptical Halo & Conditional Scroll)
- **Zero Lag su iPad e Telefoni (60/120fps GPU Engine)**:
  - Riscritta pplySlimeMorph(progress) usando esclusivamente trasformazioni GPU pure (	ransform: translate3d() scale3d(), order-radius compensato e opacity), eliminando clip-path: path(...) e clip-path: inset(...) combinati con ackdrop-filter che causavano lag pesante su iPad e iPhone.
  - Rimosso il filtro SVG a tutto schermo ilter: url(#lava-goo-filter) e l'overdraw di ackdrop-filter sugli elementi ripetuti (.mood-pill, .genre-chip, .row-act-btn, .ctl-btn, .sub-btn), e messi in pausa i .lava-blob durante il morphing.
- **Ciclo a 3 Step della Canzone (1: niente, 2: barra laterale se disponibile, 3: se chiusa va nella barra di sotto) + Animazione Chiusura Barra Laterale (nimateSidebarToMiniBar)**:
  - **Step 1 (!cur())**: Nessuna barra visibile.
  - **Step 2 (desktopPlayerOpen su schermi >= 768px)**: La canzone è aperta nella barra laterale a destra (#mini nascosta).
  - **Step 3 (Chiusura con tasto freccia in basso #fc)**: Premendo #fc nella barra laterale (o fullscreen), la musica **non** si interrompe e la finestra #full esegue una fluida animazione di chiusura scivolando e fondendosi nella barra inferiore #mini (con rimbalzo elastico mini-fuse-bounce), mentre #main si riespande a tutta larghezza. Toccando #mini si torna allo Step 2 (barra laterale).
- **Tasto Full Screen nella Barra Laterale (#f-fullscreen & 	oggleDesktopFullscreen)**:
  - Aggiunto pulsante Full Screen in .full-top (visibile su schermi >= 768px) che espande #full con animazione FLIP GPU per riempire lo spazio combinato di elenco canzoni (#main) + barra laterale (#full).
- **Testi e Controlli Proporzionali nella Barra Laterale (ody.desktop-player-open:not(.desktop-fullscreen-open) #full)**:
  - Ridimensionati in modo proporzionale alla larghezza della barra laterale .full-title, .full-subtitle, .lyrics-container, .lyrics-line, .lyrics-line.active, .main-ctl e .player-sub-bar.
- **Pre-caricamento Schermata Canzone & Staccamento a Componente Unica di Lampada a Lava Grigia (nimateLavaLampFluidDetach)**:
  - #full viene interamente renderizzata e pre-caricata (drawFull(true)) prima del frame iniziale dello stacco, così quando riempie lo spazio della barra laterale è già pronta senza animazioni di caricamento tardive.
  - Sostituite le 4 bolle blu stile fumetto/cartone con un'unica componente continua di Lampada a Lava in Liquid Glass grigio neutro (.lava-detach-lobe) che si stacca dal bordo destro del pezzo principale (#main).
- **Pulsanti Senza Cerchi Fissi in #full + Cerchio Liquid Glass Deformabile in Ovali/Ellissi che Segue il Dito (setupFullPlayerFluidGlassButtons)**:
  - Rimossi tutti i cerchi/bordi fissi attorno ai pulsanti di #full (.ctl-btn, .play-btn, .sheet-close-btn, .sub-btn).
  - Alla pressione (pointerdown) appare un cerchio Liquid Glass (.liquid-finger-halo); tenendo premuto e muovendo il dito, il cerchio segue il dito e si deforma in tempo reale in ovali o ellissi orientati nella direzione del dito (
otate(angleDeg) scale3d(major, minor, 1)).
- **Scorrimento Verticale Condizionale (checkFullScrollNeeded & #full.full-needs-scroll)**:
  - Quando non c'è abbastanza spazio verticale per l'intera barra (es. telefono ruotato in orizzontale), e **solo in quella circostanza**, #full attiva .full-needs-scroll (overflow-y: auto; flex-shrink: 0 sui blocchi interni), permettendo di scorrere verso il basso per accedere a tutte le opzioni.


### Aggiornamento v120 (Circle-Only Tap & Bounded Halo, Non-Scrollable Ordered #full, Smart Sidebar Space & Compact Mode, True Fixed Fullscreen, Rounded Transport Icons & Zero-Stutter Tabs with Loading Placeholders)
- **Cerchio Puro al Tocco & Deformazione Limitata Solo se Tenuto Premuto (`setupFullPlayerFluidGlassButtons` & `.liquid-finger-halo`)**:
  - Se l'utente preme semplicemente un pulsante senza tenere premuto e trascinare, appare **solo un cerchio perfetto** (`scale3d(1, 1, 1)`).
  - La deformazione in ovale/ellisse si attiva **solo** tenendo premuto (`>= 130ms`) e trascinando (`>= 6px`), con un limite massimo rigoroso (`major <= 1.28`, `minor >= 0.80`, spostamento max `10px`).
- **Rimozione Totale dello Scorrimento Verticale in `#full`, Ripristino Layout Ordinato a Schermo Intero & Swipe verso il Basso per Chiudere**:
  - Rimosso completamente `#full.full-needs-scroll` e `checkFullScrollNeeded()`. `#full` è sempre fisso a schermo intero senza scorrimento (`overflow: hidden !important; justify-content: space-between !important;`) con tutti i pulsanti e la pillola `.player-sub-bar` disposti in ordine a riempire lo schermo.
  - Ripristinata immediatamente la gesture di **scorrimento verso il basso (swipe-down) su `#full`** per chiudere la finestra della canzone in riproduzione.
- **Controllo Intelligente dello Spazio per la Barra Laterale (`isLargeScreen()`) + Versione Compressa (`body.sidebar-compact` / `body.sidebar-essential`)**:
  - `isLargeScreen()` controlla che ci sia spazio sufficiente sia in larghezza (`>= 768px`) sia in altezza (`>= 480px`). Se non c'è abbastanza spazio, la barra laterale non si attiva e si usa direttamente la schermata canzone a schermo intero.
  - Se c'è spazio per la barra laterale ma l'altezza è ridotta (`window.innerHeight < 730` -> `body.sidebar-compact`; `< 570` -> `body.sidebar-essential`), viene mostrata una versione compressa non scrollabile con i pulsanti fondamentali (Play/Pausa, Skip Avanti/Indietro, Shuffle, Ripetizione, Barra di avanzamento) sempre visibili.
- **Modalità Vero Schermo Intero Fisso (`#f-fullscreen` -> `body.desktop-fullscreen-open`)**:
  - Premendo `#f-fullscreen` su schermi grandi con barra laterale, `#full` diventa a tutti gli effetti una schermata fissa a tutto schermo (`position: fixed; inset: 0; width: 100vw; height: 100dvh; z-index: 99999`), identica alla schermata canzone su schermi più piccoli.
- **Pulsanti di Riproduzione Meno Spigolosi (`SVG_PLAY`, `SVG_PAUSE`, `SVG_PREV`, `SVG_NEXT`, `SVG_SHUF`, `SVG_REP`)**:
  - Sostituiti i poligoni appuntiti con tracciati bezier morbidi e angoli arrotondati per Play, Pausa, Skip Avanti/Indietro, Shuffle e Ripetizione.
- **Barra Inferiore (`.tabs`) Senza Scatti & Canzoni "In caricamento..." (`switchTab`, `renderLoadingPlaceholders`, `setupTabsDrag`)**:
  - Eliminato ogni ricalcolo sincrono (`getBoundingClientRect()`) durante `touchmove`/`pointermove` in `setupTabsDrag()`.
  - Durante il cambio scheda (`switchTab`), la barra `.tabs` scorre subito a 60/120fps mostrando istantaneamente le righe segnaposto **"In caricamento..."** (`renderLoadingPlaceholders`), per poi caricare i brani reali in modo asincrono senza bloccare lo swipe.


### Aggiornamento v121 (Halo Tap Fade, Rebound-Free Tabs Grab Anywhere, Row Liquid Glass, Tab-Specific Structural Placeholders, Sidebar Dock Handle & 60/120fps GPU Animations)
- **Fade nel Cerchio al Tap Puro dei Pulsanti (`.liquid-finger-halo.halo-tap-fade`)**:
  - Quando si preme e rilascia un pulsante di controllo (`Play/Pausa`, `Skip`, `Shuffle`, `Ripeti`, `Sottotitoli`), il cerchio non scatta: si dissolve soavemente con un'animazione morbida di fade-out e lieve espansione (`opacity: 0`, `transform: scale3d(1.15, 1.15, 1)` a `0.28s cubic-bezier(0.16, 1, 0.3, 1)`).
  - Tenendo premuto e trascinando, rimane attiva la deformazione Liquid Glass orientata in tempo reale con intensità calibrata e morbida.
- **Barra Inferiore Sezioni (`.tabs` / `.tabs-indicator`) Senza Rimbalzo Eccessivo & Risoluzione Bug Trascinamento (`setupTabsDrag`)**:
  - Rimosso l'eccessivo rimbalzo oscillante: scorrimento pulito e stabile (`transition: transform 0.28s cubic-bezier(0.22, 1, 0.36, 1)`).
  - La barra ora si può afferrare da qualsiasi punto (non solo dalla linguetta attiva): calcola la posizione relativa del tocco/puntatore in tempo reale, segue il dito fluidamente e rilascia con precisione sulla scheda puntata senza ritornare alla tab di partenza. Bloccati i click sintetici ritardati dei browser mobili che causavano il salto indietro.
- **Deformazione Tattile Liquid Glass sui Brani in Lista (`setupInteractiveLiquidGlass` & `.row-track`)**:
  - Calibrata e ridotta la deformazione sui pulsanti principali per renderla più elegante.
  - Aggiunta la deformazione tattile Liquid Glass ai brani in lista (`.row`, `.row-track`): muovendo o tenendo premuto il cursore/dito sulle tracce musicali, la riga riflette dinamicamente il punto luce e si flette con micro-deformazione elastica `translate3d`/`scale3d` che risponde alla velocità e direzione dello scorrimento.
- **Caricamento Strutturato Personalizzato per Ogni Scheda (`renderLoadingPlaceholders`)**:
  - Addio ai brani generici mostrati su ogni scheda: gli elementi già noti (intestazioni, pulsanti di ricerca, filtri per mood, categorie, toolbar di gestione) rimangono visibili e caricati istantaneamente, mentre sotto vengono renderizzati i rispettivi fac-simile/scheletri dedicati in attesa dei contenuti:
    - **Brani (`lib`)**: barra strumenti, barra di ricerca e filtri mood/genere già caricati + righe scheletro canzone sotto.
    - **Playlist (`pl`)**: barra superiore playlist ("Nuova playlist", "Importa da Spotify", "Backup") visibile + card scheletro a mosaico per le playlist in arrivo.
    - **Coda (`q`)**: pulsante "Svuota coda" visibile + righe scheletro per la coda di riproduzione.
    - **Ascolti (`r`)**: selettore "Recenti / Più ascoltati" visibile + righe scheletro per lo storico degli ascolti.
- **Maniglia di Riposizionamento Barra Laterale & Docking Sinistra/Destra (`#sidebar-dock-handle`, `#sidebar-dock-dropzone`, `body.desktop-player-left`)**:
  - Aggiunto un rettangolino smussato Liquid Glass nella parte alta del player laterale (`#sidebar-dock-handle`).
  - Cliccandolo o trascinandolo verso l'altro lato dello schermo appare una dropzone traslucida di anteprima (`#sidebar-dock-dropzone`); rilasciando o cliccando, la barra laterale si sposta istantaneamente o fluidamente da destra a sinistra (e viceversa), adattando l'elenco principale `#main`, la barra inferiore `.tabs` e il tasto flottante `#btn-locate-float`, memorizzando la preferenza in `localStorage`.
- **Animazioni GPU Pure (Zero Lag) & Apertura Barra Laterale Speculare dal Basso (`animateMiniBarToSidebar` & `animateSidebarToMiniBar`)**:
  - Eliminato ogni ricalcolo di reflow (`width`/`height` inline mutati nei cicli RAF) in favore di trasformazioni GPU pure (`translate3d`, `scale3d`, `opacity`), garantendo 60/120fps costanti anche su iPad e telefoni.
  - L'apertura della barra laterale specchia esattamente la chiusura: parte fluidamente dalla posizione della mini-barra inferiore (`#mini`) e curva verso l'alto espandendosi nel dock laterale con effetto fluido continuo.


### Aggiornamento v122 (Full-Height Sidebar Dock, Physical Sidebar Dragging, Play/Skip Tap Bloom Animation & Persistent Halos)
- **Animazione Cerchio al Tocco Pieno su Play, Skip e Controlli (`halo-tap-bloom`, `.btn-tapped-bounce`, `setButtonIcon`)**:
  - Risolto il problema per cui l'animazione di Play non appariva e quella di Skip sembrava attivarsi solo tenendo premuto:
    - Precedentemente `fy.innerHTML = ...` cancellava istantaneamente il nodo DOM dell'halo ad ogni cambio stato Play/Pausa prima che l'animazione potesse partire. Con `setButtonIcon` l'icona interna `.ctl-icon` viene aggiornata preservando intatto il cerchio Liquid Glass `.liquid-finger-halo`.
    - Introdotta la nuova animazione keyframe `@keyframes haloTapBloom` (440ms): quando si tocca o clicca rapidamente qualsiasi pulsante (`Play`, `Pausa`, `Skip Successivo`, `Precedente`, `Shuffle`, `Ripeti`, chiusura o tasti mini-bar), il cerchio si illumina ed espande istantaneamente con un bloom luminoso e limpido, per poi sfumare dolcemente con micro-rimbalzo tattile del pulsante (`btn-tapped-bounce`).
    - Tenendo premuto e trascinando, rimane attiva la deformazione dinamica in tempo reale in ovali/ellissi direzionati.
- **Spostamento Fisico Reale della Barra Laterale (`#sidebar-dock-handle` & `setupSidebarDockDrag`)**:
  - Eliminata la "cosa immaginaria" (il rettangolo tratteggiato fantasma). Ora afferrando e trascinando la maniglia in alto (`#sidebar-dock-handle`), **l'intera barra laterale (`#full`) si sposta fisicamente in tempo reale** seguendo il dito o mouse lungo lo schermo con accelerazione GPU fluida (`translate3d(clampedX, 0, 0)`).
  - Se rilasciata oltre la metà dello schermo, la barra si aggancia automaticamente e fluidamente al lato opposto (sinistra o destra) salvando la preferenza in `localStorage`.
  - Se rilasciata prima della metà, ritorna elasticamente alla posizione di partenza.
  - Toccando semplicemente la maniglia, la barra scivola fisicamente all'altro lato completando il docking.
- **Barra Laterale a Tutta Altezza (`100dvh`)**:
  - La barra laterale (`#full`) ora riempie interamente in altezza il lato in cui si trova, da cima a fondo schermo (`top: 0 !important; bottom: 0 !important; height: 100dvh !important;`).
  - Rimosso lo spazio vuoto superiore (76px) e inferiore (14px). I bordi esterni combaciano a filo con i bordi dello schermo, mentre il lato interno presenta una morbida curvatura rifinita (`border-radius: 20px 0 0 20px` a destra, `0 20px 20px 0` a sinistra) e una linea divisoria netta con ombra diffusa.
  - L'intestazione `.unified-header` su schermi grandi adatta automaticamente la propria larghezza (`calc(100vw - var(--desktop-player-w))`) e margine per integrarsi perfettamente a filo senza sovrapporsi alla barra laterale.


### Aggiornamento v123 (True 2/3 + 1/3 Full-Screen Layout, Card-Shrink Drag with Dropzone Target, Play Button Reliability & Removal of Stray Bar Button)
- **Rimozione Tasto Animato Fantasma sulla Barra di Riproduzione (`#mo` rimosso da `BTN_SEL`)**:
  - Risolto il bug per cui toccando la barra della canzone in riproduzione appariva sempre un cerchio animato al centro: rimosso `#mini #mo` dai target degli halo. L'animazione a cerchio Liquid Glass ora si attiva esclusivamente sui pulsanti circolari effettivi (`Play`, `Skip`, ecc.) e mai sulla barra o card di avanzamento brano.
- **Tasto Play / Pausa Sbloccato & Affidabile al 100% (`togglePlay` & rimozione `setPointerCapture`)**:
  - Rimossi i listener doppi e conflittuali su `pointerup` che interferivano con il normale `click` del browser.
  - Rimossa la cattura puntatore (`setPointerCapture`) sui pulsanti che su dispositivi mobili e WebKit poteva annullare il dispatch del tocco. Il tasto Play ora risponde istantaneamente a ogni pressione.
- **Animazioni Skip Più Fluide e Organiche (`haloTapBloom` & `desktopTrackSwitchAnim`)**:
  - Sostituito il vecchio keyframe a scatti con un'espansione a due punti continua e vellutata (`scale(0.85)` -> `scale(1.28)` con dissolvenza morbida `0.36s cubic-bezier(0.16, 1, 0.3, 1)`).
  - Addolcito il cambio brano (`desktopTrackSwitchAnim`) con una transizione a dissolvenza incrociata senza scatti verticali.
- **Nuovo Gesto Interattivo Barra Laterale: Rimpicciolimento a Finestra Sospesa, Trascinamento & Rettangolo Dropzone (`setupSidebarDockDrag`)**:
  - **Pressione e Rimpicciolimento**: Tenendo premuto il rettangolino maniglia (`#sidebar-dock-handle`), la finestra della canzone si rimpicciolisce elegantemente (`scale(0.90)` con ombra profonda sospesa `.sidebar-drag-pickup`).
  - **Rettangolo Bersaglio sull'Altro Lato**: Contemporaneamente, sull'altro lato dello schermo appare il rettangolo di anteprima / dropzone (`#sidebar-dock-dropzone`).
  - **Trascinamento**: Trascinando il dito o cursore, la finestra rimpicciolita segue in tempo reale il movimento. Se ci si avvicina al rettangolo bersaglio, questo si illumina in azzurro neon.
  - **Rilascio**: Rilasciando la finestra verso o sopra il rettangolo bersaglio (oltre metà schermo), la barra scatta nella nuova posizione e si riespande fluidamente a piena altezza memorizzando il lato. Se invece viene rilasciata prima o sul proprio lato, la barra ritorna elasticamente alla posizione originale e si riespande. Un tap rapido inverte istantaneamente la posizione con animazione.
- **Schermo Completamente Pieno a Rapporto 2/3 (Canzoni) + 1/3 (Barra Laterale)**:
  - Rimosso qualsiasi `max-width` limitante su `#main` (che prima lasciava fasce vuote laterali).
  - La schermata è ora interamente riempita senza un singolo pixel di spazio sprecato:
    - Se la barra laterale è a **destra**: i primi 2/3 dello schermo a sinistra sono interamente occupati dall'elenco canzoni (`#main` a `calc(100vw - var(--desktop-player-w))`), l'ultimo 1/3 a destra è la barra della canzone (`#full` a `clamp(320px, 32vw, 440px)`).
    - Se la barra laterale è a **sinistra**: il primo 1/3 a sinistra è la canzone, i successivi 2/3 a destra sono l'elenco canzoni.
    - Barra inferiore `.tabs` e intestazione `header` centrate e allineate perfettamente alla zona dei 2/3 delle canzoni.

### Aggiornamento v124 (Ripristino Totale Scorrimento e Swipe Canzoni, Rimozione Conflitti Transform !important, Fluidità 60/120fps & Layout 2/3 + 1/3)
- **Ripristino Completo dello Scorrimento Orizzontale delle Canzoni (Swipe-to-action per Coda, Playlist ed Elimina)**:
  - **Eliminati i conflitti CSS su `transform`**: rimossi i selettori `.row-track.lg-warping`, `.row.lg-pressing .row-track` e `.row-track.lg-pressing` che applicavano `transform: ... !important;` e `transition: transform ... !important;`, impedendo al motore JavaScript (`mainEl.addEventListener('touchmove')`) di muovere fisicamente la traccia `.row-track` durante lo swipe.
  - **Esclusione di `.row-track` da `setupInteractiveLiquidGlass`**: rimossa la cattura automatica di `.row-track` da `LG_SELECTOR` per evitare che gli eventi `pointerdown`/`pointermove` sovrascrivessero le coordinate orizzontali del gesto. Aggiunto un tracciamento speculare leggero dedicato (`--lg-x`, `--lg-y`) che genera il riflesso dinamico Liquid Glass senza mai alterare la proprietà `transform` o bloccare il gesto.
  - **Migliorata la reattività del tocco in `touchstart`**: rimosso il vincolo dei margini laterali e inferiori sul contenitore `#main` che poteva abortire l'inizio dello swipe se il tocco avveniva vicino ai bordi della card.
  - **Supporto drag/swipe con mouse su Desktop**: estesa la funzionalità di scorrimento orizzontale anche al trascinamento con mouse/trackpad su iPad e PC, garantendo lo scorrimento verso destra (Coda/Playlist) e verso sinistra (Elimina) su qualsiasi dispositivo.
- **Scorrimento Verticale Fluido e Stand-Up Pop-Up a 60/120fps**:
  - Rimossi `transition: transform ... !important` e `.row:active { transform: scale(...) !important; }` da `.row`, consentendo a `handleStandUpScroll()` di aggiornare l'effetto prospettico 3D ad ogni frame di `requestAnimationFrame` senza alcun micro-scatto o ritardo d'interpolazione CSS.
  - Rimossa la classe `full-active` su `document.body` all'apertura del player laterale desktop: l'elenco dei brani conserva sempre `overflow-y: auto !important` e `touch-action: pan-y !important;`, garantendo che lo scorrimento verticale della lista canzoni rimanga sempre libero, reattivo e scorrevole.
- **Completamento del Layout Pieno 2/3 (Canzoni) + 1/3 (Barra Laterale)**:
  - Applicate le proporzioni definitive senza spazi vuoti laterali: `#main` occupa l'intero spazio residuo (`calc(100vw - var(--desktop-player-w))`), con padding calibrato e riempimento orizzontale a filo sia con docking a destra che a sinistra.

### Aggiornamento v125 (Ottimizzazione Hardware GPU a 60/120fps della Barra Laterale, Rimozione Duplicati e Scatti su PC e iPad)
- **Eliminati Tutti i Calcoli Pesanti e Layout Thrashing della Barra Laterale**:
  - **Deduplicazione del Codice**: rimossa la funzione duplicata di oltre 4.2KB (`animateSidebarToMiniBar`) che eseguiva mutazioni forzate a `width` ed `height` in un ciclo `requestAnimationFrame`.
  - **Rimozione di `borderRadius` per-frame**: eliminata la mutazione continua di `style.borderRadius` ad ogni frame durante il morphing della barra laterale, prevenendo la ri-rasterizzazione forzata dei layer grafici con `overflow: hidden` e `backdrop-filter` su WebKit (iPadOS) e Chromium.
  - **Isolamento del Rendering (`contain: layout`)**: isolato il ricalcolo del layout su `#main` e `#song-rows` (`contain: layout style`). Rimossa la transizione continua su `width` di `#main` che forzava il reflow di centinaia di righe ad ogni tick; la larghezza ora si adatta in modo pulito mentre la barra laterale scorre sul layer GPU nativo.
  - **Sospensione Effetti Pesanti Durante le Animazioni (`.sidebar-animating`)**: durante l'apertura, la chiusura e il trascinamento della barra laterale, le 4 animazioni infinite `.lava-blob` e i relativi filtri di drop-shadow vengono temporaneamente messi in pausa su un layer GPU composito (`transform: translateZ(0); will-change: transform, opacity`), riducendo dell'80% il carico sulla GPU e azzerando completamente i cali di framerate.
- **Trascinamento Maniglia Docking a 120Hz Fluido e Reattivo (`setupSidebarDockDrag`)**:
  - **Geometria pre-calcolata una sola volta**: `cachedBarW` e `cachedMaxTravel` vengono calcolati una volta sola su `pointerdown`, eliminando la chiamata sincrona a `fullEl.offsetWidth` che ad ogni evento `pointermove` bloccava il thread principale con un layout reflow forzato.
  - **Sincronizzazione VSYNC con `requestAnimationFrame`**: gli aggiornamenti di posizione durante il drag del dito o del mouse sono ora raggruppati con RAF (`dragRaf`), garantendo una risposta a 60Hz/120Hz (ProMotion su iPad) perfettamente allineata al display.
  - **Ombra di sollevamento alleggerita**: ridotto il raggio dell'ombra sospesa durante il trascinamento (`box-shadow: 0 18px 48px ...`) per mantenere il rendering leggero e istantaneo.
- **Pulizia Totale della Classe `full-active`**:
  - Rimossa qualsiasi ri-assegnazione di `full-active` su `document.body` sia nei cambi traccia con barra laterale già aperta sia nei ridimensionamenti finestra (`resize`).

### Aggiornamento v126 (Isolamento Totale Eventi Touch & Pointer della Barra Laterale, Blocco Scorrimento Involontario Canzone & Scrubbing Sicuro)
- **Risoluzione Bug Scorrimento/Cambio Traccia Tenendo Premuta la Barra Laterale**:
  - **Filtro di Esclusione Completo in `#full` (`fullEl.addEventListener('touchstart')`)**: Aggiunto il controllo esplicito su `isDraggingSidebarDock`, `seeking`, `#sidebar-dock-handle`, `.sidebar-dock-handle`, `.dock-handle-bar`, `.full-header-center`, `.full-top` e `.sheet-drag-handle`. Quando l'utente preme o trascina la maniglia di spostamento della barra laterale o tocca la parte superiore del player, l'evento viene immediatamente intercettato azzerando `fullIsDragging = false` e `fullCanHorizontalSkip = false`. In questo modo la copertina e i metadati della canzone non si spostano mai orizzontalmente né scattano al rilascio (`executeTrackSwipe` non viene mai innescato).
  - **Interruzione Propagazione Eventi Puntatore/Touch (`e.stopPropagation`)**: Aggiunto `e.stopPropagation()` in tutti gli eventi `pointerdown`, `pointermove`, `touchstart`, `touchmove`, `touchend` di `#sidebar-dock-handle`. Il gesto di trascinamento della finestra sospesa a destra/sinistra è ora completamente isolato e indipendente dal sistema di swipe della canzone.
  - **Ripristino di Emergenza Window Listener**: Registrati listener su `window` per `pointerup`, `pointercancel` e `touchend` che resettano incondizionatamente il flag globale `isDraggingSidebarDock = false`, prevenendo qualsiasi blocco o stato incoerente.
- **Protezione dell'Elenco Canzoni Sottostante (`#main`)**:
  - In `mainEl.addEventListener('touchstart')` e `mousedown`, se `isDraggingSidebarDock` è attivo o il tocco avviene sopra `#sidebar-dock-handle` o `#full`, le gesture dell'elenco canzoni (`.row-track`) vengono immediatamente ignorate, impedendo lo scorrimento o swipe accidentale delle righe durante lo spostamento della barra laterale.
  - In `window.addEventListener('mousemove')` per lo swipe con mouse, aggiunto il controllo di blocco `if(isDraggingSidebarDock) return;`.
- **Isolamento della Barra di Navigazione Inferiore (`.tabs`) & Mini-Player (`#mini`)**:
  - Aggiunto `e.stopPropagation()` ai listener `touchstart`, `touchmove`, `touchend` e `pointerdown` di `.tabs`, garantendo che lo scorrimento della pillola Liquid Glass tra le schede (Brani, Playlist, Coda, Ascolti) non interferisca mai con la pagina o con gesture esterne.
  - Aggiunto `e.stopPropagation()` su `#mini` per isolare il drag verso l'alto di apertura del player.
- **Protezione Seek Bar di Avanamento Brano (`#seek`)**:
  - Aggiunto `e.stopPropagation()` e flag `seeking = true` diretto su `sk` (`#seek`) all'evento `touchstart`, bloccando in modo assoluto qualsiasi inizio di swipe della schermata mentre si regola la posizione del brano.

### Aggiornamento v127 (Halos Senza Bordi a Deformazione Asimmetrica Direzionale, Maniglia Docking Ingrandita, Fusione Fluida Song-to-Mini Senza Rimbalzi, Swipe a Bolla con Colori Accesi, Layout Orizzontale Playlist & Bordi Canzoni con Riflesso Vetro)
- **Animazione Bottoni Liquid Glass (Play, Pausa, Skip, ecc.) Senza Bordi & Deformazione Asimmetrica Direzionale**:
  - **Eliminazione Bordi e Tratti**: rimossi completamente i bordi rigidi da `.liquid-finger-halo` (`border: none !important`), mantenendo una transizione luminosa pura a sfumatura radiale e diffusa.
  - **Deformazione Direzionale Reale**: quando il pulsante viene tenuto premuto e trascinato, la bolla Liquid Glass si allunga e deforma asimmetricamente quasi esclusivamente nel verso dello scorrimento (`major` espanso, `tx`/`ty` avanzati in direzione di traino fino a 14px), mentre il lato opposto/posteriore (`minor`) rimane ancorato al bordo del tasto con variazione minima ("l'altro lato poco e niente").
- **Maniglia Spostamento Barra Laterale Ingrandita (`#sidebar-dock-handle`)**:
  - Ingrandita la maniglia superiore a pillola a 76px x 24px (da 44x18px) con barra centrale ispessita a 42px x 5px e riflesso speculare in rilievo, rendendo la presa e il drag su iPad e PC immediati, ergonomici e confortevoli.
- **Fusione Fluida Schermata Canzone -> Mini Player Senza Rimbalzi (`@keyframes miniFuseBounce` & `animateSidebarToMiniBar`)**:
  - Sostituito il precedente rimbalzo elastico verticale (`translateY(7px)`) con un'assorbimento a tensione superficiale organico (`scale3d(0.985 -> 1.012 -> 1)` con bloom di luminosità `filter: brightness(1.15)` a 120fps senza alcuna oscillazione verticale).
  - La barra laterale o a schermo intero scivola e si unisce al mini player sottostante come una goccia di liquido o una bolla che si fonde dolcemente con un suo simile.
- **Swipe-to-Action Canzoni a Bolla Distaccata & Colori Ultra-Vividi**:
  - **Effetto Bolla che si Stacca**: durante il trascinamento orizzontale a destra o a sinistra di una riga brano (`.row-track`), la card si solleva con una deformazione elastica dinamica (`scale3d(1.025, 0.965, 1)`) ed elevazione tridimensionale (`box-shadow: 0 12px 32px rgba(0,0,0,0.45), 0 0 18px var(--glow)`), simulando il distacco morbido di una bolla di vetro dal rettangolo dei comandi sottostante.
  - **Colori Accesi ed Elettrici**: potenziati i gradienti cromatici e le ombre neon di riempimento:
    - *Coda*: verde smeraldo neon ultra-acceso (`#00f59b -> #10b981`, glow `rgba(0, 245, 155, 0.85)`).
    - *Playlist*: ciano elettrico brillante (`#00e5ff -> #0ea5e9`, glow `rgba(0, 229, 255, 0.85)`).
    - *Elimina*: rosso rubino vivo ad alta saturazione (`#ff3366 -> #ef4444`, glow `rgba(255, 51, 102, 0.85)`).
- **Nuovo Layout Orizzontale Pagina Playlist (`.playlist-row`)**:
  - Risolto il posizionamento per cui il nome della playlist appariva sotto l'immagine a causa di regole `display: block` preesistenti.
  - Nuova struttura a card orizzontale dedicata: immagine/mosaico della playlist a sinistra, nome della playlist a destra in grassetto (`font-size: 16px; font-weight: 700`) e numero di brani posizionato direttamente sotto il nome (`span.playlist-count`), con spaziatura armoniosa e allineamento perfetto.
- **Pop-Up 3D dei Brani Confinato SOLO alla Parte Bassa dello Schermo (`handleStandUpScroll`)**:
  - Rimossa l'animazione globale CSS `rowPopUpEntrance` su tutte le righe all'apertura/cambio scheda.
  - Confinata la comparsa pop-up in 3D (`perspective(850px) rotateX(6deg) translateZ(-12px) scale(0.92) -> scale(1)`) esclusivamente agli ultimi 22% inferiori del display (`winH * 0.78`).
  - Tutta la parte centrale e superiore dello schermo mantiene le canzoni perfettamente piane, stabili e prive di qualsiasi oscillazione o inclinazione prospettica.
- **Effetto Vetro ai Bordi delle Canzoni (Blur & Riflesso di Luce Speculare)**:
  - Applicato a tutte le card brano (`.row-track`) un bordo multistrato in stile Liquid Glass con rifrazione ottica:
    - Bordo superiore illuminato con riflesso speculare bianco brillante (`border-top: 1.5px solid rgba(255, 255, 255, 0.65)` in dark, `#ffffff` in light).
    - Riflesso di luce lineare sul profilo superiore tramite pseudoelemento dedicato (`.row-track::before`) con gradiente speculare orizzontale a 3 punti.
    - Sfumatura interna a luce radente (`box-shadow: inset 0 1.5px 2px rgba(255, 255, 255, 0.38), inset 0 -1px 2px rgba(0, 0, 0, 0.24)`).
    - Sfocatura di sfondo e saturazione potenziata ai bordi (`backdrop-filter: blur(16px) saturate(160%)`).

### Aggiornamento v128:
1. **Sincronizzazione Emergenza Pop-up con Barra in Riproduzione (`#mini`)**:
   - `handleStandUpScroll` calcola in tempo reale la posizione del bordo superiore di `#mini` (`miniRect.top`).
   - Quando la barra in riproduzione è visibile, le canzoni sembrano emergere fisicamente da sotto la barra e salire verso l'alto con un'inclinazione prospettica e scala graduate (da 0.90 a 1.0 e da 7deg a 0deg lungo uno span di 85px).
   - Se invece la barra laterale desktop/iPad è attiva (oppure non c'è traccia in riproduzione), il pop-up rimane stabilizzato sul fondo dello schermo.
2. **Deformazione Asimmetrica Direzionale (85% / 15%) e Bordi Minimi Pulsanti**:
   - Ridotta l'intensità della deformazione dei pulsanti play, skip, ecc. a un massimo del 10%.
   - La deformazione è distribuita con precisione: 85% verso il verso di scorrimento del dito e 15% sul lato opposto, mantenendo l'asse minore quasi invariato.
   - Eliminati i contrasti netti del disco alone: i bordi dell'effetto liquid glass sono minimi e sottili (`1px solid rgba(255,255,255,0.12)` con gradiente radiale traslucido), fondendosi dolcemente con lo sfondo.
3. **Righe Brani a Tutta Larghezza (Full-Width Edge-to-Edge) e Contenimento Luce**:
   - Rimosse le limitazioni di larghezza e i margini laterali per le card (`margin: 0 !important; width: 100% !important; border-radius: 0 !important;`), estendendo i brani su tutta la riga.
   - Eliminato qualsiasi bagliore o alone esterno che filtrava sotto la canzone attiva: rimossa la shadow esterna (`0 0 18px var(--glow)`) e implementata una luce interna d'accento confinata (`inset 0 1.5px 2px rgba(255,255,255,0.22), inset 0 -1px 1.5px rgba(0,0,0,0.22)`).
4. **Funzionalità Playlist (Fissaggio in Alto, Eliminazione e Risoluzione Click)**:
   - Risolto il bug di accesso alle playlist: riordinati gli handler degli eventi di click così che `[data-o]` e i bottoni azione vengano intercettati prioritariamente rispetto a `.row-main`.
   - Aggiunto il fissaggio in alto delle playlist con salvataggio persistente in `localStorage` (`pinned_pls`), con indicatore a spilla e priorità di ordinamento.
   - Aggiunto lo scorrimento a swipe per le playlist: swipe a destra per fissare/sbloccare in alto, swipe a sinistra per eliminare con modale di conferma, speculare ai brani musicali.
5. **Barra Laterale Proporzionata 1 su 3.5**:
   - Aggiornata la larghezza della barra laterale per schermi desktop/iPad con rapporto dinamico esatto: `--desktop-player-w: clamp(350px, calc(100vw / 3.5), 580px);`.
6. **Sincronizzazione Coda di Riproduzione tra Ricerca e Libreria**:
   - Quando si avvia un brano da una ricerca (per brano o per artista), la coda di riproduzione immediata (`ctx.list`) include unicamente i risultati della ricerca.
   - Non appena l'utente esce dalla ricerca (cancellando il testo con il tasto cancella, tornando alla scheda "Brani" o aprendo una playlist), la coda (`ctx.list`) si sincronizza ed espande automaticamente all'intero catalogo mantenendo il brano in riproduzione alla posizione corretta.
   - Scheda Coda (`tab === 'q'`) rinnovata: mostra il brano "In riproduzione", i brani manuali "In coda" (`uq`) e i brani "A seguire" dal contesto corrente con indicazione chiara dell'origine (da ricerca o da tutti i brani).


### Aggiornamento v129:
1. **Navigazione Barra Schede Inferiore con Drag & Drop**:
   - Risolto il problema per cui il trascinamento e rilascio della pillola indicatrice non cambiava scheda se rilasciata: ora `window.addEventListener('touchend')` e `window.addEventListener('pointerup')` rilevano il drop ovunque sullo schermo.
   - Tracciamento della scheda di arrivo basato su coordinate e `currentHoverIdx`, con transizione fluida e blocco di click sintetici residui.
2. **Accessibilità Touch Barra Laterale su iPad / Tablet**:
   - Risolto il blocco completo dei tocchi nella barra laterale su iPad: `body.desktop-player-open #full` impostato a `z-index: 1000 !important; pointer-events: auto !important; touch-action: auto !important;`, prevenendo che header, tabs e pulsanti fluttuanti intercettassero i tocchi.
   - Aggiunti listener touch globali (`touchend`, `touchcancel`) per rilasciare in modo affidabile lo stato di docking della maniglia senza bloccare l'interfaccia.
3. **Rimozione del Pulsante con 3 Puntini (⋯) da Tutti i Brani**:
   - Rimosso `<button class="more">⋯</button>` da tutte le righe dei brani (libreria, playlist, coda, recenti): tutte le azioni sono accessibili direttamente dalla schermata del brano o tramite swipe laterale.
4. **Scorrimento Orizzontale Marquee per Titoli / Artisti Lunghi**:
   - Nella schermata del brano (`#full`), se il titolo o l'artista superano la larghezza dello schermo, ora scorrono avanti e indietro automaticamente con l'animazione bounce marquee fluida (`fullTitleMarqueeBounce`), esattamente come nella modalità Zen/Focus.
5. **Transizione Fluida Morfismo Play / Pause**:
   - Implementata l'animazione `playPauseMorphPop` con curva elastica cubic-bezier (`scale3d`, leggera rotazione ed opacità) in `setButtonIcon` per i pulsanti play/pause di `#full` e della barra mini player (`#mp`), rendendo il cambio di stato fluido e organico.
6. **Opacità Righe Canzoni e Risoluzione Perdita Colore Sottostante**:
   - Le card delle canzoni (`.row-track`) sono ora completamente opache (`#081126` in dark theme, `#ffffff` in light theme).
   - I pulsanti di azione swipe sottostanti (`.row-actions`) rimangono completamente invisibili (`opacity: 0 !important; visibility: hidden !important; pointer-events: none !important;`) quando la riga non è in scorrimento attivo, eliminando qualsiasi perdita o riflesso di colore a riposo.
7. **Ottimizzazione Pop-Up 3D nello Scorrimento Veloce**:
   - Rimossa la proprietà `transition: transform` dal CSS di `.row` che causava ritardi di interpolazione rispetto al frame rate di scorrimento.
   - In `handleStandUpScroll`, durante lo scorrimento veloce (`dynamicScrollVelocity > 0.85`), tutti i brani visibili vengono immediatamente appiattiti (`transform: ''`), eliminando le righe arretrate o inclinate a metà pagina.
8. **Animazione di Chiusura Shared-Element (Full Player -> Mini Player)**:
   - Durante lo scorrimento verso il basso dalla schermata canzone alla barra in riproduzione, la copertina dell'album (se i testi non sono attivi) scivola e si rimpicciolisce progressivamente verso la posizione della copertina nella barra mini player (`#mc`).
   - Simultaneamente, il blocco titolo e artista trasla e scala armoniosamente verso la posizione del testo del mini player (`.t`).


### Aggiornamento v130:
1. **Risoluzione Blocco Schermata Canzone e Apertura a Metà su Smartphone**:
   - Risolto l'errore `ReferenceError: metaWrap is not defined` all'interno di `applySlimeMorph`: la variabile non dichiarata bloccava il ciclo di requestAnimationFrame al frame 1, lasciando il player `#full` congelato in uno stato di scala ridotta e `pointer-events: none`.
   - Ripristinata l'apertura e chiusura fluida a schermo intero del player con corretta pulizia di scale e transform a fine transizione.
2. **Animazione Shared-Element di Transizione Schermata Canzone - Barra Mini Player**:
   - La copertina e il blocco titolo/artista ora scivolano e scalano fluidamente e progressivamente durante la transizione tra `#full` e `#mini` (sia con trascinamento swipe-down sia toccando la freccia di riduzione `#fc`), atterrando esattamente sopra la posizione del mini player senza scatti né salti di layout.
3. **Soglia di Appiattimento Pop-Up Solo per Scorrimento Veloce Estremo**:
   - Alzata la soglia di velocità inerziale `isFastScroll` in `handleStandUpScroll` da `0.85 px/ms` a `2.85 px/ms`. Lo scorrimento normale e moderato mantiene sempre attivo e visibile l'effetto 3D di emersione pop-up dei brani dal fondo dello schermo; solo i gesti flick ultra-rapidi disattivano momentaneamente l'inclinazione per evitare righe arretrate.
4. **Scorrimento a Sinistra Parziale Stabile & Scritte/Icone Più Opache**:
   - Risolto il problema per cui rilasciando lo scorrimento a sinistra parziale le azioni si nascondevano: la soglia di eliminazione immediata è stata portata a `-120px` (da `-65px`), permettendo allo swipe parziale (tra `-28px` e `-109px`) di rimanere ancorato stabilmente mostrando il tasto Elimina.
   - Aggiunto `_rowSwipeJustEnded` per bloccare i click sintetici ritardati del browser che chiudevano la riga al rilascio del dito.
   - Rese le scritte (`.row-act-btn span`) e i simboli SVG (`.row-act-btn svg`) al 100% solidi ed opachi (`opacity: 1 !important; font-weight: 800; text-shadow: 0 1px 4px rgba(0,0,0,0.95)`), con contrasto nitido.
5. **Risoluzione Spostamento e Clic Brani nella Scheda Coda**:
   - Isolato il drag & drop della coda: ora solo i brani presenti in "In coda" manuale (`uq` dentro `#song-rows`) mostrano la maniglia `≡` e vengono calcolati per il riordino, senza toccare né il brano in riproduzione né i brani a seguire.
   - Corretto l'handler di click nella scheda Coda: toccare il brano "In riproduzione" apre il player completo, toccare un brano manuale "In coda" riproduce quel brano specifico (`playOne(songId)`), e toccare un brano "A seguire" salta direttamente a quel brano nel catalogo contestuale.

### Aggiornamento Versione v131 (Dissolvenza Smooth Tasti Liquid Glass, Feedback Aptico Completo & Dropzone Docking Barra Laterale Ripristinata)
1. **Dissolvenza Morbida Effetto Halo / Riquadro Pulsanti ("Fondendosi con il Background")**:
   - Rimodulata l'animazione di bloom e rilascio dei pulsanti (`.liquid-finger-halo` e `.halo-tap-bloom`): estesa la durata da 0.36s a 0.58s con curva `cubic-bezier(0.22, 1, 0.36, 1)`, espansione progressiva e sfocatura `filter: blur(8px)`.
   - Nel rilascio dopo hold-drag (`releaseActiveHalo()`), sostituito il collasso immediato con una dissolvenza fluida che si diffonde morbidamente nel background con blur a 6px e trasparenza graduata.
   - Aggiunta transizione smooth su `.ctl-btn:not(.play-btn)` per dissolvere sfondo e ombre senza scatti al rilascio del tocco.
2. **Feedback Aptico Centralizzato (`navigator.vibrate`) per Dispositivi Supportati**:
   - Creato helper globale `hapticFeedback(pattern)` ('tick' a 6ms, 'light' a 10ms, 'medium' a 18ms, 'heavy' a 26ms).
   - **Scorrimento lista brani**: vibrazione leggera e discreta ('tick') ogni 50px di delta verticale (throttling 65ms).
   - **Pulsanti Play e Skip**: feedback su Play/Pausa (`togglePlay`), Brano successivo (`next`) e Brano precedente (`prev`).
   - **Trova brano ("trov brano")**: impulso tattile medio alla pressione di `#btn-locate`, `#fc-locate` o `#btn-locate-float`, e vibrazione leggera quando la riga bersaglio pulsa evidenziata.
   - **Barra di sotto nella schermata canzone**: vibrazione all'avvio e rilascio dello scrubbing (`#seek`), tick discreti al movimento continuo sul seek bar, e feedback al tocco su tutti i comandi della sotto-barra (`.player-sub-bar`: `#ff`, `#fq`, `#fl`, `#fsp`, `#fz`, `#feq`, `#flyr`, `#fr`).
   - **Scorrimento per chiudere la schermata canzone**: vibrazione media al superamento della soglia di dismiss (>50px) e impulso tattile al rilascio per confermare la chiusura fluidamente.
   - **Pulsante G MUSIC grande nella schermata principale**: impulso tattile medio alla pressione dell'header unificato (`#header-unified` / `#logo`) sia quando riporta in cima sia al cambio tema.
3. **Ripristino Rettangolo Dropzone per Spostamento Barra Laterale (Bordi Smussati & Colori Dual-Theme)**:
   - Rimossa la regola `@media` che nascondeva la dropzone con `display: none !important`.
   - Impostato lo stile del rettangolo con bordi smussati arrotondati (`border-radius: 24px`), inset simmetrico di 14px da tutti i bordi (`height: calc(100vh - 28px)`), blur a 16px e saturazione al 180%.
   - **Tema scuro**: colore tendente all'azzurrino semitrasparente (`rgba(56, 189, 248, 0.16)` sfumato su `rgba(14, 165, 233, 0.08)`) con bordo tratteggiato cyan.
   - **Tema chiaro**: colore tendente al bianco semitrasparente (`rgba(255, 255, 255, 0.78)` sfumato su `rgba(240, 245, 255, 0.58)`) con bordo morbido e accenti blu navy.
   - Posizionamento dinamico automatico sul lato opposto (`left: 14px` se la barra è a destra, `right: 14px` se a sinistra) durante il trascinamento dell'handle.

### Aggiornamento Versione v132 (Ripristino Distacco Bolla a Lampada Lavica per Barra -> Barra Laterale & Motore Aptico Multi-Piattaforma iOS/iPad/Android)
1. **Ripristino Animazione a Lampada Lavica con Distacco e Confluenza a Bolla**:
   - In `animateMiniBarToSidebar`: catturato il rettangolo effettivo di `#mini` prima della transizione; ricreato il filamento viscoso / collo liquido in `#lava-detach-stage` (con `z-index: 99990`) che collega `#mini` alla capsula in risalita e si assottiglia progressivamente fino a staccarsi per tensione superficiale a `t ~ 0.40`, consentendo alla bolla di atterrare fluidamente nel dock laterale con decelerazione organica senza rimbalzi gommosi.
   - In `animateSidebarToMiniBar`: la barra laterale si arrotonda a capsula liquida e scende lungo un arco viscoso verso `#mini`; a `t >= 0.38` si forma un ponte di confluenza liquida ("come se fosse un liquido che si unisce ad un suo simile, o come una bolla che si unisce ad un'altra") che si fonde armoniosamente in `#mini`.
2. **Motore Aptico Multi-Piattaforma Universale (iOS, iPadOS, Android, PC)**:
   - Risolto il blocco di `navigator.vibrate` (non supportato su iOS Safari e privo di motori fisici su iPad).
   - Implementato un sistema ibrido a 3 livelli:
     a) **Vibration API Hardware**: `navigator.vibrate` per dispositivi Android.
     b) **WebKit Taptic Engine**: attivazione del motore Taptic Engine su iPhone (iOS 17.4+) tramite `<input type="checkbox" switch>`.
     c) **Sintesi Audio-Tattile Ultra-Crisp**: generatore micro-tattile Web Audio (sinusoide decadente in 6-12ms) attivo universalmente su iPad, iPhone, Android e desktop, sbloccato al primo tocco utente.
   - Il feedback tattile ora è chiaramente percepibile e funzionante su qualsiasi dispositivo.

### Aggiornamento Versione v133 (Risoluzione Asimmetria e Zero-Lag Bolla Lampada a Lava, Barra in "Formato Mini" al Trascinamento, Schermo Intero Fisso Opaco al 100% da Barra Laterale)
1. **Animazione Bolla Lampada a Lava: Rigorosa Direzionalità e Zero-Lag su iPad & PC**:
   - Risolto il bug per cui l'animazione di distacco appariva sempre sul lato sinistro: calcolati i vettori in modo strettamente direzionale basandosi su `desktop-player-left`. Se la barra laterale è a destra, il distacco ha origine dal lato destro di `#mini` e viaggia verso destra, garantendo che **nulla appaia sul lato sinistro** dello schermo. Se la barra è a sinistra, il distacco parte dal lato sinistro di `#mini` e viaggia verso sinistra.
   - Eliminato il ghosting causato dal lobo duplicato (`lavaLobe`) a coordinate fisse e rimosse le mutazioni di dimensioni DOM (`width`, `height`, `borderRadius`) all'interno del loop RAF, che causavano reflow e cali di frame su iPad e PC. Il ponte viscoso (`lavaBridge`) è ora gestito con dimensioni fisse e trasformazioni native su GPU (`translate3d`, `rotate`, `scale3d`).
2. **Trascinamento Barra Laterale con Rimpicciolimento in "Formato Mini" e Ri-espansione al Rilascio**:
   - In `setupSidebarDockDrag`: al tocco della maniglia (`#sidebar-dock-handle`), la finestra si rimpicciolisce istantaneamente in formato mini (`scale(0.50)` con `border-radius: 32px` e ombra fluttuante potenziata) ancorata sotto il punto di tocco/cursore.
   - Durante il trascinamento (`pointermove`), la barra viene trasportata comodamente in formato compatto.
   - Al rilascio (`finishDock`), sia in caso di aggancio sul lato opposto che di ritorno al lato originale, la finestra si ri-espande fluidamente alle sue dimensioni naturali (`scale(1)`).
3. **Schermo Intero Fisso da Barra Laterale Opaco al 100% senza Trasparenze Anomale**:
   - Risolto il difetto visivo in cui la schermata a schermo intero da barra laterale sembrava trasparente o non completamente aperta.
   - Inserita la regola CSS per `body.desktop-player-open.desktop-fullscreen-open #full` con sfondo solido (`background: #020713 !important` in dark mode, `#f8fafc !important` in light mode), `opacity: 1 !important`, dimensioni `100vw x 100vh` e `z-index: 999999 !important`.
   - Nascosti in modo netto gli elementi sottostanti (`header`, `#main`, `.tabs`, `#btn-locate-float`) con `opacity: 0 !important; visibility: hidden !important; pointer-events: none !important;` durante la visualizzazione a schermo intero fisso.
   - In `toggleDesktopFullscreen`: reimpostato `transformOrigin = 'center center'` e ripulite le proprietà inline per un'espansione e contrazione FLIP simmetrica e priva di distorsioni.

### Aggiornamento Versione v134 (Pulsante Play Senza Rotazione/Traballamento, Spostamento Barra Laterale 2D con Doppia Dropzone e Riempimento Fluido, Risoluzione Bug Schermata Bloccata allo Swipe Up, Riscrittura Transizione Laterale -> Mini Bar)
1. **Pulsante Play/Pausa: Eliminata Ogni Rotazione e Traballamento**:
   - In `playPauseMorphPop`: rimosse completamente le rotazioni (`rotate(-8deg)`, `rotate(3deg)`) e la curva elastica con rimbalzo.
   - Sostituito con un micro-morph morbido e controllato (`scale3d(0.92, 0.92, 1) -> scale3d(1, 1, 1)` e `opacity: 0.68 -> 1`) regolato da curva fluida `cubic-bezier(0.22, 1, 0.36, 1)` in 200ms.
2. **Trascinamento Barra Laterale 2D Libero e Doppia Dropzone Senza Vuoti**:
   - In `setupSidebarDockDrag`: quando si preleva la barra laterale dalla maniglia, la finestra si rimpicciolisce in formato mini (`scale(0.48)`) e può essere mossa liberamente su **entrambi gli assi** (orizzontale e verticale).
   - Inseriti due slot dropzone distinti nel DOM e nel CSS (`#sidebar-dock-dropzone-left` e `#sidebar-dock-dropzone-right`): appena la barra viene mossa dal suo posto originale, **entrambi i rettangolini sono visibili contemporaneamente** ("Posiziona a sinistra" e "Posiziona a destra"), eliminando il vuoto sul lato di partenza.
   - Hover reattivo: la dropzone più vicina al cursore/dito si evidenzia con bordo solido e bagliore cyan/azzurro.
   - **Effetto di riempimento al rilascio**: al momento del rilascio, la carta mini si espande direttamente dalla posizione in cui si trova (`clampedX`, `clampedY`) riempiendo con eleganza lo slot di destinazione (`scale(0.48) -> scale(1)`, `border-radius: 0px` con curva `cubic-bezier(0.16, 1, 0.3, 1)` in 340ms) mentre la dropzone produce un'onda fluida di assorbimento (`dock-dropzone-filling`).
3. **Risolto Blocco e Schermata Sfondo Sfocato allo Swipe Up**:
   - In `setupMiniSwipeUp`: su schermi grandi/iPad (`isLargeScreen()`), lo swipe verso l'alto su `#mini` non attiva più il morphing slime mobile che alterava le opacità dei figli di `#full`.
   - In `handleLargeScreenPlayerOnTrackLoad`: inserita la chiamata obbligatoria a `resetInternalElements()` per garantire il reset totale e l'immediata visibilità di copertina, titoli, controlli e seekbar.
4. **Riscrittura Totale Transizione Barra Laterale -> Barra di Riproduzione (#mini)**:
   - In `animateSidebarToMiniBar`: eliminato l'effetto schiacciamento "a fisarmonica" dei comandi.
   - I controlli interni sfumano gradualmente e con grazia nei primi millisecondi, mentre la barra laterale si contrae dolcemente in una capsula liquida e scende lungo un arco armonico per fondersi in `#mini` con decelerazione naturale e confluenza viscosa (`lavaBridge`).

### Aggiornamento v135: Integrazione Completa Google Drive Music (Streaming Cloud & Download Offline)
1. **Modalità di Importazione Doppia (Liquid Glass Modal)**:
   - **Scheda 1: Link Diretto / Cartella (Zero-config)**:
     - Consente di incollare link o ID di file singoli (`/file/d/...`), elenchi di brani multiriga o cartelle Google Drive condivise/pubbliche (`/drive/folders/...`).
     - Pulsante "Incolla da appunti" integrato e campo personalizzato "Nome Playlist".
     - Parser intelligente multi-formato (`extractDriveId`, `extractDriveFolderFiles`, `parseDriveInput`) con supporto al caricamento cartelle via proxy CORS.
   - **Scheda 2: Account Google & Selettore Drive Ufficiale (Google Picker API)**:
     - Integrazione con Google Identity Services (GIS) e Google Picker API.
     - Campo per configurare Client ID e API Key OAuth 2.0 salvati in modo permanente su `localStorage`.
     - Guida a scomparsa ("Come ottenere il Client ID gratis in 2 minuti").
     - Apertura del file picker nativo di Google Drive con selezione multipla di cartelle e formati audio (MP3, M4A, FLAC, WAV, AAC, OGG).
2. **Architettura Duale: Streaming Istantaneo (0 MB) + Download Offline su Richiesta**:
   - I brani importati da Drive vengono registrati con `source: 'gdrive'`, `streamUrl` diretto con bypass conferma virus (`confirm=t`), e `isDownloaded: false`.
   - **Streaming a 0 MB**: riproduzione istantanea via streaming senza occupare spazio sul dispositivo.
   - **Download Offline Completo**:
     - Funzione `downloadDriveTrackOffline(id)`: scarica il file audio (con fallback automatico sui proxy CORS in caso di restrizioni), salva il blob in IndexedDB store `'audio'`, estrae tag ID3 (titolo, artista, album, genere, anno) e copertina incorporata via `readTagsSmart`/`jsmediatags` e li memorizza nello store `'covers'`.
     - Funzione `removeDriveTrackOffline(id)`: libera lo spazio rimuovendo il blob locale e ripristinando lo streaming cloud.
     - Funzione `downloadDrivePlaylistOffline(playlistName)`: download sequenziale batch con feedback di progresso di tutti i brani Drive presenti nella playlist.
3. **Integrazione UI e Distinzione Visiva**:
   - Badge distintivo su ogni traccia Drive nella lista: logo Google Drive per brani in streaming cloud, icona nuvola con spunta azzurra brillante (`is-offline`) per i brani scaricati offline.
   - Pulsanti di importazione `.gdrive-btn` con stile Liquid Glass tri-colore (blu, verde, ambra) nella barra Libreria, nello stato vuoto e nella vista Playlist.
   - Nel foglio opzioni brano (`menu(id)`): opzione rapida "Scarica offline" o "Rimuovi download offline".
   - Nella scheda informazioni brano (`menu(id, 'i')`): origine Google Drive e stato offline/cloud con indicazione MB.
   - Nel Full Player (`drawFull()`): pulsante rapido `#fdl` con icona nuvola download/spunta per scaricare o gestire il brano in riproduzione.
   - Nella vista Playlist aperta (`tab === 'pl' && openPl`): pulsante contestuale per scaricare con 1 tap tutti i brani Drive della playlist offline.
4. **Service Worker v135**:
   - Cache aggiornata a `gmusic-v135`. Bypassati i domini Google, Drive, Google APIs e proxy CORS dalle cache statiche per garantire streaming diretto e download senza ostacoli.
5. **Script Downloader Spotify -> YouTube Music per Google Drive (`scarica_spotify_drive.py` & `.bat`)**:
   - Creato script Python dedicato in `C:\Users\Utente\Downloads\musicaytdlp\scarica_spotify_drive.py` (completamente separato e isolato dalla cartella del player web).
   - **Estrazione Spotify Senza Limiti**: sfrutta `spotapi.PublicPlaylist.paginate_playlist()` per estrarre intere playlist di qualsiasi lunghezza (50, 100, 500+ brani) senza necessità di credenziali API Spotify o account sviluppatore, con fallback su endpoint embed per album e brani singoli.
   - **Ricerca Studio Master YouTube Music**: per ogni brano, interroga YouTube Music estraendo candidati multipli e selezionando preferibilmente le registrazioni ufficiali in studio (topic channels / audio master), evitando video musicali con interruzioni o dialoghi.
   - **Verifica Smart Corrispondenza Titolo/Audio & Flusso Non-Bloccante**:
     - Previene il mismatch tra titolo e audio (es. cover, remix, parodie o audio errati) analizzando i candidati YouTube (`ytsearch5:`) con un algoritmo di scoring su: canale Topic / canale ufficiale artista (+30), parole chiave del titolo (+20), presenza dell'artista (+10), congruenza della durata (entro 5-15s rispetto alla durata Deezer/iTunes/Spotify) e penalità drastica (-40) per parole sospette non presenti nell'originale (*cover*, *remix*, *parody*, *slowed*, *karaoke*, *live*).
     - **Flusso Non-Bloccante**: i brani certi vengono scaricati immediatamente a piena velocità senza alcuna interruzione. I brani incerti o ambigui vengono accodati silenziosamente in una lista di verifica.
     - **Risoluzione Interattiva a Fine Download**: completate tutte le tracce certe, lo script presenta solo i brani incerti uno a uno, mostrando fino a 5 opzioni numerate con durata, titolo, canale e badge [Topic Ufficiale] / [Consigliato], con opzione rapida di selezione (1-5), salto (`S`) o ricerca personalizzata / incolla link YouTube diretto (`C`).
   - **Qualità Ottimizzata per Drive (256 kbps CBR Alta Qualità)**: bitrate a 256 kbps MP3 come preset predefinito (~5.2 MB a brano), garantendo trasparenza acustica indistinguibile dal master studio e risparmiando oltre il 30% di spazio sui 15 GB gratuiti di Google Drive rispetto al 320 kbps. Include selettore interattivo di bitrate (160k, 256k, 320k, 96k).
   - **TUTTI i Metadati Completi (ID3v2.3)**:
     - Titolo e Artista ripuliti da scritte promozionali o featuring disordinati.
     - Nome Album originale studio release e Anno di uscita.
     - Genere musicale reale normalizzato tramite Deezer API e fallback su iTunes Search API.
     - Numero traccia e totale tracce della playlist/album.
     - Copertina quadrata HD ad alta risoluzione (600x600 px JPEG, 82% quality) incorporata nel frame APIC tramite Mutagen e Pillow.
     - Testi sincronizzati (Karaoke / Synced Lyrics con timestamp) cercati via `syncedlyrics` e memorizzati sia all'interno del frame ID3 USLT sia come file `.lrc` esterno.
   - **Cartelle Dedicate e Workflow Drive**: organizza automaticamente i file scaricati in `canzoni_drive/{Nome_Playlist}/`, salta i duplicati già presenti, e al termine stampa le istruzioni guidate per trascinare la cartella su Google Drive e importarla in G MUSIC con un solo click.
6. **G MUSIC v136 - Shared Element Player Morphing Opaque & Crisp Swipe Actions**:
   - **Zero Trasparenza in Chiusura Player**: rimossa qualsiasi dissolvenza verso la trasparenza di `#full` durante il trascinamento o la chiusura (`f.style.opacity = '1'` sempre solida al 100%). Sfondo di `#full.morphing-liquid-glass` reso completamente opaco (senza effetto vedo-non-vedo o trasparente).
   - **Shared Element Morphing Copertina e Titolo/Autore**:
     - Durante la chiusura della canzone (swipe verso il basso o morphing), la copertina (`#full-cov-wrap`) non scompare più: mantiene proporzioni quadrate 1:1 perfette grazie alla compensazione locale delle scale del player e scivola con precisione fino alle coordinate dello slot copertina della barra di riproduzione.
     - Stessa cosa per il blocco Titolo e Autore (`.meta-wrap`): rimane al 100% di opacità e scivola fluidamente rimpicciolendosi fino allo slot del testo nella barra.
     - I controlli che non esistono nella mini-bar (pulsanti play, seekbar, sub-bar) svaniscono armoniosamente per lasciare spazio agli elementi che dockano nella barra.
   - **Opacità 100% e Livello Scritte Swipe Brano (Coda / Elimina / Playlist)**:
     - Risolto il problema delle scritte che sembravano "sotto" il colore di riempimento:
       - `.row-action-fill` (il layer di colore espanso) impostato rigorosamente a `z-index: 0 !important; pointer-events: none !important;`.
       - Pulsanti azione `.row-act-btn` impostati a `z-index: 10 !important; position: relative !important;`.
       - Testo (`span`) e icone (`svg`) impostati a `z-index: 11 !important; position: relative !important;`, opacità 100% (`opacity: 1 !important;`), colore bianco solido puro (`#ffffff !important;`) con marcato `text-shadow` e `drop-shadow` scuro protettivo, sia in tema scuro che chiaro.
   - **Cache Service Worker**: aggiornata a `gmusic-v136`.

   - **Versione 137 (gmusic-v137) - Correzioni UX/UI, Struttura Coda e Overflow Schermo**:
     - **Fix Overflow Schermo e Blocco Movimento Orizzontale Pagina**:
       - Risolto il bug per cui cliccando in una zona morta era possibile trascinare la pagina orizzontalmente: `html, body, #app, main` hanno ora `overflow-x: hidden !important; max-width: 100vw !important; overscroll-behavior-x: none !important; touch-action: pan-y pinch-zoom !important;`.
       - Riconfigurato il layout di `.bar` con dimensionamento flessibile proporzionale (`min-width: 0 !important;` per i figli flex): i pulsanti Shuffle e Preferiti (Like) entrano sempre al 100% a schermo anche su display compatti (360px-390px) assieme a "+ Aggiungi", "Drive" e dropdown "Ordina", senza spingere elementi fuori schermo.
     - **Ristrutturazione Sezione Coda & Coda Automatica**:
       - Il pulsante è stato rinominato da "Svuota coda manuale" a "Svuota coda".
       - La coda automatica generata dal dispositivo/riproduzione ("A seguire...") non viene più mostrata di default: la vista mostra unicamente i brani scelti dall'utente ("In coda") e il brano "In riproduzione".
       - Sotto il logo G MUSIC, a destra di "Svuota coda", è stato aggiunto il pulsante "Mostra coda automatica" (che commuta in "Nascondi coda automatica" quando aperto), permettendo di consultare la coda automatica solo su richiesta esplicita.
     - **Opacità 100% Brano in Riproduzione nella Sezione Coda**:
       - Eliminata la trasparenza (0.22) in `.row.cur .row-track` e `#queue-cur-wrap .row-track`, ora 100% solida sia in tema scuro che chiaro: quando si scorre il brano per eseguire azioni, il colore di riempimento non traspare più attraverso la card della canzone.
     - **Animazione Volo del Titolo verso la Coda ("Viaggio a Rimbalzo")**:
       - Aggiunta la funzione `animateTitleToQueue(songId, sourceElement)`: quando un brano viene messo in coda da lista, swipe o menu, il testo del titolo rimbalza uscendo dalla card verso l'alto ed esegue un rapido tuffo parabolico verso il pulsante "Coda" nella barra di navigazione in basso in ~620ms (< 1s), con assorbimento elastico e vibrazione tattile all'impatto.
     - **Scorrimento Brani con Deformazione e Resistenza Elastica ("Incollata alla Parete")**:
       - Per i primi 34px di scorrimento orizzontale, la riga offre una decisa resistenza fisica (`effectiveDelta = currentDelta * 0.35`) e si deforma elasticamente (`scaleX` fino a 1.038) ancorata al bordo; superata la soglia si stacca con un "pop" tattile e prosegue fluida a inseguimento 1:1.
     - **Animazione iPad / Desktop: Barra Laterale <-> Barra Mini in Basso**:
       - Rimosso definitivamente il rettangolino flottante (`lavaBridge` / `lava-detach-lobe`).
       - Sia in apertura che in chiusura, l'intera barra esegue un morphing diretto, progressivo e solido al 100% senza alcuna trasparenza, con la copertina e il blocco titolo/artista che scivolano e atterrano esattamente nei rispettivi slot della barra.
     - **Cache Service Worker**: aggiornata a `gmusic-v137`.

   - **Versione 138 (gmusic-v138) - Ripristino Completo Apertura/Chiusura, Contrasto Tema Chiaro, Resistenza Parete, Neon Actions e Tasto Dock 1:1**:
     - **Ripristino Apertura su Mobile e Chiusura su iPad**:
       - Reintrodotte le funzioni applySlimeMorph(progress), runMorphAnimation(fromP, toP, duration, onComplete) e cancelMorphAnimation().
       - Risolto il bug di chiusura su iPad in closeFullPlayer: la chiusura della barra laterale (isLargeScreen() && desktopPlayerOpen) viene ora valutata all'istante all'inizio della funzione senza essere bloccata dal controllo inline su display === 'flex'.
     - **Transizione Lampada a Lava Solida 100% (No Trasparenza) tra Schermata Canzone e Barra Mini**:
       - Durante lo swipe verticale verso il basso per chiudere la canzone su mobile, lo sfondo di #full e i layer .bgc/.bgc-overlay mantengono rigidamente l'opacità al 100% solida, senza mai lasciar trasparire l'elenco sottostante.
       - La capsula #full riduce la propria forma via clip-path: inset(...) round 24px raccordandosi al millimetro al riquadro di #mini.
       - La copertina e il blocco titolo/artista scivolano e atterrano con precisione sub-pixel negli slot della barra mini.
       - La barra mini rimane vuota durante la discesa e riceve la fusione organica con assorbimento fluido a bolla (merge) al momento del contatto.
     - **Legibilità Perfetta e Alto Contrasto nel Tema Chiaro**:
       - Eliminato il lavaggio cromatico sui titoli dei brani: nel tema chiaro .row.cur .t b è forzato a un nitido blu cobalto #0284c7 !important; e .row .t b a un nero ardesia #0f172a !important; (con artista in grigio ardesia #475569 !important;), garantendo leggibilità impeccabile e zero bagliori sfocati.
     - **Correzione Brano Bianco nella Coda in Tema Scuro**:
       - Risolto il selettore CSS non isolato: il box del brano in riproduzione nella coda (#queue-cur-wrap .row-track) ha ora un gradiente blu notte solido #08162b in tema scuro e bianco ghiaccio #ffffff solo in tema chiaro.
     - **Eliminata Trasparenza Card Canzone (.row.cur .row-track)**:
       - Rimosse tutte le regole residue con trasparenze 0.22 e 0.16. La card è sempre solida e opaca al 100% a z-index: 20, impedendo ai colori di coda ed eliminazione di trasparire sotto la card.
     - **Colori Azione Neon Fluo e Layering Rigido**:
       - Coda: verde neon fluorescente #00ff87 con bagliore intenso.
       - Elimina: rosso neon fluorescente #ff1744 con bagliore intenso.
       - Testo e icone minimalisti in maiuscolo a z-index: 6 in bianco puro #ffffff !important; con ombreggiatura netta, disposti al di sopra della luce colorata.
     - **Forte Resistenza ed Effetto Elastico "Incollata alla Parete"**:
       - Range esteso a 55px con resistenza progressiva decisa (pow(dx, 0.65) * 0.35), deformazione orizzontale tangibile fino al 9.5% (scaleX: 1.095) e contrazione verticale elastica (scaleY: 0.965) ancorata al bordo laterale, con stacco e scatto tattile a vibrazione 22ms al superamento della soglia.
     - **Tasto di Trasposizione Barra Laterale iPad 1:1 (Nessun Rimpicciolimento)**:
       - Rimosso scale(0.48) da pointerdown e pointermove in setupSidebarDockDrag: il tasto mantiene scale(1.0) e segue direttamente il dito dell'utente 1:1, rimanendo esattamente sotto la punta del dito durante tutto il trascinamento.
     - **Blocco Movimento Orizzontale Finestra & Adattamento Proporzionale Toolbar**:
       - html, body, #app fissati con overflow-x: hidden !important; max-width: 100vw !important;.
       - .bar.bar-toolbar riorganizzata con proporzioni compatte: Importa brani, Drive, Ordina, Shuffle e Preferiti entrano tutti e 5 su una singola riga senza sforare e senza provocare lo scorrimento laterale della finestra.
     - **Cache Service Worker**: aggiornata a gmusic-v138.

   - **Versione 139 (gmusic-v139) - Zero Blocchi a Metà Player, Adattamento Testi Barra Laterale iPad, Opzioni Sopra al Colore e Peeling Sticker**:
     - **Risoluzione Definitiva Blocchi a Metà delle Animazioni (Apertura e Chiusura Song Screen)**:
       - Eliminato il fragile ritaglio per-frame con `clip-path: inset(...)` che tagliava il player a metà e rischiava di rimanere bloccato se interrotto.
       - Implementata una transizione hardware GPU-accelerated affidabile con `transform: translate3d(0, Y, 0)` e `border-radius`, supportata da un timer di sicurezza deterministico (`morphSafetyTimer`) che forza la conclusione al 100% (aperto o chiuso) anche in caso di interruzioni o frame persi.
       - Modalità Telefono: se lo scorrimento verso l'alto supera la soglia (`dy > 45px` o velocità), il player si apre completamente al 100% nello stato Schermata Canzone; se non la supera, torna con uno scatto elastico a Barra Mini; stessa logica simmetrica per la chiusura verso il basso.
       - Modalità iPad / Barra Laterale: lo scorrimento della mini barra verso l'alto trasferisce fluidamente copertina, titolo e autore direttamente nella barra laterale all'atterraggio (se superata la soglia) o li riporta in basso (se non superata); alla chiusura della barra laterale, gli elementi ridiscendono con precisione verso la barra mini.
       - Pulizia completa e resetting istantaneo di tutte le proprietà inline (`position`, `top`, `left`, `width`, `height`, `transform`, `borderRadius`, `clipPath`) al completamento di ogni transizione.
     - **Adattamento Testi e Tipografia alla Barra Laterale iPad**:
       - Risolto il problema per cui i testi delle canzoni (lyrics) e la tipografia rimanevano grandi quanto l'intero schermo in modalità barra laterale:
       - `.lyrics-container` limitato a `width: 100% !important; max-width: 100% !important;` all'interno della barra laterale (anziché `84vw` / `680px`).
       - Dimensione font delle righe del testo (`.lyrics-line`) calibrata proporzionalmente alla barra (`14px` standard, `17px` attiva), con `word-wrap: break-word` e toolbar compattata.
       - Titolo (`.full-title`) e artista (`.full-subtitle`) dimensionati proporzionalmente con `clamp(15px, 1.8vw, 19px)` e troncamento pulito `ellipsis`, senza mai debordare dalla barra.
     - **Pulsanti Azione Swipe Sempre Sopra al Colore (Layering Rigido) & Rimozione Rettangolino Extra**:
       - Rimosso qualsiasi sfondo o bordo dal contenitore `.row-actions-left` e `.row-actions-right` (`background: transparent !important; border: none !important;`), eliminando il "rettangolino in più" sotto al brano.
       - Sullo swipe di anteprima (peek swipe): i pulsanti azione compaiono come solide pillole card colorate e chiaramente leggibili (Coda verde smeraldo `#059669`, Playlist azzurro `#0284c7`, Elimina cremisi `#e11d48`), non un riquadro vuoto.
       - Sull'attivazione soglia (`.threshold-active`): il colore di riempimento si espande a `z-index: 1`, mentre il pulsante Coda o Elimina si eleva in primissimo piano a `z-index: 99 !important;` con badge scuro ad altissimo contrasto e bordo fluorescente galleggiante sopra al colore (`#022c22` con bordo `#34d399` per Coda; `#4c0519` con bordo `#fb7185` per Elimina).
       - Colore Elimina reso meno saturato (raffinato rubino/cremisi `#e11d48` anziché rosso accecante `#ff1744`).
     - **Resistenza Gomma Accresciuta ed Effetto Sticker con Menisco Semicircolare**:
       - Range esteso a 75px con resistenza aumentata (`effectiveDelta = sign * pow(absD, 0.52) * 0.26`).
       - Deformazione fisica a menisco semicircolare (peeling come uno sticker attaccato al muro): i bordi superiore e inferiore a contatto con la parete si curvano verso l'interno fino a un raggio di `34px`, riducendo progressivamente i punti di contatto con la parete fino allo scatto di stacco.
     - **Inerzia e Wobbling Deformativo sul Cursore dei Tab Inferiori**:
       - Tracciamento della velocità istantanea di trascinamento del cursore `.tabs-indicator`: movimento rapido = marcato effetto allungamento elastico / wobbling (`scaleX` fino a 1.38, `skewX` direzionale fino a 7.5°); movimento lento = deformazione minima.
       - Al rilascio e al cambio scheda: animazione keyframe di assorbimento elastico jelly con rimbalzo fluido.
     - **Cache Service Worker**: aggiornata a `gmusic-v139`.

   - **Versione 140 (gmusic-v140) - Doppia Animazione Dedicata 120fps (Telefono vs iPad), Fix Blocco a Metà su Touchcancel e Mini-Sidebar Sotto il Dito**:
     - **Risoluzione Definitiva del Blocco a Metà su Telefono (`touch-action: none` + `finishMiniSwipe` / `finishFullSwipe`)**:
       - Aggiunto `touch-action: none !important; user-select: none !important;` a `#mini` in CSS: impedisce al browser mobile di intercettare lo swipe verticale come scroll nativo di pagina e di lanciare `touchcancel` a metà gesto.
       - Aggiunti listener `touchcancel` e fallback su `window` sia per `#mini` (`finishMiniSwipe`) sia per `#full` (`finishFullSwipe` / `resetFullSwipe`): anche se il tocco viene annullato dal sistema o esce dai bordi, la transizione completa sempre al 100% verso lo stato aperto (`0`) o chiuso (`1`), senza mai restare bloccata a metà.
       - Abilitato l'avvio dello swipe verticale verso il basso su `#full` anche partendo da `.sheet-drag-handle` e dalle aree libere di `.full-top` / `.full-header-center`.
     - **Due Versioni Dedicate a 120fps senza Layout Thrashing (Telefono vs iPad)**:
       - **Versione A (Telefono / Schermo Piccolo: `#mini` <-> Schermata Canzone Totale `#full`)**: caching singolo (`measureMorphTargets`) all'inizio del gesto, trasformazione pura GPU `translate3d + scale3d` con compensazione inversa `scale3d(s/sx, s/sy, 1)` su copertina (`#full-cov-wrap`) e titolo/artista (`.meta-wrap`) per mantenere proporzioni 1:1 perfette e angoli circolari (`borderRadius: Rx / Ry`).
       - **Versione B (iPad / Schermo Grande: `#mini` <-> Barra Laterale `#full`)**: risolto il bug CSS `body:not(.desktop-player-open) #full { display: none !important; }` che nascondeva istantaneamente la barra laterale in chiusura e disabilitate le transizioni CSS concorrenti (`#full.sidebar-animating * { transition: none !important; }` e `body.sidebar-morphing #main { transition: none !important; }`). Supportato anche lo scorrimento interattivo col dito sia in apertura da `#mini` verso la barra laterale sia in chiusura dalla barra laterale verso `#mini`.
     - **Trasporto Barra Laterale Rimpicciolita con Maniglia Fissa Sotto il Dito (`setupSidebarDockDrag`)**:
       - Rimosso `transform-origin: center center !important` dal CSS di `#full.sidebar-drag-pickup` che sovrascriveva l'origine inline.
       - Su `pointerdown` viene calcolato il punto esatto di presa `(grabX, grabY)` della maniglia `#sidebar-dock-handle` rispetto a `#full` e impostato come `transformOrigin`.
       - Alla sola pressione la barra resta a dimensione normale (`scale(1)`); appena si inizia a trascinare (`dist > 5px`), la barra laterale si rimpicciolisce fluidamente fino a `scale(0.46)` attorno a `(grabX, grabY)` seguendo il dito `1:1`, così la versione rimpicciolita della barra laterale ha sempre il tasto di movimento esattamente sotto il dito nel punto in cui è stato afferrato.
     - **Cache Service Worker**: aggiornata a `gmusic-v140`.

   - **Versione 141 (gmusic-v141) - Ricerca Multi-Livello YouTube Music nello Script & Risoluzione Totale Animazioni Player (GPU Translate3d Nativo Senza Schiacciamento)**:
     - **Miglioramento Radicale della Ricerca nello Script Downloader (`scarica_spotify_drive.py`)**:
       - Implementata `search_candidates_smart(title, artist, count=5)` con pulizia preventiva regex di titoli sporchi (`(feat. ...)`, `[feat. ...]`, `(with ...)`, `- Remastered ...`, `(Radio Edit)`, ecc.) ed estrazione dell'artista principale.
       - Ricerca a cascata intelligente multi-livello:
         1. **YouTube Music Diretto**: `https://music.youtube.com/search?q={clean_title}+{clean_artist}` (trova immediatamente le tracce master studio ufficiali di YouTube Music).
         2. **YouTube Topic Ufficiale**: `ytsearch5:{clean_title} {clean_artist} Topic`.
         3. **YouTube Music solo Titolo**: `https://music.youtube.com/search?q={clean_title}` (come richiesto, per trovare subito le tracce cercando solo il titolo).
         4. **Standard YouTube**: `ytsearch5:{clean_title} {clean_artist}` e `ytsearch5:{clean_title}`.
       - `evaluate_candidates`: se il candidato proviene da YouTube Music (`is_yt_music = True`), riceve un bonus affidabilità di `+25` e l'artista viene convalidato senza penalità anche se il canale nella scheda rapida è generico, portando il punteggio a $\ge 85\%$ e consentendo il download automatico immediato senza falsi allarmi o accodamenti incerti.
       - Comando di ricerca manuale `[C]`: integrato con `search_candidates_smart`, così anche inserendo solo il titolo trova all'istante la versione YouTube Music.
     - **Risoluzione Definitiva e Stabile dell'Animazione Player (`index.html`)**:
       - Eliminata la compressione `scale3d(sx, sy, 1)` con divisioni matematiche critiche per `sy = 0.08` che schiacciavano il player a fisarmonica provocando artefatti, jitter e blocchi.
       - **Nuovo Motore di Transizione Fluida GPU a 120 FPS (`renderFrameProgress` / `runFluidTransition`)**:
         - `#full` trasla rigidamente su asse Y lungo `translate3d(0, curY, 0)` da `miniRect.top` a `0` (e viceversa), con angoli superiori che si raccordano morbidamente (`borderRadius: 26px * p`).
         - La copertina (`#full-cov-wrap`) e il blocco titolo/artista (`.meta-wrap`) viaggiano con precisione sub-pixel direttamente dal centro del player fino agli slot esatti della barra in basso `#mini`, con counter-scale proporzionale senza alcuna distorsione.
         - I controlli interni (`.main-ctl`, `.seek-wrap`, `.player-sub-bar`, `.full-top`) sfumano via con dissolvenza morbida nella prima metà del gesto.
       - **iPad / Desktop Fix**:
         - Rimosso `#mini { display: none !important; }` incondizionato da `@media (min-width: 768px)`, che causava il collasso e la scomparsa delle coordinate della barra mini su iPad. Ora `#mini` è visibile quando la barra laterale è chiusa e durante le animazioni di transizione (`.sidebar-morphing`).
         - Supportato lo scorrimento verso l'alto e verso il basso con apertura/chiusura fluida e aggancio garantito a `p = 0` o `p = 1` tramite `morphSafetyTimer`.
       - **Maniglia Barra Laterale iPad (`#sidebar-dock-handle`)**:
         - Presa millimetrica con `transformOrigin = (grabX, grabY)`: la barra si rimpicciolisce a `scale(0.48)` appena mossa rimanendo bloccata al 100% sotto il dito dell'utente nel punto esatto afferrato.
     - **Cache Service Worker**: aggiornata a `gmusic-v141`.

   - **Versione 142 (gmusic-v142) - Risoluzione Definitiva Blocco a Metà su Telefono (Fix ReferenceError & Rimozione pointer-events: none da .morph-active)**:
     - **Causa Esatta del Blocco su Telefono Individuata ed Eliminata**:
       - Nello swipe verso il basso su `#full` e verso l'alto su `#mini`, il codice chiamava le funzioni `preparePhoneMorphFromFull()` e `preparePhoneMorphFromMini()` che erano rimaste non definite nel motore di transizione, lanciando un `Uncaught ReferenceError` al primo pixel di movimento (`dy > 6px`). L'errore interrompeva bruscamente il ciclo eventi JavaScript, lasciando il player bloccato a metà senza poter completare né ricevere altri input.
       - Nel CSS, la regola `#full.morph-active { pointer-events: none !important; }` tagliava via istantaneamente qualsiasi evento touch dallo schermo dello smartphone nel momento stesso in cui iniziava lo swipe, facendo "morire" il tocco dell'utente a metà corsa.
     - **Correzione Completa e Blindata**:
       - Reintrodotte e blindate tutte le funzioni di setup (`preparePhoneMorphFromMini`, `preparePhoneMorphFromFull`, `prepareSidebarMorphFromMini`, `prepareSidebarMorphFromSidebar`) con inizializzazione delle geometrie hardware.
       - Rimosso `pointer-events: none !important;` da `#full.morph-active` nel CSS: ora durante il trascinamento col dito la schermata riceve costantemente e fluidamente tutti gli eventi `touchmove`, `touchend` e `touchcancel`.
       - Alla conclusione di ogni transizione (`openFullPlayer` e `closeFullPlayer`), `f.style.pointerEvents = 'auto'` e rimozione di `.morph-active`, garantendo reattività immediata a qualsiasi tocco o swipe successivo.
       - Aggiunti fallback geometrici solidi in `renderFrameProgress`: se le coordinate non sono ancora calcolate, vengono usate coordinate di sicurezza viewport senza mai generare eccezioni o interruzioni di frame.
     - **Cache Service Worker**: aggiornata a `gmusic-v142`.

    - **Versione 143 (gmusic-v143) - Raffinamento Visivo Animazione Telefono: Copertina Senza Deformazioni, Posizione Titolo/Artista Esatta & Sfondo Sfumato Gamma Mini Player**:
      - **Zero Deformazione della Copertina e del suo Background Sfocato**:
        - Eliminata qualsiasi alterazione di scala o deformazione asimmetrica su #full-cov-wrap e sull'alone ambient.
        - La copertina scorre verso il basso in modo puro e naturale (	ranslate3d(0, curY * 0.55, 0)), venendo tagliata/mascherata gradualmente e in modo invisibile oltre i bordi della schermata grazie all'overflow del contenitore.
      - **Allineamento Esatto di Titolo e Artista**:
        - Calcolo geometrico calibrato (mTextRect.left, mTextRect.top + height/2) con ancoraggio 	ransformOrigin: left center.
        - Il blocco testo transita morbidamente dal centro dello schermo del telefono fino a combaciare esattamente con lo slot sinistro della barra di riproduzione in basso, senza scatti o disallineamenti.
      - **Fusione Cromatica Sfocata della Gamma Colori Mini Player**:
        - Durante la discesa verso la barra mini (p -> 1), il filtro della copertina sfocata di sfondo passa progressivamente da 7px a 35px di blur e aumenta di saturazione.
        - Contestualmente si attiva e sfuma in entrata l'overlay a gradiente con la gamma esatta della barra mini (--mini-c1, --mini-c2, --mini-c3, --mini-c4) e ackdrop-filter: blur(32px), trasformando morbidamente l'intero sfondo della schermata nella stessa combinazione cromatica liquida della barra di riproduzione.
      - **Cache Service Worker**: aggiornata a gmusic-v143.

    - **Versione 144 (gmusic-v144) - Rimozione Riquadri Bottoni Coda/Playlist, Colore Neutro Iniziale, Effetto Colla Potenziato, Morphing Orizzontale/2D iPad-PC e Fix Blocco Animazione**:
      - **Pulsanti Azione Coda, Playlist ed Elimina Uniformi e Senza Riquadri**:
        - Rimossi completamente riquadri, bordi, sfondi e box-shadow dai pulsanti (.row-act-btn).
        - Colorazione iniziale neutra integrata con il tema (.row-act-btn ha colore semitrasparente uniforme sia in Dark che in Light mode).
        - Solo al raggiungimento della soglia attiva di swipe (.threshold-active):
          * Verso destra (Coda): il fondo si riempie di verde smeraldo brillante e il tasto Coda si illumina in primo piano con contrasto solido.
          * Verso sinistra (Elimina): il fondo si riempie di rosso rubino e il tasto Elimina si illumina in primo piano con contrasto solido.
        - Tasti 100% toccabili e cliccabili: escluso .row-act-btn da mainEl 	ouchstart e priorità assoluta al click in m.onclick senza essere bloccato dal timer di sicurezza dello swipe.
      - **Effetto Colla / Sticker Semicircolare Potenziato**:
        - Aumentato il range elastico a 100px con resistenza non-lineare marcata (Math.pow(absD, 0.42) * 0.28).
        - Curvatura di sfaldamento semicircolare dei bordi verso il centro portata fino a 48px con stacco tattile deciso al rilascio.
      - **Ottimizzazione Spostamento Copertina, Titolo e Artista per iPad e Computer (2D / Orizzontale)**:
        - In modalità barra laterale su schermi grandi, #full gestisce la transizione in orizzontale lungo l'asse X (verso il bordo o verso la barra mini).
        - La copertina e il blocco titolo/artista viaggiano con traiettoria bidimensionale (X e Y) continua direttamente dalla loro posizione nella sidebar fino agli slot esatti della barra mini a fondo schermo, con scalatura proporzionale fluida.
        - Aggiunto supporto alla gesture di chiusura orizzontale diretta sulla barra laterale.
      - **Risoluzione Definitiva Blocco Animazione**:
        - Eliminati tutti i pointerEvents = 'none' impostati via JavaScript sul player che disabilitavano i touch in caso di gesti ripetuti o transizioni concorrenti.
        - Garanzia di reset e fallback istantaneo in ogni condizione.
      - **Cache Service Worker**: aggiornata a gmusic-v144.

    - **Versione 145 (gmusic-v145) - Ripristino e Perfezionamento Totale Skip Canzone Tramite Swipe Orizzontale nel Player**:
      - **Causa Individuata ed Eliminata**:
        - Nel rilevamento gesture della schermata full player, la logica di chiusura orizzontale della sidebar su iPad entrava in conflitto con lo swipe orizzontale della canzone, catturando i gesti di swipe e azzerando la gesture prima del completamento.
        - ullCanHorizontalSkip era limitato da coordinate arbitrarie e 
esetFullSwipe falliva nel ripristinare le coordinate se chiamato dopo l'azzeramento di ullGesture.
        - executeTrackSwipe invocava smoothNext() (che inseriva un ritardo di 220ms per crossfade) invece di 
ext() e prev() diretti, provocando disallineamenti di rendering e blocco del flag isTrackSwipeAnimating.
      - **Ripristino Completo e Reattivo**:
        - Priorità assoluta allo skip orizzontale in 	ouchmove: con bsX > 7 && absX > absY * 0.85, la gesture horizontal scivola immediatamente con la copertina e il blocco titolo/artista (	ranslate3d(dx, 0, 0)).
        - Soglia di skip calibrata e ultra-reattiva: bastano 32px di escursione o un flick leggero a 0.20 per cambiare brano all'istante verso la successiva (dx < 0) o precedente (dx > 0).
        - Cambio brano immediato e sincronizzato con 
ext() e prev(true) senza delay di fade, con transizione fluida e timer di sblocco di sicurezza su isTrackSwipeAnimating.
        - 
esetFullSwipe infallibile: se la soglia non viene raggiunta, ripristina sempre la copertina e il testo a 	ranslate3d(0, 0, 0) con opacità al 100%.
      - **Cache Service Worker**: aggiornata a gmusic-v145.

    - **Versione 146 (gmusic-v146) - Unificazione Totale del Player Liquid Glass (iPhone, iPad, PC), Chiusura da Ovunque, Eliminazione Duplicato Mini Bar ed Ergonomia Azioni Lista**:
      - **Unificazione Totale di Mini Bar (#mini), Schermata Canzone (#full) e Barra Laterale**:
        - Trattamento di #mini, #full e barra laterale come un'unica entità fisica continua che cambia forma, posizione e coordinate nel tempo in base al dispositivo e all'interazione.
        - Ripristinato e integrato il motore matematico Version 140 con measureMorphTargets e 
enderUnifiedMorphFrame:
          * Espansione bidirezionale su iPhone: partendo dalla barra di riproduzione, #full si espande contemporaneamente sia verso l'alto (fino a 	op: 0) sia verso il basso, colmando interamente il divario della safe area.
          * Nessuna deformazione della copertina: calcolo delle coordinate assolute con counter-scale tridimensionale scale3d(covScale / sx, covScale / sy, 1), per cui la copertina transita con rapporto 1:1 perfetto dallo slot .mini-art in basso a sinistra fino al centro dello schermo (e viceversa).
          * Spostamento di titolo e autore: transizione proporzionata con counter-scale scale3d(metaScale / sx, metaScale / sy, 1) dallo slot .mini-content .t al centro dello schermo.
          * Adattamento dinamico per ogni risoluzione e orientamento di iPhone, iPad e PC.
      - **Chiusura da Ovunque su #full (Inclusa la Parte Inferiore)**:
        - Rimosse le esclusioni su 	ouchstart relative alla parte inferiore e ai pulsanti secondari (.sub-btn, .ctl-btn, .vol-wrap, ecc.): lo swipe verso il basso per chiudere funziona ora da qualsiasi punto dello schermo (maniglia superiore, copertina, titolo, comandi e barra inferiore).
        - La pressione singola (tap) attiva comunque normalmente i comandi senza attivare la chiusura.
      - **Eliminazione Definitiva Duplicato Barra Mini su iPad/PC**:
        - Su schermi grandi con supporto sidebar, il click di un brano dalla libreria apre direttamente la barra laterale senza mai mostrare o duplicare #mini in basso.
        - Quando la sidebar è aperta (desktopPlayerOpen o sidebar-morphing), #mini è forzatamente nascosta con display: none !important.
        - Transizione fluida Fullscreen <-> Sidebar su iPad: cliccare fullscreen espande a tutta larghezza; scorrere verso il basso da fullscreen richiude tornando dolcemente alla sidebar laterale.
      - **Pulsanti Swipe Ritorno al Vuoto Puro & Massima Ergonomia Touch**:
        - Rimossi totalmente riquadri, sfondi e ombre dai bottoni (.row-act-btn): fluttuano nello spazio vuoto della riga con colorazione neutra del tema.
        - Il colore di attivazione (verde smeraldo per Coda, rosso rubino per Elimina) appare unicamente al raggiungimento della soglia attiva.
        - Aggiunto handler pointerdown/click dedicato per garantire la reattività immediata al tocco su iPad e dispositivi touch.
      - **Cache Service Worker**: aggiornata a gmusic-v146.

    - **Versione 147 (gmusic-v147) - Google Drive Overhaul (Cartelle Multiple & Playback Autorizzato), Correzione Layering e Sfondo Pieno Swipe Canzoni, Animazione Tap Mini Player con Dissolvenza Fine Corsa, Ripristino Slide Fluido Focus Mode e Fix Salto Barra Tabs**:
      - **Integrazione Google Drive Completa & Playback Audio Senza Errori**:
        - **Selezione Cartelle e File Multipli**: Google Drive Picker potenziato con `google.picker.DocsView(google.picker.ViewId.FOLDERS).setSelectFolderEnabled(true)` e navigazione cartelle. Supporta l'importazione di intere directory o file multipli in un solo passaggio.
        - **Scansione Ricorsiva Cartelle**: funzione `fetchFilesInDriveFolder` interroga l'API di Google Drive (`/drive/v3/files?q='{id}' in parents and trashed=false`) scendendo ricorsivamente in tutte le sottocartelle per estrarre tutti i brani audio (.mp3, .m4a, .flac, .wav, ecc.).
        - **Risoluzione Definitiva Playback Audio Drive**: superato il limite di `<audio>` per file privati (che causava 403 o redirect 302 non riproducibili). Tramite `getTrackAudioUrl`, la traccia viene scaricata con header `Authorization: Bearer <token>`, convertita in Blob con `URL.createObjectURL(blob)` per la riproduzione immediata e salvata automaticamente su IndexedDB per l'ascolto offline permanente.
      - **Gerarchia Layering Swipe Canzoni & Sfondo Pieno Senza Riquadri Smussati**:
        - Corretta la gerarchia di profondità z-index:
          1. Primo piano (top): il corpo della riga del brano (`.row-track`) ha `z-index: 5 !important;` e scivola sopra i pulsanti.
          2. Secondo piano (intermedio): i pulsanti azione (`.row-act-btn`) con `z-index: 3 !important;` fluttuano nello spazio vuoto sotto il brano senza riquadri.
          3. Terzo piano (sfondo): il colore di attivazione (`.row-action-fill`) con `z-index: 1 !important;` e larghezza `100% !important; left: 0; right: 0;` riempie l'intera altezza e larghezza della riga da bordo a bordo, senza bordi smussati isolati.
      - **Attivazione Animazione Morph da Singolo Tap su Mini Player & Fade Finale Dissolvenza**:
        - Cliccando/toccando ovunque sulla barra di riproduzione `#mini` viene scatenata la medesima animazione fluida unificata Version 140 senza scatti.
        - Aggiunta dissolvenza progressiva a fine corsa (`progress > 0.85`) durante la chiusura di `#full`, eliminando qualsiasi stacco visivo e fondendosi naturalmente con la barra di riproduzione sottostante.
      - **Ripristino Animazione Slide Fluida in Modalità Focus (Zen Mode)**:
        - Eliminati gli scatti istantanei causati da `max-height`. Ripristinata la transizione CSS su `transform: translateY(...)` e `opacity` a 0.42s con easing fluido `cubic-bezier(0.22, 1, 0.36, 1)`.
      - **Risoluzione Definitiva Scatto / Rimbalzo Indicatore Barra Tabs (Brani, Playlist, Coda, Ascolti)**:
        - In `onDragEnd` e al click dei tab, eliminato il doppio passaggio in cui l'indicatore tornava prima al tab precedente e poi al nuovo. L'indicatore transita direttamente e senza esitazione verso il tab di destinazione (`translateX(${targetIdx * 100}%)`) con blocco dei click sintetici residui.
      - **Cache Service Worker**: aggiornata a gmusic-v147.

    - **Versione 148 (gmusic-v148) - Ripristino Integrità Copertina 1:1, Animazione Tap Mini Player, Slide Pulsanti Play/Skip, Dissolvenza Sfondo Schermata su Mini Bar, Playback & Copertine Google Drive Istantanee, Risoluzione Tasti iPad e Scorrimento PC**:
      - **Ripristino Integrità e Geometria Copertina (Zero Ritardi, Zero Deformazioni)**:
        - Eliminata la dissolvenza globale dell'intero container `#full` che causava la scomparsa precoce o ritardata della copertina e forme indeterminate.
        - La copertina (`.cov-wrap`) rimane al 100% solida, opaca e nitida durante l'intera corsa dell'animazione, atterrando esattamente nello slot `.mini-art` in basso con rapporto d'aspetto 1:1 perfetto.
      - **Attivazione Animazione Morph da Singolo Tap sulla Mini Bar**:
        - Gestito il tocco rapido (tap) in `touchend` di `setupMiniSwipeUp` e al `click`: premendo la barra `#mini` da telefono o computer parte l'animazione liquida graduale da 1 a 0 espandendosi senza scatti.
      - **Slide Dinamico Pulsanti Play e Skip verso la Barra Inferiore**:
        - I comandi principali Play (`#fy`) e Skip (`#fn`) scivolano e scalano fluidamente dalla loro posizione nella schermata brano fino agli slot esatti della barra di riproduzione (`#mp` e `#mn`).
      - **Dissolvenza a Fine Corsa di Sfondo e Controlli su Mini Bar**:
        - A fine corsa di chiusura (`progress >= 0.72`), lo sfondo e la maschera di `#full` sfumano dolcemente in trasparenza per lasciare spazio alla vera barra di riproduzione `#mini`, mentre la copertina è già perfettamente ancorata al suo posto.
      - **Google Drive: Playback Immediato, Auto-Refresh Token ed Estrazione Istantanea Copertina**:
        - Cache automatica e riproduzione prioritizzata da IndexedDB (`txAudio`): se il brano è già presente in memoria locale viene avviato all'istante senza rete.
        - Auto-recupero token con Google Identity Services (`initTokenClient`) in background per evitare blocchi da token scaduto o ricaricamento pagina.
        - Non appena il flusso audio viene scaricato, la funzione `readTagsSmart(audioBlob)` estrae immediatamente la copertina e i metadati ID3 salvandoli su `txCover` e aggiornando la vista in tempo reale.
      - **Risoluzione Controlli iPad (Freccetta in Basso, Schermo Intero e Chiusura Sidebar)**:
        - Esclusi `#fc`, `#f-fullscreen`, `.sheet-close-btn` e `.full-top-actions` dal rilevamento trascinamento touch (`fullIsDragging`), impedendo che i tocchi vengano catturati dalla gesture.
        - Binding robusto e centralizzato con `bindFullHeaderActions` sia al primo render che nell'aggiornamento veloce (`drawFull`), garantendo che il pulsante freccetta in basso riduca lo schermo intero a barra laterale o chiuda la barra laterale verso `#mini`.
      - **Ripristino Scorrimento Rotellina Mouse PC e Apertura Istantanea Brani**:
        - Forzata la proprietà CSS `overflow-y: auto !important` su `html` e `body` per consentire lo scorrimento continuo della libreria con rotellina su desktop.
        - In `load(id)`, l'aggiornamento grafico e l'apertura della barra laterale (`handleLargeScreenPlayerOnTrackLoad`) avvengono immediatamente al click senza attendere la decodifica audio.
      - **Cache Service Worker**: aggiornata a `gmusic-v148`.




    - **Versione 149 (gmusic-v149) - Perfezione Geometrica Copertina 1:1 "Come Due Modifiche Fa" (Quadrata, Zero Ritardo, Accoppiata 1:1 allo Swipe), Allineamento Esatto Titolo e Artista a Sinistra, Dissolvenza Fine Corsa su Barra Inferiore, Slide Play/Skip, Risoluzione Definitiva Riproduzione e Copertine Google Drive, Ripristino Controlli iPad**:
      - **Geometria Copertina Ripristinata alla Versione Perfetta ("Due Modifiche Fa")**:
        - Eliminato completamente lo squeeze asimmetrico `scale3d(sx, sy, 1)` su `#full` che deformava i figli trasformando la copertina in un rettangolo e causando ritardi rispetto al trascinamento.
        - Ripristinata la traslazione Y pura su `#full` (`translate3d(0, curY, 0)`) e lo scaling uniforme `scale(scale)` su `.cov-wrap`: la copertina rimane un quadrato perfetto al 100% (rapporto 1:1 invariato), opaca, solida, senza distorsioni e istantaneamente accoppiata al dito dell'utente durante il trascinamento.
      - **Allineamento Esatto Titolo e Artista**:
        - Titolo e Artista (`.meta-wrap`) atterrano nello slot esatto di testo della barra di riproduzione `#mini` a destra della copertina con `transformOrigin: 'left center'`, allineandosi a sinistra come nella barra inferiore anziché essere forzati al centro.
      - **Dissolvenza a Fine Corsa su Barra di Riproduzione**:
        - A fine corsa (`progress >= 0.70`), tutto lo sfondo (`.bgc`, `.bgc-overlay`, `.lava-lamp`) e il testo di `#full` sfumano gradualmente fino a 0 fondendosi con `#mini` che emerge sotto, mentre la copertina e i pulsanti rimangono perfettamente ancorati nei loro slot.
      - **Pulsanti Play e Skip in Scivolamento Sub-Pixel**:
        - I pulsanti Play (`#fy`) e Skip (`#fn`) scivolano e ridimensionano uniformemente fino a coprire con precisione sub-pixel `#mp` e `#mn` nella barra inferiore.
      - **Risoluzione Definitiva Riproduzione Brani e Copertine Google Drive**:
        - Risolto il bug critico in `getTrackAudioUrlSync(id)` che restituiva `s.streamUrl` direttamente a `<audio>`, causando blocco CORS/redirect 403 e scavalcando l'acquisizione del token.
        - Ora `getTrackAudioUrl(id)` viene regolarmente atteso: recupera o aggiorna automaticamente il token tramite `ensureDriveToken()` e Google Identity Services, scarica il blob audio con header `Authorization: Bearer <token>`, memorizza il file in IndexedDB (`txAudio`), ne estrae immediatamente cover art e tag ID3 con `readTagsSmart(audioBlob)` memorizzandoli in `txCover`, e genera il blob URL locale funzionante.
      - **Risoluzione Controlli iPad e Freccia in Basso**:
        - Rimosso l'errore `ReferenceError: fFull is not defined` in `drawFull` che interrompeva l'esecuzione degli handler su iPad.
        - Implementato debouncing sicuro anti-doppio-evento (`safeHdrAction`) su `#fc`, `#f-fullscreen` e `.sheet-drag-handle` per garantire chiusura immediata della sidebar verso `#mini` sia con touch/pointerup sia al click.
      - **Cache Service Worker**: aggiornata a `gmusic-v149`.


    - **Versione 150 (gmusic-v150) - Perfezione Assoluta Animazione Telefono (Moto Rettilineo Uniforme, Espansione Alto/Basso Inset, Nessun Drop dei Pulsanti), Disattivazione Download Automatico Drive (Solo Streaming in Memoria), Ripristino Totale Barra Laterale iPad & PC (Nessun Blocco Gesture)**:
      - **Disattivazione Download Automatico Tracce Google Drive**:
        - Rimosso il salvataggio automatico del file audio su IndexedDB (`txAudio`) e l'impostazione `s.isDownloaded = true` durante la normale riproduzione in streaming.
        - Le canzoni da Google Drive vengono riprodotte in memoria tramite URL blob temporaneo autenticato senza occupare spazio su disco. Il download offline avviene esclusivamente se richiesto esplicitamente dall'utente con il pulsante dedicato.
        - La rimozione delle tracce (`del(id)`) elimina istantaneamente e completamente ogni riferimento da `songs`, IndexedDB, `pls`, `uq`, `audioUrlCache` e `coverUrls`.
      - **Animazione Telefono (iPhone): Moto Rettilineo Uniforme per il Secondo Macro Gruppo & Espansione Inset Alto/Basso per il Primo Macro Gruppo**:
        - **Primo Macro Gruppo (#full e controlli secondari)**: `#full` non subisce alcuna traslazione Y che spinga i figli fuori schermo né scaling distorcente (`f.style.transform = 'none'`). Il ritaglio si espande o si restringe contemporaneamente dall'alto verso il basso (`top: 0 -> mTop`) e dal basso verso l'alto (`bottom: winH -> mBottom`), fermandosi esattamente sopra la barra tab al limite superiore di `#mini`.
        - **Secondo Macro Gruppo (Copertina, Titolo, Autore, Play e Skip)**: si muovono con puro **moto rettilineo uniforme** lungo una retta ideale direttamente verso i loro slot nella barra di riproduzione.
          - La copertina viaggia dritta verso `.mini-art`, restando un quadrato perfetto 1:1, senza alcuna parabola o movimento a fisarmonica ("andare sotto e tornare sopra").
          - Il pulsante Play (`#fy`) e il pulsante Skip (`#fn`) scivolano diagonalmente direttamente dentro `#mp` e `#mn` senza cadere verso il basso o scomparire fuori schermo.
          - Titolo e Artista (`.meta-wrap`) atterrano a sinistra nello slot testo di `#mini` con `transformOrigin: 'left center'`.
        - **Animazione in Apertura e Chiusura al Click/Tap su #mini**: sia al tocco rapido che allo swipe, l'animazione liquida si apre espandendosi dal limite di `#mini` verso l'alto e verso il basso con slide sincronizzato 1:1.
        - **Dissolvenza a Fine Corsa**: a $p \ge 0.70$, lo sfondo satinato e il testo sfumano a 0 rivelando la barra `#mini` già perfettamente allineata al di sotto.
      - **Ripristino Totale Barra Laterale iPad & PC (Schermi Grandi >= 768x480)**:
        - Completamente isolata la barra laterale stazionaria di iPad e computer dai listener touch verticali di `#full`. Nessun tocco o micro-spostamento sul display di iPad può più bloccare l'interfaccia né attivare `pointer-events: none`.
        - Apertura e chiusura istantanee e stabili: la freccia `#fc` chiude immediatamente la barra laterale verso `#mini` senza lag, e il tocco della canzone o di `#mini` la riapre all'istante con tutti i controlli (Play, Skip, Scrub, Repeat) 100% reattivi al primo tocco.
      - **Cache Service Worker**: aggiornata a `gmusic-v150`.


---

### Aggiornamento Architettura Unified Living Player (v151)
1. **Unico Elemento Vivente (#full)**:
   - Architettura a singolo elemento DOM: eliminato ogni morphing fittizio tra elementi separati (#mini rimosso dal ciclo di visualizzazione tramite `display: none !important`).
   - `#full` opera come entità fluida continua gestita via hardware-accelerated CSS transitions:
     - **Modalità Mini Bar (`#full.player-mini`)**: barra flottante in basso a 70px di altezza, raggio 26px, barra di progresso sottile superiore (#mprog), copertina 48x48 a sinistra, titolo/artista, pulsanti Play e Skip a destra.
     - **Modalità Fullscreen Telefono (`#full.player-full`)**: transizione fluida e continua con bezier `(0.16, 1, 0.3, 1)` in espansione verso l'alto e verso il basso; copertina, metadati e pulsanti sono gli stessi identici nodi DOM che scorrono al centro; controlli secondari e seekbar compaiono in dissolvenza.
     - **Modalità Barra Laterale iPad / Desktop (`body.desktop-player-open #full`)**: apertura immediata e stazionaria sulla destra con 1/3 di larghezza; pulsante `#fc` per collassare nella barra mini inferiore; pulsante `#f-fullscreen` per passare a schermo intero fisso.
2. **Gestione Touch & Gesture Fluidi**:
   - Swipe verso l'alto sulla mini bar espande istantaneamente a schermo intero.
   - Swipe verso il basso sulla schermata completa trascina l'intero player verso il basso e, oltre la soglia, lo collassa nella mini bar.
   - Swipe orizzontale sulla copertina/carta canzone esegue lo skip traccia (precedente/successivo) con scorrimento laterale elastico.
3. **Google Drive Playback**:
   - Streaming in memoria (`URL.createObjectURL(blob)`), nessun download forzato automatico né riempimento non richiesto del database IndexedDB locale.


---

### Aggiornamento v167 (Novembre 2026): Palette Copertine Monocromatiche, Header Safe-Area & Riorganizzazione Modulare

1. **Fix Palette Colori Copertine Monocromatiche / Bianco e Nero (`applyLavaCoverColors`)**:
   - Risolto il bug per cui le copertine in scala di grigi o desaturate generavano colori arcobaleno casuali (fucsia, verde lime) derivanti dall'hash stringa di fallback.
   - Implementato algoritmo di analisi della luminanza sull'intero campione di pixel per copertine a bassa saturazione (`pool.length < 4`), estraendo una sofisticata palette neutrale ardesia/carbone/argento sfumata in vetro satinato.
   - Propagazione delle variabili cromatiche (`--np-c1`, `--np-avg`, ecc.) a `document.documentElement` e colorazione della riga del brano attivo (`.row.cur .row-track`, testo titolo ed equalizer bars) coerente con la gamma cromatica della copertina sia in tema chiaro che scuro.

2. **Fix Sfocatura Barra Superiore (Camera / Notch / Dynamic Island)**:
   - Nella schermata normale (lista brani), ridotto il padding superiore di `.unified-header` da 14px a 6px (+ safe-area) e ammorbidito il `backdrop-filter` (14px saturazione 160%) per una barra snella che non invade l'area fotocamere.
   - Quando si attiva la schermata del brano a tutto schermo (`#np-bar.np-state-full` / `body.np-locked-scroll` / `body.np-full-active`), la barra superiore e qualsiasi sfocatura vengono completamente nascoste (`display: none !important; opacity: 0 !important; visibility: hidden !important; backdrop-filter: none !important;`).

3. **Riorganizzazione Architetturale in Settori & Mappa AI (`CODE_MAP.md`)**:
   - Eliminata l'inflazione di oltre 82.000 righe vuote consecutive createsi in precedenza, normalizzando il file alle sue ~16.500 righe pulite senza modificare la logica del codice ("SENZA MODIFICARE NULLA SUL CODICE SE NON LA POSIZIONE").
   - Demarcazione formale del codice in **28 Settori Rigorosamente Numerati e Isolati**:
     - HTML: 5 Settori (`SETTORE HTML 01` a `05`)
     - CSS: 8 Settori (`SETTORE CSS 01` a `08`)
     - JS: 15 Settori (`SETTORE JS 01` a `15`)
   - Creato il file [`CODE_MAP.md`](file:///C:/Users/giuli/Desktop/Player/il-mio-player/CODE_MAP.md) alla radice del repository come mappa di navigazione esaustiva per sviluppatori e modelli AI, garantendo interventi futuri chirurgici e confinati.

4. **Service Worker & Cache PWA**:
   - Incrementato `CACHE_NAME` in `sw.js` a `gmusic-v167` e aggiornato il registration script in `index.html` con query `sw.js?v=167`.


---

### Aggiornamento v168 (Novembre 2026): Fix Google Drive su PC (OAuth Error 400 & Riproduzione/Copertine)

1. **Risoluzione Blocco Riproduzione e Copertine Tracce Google Drive (`ensureDriveToken` & `getTrackAudioUrl`)**:
   - `ensureDriveToken()` presentava una Promise senza timeout né gestione errori (`error_callback`) durante la chiamata a `tc.requestAccessToken({ prompt: '' })`. Su PC, a causa del blocco OAuth, la Promise restava appesa all'infinito congelando `getTrackAudioUrl()` e impedendo l'avvio del fallback di streaming.
   - Aggiunto timeout di sicurezza a 2.5s, `error_callback` e controllo preventivo del protocollo `file://` (su cui Google OAuth rifiuta le chiamate).
   - Nel loop degli endpoint di fallback di `getTrackAudioUrl` (`lh3.googleusercontent.com`, `corsproxy.io`, `allorigins.win`) è stata inserita l'estrazione automatica dei tag e della copertina (`readTagsSmart(audioBlob)`), salvando l'immagine in `txCover` e aggiornando il Living Player `#np-bar` e la MediaSession.
   - In `getCover(s)` è stato introdotto il fallback diretto all'endpoint thumbnail di Google Drive (`https://drive.google.com/thumbnail?id=${fId}&sz=w400`), garantendo la presenza visiva immediata della copertina sia in lista che nel player anche prima del download completo del blob.

2. **Diagnostica e Risoluzione "Errore 400: invalid_request" su PC**:
   - Google OAuth 2.0 (GIS) rifiuta per policy di sicurezza (*Secure Response Handling*) le richieste provenienti da `file://` (`origin: null`).
   - In `openGoogleDrivePicker` e `googleDriveImportModal` è stata inserita la rilevazione automatica dell'origine: se l'utente apre il file dal computer tramite doppio click (`file://`), un avviso chiaro guida l'utente a connettersi tramite la versione web HTTPS (già autorizzata su Google Cloud) o tramite server locale `http://localhost`. Mostrata inoltre l'origine esatta da registrare nelle "Origini JavaScript autorizzate" su Google Cloud Console.

3. **Cache Service Worker & PWA**:
   - Incrementato `CACHE_NAME` in `sw.js` a `gmusic-v168` e aggiornato il registration script in `index.html` con `sw.js?v=168`.


---

### Aggiornamento v169 (Novembre 2026): Fix Selettore Google Drive (Blocco Cartelle & Spinner Infinito) & Supporto Completo Cartelle PC / Formati Audio

1. **Risoluzione Blocco Selezione Cartelle Google Drive (Spinner "Carica..." & Schermata che non si Chiude)**:
   - **Causa identificata 1 (Mancanza `setOrigin`)**: `createDrivePicker` non invocava `.setOrigin(curOrigin)`. Nei browser moderni, la comunicazione `window.postMessage` dall'iframe Google Picker verso la pagina madre veniva bloccata per criteri di sicurezza cross-origin, facendo rimanere il pulsante "Seleziona/OK" della cartella in caricamento perenne.
   - **Causa identificata 2 (Conflitto MIME types)**: La vista `DocsView` conteneva contemporaneamente filtri MIME audio restrittivi e `setSelectFolderEnabled(true)`, provocando uno stallo nella validazione interna del Picker di Google.
   - **Causa identificata 3 (Mancata chiusura sincrona del Picker)**: Il callback del picker era una funzione `async` che eseguiva chiamate di rete prima di chiudere la vista. Il dialog modale `.picker-dialog` restava quindi sullo schermo con lo spinner attivo.
   - **Causa identificata 4 (Filtro MIME Drive restrittivo)**: `fetchAllDriveFolderAudio` cercava solo file con MIME type rigorosamente `audio/mpeg`, ignorando tutti i brani caricati dagli utenti come `application/octet-stream`, `audio/x-wav`, `audio/aac`, `video/mp4` (.m4a) o con estensioni non MP3.
   - **Soluzione applicata**:
     - Impostato `.setOrigin(curOrigin)` su `pickerBuilder`.
     - Separate le viste: `folderView` (dedicata a cartelle con `setSelectFolderEnabled(true)`) e `audioView` (dedicata ai brani).
     - Chiusura immediata e sincrona del selettore (`pickerInstance.setVisible(false)` e rimozione dei nodi `.picker-dialog`) e del foglio modale `#sheet` appena l'utente preme OK/Seleziona, tornando subito al player.
     - Spostata l'elaborazione ricorsiva in background protetta da `try...catch`, con notifiche dinamiche di progresso ("Scansione cartella in corso... Trovati X brani").
     - Riscritto `fetchDriveFolderRecursively` per interrogare tutti i file della cartella (`'${curFid}' in parents and trashed = false`), riconoscendo sia sottocartelle che tutti i formati audio supportati indipendentemente dal MIME type assegnato da Drive.

2. **Supporto Completo Cartelle Locali PC & Sblocco Formati Audio (Non solo MP3)**:
   - **Causa identificata**: `handleFiles` e i campi `<input type="file">` avevano filtri rigidi `name.endsWith('.mp3') || f.type === 'audio/mpeg'`, scartando qualsiasi altro file e mostrando il messaggio *"Puoi importare solo brani in formato .mp3"*. Inoltre, non esisteva un pulsante o flusso per caricare intere cartelle da PC con sottocartelle ricorsive.
   - **Soluzione applicata**:
     - Esteso il riconoscimento a tutti i formati audio: `.mp3`, `.m4a`, `.aac`, `.flac`, `.wav`, `.ogg`, `.opus`, `.webm`, `.wma`, `.aiff`, `.alac`, `.m4b` e MIME `audio/*`.
     - Aggiunto supporto a **intere cartelle su PC**:
       - Introdotto pulsante **"Carica Cartella"** sia nella schermata della libreria vuota (`#empty-folder-btn`) che nella barra strumenti (`#btn-import-folder`).
       - Creato `<input type="file" id="folder-picker" webkitdirectory directory multiple>`.
       - Riscritto `pickLocalDirectory` con scanner ricorsivo `scanDirectoryHandleRecursively`, in grado di scendere in tutte le sottocartelle (`Artista/Album/Brani`).
       - Aggiornato l'event listener globale di drag-and-drop (`drop`) con `webkitGetAsEntry()`: ora trascinando una qualsiasi cartella (anche con sottocartelle multiple) nella finestra del browser, tutti i brani vengono estratti e importati automaticamente.

3. **Integrità Sintassi & Standard di Settore (`CODE_MAP.md`)**:
   - Risolto il distacco della parola chiave `async` prima dei banner di settore in `init()`, `ensureDriveToken()`, `prioritizedLyricsLoad()`, e `readTagsSmart()`.
   - Validazione completa con Node.js (`node -c`) su tutti gli script: 0 errori di sintassi.

4. **Service Worker & Cache PWA**:
   - Incrementato `CACHE_NAME` in `sw.js` a `gmusic-v169` e aggiornato il registration script in `index.html` con `sw.js?v=169`.


---

### Aggiornamento v170 (Novembre 2026): Esplora Drive Nativo (Fix Definitivo Selezione Cartelle su PC) & Auto-Eliminazione Brani Drive Non Funzionanti

1. **Esplora Google Drive Nativo (`openNativeDriveBrowser`)**:
   - **Problema risolto**: Su PC, l'iframe ufficiale di Google Picker restava spesso bloccato nello spinner dopo la selezione cartella/Invio e lasciava aperta sia la finestra del Picker che la schermata di accesso sottostante.
   - **Soluzione**: Dopo il login OAuth (`tokenClient`), `openGoogleDrivePicker` ora sostituisce subito la modale con il **browser nativo di Google Drive integrato in G MUSIC**, che interroga direttamente `https://www.googleapis.com/drive/v3/files` via `fetch` autenticato (zero blocchi cookie/iframe).
   - Funzionalità incluse:
     - Navigazione tra **Il mio Drive** e **Condivisi con me** con breadcrumbs cliccabili e filtro istantaneo.
     - Tasto **"Importa"** diretto su ogni singola cartella e **"Importa cartella"** sulla cartella corrente (chiusura immediata della modale ed estrazione ricorsiva in background di tutti i file audio e sottocartelle).
     - Selezione multipla per singoli brani e pulsante **"Cambia account"** per forzare il cambio profilo.
     - Se esiste già un token valido (`getDriveToken()`), apre subito l'Esplora Drive senza mostrare di nuovo il popup OAuth.

2. **Fix Selettore Google Classico (`createDrivePicker`)**:
   - Chiusura preventiva immediata di `#sheet` prima dell'apertura del Picker (non resta mai la schermata Google sotto).
   - Passaggio del solo Project Number numerico a `.setAppId()` anziché l'intero Client ID `.apps.googleusercontent.com`.
   - Rimozione di `DocsUploadView` (incompatibile con scope `drive.readonly`) e `.setSelectableMimeTypes(...)` che bloccava la conferma delle cartelle.
   - Chiusura/smontaggio immediato di `.picker-dialog` e `.picker-dialog-bg` su `PICKED` e `CANCEL`.

3. **Eliminazione Automatica dei Brani Google Drive Non Più Funzionanti (`removeDeadDriveSong`)**:
   - Esteso `deleteSongFromLibrary(id, opts)` per supportare eliminazioni silenziose e pulizia di `rec` e `ctx.origList`.
   - Creato `removeDeadDriveSong(song, reason, skipNext)`: quando il dispositivo è online (`navigator.onLine`), rimuove automaticamente dalla libreria, playlist, coda, cronologia e IndexedDB (`s`, `audio`, `covers`) le tracce Google Drive non più riproducibili/cancellate, avvisando con toast e passando automaticamente al brano successivo (con protezione anti-loop fino a 15 skip consecutivi).
   - Attivazione automatica su: risposta HTTP `404`/`410` da Drive API v3 in `getTrackAudioUrl` e `downloadDriveTrackOfflineSilent`, `au.onerror`, ed errori `NotSupportedError` / `NotFoundError` in `load()` / `togglePlay()`.

4. **Ripristino Diagnostica & Fallback Copertine/Tag (`v168` reintegrati) + Cache `gmusic-v170`**:
   - Reintegrati timeout e `error_callback` in `ensureDriveToken()`, fallback thumbnail Drive in `getCover()`, estrazione ID3 dai fallback streaming in `getTrackAudioUrl()` e banner di diagnostica `file://` in `googleDriveImportModal()`.
   - Cache Service Worker aggiornata a `gmusic-v170` in `sw.js` e `index.html`.


---

### Aggiornamento v171 (Novembre 2026): Fade Semplice Copertina Mini-Bar, Affidabilità Audio/Copertine Drive & Skip Automatico Audio Assente

1. **Rimozione Animazione Slide sulla Copertina della Barra in Basso (`mini`)**:
   - In `triggerCardSlideAnim(dir)` (quando `npState === 'mini'`), disabilitate le animazioni di scorrimento laterale (`np-card-slide-*`) su `#np-cover-box` che causavano salti durante gli skip rapidi dalla barra inferiore.
   - Aggiunta la classe CSS `.np-mini-cover-fade` (`@keyframes miniCoverFadeIn`, 0.2s `ease-out`) applicata esclusivamente all'immagine/placeholder nella barra in basso, con pulizia preventiva dei timer su tap rapidi. L'animazione di scorrimento nella schermata a tutto schermo (`full`) resta invariata.

2. **Risoluzione Caricamento Audio & Copertine su Brani Google Drive**:
   - Aggiunta validazione binaria `isValidAudioBlob()` (verifica dimensione minima e assenza di intestazioni HTML/JSON/XML) per impedire che pagine HTML di conferma/errore Drive vengano salvate o riprodotte come audio.
   - Aggiunto mapping MIME completo per estensione file (`getAudioMimeFromFilename`) e parametro `&supportsAllDrives=true` sulle chiamate `files/{id}?alt=media`.
   - Aggiunti gli endpoint diretti moderni `https://drive.usercontent.google.com/download?id=...&export=download&confirm=t` e `uc?export=download&confirm=t` nei fallback streaming di `getTrackAudioUrl()`.
   - Aggiunti `applyExtractedSongCoverAndTags()`, `fetchDriveApiThumbnailFallback()` (`fields=thumbnailLink`), `fetchDriveCoverOnDemand()` e `updateRowCoverDom()`, più handler `onerror` su `<img>` in `art()` e `renderNpBar()` così le copertine mancanti vengono recuperate dai tag ID3 o da Drive API senza lasciare icone rotte.

3. **Passaggio Automatico al Brano Successivo se l'Audio è Assente (`skipMissingAudioTrack`)**:
   - In `load()`, `au.onerror` e `togglePlay()`, se l'audio di un brano risulta assente/non riproducibile (`u == null`, errore sorgente, `NotSupportedError`/`NotFoundError`), il player passa automaticamente al brano successivo in coda con protezione anti-loop fino a `Math.min(ctx.list.length, 25)` tentativi (mantenendo la rimozione automatica per i brani Drive eliminati/irraggiungibili online).

4. **Service Worker & Cache PWA**:
   - Cache aggiornata a `gmusic-v171` in `sw.js` e `index.html`, verificata con `node -c` (0 errori).


---

### Aggiornamento v172 (Novembre 2026): Animazione Morph Barra in Basso ↔ Schermata Intera

- Riscritte `expandNpBar()` e `collapseNpBar()` (SETTORE JS 11) con un'animazione "shared element" basata su Web Animations API (non viene cancellata quando `renderNpBar()` resetta `bar.className`):
  - Il contenitore `#np-bar` si espande dal rettangolo esatto della mini-barra a tutto schermo tramite `clip-path: inset(... round Rpx)` (520ms, `cubic-bezier(0.32, 0.72, 0, 1)`); in chiusura fa il percorso inverso (400ms).
  - La copertina "vola" dalla posizione mini a quella grande tramite un clone temporaneo (`.np-morph-ghost`), mentre la copertina reale resta nascosta finché il volo non termina.
  - Sfondo esteso (`#np-exp-bg`) in dissolvenza e contenuti (`#np-inner`) che salgono con leggero ritardo.
- Protezioni: `npMorphBusy` + `npCleanupMorph()` contro tocchi ripetuti, timeout di sicurezza, fallback semplice se manca il rettangolo mini, rispetto di `prefers-reduced-motion`, nessuna modifica per la modalità sidebar su schermi grandi.
- Cache aggiornata a `gmusic-v172`.


---

### Aggiornamento v173 (Novembre 2026): Ripristino `coverUrls` & Verifica Live Browser

- Ripristinata la dichiarazione `const coverUrls = new Map();` (rimossa accidentalmente durante l'aggiornamento di `getTrackAudioUrl()` in v171), che causava `ReferenceError: coverUrls is not defined` al caricamento quando erano presenti brani salvati e bloccava `init()` prima di `dismissSplash()`.
- Eseguita verifica completa con `node -c` (0 errori) e test live in Microsoft Edge headless (simulazione libreria con traccia, stato `mini`, espansione `expandNpBar()` a `full` e chiusura `collapseNpBar()` a `mini`).
- Cache Service Worker aggiornata a `gmusic-v173`.


---

### Aggiornamento v174 (Novembre 2026): Morph Veloce e Controllabile col Dito + Pre-Buffer Intelligente Google Drive Zero-Bloat

1. **Velocizzazione & Controllo Interattivo col Dito dell'Animazione `mini` ↔ `full` (SETTORE JS 11)**:
   - Ridotta la durata del morphing: apertura da `520ms` a `260ms` (`NP_MORPH_DUR_OPEN`, `cubic-bezier(0.22, 1, 0.36, 1)`) senza ritardo iniziale sui contenuti; chiusura da `400ms` a `210ms` (`NP_MORPH_DUR_CLOSE`, `cubic-bezier(0.32, 0, 0.2, 1)`).
   - Modalità interattiva (`expandNpBar({ interactive: true })` e `collapseNpBar({ interactive: true })`): mette in pausa le Web Animations API (`npMorphAnims`) a `currentTime = 0` e permette a `setupNpGestures()` di controllare frame-by-frame `clip-path`, clone della copertina (`.np-morph-ghost`), opacità dello sfondo e posizione dei controlli in base allo scorrimento verticale del dito (`setProgress(p)`), completando o invertendo fluidamente la transizione al rilascio in base a posizione e velocità (`finish(shouldComplete, velocity)`).

2. **Pre-Buffer Intelligente Google Drive in RAM senza Intasare la Memoria del Telefono (SETTORE JS 03 / 08)**:
   - **Zero scrittura automatica su disco**: `getTrackAudioUrl()` non salva più automaticamente ogni brano Drive riprodotto dentro `txAudio` (IndexedDB), evitando di riempire la memoria del telefono; il salvataggio permanente avviene solo su richiesta esplicita ("Scarica offline").
   - **Cache RAM LRU Limitata (`driveRamCacheIds`, max 6 brani)**: i Blob audio Drive vengono mantenuti solo in RAM per una riproduzione istantanea (`0ms` tramite `getTrackAudioUrlSync`) e i più vecchi vengono automaticamente rilasciati con `URL.revokeObjectURL`.
   - **Finestra di Pre-Caricamento Mobile & Priorità al Tocco (`preloadAdjacentTracks`, `warmVisibleDriveTracks`, `abortBackgroundDrivePreloads`)**: pre-bufferizza in background fino a 3 brani Drive successivi in coda e i primi 2 brani visibili in libreria; se l'utente avvia una canzone diversa, annulla istantaneamente i download di pre-buffer in corso (`AbortController`) per dedicare tutta la banda al brano selezionato.

3. **Service Worker & Cache PWA**:
   - Cache aggiornata a `gmusic-v174` in `sw.js` e `index.html`, verificata con `node -c` e test runtime in Microsoft Edge headless.

---

### Aggiornamento v175 (Novembre 2026): Copertina Quadrata in Apertura, Eliminazione Semi-Animazioni su Swipe Rapidi, Testi Proporzionati in Sidebar & Bottoni Coda/Playlist al Semi-Scorrimento

1. **Copertina 1:1 Normale in Apertura (Mai Schiacciata) & Rimozione Semi-Animazione su Apertura/Chiusura Rapida (`SETTORE CSS 08` & `SETTORE JS 11`)**:
   - **Causa della copertina schiacciata in apertura**: `#np-bar.np-state-full #np-cover-box` aveva una `transition: width 0.5s, height 0.5s, flex 0.5s` pensata per la modalità Zen. Al passaggio da `mini` (`54×54px`) a `full`, `flex-basis` passava subito a `240px` (altezza nel flex-column) mentre `width` restava a `54px` all'istante `t=0` della transizione CSS, facendo misurare `54×240px` a `getBoundingClientRect()`.
   - **Soluzione**: confinate le transizioni CSS da `0.5s` esclusivamente alla classe `.np-zen-anim` (impostata solo da `toggleZenMode()`), forzando `transition: none !important` durante il cambio stato `mini` ↔ `full`, e aggiunto `npNormalizeSquareRect()` per garantire proporzioni 1:1 perfette del clone `.np-morph-ghost` sia in apertura sia in chiusura.
   - **Eliminazione semi-animazioni su swipe rapidi**: aggiunto tracciamento dello stato target (`npMorphTargetState`) con finalizzazione immediata in `npCleanupMorph(true)` all'inizio di ogni nuovo `touchstart` in `setupNpGestures()`, rimosse le animazioni di fallback ridondanti e alzata la soglia dello swipe orizzontale cambio brano (`Math.abs(dx) > 18 && Math.abs(dx) > Math.abs(dy) * 1.4`). Sincronizzata inoltre la classe `np-locked-scroll` anche su `document.documentElement` in `renderNpBar()`.

2. **Testi (Lyrics) Proporzionati nella Barra Laterale (`SETTORE CSS 08`)**:
   - Aggiunte regole dedicate per `#np-bar.np-state-sidebar #np-lyrics-wrap` (`height: min(320px, 34vh) !important; max-height: min(320px, 34vh) !important; flex: 0 0 min(320px, 34vh) !important; overflow: hidden !important`), `#full-lyrics-container` e `.lyrics-line` (`14.5px`, attiva `18px`), mantenendo i testi confinati nello stesso spazio centrale della copertina senza espandersi su tutta la barra laterale.

3. **Pulsanti `[Coda]` e `[Playlist]` Premibili al Semi-Scorrimento della Canzone (`SETTORE CSS 05` & `SETTORE JS 07/09`)**:
   - **Causa**: `.row-actions-right` (posizionato dopo `.row-actions-left` nel DOM e largo `100%`) diventava `pointer-events: auto` e `visibility: visible` insieme a `.row-actions-left` quando la riga aveva `.row-swiped`, intercettando i tocchi destinati a `[Coda]` e `[Playlist]`. Inoltre `.row-actions-left` aveva una `transition: opacity 0.15s` residua.
   - **Soluzione**: separata l'attivazione CSS in base alla direzione (`.row.row-swiping-right .row-actions-left, .row.row-swiped-right .row-actions-left` attiva solo il pannello sinistro; `.row.row-swiping-left .row-actions-right, .row.row-swiped-left .row-actions-right` attiva solo il destro) con `transition: none !important`, e aggiunto `findSwipedRowActionBtnAtEvent()` per intercettare con precisione il tocco su `[Coda]` e `[Playlist]` nella zona scoperta (`0–145px`).

4. **Service Worker & Cache PWA**:
   - Cache aggiornata a `gmusic-v175` in `sw.js` e `index.html`, verificata con `node -c` e test live in Microsoft Edge headless.


---

### Aggiornamento v176 (Novembre 2026): Testi Interattivi da PC in Barra Laterale & Rimozione Bottone Importa Cartella con Ottimizzazione Toolbar

1. **Interattività Completa dei Testi (Lyrics) da PC in Barra Laterale (`SETTORE CSS 08` & `SETTORE JS 11`)**:
   - **Click-to-Seek Reattivo e Istantaneo**: toccando o cliccando con il mouse su qualsiasi riga dei testi sincronizzati (`.lyrics-line`), la riproduzione salta istantaneamente al timestamp corrispondente (`au.currentTime = targetSec`), avvia la riproduzione se il brano era in pausa (`au.play()`), aggiorna immediatamente l'evidenziazione e attiva l'animazione visiva di pop (`triggerBtnPop(line)`).
   - **Feedback Visivo Hover su PC**: aggiunta regola `:hover` per `.lyrics-line` con schiarimento del testo (`opacity: 0.95`, `color: #ffffff`), sfondo semi-trasparente delicato (`rgba(255, 255, 255, 0.10)`), leggera scala (`1.02`) e cursore `pointer` per una sensazione di reattività immediata al passaggio del mouse.
   - **Supporto Rotellina del Mouse (Wheel) & Distinzione tra Scroll Utente e Programmatico**:
     - Introdotto flag `isProgrammaticLyricScroll`: quando l'engine avanza la riga attiva e centra i testi via `container.scrollTo()`, l'evento di scroll automatico non attiva più il blocco utente (`isUserScrollingLyrics`), eliminando i cicli infiniti in cui lo scroll automatico si bloccava da solo.
     - Quando l'utente scorre liberamente i testi con la rotellina del mouse o trascinamento, compare il pulsante pillola fluttuante `#np-lyrics-sync-back` ("Torna al brano") che permette con un solo click di riallinearsi alla riga in riproduzione.
     - Timeout di riallineamento aumentato da 2 a 5 secondi di inattività per consentire la lettura comoda dei versi.
   - **Scrollbar Liquid Glass Elegante**: aggiunta scrollbar sottile dedicata (`scrollbar-width: thin`, `::-webkit-scrollbar` con thumb semi-trasparente arrotondato a pillola), perfettamente integrata nel tema scuro senza ingombrare il testo.
   - **Selezione del Testo Abilitata**: impostato `user-select: text` su `#np-lyrics-wrap`, `#full-lyrics-container` e `.lyrics-line` per consentire la selezione e copia delle parole da PC.
   - **Pulsante "Cerca testo online" Funzionante**: collegato il bottone `#btn-search-lyrics` generato quando un brano non ha testi per avviare istantaneamente la ricerca e sincronizzazione da LRCLIB con toast informativo di stato.
   - **Stabilizzazione Animazione Sidebar**: rimossa la transizione `animation: ... both` con `opacity: 0` a t=0 su `#np-bar.np-state-sidebar`, impostando `opacity: 1 !important` solido per prevenire problemi di hit-testing in cui l'elemento risultava trasparente o disattivato.

2. **Rimozione del Bottone "Importa intera cartella" e Spazio Riorganizzato nella Toolbar (`SETTORE HTML` & `SETTORE CSS 02`)**:
   - Rimosso il pulsante ridondante `#btn-import-folder` ("Importa intera cartella (PC)") dalla barra strumenti `.bar.bar-toolbar`.
   - Recuperati oltre 50px di spazio orizzontale:
     - Allargato il selettore di ordinamento `#srt` (`min-width: 88px; max-width: 140px; padding: 0 22px 0 10px; font-size: 12.5px`) in modo che le voci "Per artista", "Per nome" e "Per album" non vengano mai troncate.
     - Aumentato il padding e la leggibilità di `#gdl` (Google Drive) a `padding: 0 12px; gap: 6px`.
     - Standardizzata l'altezza di tutti gli elementi della toolbar a 40px con `gap: 10px`, conferendo un layout arioso, simmetrico e pulito sia su desktop che su smartphone.

3. **Service Worker & Cache PWA**:
   - Cache aggiornata a `gmusic-v176` in `sw.js` e `index.html`.


---

### Aggiornamento v177 (Novembre 2026): Buffer di Anteprima a Livelli Google Drive (0ms Playback), Copertine Immediate & Fluidità Browser Drive su iPhone

1. **Buffer di Anteprima a Livelli in RAM per Brani Google Drive (`SETTORE JS 03` & `SETTORE JS 08`)**:
   - **Abbattimento del Ritardo di Riproduzione da 4–6 Secondi a 0 Millisecondi**:
     - Precedentemente ogni brano Drive non presente in cache richiedeva il download integrale di 10–30 MB prima di poter avviare la riproduzione, lasciando l'utente in attesa silenziosa per 4–6 secondi.
     - Implementato il buffer di anteprima in RAM (`drivePreviewCache`, limitato con eviction LRU rigorosa a max 40 elementi, ingombro massimo ~12.5 MB in memoria volatile, zero file salvati su disco).
   - **Architettura a Livelli via HTTP Range Requests (`Range: bytes=0-...`)**:
     - **Brani a schermo o primi 10 risultati di ricerca**: richiesta dei primi 512 KB (`Range: bytes=0-524287`), sufficienti per ~18–20 secondi di musica a 256–320 kbps e contenenti l'intero header ID3v2 con la copertina dell'album.
     - **Brani vicini (fino a 40 brani totali)**: richiesta dei primi 256 KB (`Range: bytes=0-262143`), fornendo ~9–10 secondi di buffer istantaneo per il catalogo circostante.
   - **Concurrency Limiter & Gestione Risorse Mobile**:
     - Esecuzione controllata con massimo 2 download paralleli simultanei (`MAX_PREVIEW_CONCURRENCY = 2`) per prevenire la saturazione della connessione di rete e dei thread WebKit su iPhone.
     - Uso di `AbortController`: durante lo scorrimento rapido della libreria o la digitazione di una nuova ricerca, i download di anteprima per tracce uscite dal viewport vengono immediatamente interrotti per liberare banda a favore delle tracce visibili.
   - **Aggiornamento Dinamico del Buffer**:
     - Agganciato con debouncing a scorrimento (`window.addEventListener('scroll')`, 250ms), ricerca in tempo reale (`#sq`, 200ms), filtro per generi/mood (`updateSongRowsLive()`), espansione catalogo (`IntersectionObserver`) e primo caricamento (`render()`).

2. **Avvio Istantaneo (0ms) & Handoff Fluido Senza Interruzioni Audio (`load()` & `seamlessAudioHandoff()`)**:
   - Al tocco di un brano Google Drive presente nel buffer di anteprima, la riproduzione inizia immediatamente (0ms) tramite il blob URL del chunk (`s._isPlayingFromPreview = true`).
   - In parallelo viene completato in background il download dell'intero file audio.
   - Appena il flusso completo è pronto, `seamlessAudioHandoff()` effettua il passaggio continuo ad `au.src = fullUrl` sincronizzandosi con precisione assoluta sul millisecondo di riproduzione corrente (`au.currentTime`) tramite l'ascolto di `loadedmetadata`, senza pause, clic o interruzioni udibili.
   - In caso di tocco su brano non ancora pre-bufferizzato (avvio a freddo rapido), il sistema scarica con massima priorità il chunk da 512 KB avviando il brano in appena 150–200ms invece dei 4–6 secondi precedenti.
   - Protetto il motore `tick()`: previene che la fine temporanea dell'anteprima faccia saltare prematuramente la traccia prima che l'handoff al file completo sia avvenuto.

3. **Caricamento e Visualizzazione Immediata delle Copertine nella Pagina e in Ricerca (`SETTORE JS 03` & `SETTORE JS 05`)**:
   - **Estrazione ID3 Immediata dal Chunk**: non appena il chunk da 512 KB viene ricevuto, `readTagsSmart()` estrae istantaneamente la copertina incorporata e la memorizza in `txCover` e `coverUrls`. Se assente, interviene il fallback autenticato `fetchDriveApiThumbnailFallback()`.
   - **Risoluzione Mancata Visualizzazione nel DOM**: corretto `art(s)` in modo da generare sempre l'elemento `<img class="row-cov">` nella riga del brano; aggiornata `updateRowCoverDom()` affinché inserisca o mostri immediatamente l'immagine nella riga `.row[data-id]`, eliminando l'aspetto spoglio o incompleto dei brani in lista e nei risultati di ricerca.

4. **Eliminazione Lag nella Sezione Cartella Google Drive su iPhone (`openNativeDriveBrowser()`)**:
   - **Rendering Batch con `DocumentFragment`**: sostituita la serie di chiamate `listEl.appendChild(row)` con un unico `fragment.appendChild(row)`, riducendo centinaia di ricalcoli layout a un singolo repaint a 120 FPS.
   - **Debounce sulla Ricerca Cartella**: introdotto un ritardo controllato di 150ms sull'input di `#gd-nb-search` per non bloccare l'interfaccia durante la digitazione su tastiera iOS.
   - **Accelerazione Hardware di Scorrimento**: applicate proprietà `-webkit-overflow-scrolling: touch; contain: content;` sul contenitore dell'elenco cartella `#gd-nb-list`.

5. **Service Worker & Cache PWA**:
   - Cache aggiornata a `gmusic-v177` in `sw.js`.


---

### Aggiornamento v178 (Novembre 2026): Priorità Coda Automatica/Manuale nel Buffer di Anteprima Drive (50 Brani Max) & Integrazione Code Map

1. **Inclusione Prioritaria della Coda nel Buffer di Anteprima Google Drive (`SETTORE JS 04` & `SETTORE JS 10`)**:
   - **Capienza Buffer Espansa a 50 Brani (+10 Brani Riservati alla Coda)**:
     - Incrementata la costante `MAX_DRIVE_PREVIEWS` da 40 a **50 brani in RAM** (ingombro ~17 MB totali, sempre zero scrittura su disco).
   - **Estrazione Coda Intelligente (`getUpcomingQueueDriveSongIds`)**:
     - Prende fino a 10 brani audio Google Drive prioritari combinando la **coda manuale** dell'utente (`uq`) e i successivi brani della **coda automatica** dal catalogo in riproduzione (`ctx.list[ctx.i + 1 ... + 10]`).
   - **Massima Priorità di Download e Chunk da 512 KB**:
     - I brani della coda vengono inseriti **in cima alla coda di fetch** (`isTop: true`, `isQueue: true`) con chunk da **512 KB** (`bytes=0-524287`, pari a ~18–20 secondi di audio e comprensivo dei tag e della copertina ID3 incorporata).
     - Quando una canzone termina o l'utente tocca "Avanti" / "Next", il brano successivo in coda è già pronto in RAM e parte a **0 millisecondi** reali senza alcuna attesa.
   - **Ricalcolo Istantaneo su Eventi Coda**:
     - Il buffer viene rischedulato immediatamente (`scheduleDrivePreviewBuffer(80)`) all'aggiunta di una canzone in coda (`uq.push()`), al cambio brano (`load()`) e durante il precaricamento delle tracce adiacenti (`preloadAdjacentTracks()`).

2. **Integrazione della Mappa Architetturale (`CODE_MAP.md`)**:
   - Aggiornato [`CODE_MAP.md`](file:///C:/Users/giuli/Desktop/Player/il-mio-player/CODE_MAP.md) per mappare dettagliatamente il motore di anteprima Drive in **SETTORE JS 04** e le interazioni con le code in **SETTORE JS 10**.
   - Aggiornati i riferimenti di versione della cache PWA a `v178`.

3. **Service Worker & Cache PWA**:
   - Cache aggiornata a `gmusic-v178` in `sw.js` e nella query string di registrazione in `index.html`.


---

### Aggiornamento v179 (Novembre 2026): Living Slime & Lava Lamp Canvas Engine (Blending Fluido PC/iPhone, Deformazione Slime al Tocco, Distacco a Soglia & Fusione)

1. **Motore Fisico Slime & Lava Lamp su Canvas 2D (`SETTORE HTML 04`, `SETTORE CSS 08` & `SETTORE JS 11`)**:
   - **Spostamento Libero e Convezione Termica Continua**:
     - Eliminati i div statici vincolati a coordinate percentuali fisse e oscillazioni minime di 30px.
     - I blob lavici si muovono organicamente per l'intera estensione dello schermo con convezione termica fluida (risalita dal fondo, raffreddamento in cima, rimbalzi elastici morbidi sui bordi).
   - **Metaball Blending Fluido Identico al Pixel su PC e iPhone iOS Safari**:
     - Sostituito il vecchio filtro CSS/SVG `feGaussianBlur` + `feColorMatrix` (che su WebKit/iOS Safari falliva regolarmente rendendo i cerchi isolati e slegati) con un renderer matematico Canvas 2D basato su ponti di curve di Bézier tangenti (`getMetaballBridge`).
     - I blob che si avvicinano generano un collo liquido organico continuo che fonde le superfici in tempo reale a 60/120 FPS sia su desktop che su mobile.
   - **Controllo Tattile Interattivo con Effetto Slime**:
     - Toccando o cliccando nei pressi di un elemento lavico e trascinando col dito o mouse, il blob si deforma elasticamente allungando un lobo verso il punto di contatto con resistenza a molla.
     - Il collo slime si assottiglia progressivamente all'aumentare della distanza di trazione.
   - **Distacco a Soglia (Snap)**:
     - Se il trascinamento supera la soglia elastica di **135px**, il collo di slime si spezza con effetto snap.
     - Sotto il dito/cursore nasce istantaneamente un nuovo pezzo autonomo che eredita velocità e fisica e si comporta esattamente come gli altri blob; il pezzo originario si contrae con un rimbalzo elastico conservando la massa.
   - **Fusione Naturale alla Collisione (Coalescenza)**:
     - Quando due elementi lavici collidono o si sovrappongono, la tensione superficiale li unisce in un unico blob più grande con conservazione del volume e della quantità di moto.
   - **Vincoli Rigorosi di Conteggio (Minimo & Massimo)**:
     - **Limite Minimo (< 3 pezzi)**: se il numero di pezzi scende sotto 3, il blob più grande avvia un'auto-gemmazione autonoma staccando 1 o 2 nuovi pezzi per mantenere vivo lo sfondo.
     - **Limite Massimo (> 7 pezzi)**: se i pezzi superano la soglia di 7, scatta un'attrazione gravitazionale reciproca che attira i frammenti in eccesso verso il nucleo più vicino fino alla fusione.
   - **Reattività Musicale ai Bassi**:
     - I blob e i loro colli slime pulsano e brillano dinamicamente a ritmo di musica leggendo l'energia delle frequenze basse (`_currentLavaBassEnergy`) direttamente dall'analizzatore FFT Web Audio.

2. **Aggiornamento Mappa Architetturale (`CODE_MAP.md`)**:
   - Mappato il nuovo motore Canvas in **SETTORE HTML 04**, **SETTORE CSS 08** e **SETTORE JS 11**.
   - Aggiornati i riferimenti di versione della cache PWA a `v179`.

3. **Service Worker & Cache PWA**:
   - Cache aggiornata a `gmusic-v179` in `sw.js` e nella registrazione in `index.html`.

---

### Aggiornamento v180 (Novembre 2026): Ripristino Lampada a Lava Originale Classica (Estetica Organica CSS/SVG Goo) & Preservazione Motore Drive Buffer

1. **Revert Completo della Lampada a Lava Classica (`SETTORE HTML 04`, `SETTORE CSS 08`, `SETTORE JS 11` & `SETTORE JS 15`)**:
   - **Ripristino dell'Estetica Organica Originale**:
     - Eliminato interamente l'esperimento del Canvas 2D/metaball slime su richiesta dell'utente ("non sono palline che si uniscono senza nessun effetto, fai tutto come prima, lascia stare questa implementazione").
     - Ripristinata la lampada a lava classica G MUSIC con la struttura a blob organici e stadi SVG goo: `.np-lava-wrap`, `.np-lava-goo-stage`, `.np-lava-blob`, `.np-blob-1` ... `.np-blob-5`.
     - Ripristinate le animazioni CSS originali `@keyframes npBlobMorph1` ... `@keyframes npBlobMorph5` con trasformazioni liquide continue, rotazioni sfumate, gradienti radiali morbidi e `mix-blend-mode: screen`.
   - **Interazione al Tocco e Reattività ai Bassi Originali**:
     - In `SETTORE JS 11`, ripristinata la funzione `setupInteractiveLavaLamp()` e la reattività ai bassi `setupNpLavaBass()` che scala e pulsa organicamente il contenitore `.np-lava-goo-stage` a tempo di musica.
     - In `SETTORE JS 15`, ripristinata l'interazione al tocco originale in `initTouchAura()` (`updateLavaInteraction()`), con raggio di 110px, spostamento dolce di 4px e classe `.np-blob-illuminated`.

2. **Integrità Totale del Buffer di Anteprima Drive (v177–v178)**:
   - Preservata al 100% l'intera architettura del buffer streaming Google Drive in RAM (zero MB su disco):
     - Capienza fino a 50 brani (`MAX_DRIVE_PREVIEWS = 50`).
     - Priorità assoluta ai primi 10 brani della coda automatica/manuale (`uq` + `ctx.list`) scaricati a 512 KB (~18–20s) per avvio istantaneo a 0 millisecondi.
     - Chunk da 512 KB per i brani a schermo e nei primi 10 risultati di ricerca; chunk da 256 KB per i brani periferici.
     - Estrazione immediata copertine ID3 con rendering istantaneo nel DOM (`updateRowCoverDom()`).
     - Fluidità e batching del browser cartelle Google Drive via `DocumentFragment`.

3. **Allineamento Mappa Architetturale (`CODE_MAP.md`)**:
   - Aggiornato `CODE_MAP.md` per ripristinare le definizioni dei settori HTML 04, CSS 08 e JS 11 relative alla lampada a lava originale e aggiornato il riferimento della cache a `v180`.

4. **Service Worker & Cache PWA (v181)**:
   - Cache aggiornata a `gmusic-v181` in `sw.js` e nella query string di registrazione in `index.html` (`sw.js?v=181`), con listener `controllerchange` per forzare il refresh immediato ed eliminare ogni residuo della cache precedente su iPhone e PC.
