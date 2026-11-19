====================================================================================================
               G MUSIC (IL-MIO-PLAYER) — SPECIFICA TECNICA E FUNZIONALE COMPLETA
                                       ARCHITETTURA "PROJECT CORE"
====================================================================================================
Versione Applicazione: v151 (Unified Living Player Architecture)
Data Rilascio Specifica: Novembre 2026
Stato Architettura: Single Living DOM Element Engine
Piattaforme Supportate: iOS (iPhone), iPadOS (iPad), Desktop (macOS / Windows / Linux), Android
Tecnologie di Base: Vanilla JavaScript (ES6+ Strict Mode), HTML5 Canvas & Audio, CSS3 Glassmorphism
Storage & Network: IndexedDB (GMusicDB), Cache API (Service Worker gmusic-v151), Google Drive API v3
Prestazioni Obiettivo: 60 FPS / 120 FPS su display ProMotion / High Refresh Rate

====================================================================================================
INDICE GENERALE DEGLI ARGOMENTI
====================================================================================================
CAPITOLO 1: MISSIONE, VISIONE E PRINCIPI ARCHITETTURALI FONDAMENTALI
CAPITOLO 2: STACK TECNOLOGICO E INFRASTRUTTURA CLIENT-SIDE
CAPITOLO 3: DESIGN SYSTEM "LIQUID GLASS MOTION ENGINE" & FISICA OTTICA
   3.1 Principi di Rifrazione e Glassmorfismo Tridimensionale
   3.2 Mappa Completa delle Variabili CSS (:root & Temi)
   3.3 Motore di Interpolazione Dinamica dei Temi (Dark / Light / Auto)
   3.4 Algoritmo di Estrazione Cromatica Real-Time dalle Copertine
   3.5 Motore Lampada a Lava (Organic Multi-Blob Animation)
   3.6 Halos Tattili Direzionali Asimmetrici e Touch Bloom
   3.7 Motore Prospettico 3D "Stand-Up Rolodex" per lo Scorrimento Libreria
CAPITOLO 4: ARCHITETTURA DEL PLAYER UNIFICATO ("UNICO ELEMENTO VIVENTE")
   4.1 Superamento dell'Architettura Duale (#mini vs #full)
   4.2 Anatomia Funzionale del Nodo #full
   4.3 Modalità Mini Bar (#full.player-mini)
   4.4 Modalità Schermo Intero Mobile (#full.player-full)
   4.5 Modalità Barra Laterale iPad & Desktop (body.desktop-player-open)
   4.6 Modalità Schermo Intero Fisso Desktop (body.desktop-fullscreen-open)
   4.7 Transizioni Cinematiche Senza Scatti né Morphing Tramite GPU
CAPITOLO 5: INVENTARIO ONNICOMPRENSIVO DI TUTTI I CONTROLLI, BOTTONI E COMPONENTI
   5.1 Header Superiore Unificato e Strumenti di Testa
   5.2 Barra di Ricerca, Cancellazione Istantanea e Filtri Chip
   5.3 Barra di Navigazione Flottante Inferiore (.tabs)
   5.4 Righe Canzoni nella Libreria (.row) ed Indicatori di Stato
   5.5 Meccanismo di Azione Swipe sulle Righe (Coda ed Eliminazione)
   5.6 Schermata e Funzionalità della Sezione Playlist
   5.7 Schermata e Gestione della Coda di Riproduzione
   5.8 Schermata Cronologia Recenti e Filtro Preferiti
   5.9 Controlli Dettagliati del Player Unificato (Header, Scrubbing, Trasporto, Sub-Bar)
   5.10 Sezione Testi Sincronizzati (Lyrics Karaoke) e Toolbar di Sincronizzazione
   5.11 Finestra Modale Equalizzatore Grafico Multibanda
   5.12 Finestra Modale Sleep Timer (Spegnimento Programmato)
   5.13 Finestra Modale Google Drive (Accesso, Esplorazione e Selezione)
   5.14 Menu Contestuali Bottom Sheet (.sheet)
   5.15 Sistema Toast di Notifica a Pillola Flottante
   5.16 Splash Screen di Avvio con Protezione Failsafe
CAPITOLO 6: GESTURE ENGINE, FISICA TOUCH E FLUIDITÀ A 120 FPS
   6.1 Tracciamento Vettoriale Touch e Discriminazione Assi X/Y
   6.2 Swipe Orizzontale Elastico per Skip Traccia
   6.3 Chiusura Fluida dal Basso verso l'Alto e dall'Alto verso il Basso
   6.4 Espansione Naturale dalla Mini Bar alla Schermata Completa
   6.5 Sistema di Docking Trascinabile della Barra Laterale (Drag & Drop 2D)
   6.6 Motore Aptico Multi-Piattaforma (iOS Haptic Engine & Android Vibration API)
CAPITOLO 7: MOTORE AUDIO, WEB AUDIO API ED ELABORAZIONE DEL SEGNALE
   7.1 Pipeline Audio Ibrida HTML5 & Web Audio API
   7.2 Equalizzatore a 10 Bande BiquadFilterNode
   7.3 Spazializzazione Sonora 3D & Bass Boost Dinamico
   7.4 Prevenzione di Pop e Crack tramite Dissolvenze Incrociate (Smooth Fades)
   7.5 Visualizzatore Spettro Sonoro Real-Time su Canvas (FFT AnalyserNode)
   7.6 Gestione Audio in Background su iOS/Safari (Loop Audio Session Hack)
   7.7 Integrazione Avanzata MediaSession API (Lockscreen & Control Center)
CAPITOLO 8: INTEGRAZIONI ESTERNE, CLOUD E SERVIZI TERZI
   8.1 Integrazione Google Drive (OAuth 2.0 & Drive REST API v3)
   8.2 Streaming Audio Cloud In-Memory Diretto (Senza Download Forzato)
   8.3 Download e Gestione Offline Selettiva dei File Drive
   8.4 Scraper Serverless Spotify (Vercel Serverless Function api/spotify.js)
   8.5 Motore di Recupero e Parsing Testi Sincronizzati (LRC Engine)
CAPITOLO 9: PERSISTENZA DATI, STORAGE LOCALE E DATABASE
   9.1 Database IndexedDB "GMusicDB" e Object Stores
   9.2 Gestione File Audio Locali (txAudio Storage)
   9.3 Cache delle Copertine Estratte (Covers Object Store)
   9.4 LocalStorage: Configurazione, Preferiti, Coda, Stato Riproduzione
   9.5 Politica di Rimozione Pulita Totale (Zero Orfani)
CAPITOLO 10: PROGRESSIVE WEB APP (PWA), SERVICE WORKER & OFFLINE ENGINE
   10.1 Service Worker (sw.js) e Strategie di Caching v151
   10.2 Web App Manifest e Configurazione Standalone
   10.3 Ciclo di Vita Offline e Re-Sincronizzazione
CAPITOLO 11: COMPATIBILITÀ MULTI-DISPOSITIVO E SCHERMI ADATTIVI
   11.1 Ottimizzazioni per iPhone (Safe Areas, Notch, Home Bar)
   11.2 Ottimizzazioni per iPad (Split View, Multitasking, Layout 2/3 + 1/3)
   11.3 Ottimizzazioni per Desktop (Mouse Hover, Scorciatoie, Sidebar Fissa)
CAPITOLO 12: SCHEMA COMPLETO DEI FILE, REGOLE ARCHITETTURALI E MANUTENZIONE

====================================================================================================
CAPITOLO 1: MISSIONE, VISIONE E PRINCIPI ARCHITETTURALI FONDAMENTALI
====================================================================================================
G MUSIC (denominato nella struttura operativa come "il-mio-player") rappresenta una sintesi avanzata
tra ingegneria del software orientata alle massime prestazioni ed estetica visiva di livello premium.
Il progetto si propone di colmare il divario tradizionale tra le applicazioni web (spesso lente,
pesanti e graficamente anonime) e le applicazioni native iOS / macOS, dimostrando come una Single Page
Application (SPA) client-side possa raggiungere una reattività istantanea a 60 o 120 FPS integrando
al contempo una resa ottica di altissima complessità visiva (glassmorfismo tridimensionale, riflessi
speculari, rifrazione dinamica e transizioni fisiche organiche).

I principi architetturali cardine del progetto sono:

1. Zero Framework Overhead:
   Nessun uso di React, Angular, Vue o altre librerie esterne di virtual-DOM. L'intera applicazione
   è costruita su fondamenta Vanilla JavaScript (ES6+ standard), HTML5 puro e fogli di stile CSS3
   modulari. Questo approccio azzera i costi di bootstrap, previene la garbage collection massiva
   e garantisce che ogni singolo byte scaricato dal browser sia direttamente funzionale all'esperienza
   dell'utente.

2. Hardware Acceleration First:
   Tutte le animazioni dell'interfaccia utente (apertura player, trascinamento, scorrimento schede,
   pulsazioni luminose, lampada a lava) sono delegate al Compositor Thread della GPU tramite proprietà
   quali `transform: translate3d()`, `scale3d()`, `opacity` e `will-change`. Il Main Thread di
   JavaScript rimane costantemente libero per la gestione fluida dei flussi audio, l'analisi dei
   metadati e la decodifica dei buffer sonori.

3. Sovranità dei Dati e Privacy Locale:
   La musica dell'utente rimane interamente sotto il suo controllo. L'applicazione memorizza i file
   audio all'interno del database isolato del browser (`IndexedDB`), elaborando copertine e tag ID3
   sul dispositivo locale. I servizi cloud (Google Drive, Spotify) operano secondo il principio del
   minimo privilegio, garantendo lo streaming diretto in RAM senza salvare copie non autorizzate.

4. Resilienza Offline Totale (Offline-First):
   Una volta installata o aperta la prima volta, la Progressive Web App è in grado di funzionare
   al 100% in assenza di connessione internet, consentendo l'accesso alla libreria memorizzata,
   all'equalizzatore e a tutte le playlist salvate.


====================================================================================================
CAPITOLO 2: STACK TECNOLOGICO E INFRASTRUTTURA CLIENT-SIDE
====================================================================================================
L'ecosistema di G MUSIC è strutturato su un'architettura monolitica client-side con estensioni
serverless mirate:

1. Modulo di Presentazione & UI (index.html):
   - Un unico file altamente ottimizzato contenente struttura semantica HTML5, il motore di stile CSS3
     e i moduli logici JavaScript per la gestione della reattività.
   - Totale assenza di bundler complessi (Webpack, Vite, Rollup) in fase di esecuzione: il codice è
     immediatamente leggibile ed eseguibile dal motore V8 (Chrome/Edge/Android), JavaScriptCore (Safari/iOS)
     e SpiderMonkey (Firefox).

2. Modulo di Riproduzione & Signal Processing (Web Audio API):
   - Pipeline a doppio canale composta da un elemento HTML5 `<audio id="au">` accoppiato a una catena
     di elaborazione `AudioContext`.
   - Modulo DSP con equalizzazione a 10 bande parametriche, spatializer 3D, boost delle basse frequenze
     e analizzatore di frequenza FFT a 256 campioni collegato a un Canvas 2D per il rendering grafico
     in tempo reale dello spettro sonoro.

3. Modulo Metadati Audio & Tag Parsing (jsmediatags.min.js):
   - Libreria client-side ad alte prestazioni per la lettura di frame ID3v1, ID3v2.2, ID3v2.3, ID3v2.4
     e tag MP4/M4A/FLAC.
   - Estrazione istantanea di: Titolo, Artista, Album, Anno, Numero Traccia, Genere musicale e immagini
     APIC (copertine incorporate codificate in JPEG o PNG).

4. Modulo di Persistenza Locale (IndexedDB & LocalStorage):
   - Database transazionale `GMusicDB` contenente gli object store binari `audio`, `covers`, `playlists`
     e `settings`.
   - `LocalStorage` ad accesso sincrono per le preferenze utente, lo stato dell'equalizzatore, il tema
     attivo e la cronologia temporale recente.

5. Modulo PWA & Caching (sw.js & manifest.json):
   - Service Worker conforme agli standard W3C registrato con cache versionata `gmusic-v151`.
   - Strategia di caching ibrida: Cache-First con Network Revalidation per le risorse statiche,
     Network-First per le query cloud dinamiche.

6. Modulo Cloud Google Drive:
   - Integrazione diretta con le API REST v3 di Google Drive e la libreria Google Identity Services (GIS).
   - Gestione dei token OAuth 2.0 con rinnovo silente e streaming audio in-memory protetto da Bearer token.

7. Backend Serverless Spotify (api/spotify.js):
   - Microservizio Node.js ospitato su piattaforma Vercel per la scansione delle pagine embed pubbliche
     di Spotify, estraendo metadati e tracklist di album e playlist per facilitare la ricostruzione
     della libreria musicale dell'utente.


====================================================================================================
CAPITOLO 3: DESIGN SYSTEM "LIQUID GLASS MOTION ENGINE" & FISICA OTTICA
====================================================================================================

3.1 Principi di Rifrazione e Glassmorfismo Tridimensionale
Il design system "Liquid Glass" non è un semplice sfondo semitrasparente, bensì una simulazione ottica
multi-strato formulata attraverso la combinazione di principi fisici della rifrazione della luce:
- Profondità Ottica a Doppia Lente:
  Ogni pannello vetrato applica un filtro di dispersione `backdrop-filter: blur(28px) saturate(190%)`
  (con prefisso `-webkit-backdrop-filter` per la compatibilità con il motore WebKit di iOS). Questo
  effetto sfoca le forme sottostanti amplificandone la saturazione cromatica, facendo risaltare
  i colori senza confondere la tipografia.
- Angolo di Incidenza Speculare (Specular Edge Highlight):
  Sulla superficie superiore delle card e dei pannelli è applicato un bordo di 1.5 pixel con gradiente
  ad altissima riflettanza (`border-top: 1.5px solid rgba(255, 255, 255, 0.85)`). Questo simula il modo
  in cui una sorgente luminosa zenitale riflette lungo il bordo smussato di una lastra di cristallo sintetico.
- Trasparenza Spaziale a Gradiente Angolare:
  Il corpo dei contenitori utilizza gradienti lineari a 115° - 135° che sfumano da una densità maggiore
  in alto a sinistra verso una trasparenza più eterea in basso a destra, creando una percezione di volume
  tridimensionale tangibile.

3.2 Mappa Completa delle Variabili CSS (:root & Temi)
Il motore grafico è interamente parametrizzato attraverso variabili CSS globali definite all'interno
dello pseudoselettore `:root` e ridefinite dinamicamente a seconda del tema:

1. Variabili per la Modalità Scura (:root / [data-theme=dark]):
   - `--bg: #020713`: Sfondo primario dell'applicazione, un blu notte abissale ad alto assorbimento.
   - `--fg: #ffffff`: Testo primario bianco ottico al 100% di luminosità.
   - `--mut: rgba(255, 255, 255, 0.65)`: Testo secondario e didascalie con opacità al 65%.
   - `--card: rgba(10, 25, 47, 0.62)`: Base cromatica dei pannelli vetrati.
   - `--card-grad`: Gradiente lineare inclinato per le schede con sfumature indaco e ciano scuro.
   - `--card-b: rgba(255, 255, 255, 0.09)`: Bordo perimetrale dei contenitori secondari.
   - `--border-highlight: rgba(255, 255, 255, 0.85)`: Bordo riflettente superiore.
   - `--glass: rgba(14, 165, 233, 0.08)`: Tinta d'accento per le superfici traslucide.
   - `--acc: #0ea5e9`: Colore d'accento predefinito (azzurro cielo ciano vibrante).
   - `--acc-glow: rgba(14, 165, 233, 0.40)`: Alone luminoso generato dagli elementi interattivi attivi.
   - `--desktop-player-w: clamp(350px, calc(100vw / 3.5), 580px)`: Larghezza dinamica barra laterale desktop.

2. Variabili per la Modalità Chiara (:root[data-theme=light]):
   - `--bg: #f8fafc`: Sfondo candido con lievissima sfumatura celeste pastello.
   - `--fg: #0f172a`: Testo primario ad altissimo contrasto in ardesia scuro.
   - `--mut: rgba(15, 23, 42, 0.65)`: Testo secondario con opacità al 65%.
   - `--card: rgba(255, 255, 255, 0.72)`: Vetro opalescente chiaro ad alta brillantezza.
   - `--card-grad`: Gradiente lineare bianco puro con riflessi argento e cielo.
   - `--card-b: rgba(14, 165, 233, 0.22)`: Bordo azzurrato sottile e definito.
   - `--border-highlight: rgba(255, 255, 255, 0.95)`: Riflesso speculare su cristallo chiaro.
   - `--acc: #0284c7`: Accento ciano cobalto profondo per preservare il contrasto visivo WCAG AAA.
   - `--acc-glow: rgba(2, 132, 199, 0.25)`: Bagliore diffuso sobrio ed elegante.

3.3 Motore di Interpolazione Dinamica dei Temi (Dark / Light / Auto)
Il cambio tema può essere attivato dall'utente cliccando sull'header unificato o sincronizzarsi
automaticamente con le preferenze di sistema del dispositivo.
Per prevenire qualsiasi flash visivo o scatto istantaneo:
- L'applicazione verifica la presenza dell'API moderna `document.startViewTransition`. Se disponibile,
  il browser esegue una dissolvenza incrociata fotorealistica tra lo stato precedente e quello nuovo.
- In ambiente di fallback (iOS Safari o browser non compatibili con View Transitions):
  Viene aggiunta la classe `.theme-cross-fading` all'elemento `<body>`, applicando una transizione CSS:
  `transition: background 0.24s cubic-bezier(0.2, 0.9, 0.3, 1), color 0.24s ease, border-color 0.24s ease !important;`.
  Dopo 260ms, la classe temporanea viene rimossa pulitamente, garantendo una fluidità totale.

3.4 Algoritmo di Estrazione Cromatica Real-Time dalle Copertine
Quando un brano viene caricato, la funzione JavaScript `applyLavaCoverColors(coverSrc)` avvia il processo:
1. Viene istanziato un elemento `<canvas>` invisibile di dimensioni 64x64 pixel.
2. L'immagine di copertina viene disegnata scalata nel canvas.
3. Il metodo `ctx.getImageData(0, 0, 64, 64)` estrae l'array dei valori RGBA di tutti i 4096 pixel.
4. Un algoritmo di quantizzazione e saturazione analizza i pixel scartando i colori troppo scuri (nero/grigio)
   o eccessivamente saturi vicini al bianco, identificando il baricentro cromatico del brano.
5. Vengono generate quattro coordinate cromatiche armoniche:
   - `--mini-c1`: Tonalità primaria dominante (spinta di luminosità al 45%).
   - `--mini-c2`: Tonalità complementare o secondaria (offset di tinta a 40°).
   - `--mini-c3`: Tonalità scura profonda per dare contrasto alla lampada a lava.
   - `--mini-c4`: Bagliore di contorno speculare.
6. Queste proprietà vengono iniettate direttamente nello stile inline dell'elemento `#full`, trasformando
   il player in un'entità visiva viva che riflette l'identità artistica del brano attualmente in riproduzione.
7. Se il file audio è privo di copertina, la funzione `getSongFallbackColors(s)` genera istantaneamente
   una combinazione cromatica armonica procedurale basata su un algoritmo di hashing sul titolo e sull'artista.

3.5 Motore Lampada a Lava (Organic Multi-Blob Animation)
All'interno del player risiede il componente dinamico `.lava-lamp`:
- Composto da 4 sfere organiche indipendenti (`.lava-blob.blob-1`, `.blob-2`, `.blob-3`, `.blob-4`).
- Ogni sfera possiede un gradiente radiale proprio, posizioni iniziali asimmetriche e curve di animazione
  `@keyframes` uniche con durate differenziate (da 12 a 22 secondi) per prevenire ripetitività visiva.
- Il contenitore applica un filtro estremo `filter: blur(38px)` che provoca la fusione ottica dei lobi
  nel momento in cui le loro orbite si intersecano.
- La funzione `updateLavaRhythm()` modula la velocità di oscillazione dei lobi in base allo stato
  di riproduzione (più veloce ed energica durante il play, morbidamente rallentata durante la pausa).

3.6 Halos Tattili Direzionali Asimmetrici e Touch Bloom
Tutti i pulsanti interattivi e le schede principali integrano il sistema "Halos":
- Durante l'evento `pointerdown` o `touchstart`, la funzione `attachFullPlayerHalos()` calcola
  la posizione esatta del polpastrello rispetto ai confini del pulsante (`clientX - rect.left`, `clientY - rect.top`).
- Viene generato un gradiente radiale asimmetrico che segue millimetricamente il dito.
- Al rilascio del tocco, l'alone non scompare a scatto, ma si espande ("bloom effect") attenuando la sua
  opacità a zero nell'arco di 220ms, regalando un feedback visivo immediato e gratificante.

3.7 Motore Prospettico 3D "Stand-Up Rolodex" per lo Scorrimento Libreria
Nello scorrimento verticale della lista delle canzoni nella scheda "Brani":
- Un listener ottimizzato tramite `requestAnimationFrame` monitora la velocità di scrolling (`scrollVelocity`).
- Le righe dei brani che entrano nel viewport dal fondo dello schermo vengono istanziate con una matrice
  tridimensionale: `transform: perspective(600px) rotateX(12deg) scaleX(0.96) translateZ(-16px)`.
- Proseguendo verso il centro dello schermo, la matrice si linearizza gradualmente fino a `rotateX(0deg)`
  e `scaleX(1.0)`, producendo un sofisticato effetto "stand-up" (come le schede di un archivio rotante
  che si alzano in piedi al passaggio del dito).

====================================================================================================
CAPITOLO 4: ARCHITETTURA DEL PLAYER UNIFICATO ("UNICO ELEMENTO VIVENTE")
====================================================================================================

4.1 Superamento dell'Architettura Duale (#mini vs #full)
Nelle versioni precedenti dell'applicazione, il lettore audio era diviso in due entità separate nel DOM:
1. Una barra inferiore fissa (`#mini`);
2. Una finestra modale a schermo intero (`#full`).
Questa separazione richiedeva funzioni JavaScript estremamente complesse (`preparePhoneMorphFromMini`,
`applySlimeMorph`, `renderUnifiedMorphFrame`) che misuravano geometricamente con `getBoundingClientRect()`
le posizioni relative e forzavano stili inline su decine di elementi contemporaneamente.
Le conseguenze negative di questa vecchia architettura includevano:
- Rallentamenti e perdite di fotogrammi (dropped frames) durante lo scorrimento;
- Desincronizzazione visiva tra il movimento del dito e la copertina dell'album;
- Conflitti bloccanti su iPad e PC desktop quando la barra laterale veniva chiusa, poiché la barra
  inferiore non riusciva a coordinarsi con le media query dello schermo grande;
- Possibilità che i controlli sparissero momentaneamente dallo schermo a causa di stili inline rimasti bloccati.

Con la versione v151, l'architettura è stata completamente unificata:
OGGI ESISTE UN SOLO E UNICO ELEMENTO PLAYER NELL'INTERO PROGETTO: `<div id="full"></div>`.
L'elemento storico `#mini` è stato definitivamente nascosto (`#mini { display: none !important; }`).
Il contenitore `#full` è un "organismo vivente continuo": non viene mai distrutto, mai ricreato e non
cambia la propria identità nel DOM. Modifica unicamente il proprio stato visivo, le coordinate spaziali
e le proprietà CSS hardware-accelerate.

4.2 Anatomia Funzionale del Nodo #full
La transizione tra i vari stati di `#full` è governata a livello hardware dal motore grafico attraverso
una singola regola CSS cinematicamente calibrata:
```css
#full {
  transition: transform 0.45s cubic-bezier(0.16, 1, 0.3, 1),
              height 0.45s cubic-bezier(0.16, 1, 0.3, 1),
              width 0.45s cubic-bezier(0.16, 1, 0.3, 1),
              max-width 0.45s cubic-bezier(0.16, 1, 0.3, 1),
              border-radius 0.45s cubic-bezier(0.16, 1, 0.3, 1),
              left 0.45s cubic-bezier(0.16, 1, 0.3, 1),
              right 0.45s cubic-bezier(0.16, 1, 0.3, 1),
              top 0.45s cubic-bezier(0.16, 1, 0.3, 1),
              bottom 0.45s cubic-bezier(0.16, 1, 0.3, 1),
              box-shadow 0.45s ease,
              background 0.45s ease !important;
}
```
Questa curva di Bezier quintica (`cubic-bezier(0.16, 1, 0.3, 1)`) è la stessa adottata nei framework
nativi di Apple (CoreAnimation / SwiftUI): offre uno slancio iniziale istantaneo seguito da un atterraggio
estremamente morbido, naturale e privo di rimbalzi sgradevoli.

4.3 Modalità Mini Bar (#full.player-mini)
Quando è presente un brano in riproduzione ma il player non è espanso a schermo intero (su smartphone,
oppure su iPad/PC dopo che l'utente ha ridotto la barra laterale), `#full` riceve la classe `.player-mini`:
- Proprietà Geometriche:
  - `position: fixed !important;`
  - `left: 16px !important; right: 16px !important;`
  - `bottom: calc(76px + env(safe-area-inset-bottom, 0px)) !important;`
  - `top: auto !important;`
  - `height: 70px !important; min-height: 70px !important; max-height: 70px !important;`
  - `max-width: min(680px, calc(100vw - 32px)) !important;`
  - `margin: 0 auto !important;`
  - `border-radius: 26px !important;`
  - `box-shadow: 0 12px 36px rgba(10, 25, 60, 0.28), 0 0 28px var(--mini-cover-glow) !important;`
  - `border: 1.5px solid var(--mini-cover-border) !important;`
  - `border-top: 1.5px solid rgba(255, 255, 255, 0.85) !important;`
- Barra di Progresso Superiore (.mini-bar):
  - Integrata direttamente nel bordo superiore della pillola (`top: 0; left: 0; right: 0; height: 3px`).
  - L'elemento interno `#mprog` avanza in tempo reale proporzionalmente alla percentuale di avanzamento
    della canzone con un bagliore neon coordinato.
- Copertina Minuta (.cov-wrap):
  - Si sposta nell'angolo sinistro (`left: 12px; top: 11px`), dimensioni fisse 48x48 pixel, raggio 12px.
- Testo e Metadati (.meta-wrap):
  - Posizionato a fianco della copertina (`left: 70px; right: 116px; top: 14px`).
  - Titolo in grassetto (14.5px) e artista in secondo piano (12px), con scorrimento orizzontale automatico
    (marquee) qualora la lunghezza del testo ecceda la larghezza disponibile.
- Pulsanti Essenziali (.main-ctl):
  - Riorganizzati sul bordo destro (`right: 8px; top: 11px`).
  - Mostra unicamente il pulsante Play/Pausa (`#fy`) e il pulsante Skip traccia (`#fn`).
- Dissolvenza Elementi Secondari:
  - Controlli secondari (`.full-top`, `.seek-wrap`, `.player-sub-bar`, `.lyrics-container`, `.sheet-drag-handle`)
    vengono oscurati via CSS (`display: none !important; opacity: 0; pointer-events: none;`).

4.4 Modalità Schermo Intero Mobile (#full.player-full)
Toccando la mini bar o scorrendo con il dito verso l'alto:
- La classe `.player-mini` viene rimossa e viene assegnata `.player-full` (assieme a `body.full-active`).
- Il contenitore `#full` si espande istantaneamente a copertura totale:
  - `inset: 0 !important; top: 0; left: 0; right: 0; bottom: 0;`
  - `width: 100vw !important; height: 100vh !important; height: 100dvh !important;`
  - `border-radius: 0 !important; border: none !important; box-shadow: none !important;`
- La copertina migra morbidamente dalla posizione in miniatura 48x48 verso il centro dello schermo,
  ingrandendosi a piena risoluzione fino a 380x380 pixel (o 16:9 se orizzontale).
- Il blocco dei metadati si centra al di sotto della copertina.
- La seekbar, i controlli completi di trasporto e la barra secondaria compaiono con una transizione
  di fade-in ad alta fluidità.

4.5 Modalità Barra Laterale iPad & Desktop (body.desktop-player-open)
Su dispositivi dotati di schermi ampi (larghezza viewport >= 900px o iPad in orientamento landscape):
- Al caricamento di una traccia, il sistema attiva automaticamente `body.desktop-player-open`.
- L'area principale dei contenuti `#main` si contrae elegantemente a `calc(100vw - var(--desktop-player-w))`,
  lasciando un terzo dello schermo dedicato stabilmente al lettore musicale.
- L'elemento `#full` si ancora al bordo laterale (destro per impostazione predefinita, o sinistro se riposizionato):
  - `top: 0 !important; bottom: 0 !important; height: 100vh !important;`
  - `width: var(--desktop-player-w) !important;` (pari a circa 1/3 della larghezza totale del display).
  - Bordo di separazione verticale satinato con riflessi speculari.
- Chiusura a Mini Bar:
  Se l'utente desidera liberare tutto lo schermo per la libreria, cliccando sulla freccia in giù (`#fc`):
  `collapsePlayer()` rimuove `desktop-player-open` e aggiunge `player-mini` a `#full`.
  La barra laterale collassa morbidamente nella mini bar inferiore. Toccando la mini bar, si riapre istantaneamente
  come barra laterale.

4.6 Modalità Schermo Intero Fisso Desktop (body.desktop-fullscreen-open)
Dalla barra laterale su PC o iPad, cliccando sul pulsante dedicato `#f-fullscreen`:
- Viene applicata la classe `body.desktop-fullscreen-open`.
- `#full` si allarga a coprire il 100% dello schermo attraverso una transizione FLIP (First, Last, Invert, Play)
  hardware-accelerata.
- Lo sfondo diventa opaco e profondo, le dimensioni della copertina e dei testi si amplificano per
  una visualizzazione perfetta a distanza (modalità festa o TV multimediale).
- Premendo nuovamente `#f-fullscreen` o il tasto Esc sulla tastiera, il player ritorna docile nella barra laterale.

4.7 Transizioni Cinematiche Senza Scatti né Morphing Tramite GPU
Grazie alla totale unificazione in un unico nodo DOM:
- Non vi è alcuna misurazione forzata via script durante l'animazione, scongiurando il fenomeno del "layout thrashing".
- Non si verificano disallineamenti tra testo e copertina: il browser interpola contemporaneamente
  le posizioni relative di tutti i nodi figli nello stesso fotogramma di rendering.
- L'intero processo consuma meno dell'1% di CPU, mantenendo il dispositivo fresco e preservando l'autonomia.

====================================================================================================
CAPITOLO 5: INVENTARIO ONNICOMPRENSIVO DI TUTTI I CONTROLLI, BOTTONI E COMPONENTI
====================================================================================================
Questo capitolo documenta esaustivamente ogni singolo pulsante, slider, indicatore, campo di testo,
icona e componente visivo presente nell'intera applicazione.

5.1 Header Superiore Unificato e Strumenti di Testa
- **Contenitore Header Unificato (`#header-unified`)**:
  - Posizionato come elemento sticky in cima alla pagina (`top: 0; z-index: 80`).
  - Struttura in vetro satinato Liquid Glass con pattern SVG di strumenti musicali in trasparenza (`.instruments-bg`).
  - Azione Click su Logo: esegue uno scorrimento fluido istantaneo verso l'inizio della libreria brani.
  - Azione Click sull'Area Header: esegue il cambio ciclico del tema visivo (Scuro -> Chiaro -> Automatico)
    con transizione a dissolvenza incrociata.
- **Pulsante Importa File Audio (`#btn-import` collegato all'input file `#fl-in`)**:
  - Icona: SVG vettoriale raffigurante una cartella multimediale con segno `+`.
  - Attributi Input: `type="file" multiple accept="audio/*,.mp3,.m4a,.aac,.flac,.wav,.ogg,.webm"`.
  - Funzione associata: apre il file picker di sistema (Esplora File di Windows, Finder di macOS, File di iOS/Android)
    consentendo la selezione di centinaia di brani contemporaneamente.
  - Supporta nativamente anche il trascinamento (drag and drop) di file o intere cartelle direttamente
    sulla schermata.
- **Pulsante Cloud Google Drive (`#btn-gdrive-main`)**:
  - Icona: Logo ufficiale geometrico a tre colori di Google Drive.
  - Funzione associata: apre la finestra modale per connettere l'account Google, sfogliare le cartelle
    cloud e importare la musica in streaming.
- **Selettore di Ordinamento Libreria (`#sort-sel`)**:
  - Menu a tendina a pillola Liquid Glass.
  - Opzioni disponibili:
    1. `Per Nome`: ordina alfabeticamente per Titolo (A-Z).
    2. `Per Artista`: raggruppa alfabeticamente per Autore.
    3. `Per Album`: ordina per titolo della raccolta discografica.
    4. `Data Aggiunta`: dispone i brani inseriti più di recente in cima.
    5. `Durata`: ordina dai brani più lunghi ai più corti.
- **Pulsante Riproduzione Casuale Totale (`#btn-shuf-all`)**:
  - Icona: due frecce incrociate (SVG Shuffle).
  - Funzione associata: mescola l'intera libreria visibile secondo l'algoritmo Fisher-Yates, azzera la coda
    e avvia immediatamente il primo brano selezionato.
- **Pulsante Filtro Preferiti (`#btn-fav-filter`)**:
  - Icona: Cuore stilizzato con bordo neon.
  - Stato attivo (`.on`): filtra istantaneamente la vista mostrando solo i brani contrassegnati con il cuore.

5.2 Barra di Ricerca, Cancellazione Istantanea e Filtri Chip
- **Input di Ricerca Testuale (`#q`)**:
  - Casella a pillola con icona lente d'ingrandimento e placeholder contestuale ("Cerca brano, artista, album...").
  - Funzione reattiva: ricerca live ad alta velocità (debounce a 40ms) comparando la query su titolo, artista,
    album, genere e nome originario del file.
- **Pulsante Cancella Ricerca (`#q-clear`)**:
  - Icona `x` circolare posizionata sul margine destro del campo di ricerca.
  - Visibilità condizionale: compare unicamente quando il campo contiene caratteri; cliccandolo azzera la query
    e ripristina la visualizzazione della libreria completa con un solo tocco.
- **Barra Chip Orizzontali per Mood e Generi**:
  - Contenitore a scorrimento orizzontale touch (`.mood-scroll-container`):
    - Chip Mood: "⚡ Energetica", "🌙 Rilassante", "💪 Allenamento", "🎯 Focus / Studio", "🎉 Party".
    - Chip Generi Musicali: Pop, Rock, Hip-Hop / Rap, Electronic / EDM, Jazz, Classica, Heavy Metal, R&B, Reggae, Ambient, Folk.
  - Toccando un chip, l'algoritmo filtra le canzoni combinando i tag ID3 e le frequenze audio dominanti.
  - Un secondo tocco sul chip attivo deseleziona il filtro ripristinando la visualizzazione standard.

5.3 Barra di Navigazione Flottante Inferiore (.tabs)
Posizionata a `bottom: calc(10px + env(safe-area-inset-bottom, 0px))`, centrata orizzontalmente come
una capsula fluttuante in vetro satinato:
- **Indicatore Liquido Scivolante (`.tabs-indicator`)**:
  - Capsula luminosa interna che scivola orizzontalmente posizionandosi dietro il tab attivo con curva
    cinematica naturale (`cubic-bezier(0.18, 1, 0.32, 1)`).
- **Tab 1: Brani (`#tab-songs`)**:
  - Icona note musicali; visualizza la libreria completa di tutte le tracce caricate.
- **Tab 2: Playlist (`#tab-pl`)**:
  - Icona cartella/raccolta; visualizza l'elenco delle playlist create dall'utente e i mix automatici.
- **Tab 3: Coda (`#tab-queue`)**:
  - Icona elenco d'attesa con badge numerico indicante quanti brani sono pronti per la riproduzione.
- **Tab 4: Ascolti (`#tab-rec`)**:
  - Icona cronometro/orologio; mostra la cronologia degli ultimi 90 brani riprodotti con data e ora.

5.4 Righe Canzoni nella Libreria (.row) ed Indicatori di Stato
Ogni canzone presente nell'elenco è rappresentata da una riga `.row[data-id="..."]`:
- **Miniatura Copertina (`.row-cov`)**:
  - Quadrato arrotondato (44x44 pixel, raggio 10px).
  - Mostra l'immagine estratta dal file; se non presente, visualizza un gradiente astratto coordinato.
- **Badge Google Drive (`.ph-gdrive` / `.gdrive-track-badge`)**:
  - Piccola icona distintiva per i brani cloud. Mostra una spunta verde se il brano è già stato scaricato
    nella memoria offline del dispositivo.
- **Metadati Canzone (`.row-title`, `.row-sub`)**:
  - Titolo formattato in grassetto; nome dell'artista e dell'album separati da un punto mediano stilizzato (`•`).
- **Indicatore di Canzone in Riproduzione (`.row.active`)**:
  - La riga attiva si illumina con un bordo sottile nel colore d'accento del brano (`--acc`) e mostra
    un'animazione grafica ad onde sonore che pulsa a tempo di musica.
- **Pulsante Preferito Diretto (`.row-fav`)**:
  - Icona cuore: se premuta, aggiunge o rimuove istantaneamente il brano dai preferiti aggiornando il database.
- **Pulsante Opzioni Aggiuntive (`.more`)**:
  - Icona con tre puntini verticali (`⋮`); apre il menu contestuale inferiore con tutte le azioni avanzate.

5.5 Meccanismo di Azione Swipe sulle Righe (Coda ed Eliminazione)
Trascinando orizzontalmente una riga con il dito:
- **Swipe verso Destra (Aggiungi alla Coda)**:
  - Lo sfondo si riempie morbidamente di verde smeraldo brillante (`#10b981`).
  - L'icona coda e il testo "In coda" compaiono gradualmente; nessun box o riquadro smussato staccato:
    il colore abbraccia armoniosamente l'intera campitura della riga.
  - Al superamento della soglia (circa 65px), un feedback aptico scatta e al rilascio il brano viene accodato
    mostrando una notifica toast.
- **Swipe verso Sinistra (Elimina Brano)**:
  - Lo sfondo si colora di rosso scarlatto intenso (`#ef4444`).
  - Compare l'icona cestino con la dicitura "Elimina".
  - Al rilascio oltre la soglia, il sistema richiede una rapida conferma e purga definitivamente il brano.

5.6 Schermata e Funzionalità della Sezione Playlist
- **Pulsante Crea Nuova Playlist (`#btn-new-pl`)**:
  - Icona `+` con dicitura "Nuova Playlist". Apre una finestra di dialogo Liquid Glass per digitare il nome.
- **Pulsante Importa da Spotify (`#btn-import-spotify`)**:
  - Permette di incollare il link di una playlist o album di Spotify per ricostruirla automaticamente.
- **Card Playlist Orizzontali (`.pl-card`)**:
  - Copertina a mosaico composta dalle prime quattro copertine dei brani inclusi.
  - Titolo della playlist, conteggio tracce e durata totale in ore e minuti.
- **Pulsante Download Offline Playlist Drive (`#pl-dl-drive`)**:
  - Compare se la playlist contiene tracce di Google Drive non ancora scaricate, permettendo di scaricarle
    tutte con un solo clic per l'ascolto senza connessione internet.

5.7 Schermata e Gestione della Coda di Riproduzione
- **Elenco Brani in Coda (`.queue-row`)**:
  - Visualizzazione ordinata dei brani pronti per essere suonati.
- **Maniglia di Riordino Drag-and-Drop (`.drag-handle`)**:
  - Icona con barre orizzontali: afferrandola (sia con il mouse che con il touch), permette di trascinare
    la canzone in alto o in basso per modificare l'ordine d'ascolto in tempo reale.
- **Pulsante Svuota Coda (`#btn-clear-queue`)**:
  - Cancella tutti i brani futuri lasciando attiva unicamente la traccia corrente.

5.8 Schermata Cronologia Recenti e Filtro Preferiti
- **Elenco Cronologico (`.rec-row`)**:
  - Mostra la sequenza temporale degli ultimi 90 ascolti con orario relativo (es. "5 minuti fa", "Ieri").
- **Pulsante Svuota Cronologia (`#btn-clear-rec`)**:
  - Azzera l'archivio della cronologia liberando lo spazio in `localStorage`.

5.9 Controlli Dettagliati del Player Unificato (Header, Scrubbing, Trasporto, Sub-Bar)
All'interno dell'elemento unificato `#full`:
- **Pulsante Riduci a Mini Bar (`#fc`)**:
  - Icona chevron rivolta verso il basso.
  - Su smartphone: fa collassare fluidamente `#full` nella mini bar inferiore.
  - Su PC/iPad: chiude la barra laterale stazionaria riducendola alla mini bar.
- **Pulsante Schermo Intero Desktop (`#f-fullscreen`)**:
  - Compare su schermi grandi: commuta tra la barra laterale da 1/3 e la modalità full-screen totale.
- **Pulsante Localizza Brano Corrente (`#fc-locate`)**:
  - Chiude temporaneamente la schermata ed esegue uno scroll rapido della libreria per mostrare dove si trova
    la canzone che sta suonando in questo momento.
- **Maniglia Superiore di Trascinamento Mobile (`.sheet-drag-handle`)**:
  - Barra orizzontale arrotondata in cima al player, intuitiva per il trascinamento verso il basso.
- **Maniglia Docking Desktop (`#sidebar-dock-handle`)**:
  - Maniglia per afferrare la barra laterale su schermi grandi e spostarla a sinistra o a destra.
- **Contenitore Copertina Grande (`#full-cov-wrap`)**:
  - Immagine quadrata ad alta risoluzione con angoli arrotondati e riflessi tridimensionali.
  - Sfondo diffuso con copertina sfocata a 50px (`.cov-ambient`).
  - Toccando la copertina: attiva la **Zen Mode** (dissolve controlli e barre per lasciare solo la musica e l'arte).
  - Swipe orizzontale sulla copertina: esegue lo skip traccia (avanti o indietro) con animazione elastica a scheda.
- **Area Metadati Principali (`.meta-wrap`)**:
  - Titolo canzone (`.full-title`) con animazione di scorrimento marquee se il testo supera i bordi.
  - Artista (`.meta-art`), punto separatore (`.meta-dot`) e Nome Album (`.meta-alb`).
- **Scrubber Barra di Avanzamento (`.seek-wrap` & `#seek`)**:
  - Slider continuo personalizzato con riempimento colorato nel colore d'accento del brano.
  - Tempo trascorso (`#t1`, es. `2:15`) e tempo rimanente (`#t2`, es. `-1:45`).
  - Supporta lo scorrimento continuo con il dito (scrubbing) senza produrre disturbi sonori.
- **Controlli Primari di Trasporto (.main-ctl)**:
  - Pulsante Shuffle Casuale (`#fs`): attiva/disattiva la riproduzione in ordine casuale.
  - Pulsante Traccia Precedente (`#fp`): riavvia il brano o torna al precedente se premuto nei primi secondi.
  - Pulsante Centrale Play / Pausa (`#fy`): grande pulsante circolare con riflesso di luce e alone neon reattivo.
  - Pulsante Traccia Successiva (`#fn`): avanza istantaneamente al brano successivo.
  - Pulsante Ripetizione (`#fr`): gestisce 3 stati con badge integrato (`Off`, `ALL` ripeti tutti, `1` ripeti traccia).
- **Barra Controlli Secondari (.player-sub-bar)**:
  - Pulsante Preferito (`#ff`): aggiunge o rimuove il brano dai preferiti salvando lo stato.
  - Pulsante Metti in Coda (`#fq`): accoda una copia del brano in cima alla sequenza di riproduzione.
  - Pulsante Aggiungi a Playlist (`#fl`): apre il selettore per inserire il brano in una playlist.
  - Pulsante Selettore Velocità (`#fsp`): mostra il moltiplicatore (`1.0x`, `1.25x`, `1.5x`, `2.0x`, `0.75x`).
  - Pulsante Sleep Timer (`#fz`): apre la finestra per impostare il timer di autospegnimento.
  - Pulsante Equalizzatore Multibanda (`#feq`): apre il modulo con i cursori di frequenza a 10 bande.
  - Pulsante Download Offline Drive (`#fdl`): scarica il brano da Google Drive nella memoria locale permanente.
  - Pulsante Mostra Testi (`#flyr`): commuta la vista tra la copertina dell'album e i testi sincronizzati.
  - Pulsante Informazioni Traccia (`#fi`): visualizza dettagli tecnici su codec, bitrate, dimensione file e campionamento.

5.10 Sezione Testi Sincronizzati (Lyrics Karaoke) e Toolbar di Sincronizzazione
- **Contenitore Testi (`#full-lyrics-container`)**:
  - Sostituisce l'area copertina quando il pulsante `#flyr` è attivo.
  - I testi scorrono verticalmente in tempo reale: la strofa cantata in quel secondo si illumina di bianco
    brillante e aumenta leggermente di dimensione (`.lyrics-line.active`), mentre le strofe passate e future
    rimangono semitrasparenti.
  - Toccando una strofa qualsiasi del testo: il brano salta istantaneamente a quel secondo preciso.
- **Toolbar Regolazione Sincronizzazione (`#full-lyrics-toolbar`)**:
  - Pulsante Anticipa (`#btn-lyr-minus`): sposta i testi indietro di 0.5 secondi.
  - Badge Offset (`#lyr-offset-val`): mostra lo sfasamento applicato (es. `+1.0s`, `0.0s`); toccandolo si azzera l'offset.
  - Pulsante Ritarda (`#btn-lyr-plus`): sposta i testi in avanti di 0.5 secondi.
  - Pulsante Cambia Testo (`#btn-lyr-alt`): esegue una ricerca online di versioni o formati alternativi del testo.

5.11 Finestra Modale Equalizzatore Grafico Multibanda
- Cursori verticali ad alta precisione per 10 bande di frequenza:
  `32Hz`, `64Hz`, `125Hz`, `250Hz`, `500Hz`, `1kHz`, `2kHz`, `4kHz`, `8kHz`, `16kHz`.
- Escursione da `-12 dB` a `+12 dB` per ciascuna banda.
- Preset audio selezionabili con un tocco: Flat, Bass Boost, Rock, Pop, Elettronica, Jazz, Voce, Acustica.
- Interruttore generale On/Off con rampa di attenuazione automatica per scongiurare pop acustici.

5.12 Finestra Modale Sleep Timer (Spegnimento Programmato)
- Opzioni selezionabili: `15 minuti`, `30 minuti`, `45 minuti`, `60 minuti`, `A fine brano`.
- Negli ultimi 10 secondi prima dello spegnimento, il volume si abbassa progressivamente con un morbido
  fade-out per accompagnare l'utente al sonno senza interruzioni traumatiche.

5.13 Finestra Modale Google Drive (Accesso, Esplorazione e Selezione)
- Permette di accedere tramite Google Identity Services, navigare la struttura delle cartelle del proprio Drive
  e selezionare file audio o intere cartelle con un clic ("Seleziona tutto").

5.14 Menu Contestuali Bottom Sheet (.sheet)
- Pannelli a scomparsa con angoli arrotondati che salgono dal basso dello schermo, consentendo operazioni
  mirate (modifica tag, inserimento in playlist, informazioni traccia, cancellazione).

5.15 Sistema Toast di Notifica a Pillola Flottante
- Notifica fluttuante `#toast` centrata nella parte superiore dello schermo.
- Non copre mai pulsanti essenziali ed è dismissibile istantaneamente tramite uno swipe verso l'alto con il dito.

5.16 Splash Screen di Avvio con Protezione Failsafe
- Schermata `#splash-screen` con logo animato "G MUSIC" e bagliore circolare ad anello.
- Failsafe a 1.5 secondi: garantisce che la schermata iniziale non rimanga mai bloccata anche in caso di rete lenta.

====================================================================================================
CAPITOLO 6: GESTURE ENGINE, FISICA TOUCH E FLUIDITÀ A 120 FPS
====================================================================================================

6.1 Tracciamento Vettoriale Touch e Discriminazione Assi X/Y
Il motore touch su `#full` implementa un sistema di calcolo vettoriale avanzato per discernere
le intenzioni dell'utente fin dai primi millisecondi di contatto:
- All'evento `touchstart`, il sistema memorizza le coordinate iniziali:
  `fullTouchStartX = t.clientX; fullTouchStartY = t.clientY; fullTouchLastTime = performance.now();`
- Durante i primi 6-8 pixel di escursione (`dx = curX - startX`, `dy = curY - startY`):
  - Se `|dx| > 8` e `|dx| > |dy| * 0.85`: Il gesto viene classificato come Orizzontale (`fullGesture = 'horizontal'`).
  - Se `dy > 6` e `dy > |dx| * 0.75`: Il gesto viene classificato come Verticale verso il basso (`fullGesture = 'vertical'`).
  - Se `fullEl.classList.contains('player-mini')` e `dy < -20`: Il gesto viene riconosciuto come swipe verso l'alto
    per espandere la barra, attivando immediatamente `expandPlayer()`.
- Una volta assegnato il tipo di gesto, il browser chiama `e.preventDefault()` solo se necessario,
  garantendo zero conflitti con lo scorrimento nativo della pagina.

6.2 Swipe Orizzontale Elastico per Skip Traccia
Nel player a schermo intero (`.player-full`):
- Quando `fullGesture === 'horizontal'`, la scheda attiva della copertina `.cov-wrap` e i metadati `.meta-wrap`
  seguono il dito in tempo reale con accelerazione GPU:
  `activeCard.style.transform = 'translate3d(' + dx + 'px, 0, 0)';`
- L'opacità della scheda si attenua progressivamente man mano che ci si avvicina ai bordi del display:
  `activeCard.style.opacity = Math.max(0.2, 1 - (|dx| / (window.innerWidth * 0.85))).toFixed(2);`
- Al rilascio (`touchend`):
  - Se `|dx| >= 32px` oppure la velocità di slancio (`fullTouchVelocity`) supera `0.20 px/ms`:
    Viene chiamata `executeTrackSwipe(isNext)`. La traccia corrente scivola fuori dallo schermo,
    viene caricata la nuova canzone e la nuova scheda entra dal lato opposto con una curva di rientro
    cinematica elastica (`cubic-bezier(0.18, 1, 0.32, 1)`) in 240 millisecondi.
  - Se lo spostamento è inferiore alla soglia:
    La scheda corrente ritorna elasticamente alla posizione centrale (`translate3d(0, 0, 0)`) in 220ms.

6.3 Chiusura Fluida dal Basso verso l'Alto e dall'Alto verso il Basso
Nel player a schermo intero:
- Quando l'utente trascina il dito verso il basso (`fullGesture === 'vertical'` con `dy > 0`):
  L'INTERO elemento `#full` trasla verticalmente verso il basso seguendo il dito:
  `fullEl.style.transform = 'translate3d(0, ' + dy + 'px, 0)';`
  Tutti i componenti (copertina, titolo, comandi, testi, sfondo della lampada a lava) si muovono
  all'unisono come un solo corpo vivente, senza alcuno sfasamento o deformazione.
- Al rilascio (`touchend`):
  - Se `dy > 60px` o la velocità verso il basso (`fullTouchVelocityY`) supera `0.25 px/ms`:
    Viene erogato un impulso aptico medio (`hapticFeedback('medium')`), lo stile inline `transform` viene
    azzerato e viene chiamata `collapsePlayer()`. `#full` esegue la sua transizione CSS continua
    restringendosi e posizionandosi come la mini-bar flottante in basso a 70px di altezza.
  - Se l'utente rilascia prima della soglia:
    Il player scatta morbidamente tornando in cima (`translate3d(0, 0, 0)`) in 250ms con curva naturale.

6.4 Espansione Naturale dalla Mini Bar alla Schermata Completa
Quando `#full` è nello stato mini-bar (`#full.player-mini`):
- Toccando un punto qualsiasi della barra (esclusi i tasti Play e Skip) oppure eseguendo uno swipe verso l'alto:
  Viene richiamata `expandPlayer()`.
- L'elemento `#full` perde `.player-mini` e acquisisce `.player-full`:
  Grazie alla transizione CSS centralizzata su `top`, `bottom`, `left`, `right`, `height`, `border-radius`,
  la pillola si espande contemporaneamente verso l'alto (fino a `top: 0`) e verso il basso (fino a `bottom: 0`).
- La copertina cresce fluidamente da 48px a 280-380px al centro; il titolo e i pulsanti scorrono nelle loro
  posizioni a pieno schermo; la barra di avanzamento e i tasti secondari compaiono in dissolvenza.
- L'intera transizione dura 450 millisecondi ed è eseguita al 100% dal motore grafico hardware della GPU.

6.5 Sistema di Docking Trascinabile della Barra Laterale (Drag & Drop 2D)
Su iPad e PC desktop (quando `isLargeScreen()` è attivo):
- La maniglia `#sidebar-dock-handle` posta in cima alla barra laterale consente il trascinamento orizzontale.
- Durante il drag, compaiono due dropzone traslucide illuminate sui bordi dello schermo ("Posiziona a sinistra"
  e "Posiziona a destra").
- Rilasciando la maniglia in prossimità di una dropzone, la barra laterale si ancora istantaneamente
  al lato selezionato, aggiornando le variabili di layout e riorganizzando automaticamente lo spazio
  dei contenuti a 2/3.

6.6 Motore Aptico Multi-Piattaforma (iOS Haptic Engine & Android Vibration API)
La routine `hapticFeedback(pattern)` fornisce un riscontro tattile realistico e immersivo:
- Su dispositivi Android e browser con supporto a `navigator.vibrate`:
  - `light`: impulso microscopico da 12ms per tap su pulsanti standard.
  - `medium`: impulso deciso da 22ms per skip traccia, preferito o aggancio docking.
  - `success`: doppio impulso coordinato `[15ms, 40ms, 25ms]` per completamento importazioni o download.
  - `delete`: impulso profondo da 35ms per eliminazione brani.
- Su dispositivi iOS/iPadOS:
  - Sfrutta micro-trigger aptici su elementi nativi simulati per restituire la sensazione di un interruttore
    fisico sotto il vetro del display.


====================================================================================================
CAPITOLO 7: MOTORE AUDIO, WEB AUDIO API ED ELABORAZIONE DEL SEGNALE
====================================================================================================

7.1 Pipeline Audio Ibrida HTML5 & Web Audio API
L'architettura audio di G MUSIC combina la stabilità a basso consumo dell'elemento `<audio>` con
la potenza computazionale dell'API Web Audio:
- Quando viene caricato un brano, la sorgente binaria (`Blob URL` locale o streaming Drive) viene
  assegnata a `au.src`.
- Al primo tocco dell'utente, viene istanziato un contesto globale `AudioContext` (con frequenza di campionamento
  standard a 44100Hz o 48000Hz).
- Il segnale sonoro viene estratto tramite `createMediaElementSource(au)` e instradato attraverso una catena
  di nodi audio modulari:
  `MediaElementSource` -> `10x BiquadFilterNodes (EQ)` -> `BassBoost Gain/Filter` -> `StereoPannerNode` -> `AnalyserNode` -> `AudioDestination`.

7.2 Equalizzatore a 10 Bande BiquadFilterNode
Le 10 bande dell'equalizzatore corrispondono alle frequenze acustiche standard ISO:
1. `32 Hz`: Sub-bassi profondi (vibrazione sismica);
2. `64 Hz`: Basso cassa e percussioni primarie;
3. `125 Hz`: Corpo del basso elettrico e calore degli strumenti;
4. `250 Hz`: Frequenze basse della voce maschile e transizione ritmica;
5. `500 Hz`: Frequenze medie piene, pianoforte, chitarre acustiche;
6. `1 kHz`: Presenza vocale principale e chiarezza degli ottoni;
7. `2 kHz`: Attacco e definizione del rullante, articolazione della voce;
8. `4 kHz`: Dettaglio brillantezza chitarre e strumenti a corda;
9. `8 kHz`: Piatti della batteria, sibilanti vocali ad alta fedeltà;
10. `16 kHz`: "Aria" e trasparenza acustica ad altissima frequenza.
Ogni banda è controllata da un filtro Biquad con guadagno modificabile in tempo reale da -12dB a +12dB.
I cambi di preset utilizzano rampe lineari (`linearRampToValueAtTime`) di 40ms per impedire qualsiasi click digitale.

7.3 Spazializzazione Sonora 3D & Bass Boost Dinamico
- **Spatializer 3D**: Sfrutta le coordinate stereo tridimensionali per allargare il fronte sonoro
  in cuffia, creando una percezione di profondità e spazialità tipica delle sale da concerto.
- **Dynamic Bass Boost**: Un filtro passa-basso con curva armonica risonante sui 60-90Hz che esalta
  le basse frequenze senza distorcere le voci medie o gli strumenti acustici.

7.4 Prevenzione di Pop e Crack tramite Dissolvenze Incrociate (Smooth Fades)
Qualsiasi interruzione, cambio traccia, riavvolgimento o messa in pausa attiva una rampa di volume
impercettibile (15-25ms):
- Evita il salto istantaneo della forma d'onda dal valore corrente a zero, azzerando completamente
  i classici rumori di "pop" o "click" udibili in altoparlanti e cuffie.

7.5 Visualizzatore Spettro Sonoro Real-Time su Canvas (FFT AnalyserNode)
L'`AnalyserNode` configurato con dimensione FFT a 256 campioni estrae in tempo reale le frequenze:
- I dati vengono processati da una routine di rendering a 60 FPS che disegna barre d'onda fluide
  sul canvas dell'equalizzatore o nelle miniature attive della libreria.

7.6 Gestione Audio in Background su iOS/Safari (Loop Audio Session Hack)
Per impostazione predefinita, il browser Safari su iOS interrompe la sessione audio e iberna la web app
quando una traccia termina naturalmente (`ended` event) con lo schermo bloccato.
G MUSIC risolve brillantemente questo problema impostando costantemente `au.loop = true`.
Un timer ad alta precisione monitora `currentTime`: quando il brano si trova a circa 150ms dalla fine,
lo script carica e fa partire la traccia successiva in modo controllato, mantenendo la sessione audio
sempre attiva e consentendo l'ascolto infinito a schermo spento senza interruzioni.

7.7 Integrazione Avanzata MediaSession API (Lockscreen & Control Center)
La funzione `updateMediaSessionMetadata(s)` comunica con il sistema operativo:
- Titolo, Artista e Album vengono trasmessi alla schermata di blocco di iPhone, Apple Watch, Android,
  widget multimediale di Windows e macOS.
- La copertina viene convertita e trasmessa in array multi-risoluzione (fino a 512x512 PNG).
- Supporto completo ai pulsanti hardware e remoti: Play, Pausa, Traccia Successiva, Traccia Precedente,
  Scrubbing della barra temporale con aggiornamento del `playbackState` e del `positionState`.

====================================================================================================
CAPITOLO 8: INTEGRAZIONI ESTERNE, CLOUD E SERVIZI TERZI
====================================================================================================

8.1 Integrazione Google Drive (OAuth 2.0 & Drive REST API v3)
L'applicazione permette di collegare direttamente il proprio spazio Google Drive personale:
- Autenticazione conforme agli standard OAuth 2.0 tramite `google.accounts.oauth2.initTokenClient`.
- Richiesta di permessi strettamente confinata all'ambito `https://www.googleapis.com/auth/drive.readonly`
  (sola lettura dei file multimediali, totale sicurezza per i file dell'utente).
- Esploratore cartelle integrato che permette di selezionare un'intera cartella o singoli file audio.

8.2 Streaming Audio Cloud In-Memory Diretto (Senza Download Forzato)
A differenza di altre app che scaricano e intasano la memoria locale del telefono:
- I brani di Google Drive vengono riprodotti in streaming diretto in memoria:
  - Viene inviata una richiesta `fetch` con header `Authorization: Bearer [token]` all'endpoint Drive v3:
    `https://www.googleapis.com/drive/v3/files/[id]?alt=media`.
  - Il flusso binario viene trasformato al volo in un Object URL temporaneo (`URL.createObjectURL(blob)`).
  - I tag ID3 e la copertina vengono letti al volo in RAM.
  - Nessun dato viene scritto permanentemente su IndexedDB senza l'esplicita volontà dell'utente.

8.3 Download e Gestione Offline Selettiva dei File Drive
Se l'utente desidera ascoltare brani di Drive senza consumare traffico dati:
- Può premere il pulsante dedicato "Scarica offline" (`#fdl` o pulsante nella playlist).
- Il blob audio viene allora memorizzato permanentemente nel database locale `txAudio`.
- Il brano assume il badge verde con la spunta cloud (`SVG_CLOUD_CHECK`), diventando ascoltabile
  anche in modalità aereo.
- Un tocco successivo consente di eliminare il download locale liberando memoria istantaneamente.

8.4 Scraper Serverless Spotify (Vercel Serverless Function api/spotify.js)
Il file `api/spotify.js` deployato su Vercel permette di incollare link a playlist o album Spotify:
- Lo script analizza l'embed pubblico Spotify estraendo la lista ordinata dei brani (titolo, autore, durata).
- G MUSIC importa la scaletta e cerca automaticamente le corrispondenze nella libreria locale o su Drive,
  permettendo di ricostruire le proprie playlist preferite con facilità.

8.5 Motore di Recupero e Parsing Testi Sincronizzati (LRC Engine)
- Il motore interroga database aperti di testi sincronizzati (quali LRCLIB).
- I file scaricati in formato `.lrc` vengono analizzati tramite espressioni regolari per estrarre:
  `[mm:ss.xx] Testo della riga cantata`.
- Vengono convertiti in array di oggetti JavaScript ordinati `{ time: secondi, text: stringa }` pronti
  per l'animazione karaoke sincrona.


====================================================================================================
CAPITOLO 9: PERSISTENZA DATI, STORAGE LOCALE E DATABASE
====================================================================================================

9.1 Database IndexedDB "GMusicDB" e Object Stores
Tutti i dati pesanti risiedono in un database relazionale/documentale locale `IndexedDB`:
- `audio`: Contiene gli oggetti binari dei file musicali (`id`, `blob`, `fileName`, `fileType`).
- `covers`: Memorizza le miniature e le copertine estratte in formato compresso per velocizzare
  il caricamento della libreria senza dover ri-leggere i metadati ogni volta.
- `playlists`: Salva le playlist con i loro identificatori univoci, nomi, timestamp e array ordinati di ID traccia.
- `settings`: Conserva configurazioni audio avanzate, curve EQ personalizzate e impostazioni PWA.

9.2 Gestione File Audio Locali (txAudio Storage)
L'importazione locale memorizza i file audio tramite transazioni atomiche:
```javascript
txAudio('readwrite', store => store.put({ id: trackId, blob: audioBlob, ... }));
```
Questo garantisce che un'eventuale chiusura improvvisa del browser non corrompa il database.

9.3 Cache delle Copertine Estratte (Covers Object Store)
Per evitare rallentamenti su librerie contenenti migliaia di brani:
- La prima volta che un brano viene scansionato da `jsmediatags`, l'immagine di copertina viene ridimensionata,
  convertita in Blob e salvata in `covers`.
- Ai successivi avvii, la visualizzazione della lista avviene a latenza zero attingendo direttamente
  dalla cache delle copertine.

9.4 LocalStorage: Configurazione, Preferiti, Coda, Stato Riproduzione
I dati leggeri e ad accesso immediato sono mantenuti in `localStorage`:
- `rec`: Array JSON contenente gli ID delle ultime 90 tracce ascoltate.
- `fav`: Set serializzato degli ID dei brani contrassegnati con il cuore.
- `gmusic_theme`: Preferenza del tema visivo (`dark`, `light`, `auto`).
- `spd`: Velocità di riproduzione corrente (default `1`).
- `rep`: Stato del ciclo di ripetizione (`0` = spento, `1` = tutti, `2` = traccia singola).
- `shuf`: Booleano per la riproduzione casuale attiva.
- `eqV`: Array di 10 valori numerici con i guadagni in decibel dell'equalizzatore.

9.5 Politica di Rimozione Pulita Totale (Zero Orfani)
Quando l'utente elimina un brano (`del(id)`):
- Il record audio viene rimosso da IndexedDB (`audio`);
- L'eventuale copertina orfana viene rimossa da IndexedDB (`covers`);
- L'ID della traccia viene purgato da tutte le playlist esistenti;
- Il brano viene eliminato dalla cronologia recenti e dai preferiti;
- Gli Object URL in memoria RAM vengono revocati (`URL.revokeObjectURL`) per liberare memoria.


====================================================================================================
CAPITOLO 10: PROGRESSIVE WEB APP (PWA), SERVICE WORKER & OFFLINE ENGINE
====================================================================================================

10.1 Service Worker (sw.js) e Strategie di Caching v151
Il file `sw.js` implementa il gestore della cache di versione:
- Versione Corrente della Cache: `gmusic-v151`.
- Strategia "Cache-First with Network Revalidation":
  - Tutte le risorse essenziali dell'interfaccia (`index.html`, icone, script ID3, manifest) vengono
    servite istantaneamente dalla cache locale anche in assenza totale di rete.
  - Al contempo, in background viene verificata la presenza di nuove versioni sul server.
  - All'aggiornamento della versione, le vecchie cache obsolete vengono purgate automaticamente
    durante l'evento `activate` (`caches.delete(key)`).

10.2 Web App Manifest e Configurazione Standalone
Il file `manifest.json` istruisce il sistema operativo su come avviare l'applicazione:
- `display: standalone`: nasconde barre degli indirizzi e controlli del browser, regalando un'esperienza
  indistinguibile da un'app nativa.
- `theme_color`: `#020713` (o chiaro a seconda del tema).
- Icone multi-dimensione ad alta risoluzione (192x192, 512x512 con supporto `maskable`).

10.3 Ciclo di Vita Offline e Re-Sincronizzazione
In caso di assenza di rete:
- L'app continua a riprodurre tutti i brani memorizzati localmente e quelli scaricati da Google Drive.
- I brani Drive presenti solo in streaming cloud mostrano un indicatore discreto e vengono temporaneamente
  saltati nella riproduzione con apposito toast informativo senza bloccare la coda musicale.


====================================================================================================
CAPITOLO 11: COMPATIBILITÀ MULTI-DISPOSITIVO E SCHERMI ADATTIVI
====================================================================================================

11.1 Ottimizzazioni per iPhone (Safe Areas, Notch, Home Bar)
- Pieno supporto a `env(safe-area-inset-bottom)` e `env(safe-area-inset-top)`: la barra inferiore
  dei tab e il mini-player galleggiano al di sopra dell'indicatore home di iOS senza sovrapposizioni.
- Disattivazione di rimbalzi sgraditi della pagina con `overscroll-behavior: none`.
- Blocco del doppio tap per zoom tramite gestione attiva degli eventi touch su elementi interattivi.

11.2 Ottimizzazioni per iPad (Split View, Multitasking, Layout 2/3 + 1/3)
- Riconoscimento dinamico dell'orientamento e delle dimensioni dello schermo (`isLargeScreen()`).
- In modalità orizzontale o schermo ampio, il layout si sdoppia:
  - 2/3 a sinistra: libreria canzoni, playlist, ricerca e controlli di gestione;
  - 1/3 a destra: player laterale stazionario completo con testi sincroni e copertina grandangolare.

11.3 Ottimizzazioni per Desktop (Mouse Hover, Scorciatoie, Sidebar Fissa)
- Supporto a rotellina del mouse senza scatti.
- Scorciatoie da tastiera intuitive:
  - `Spazio`: Play / Pausa;
  - `Freccia Destra`: Brano successivo (o avanti di 5s con Shift);
  - `Freccia Sinistra`: Brano precedente (o indietro di 5s con Shift);
  - `M`: Mute / Riattiva audio;
  - `F`: Toggle Preferiti.


====================================================================================================
CAPITOLO 12: SCHEMA COMPLETO DEI FILE, REGOLE ARCHITETTURALI E MANUTENZIONE
====================================================================================================

| NOME FILE                   | DESCRIZIONE E RESPONSABILITÀ                                                    |
| :-------------------------- | :------------------------------------------------------------------------------ |
| `index.html`                | Monolite applicativo: contiene HTML, CSS completo e tutta la logica JavaScript  |
| `sw.js`                     | Service Worker PWA: gestione della cache offline v151 e strategie di rete       |
| `manifest.json`             | Descrittore PWA: nome, icone, colori tema, orientamento e avvio standalone       |
| `jsmediatags.min.js`        | Libreria locale per la lettura e l'estrazione binaria dei tag ID3 da file audio |
| `api/spotify.js`            | Endpoint serverless Node.js (Vercel) per lo scraping dei metadati Spotify       |
| `vercel.json`               | File di configurazione per il deployment e instradamento su Vercel               |
| `icon.svg` / PNGs           | Risorse grafiche e icone dell'applicazione a varie risoluzioni                   |
| `PROJECT_CORE.txt` / `.md`  | Questa documentazione tecnica esaustiva e immutabile                            |

Regole d'Oro per la Manutenzione Futura:
1. NON reintrodurre mai elementi duplicati per la riproduzione: `#full` deve rimanere l'UNICO elemento vivente.
2. Non applicare mai trasformazioni o stili inline che vadano in conflitto con le transizioni CSS
   GPU-accelerate del player.
3. Mantenere sempre aggiornato il numero di versione della cache in `sw.js` ad ogni modifica di stile o logica.
4. Preservare l'architettura Vanilla priva di librerie esterne per preservare velocità ed efficienza.

====================================================================================================
                         FINE DELLA DOCUMENTAZIONE UFFICIALE PROJECT CORE
====================================================================================================


====================================================================================================
APPENDICE A: DIZIONARIO COMPLETO DELLE ICONE VETTORIALI SVG
====================================================================================================
Tutte le icone dell'interfaccia sono definite come stringhe costanti SVG inline ottimizzate,
azzerando le richieste HTTP di rete e garantendo nitidezza infinita su schermi Retina:

1. SVG_PLAY:
   - Poligono geometrico a triangolo equilatero orientato a destra (`viewBox="0 0 24 24"`),
     utilizzato per avviare o riprendere la riproduzione musicale.
2. SVG_PAUSE:
   - Doppia barra rettangolare verticale parallela con spigoli finemente smussati, utilizzata
     per sospendere temporaneamente la riproduzione.
3. SVG_NEXT / SVG_PREV:
   - Composizione di freccia triangolare combinata con barriera verticale d'arresto, utilizzata
     per avanzare al brano successivo o retrocedere a inizio traccia / brano precedente.
4. SVG_SHUF (Shuffle):
   - Due frecce sinuose intrecciate che si scambiano di quota, rappresentanti la modalità casuale.
5. SVG_REP (Repeat):
   - Frecce curvilinee continue in anello circolare chiuso, con supporto ai badge dinamici
     "ALL" (ripeti lista completa) e "1" (ripeti brano singolo in loop).
6. SVG_DOWN (Chevron Down):
   - Freccia angolare piegata verso il basso, impiegata nel pulsante `#fc` per collassare
     il player a tutto schermo nella mini bar o chiudere la barra laterale su desktop.
7. SVG_FULLSCREEN_EXPAND / SVG_FULLSCREEN_COLLAPSE:
   - Quattro frecce divergenti verso gli angoli esterni per espandere a tutto schermo, e convergenti
     verso l'interno per rientrare nella barra laterale docking da 1/3.
8. SVG_LOCATE:
   - Mirino a reticolo concentrico (`#fc-locate`) per individuare e mettere a fuoco la canzone
     corrente all'interno dell'elenco della libreria.
9. SVG_QUEUE_ADD:
   - Tre righe di testo stilizzate con simbolo `+` in basso a destra per accodare tracce.
10. SVG_PL (Playlist):
    - Note musicali con cartella per aggiungere un brano a una raccolta personalizzata.
11. SVG_HFULL / SVG_HOUT (Cuore Preferiti):
    - Cuore con riempimento pieno lucido (`SVG_HFULL`) e cuore a solo contorno (`SVG_HOUT`).
12. SVG_EQ (Equalizzatore):
    - Tre cursori verticali paralleli sfalsati indicanti le frequenze grafiche.
13. SVG_TM (Timer / Sleep):
    - Quadrante d'orologio a lancette per la programmazione dell'autospegnimento.
14. SVG_LYRICS:
    - Microfono o balloon di testo con onde vocali per l'attivazione dei testi karaoke.
15. SVG_INFO:
    - Lettera "i" racchiusa in cerchio riflettente per i dettagli audio e metadati.
16. SVG_GDRIVE_MINI / SVG_CLOUD_DOWNLOAD / SVG_CLOUD_CHECK:
    - Logo sagomato di Google Drive, nuvola con freccia verso il basso per il download offline
      e nuvola con spunta verde brillante per i brani già residenti in memoria locale.


====================================================================================================
APPENDICE B: MANUALE TECNICO DELLE FUNZIONI JAVASCRIPT CORE
====================================================================================================
Questo inventario documenta le funzioni JavaScript più importanti presenti in `index.html`:

1. load(id):
   - Funzione maestra per il caricamento e l'avvio di un brano.
   - Pulisce eventuali rampe di volume in corso (`clearFade()`), resetta flag e inserisce l'ID
     nella cronologia recente (`rec`).
   - Verifica la tipologia di schermo (`isLargeScreen()`) e dispone `#full` immediatamente
     nello stato corretto: barra laterale (`desktop-player-open`) su PC/iPad, o mini bar (`player-mini`)
     su smartphone.
   - Richiama `drawFull(true)` per aggiornare l'interfaccia, imposta i metadati MediaSession
     e chiama `playUrl()` per avviare il flusso sonoro.

2. playUrl(u):
   - Riceve l'URL audio (Blob locale o streaming cloud in RAM), assegna `au.src = u`, sblocca
     l'`AudioContext` se sospeso, avvia `au.play()` e gestisce le promesse di riproduzione asincrona
     gestendo con grazia eventuali restrizioni del browser su autoplay.

3. expandPlayer():
   - Trasforma `#full` dalla modalità ridotta alla modalità espansa.
   - Su desktop/iPad: assegna `body.desktop-player-open`, apre la barra laterale e aggiorna lo spazio
     occupato con `updateSidebarSpaceMode()`.
   - Su smartphone: rimuove `player-mini`, assegna `player-full` e `body.full-active`.
   - Chiama `drawFull(true)` e sincronizza la lampada a lava con `updateLavaRhythm()`.

4. collapsePlayer():
   - Esegue l'operazione inversa di riduzione.
   - Su desktop/iPad: se a schermo intero fisso, torna alla barra laterale; se nella barra laterale,
     chiude quest'ultima e fa comparire la mini-bar inferiore (`#full.player-mini`).
   - Su smartphone: rimuove `player-full` e `full-active`, aggiunge `player-mini` e `has-mini`.
   - Chiama `drawFull(true)`.

5. drawFull(force = false):
   - Esegue il rendering o l'aggiornamento incrementale di `#full`.
   - Se `!cur()` (nessuna canzone attiva), nasconde `#full` e ripulisce tutte le classi di stato.
   - Se gli elementi interni esistono già (`existingCov`), esegue un aggiornamento incrementale
     ad alta velocità (copertina, titolo, tempo, pulsanti Play/Pausa/Shuffle/Repeat/Lyrics)
     senza ri-scrivere l'HTML.
   - Se `#full` è vuoto (primo avvio), inietta il markup completo comprensivo di `.mini-bar`,
     `.bgc`, `.lava-lamp`, header, copertina, testi e barre strumenti.

6. tick():
   - Eseguita a intervalli regolari (circa ogni 150-250ms tramite eventi audio o RAF).
   - Calcola la percentuale di avanzamento `pct = (currentTime / duration) * 100`.
   - Aggiorna la larghezza della mini barra `#mprog.style.width = pct + '%'`.
   - Se `#full` è visibile e l'utente non sta attivamente trascinando lo scrubber (`!seeking`),
     aggiorna la seekbar `#seek.value`, il tempo trascorso `#t1` e il tempo rimanente `#t2`.
   - Monitora la sincronizzazione dei testi LRC evidenziando la riga corretta.

7. executeTrackSwipe(isNext):
   - Gestisce la fisica dello skip canzone orizzontale a schermo intero.
   - Fa scivolare fuori dallo schermo la copertina e il titolo della canzone corrente, chiama
     `next()` o `prev(true)`, carica i nuovi metadati e fa entrare la nuova scheda con rimbalzo elastico.

8. toggleDesktopFullscreen():
   - Calcola le geometrie di partenza (`getBoundingClientRect()`), inverte la classe
     `desktop-fullscreen-open` e applica una transizione FLIP continua per passare da 1/3 di schermo
     a 100% dello schermo senza salti visivi.

9. applyLavaCoverColors(coverSrc):
   - Campiona l'immagine dell'album via Canvas 64x64, quantizza le tinte ed esporta le variabili
     CSS `--acc`, `--mini-c1` .. `--mini-c4` per illuminare dinamicamente lo sfondo.

10. readTagsSmart(blob):
    - Interroga la libreria `jsmediatags` per estrarre tag ID3 e immagini APIC senza bloccare
      il Main Thread.

11. txAudio(mode, callback):
    - Wrapper asincrono per transazioni atomiche sicure su IndexedDB store `audio`.


====================================================================================================
APPENDICE C: CRONOLOGIA EVOLUTIVA DELLE VERSIONI RECENTI
====================================================================================================
- **v117 - v124**:
  - Introduzione del layout 2/3 + 1/3 per iPad e schermi grandi.
  - Implementazione dei riflessi di bordo speculari Liquid Glass e rimozione dei conflitti `transform !important`.
- **v125 - v134**:
  - Isolamento degli eventi pointer della barra laterale e ottimizzazione GPU a 120 FPS.
  - Eliminazione di traballamenti sul pulsante Play centrale e introduzione della maniglia docking 2D.
- **v135 - v145**:
  - Integrazione completa di Google Drive via OAuth 2.0 e streaming in memoria RAM.
  - Sistema testi LRC sincronizzati con toolbar per la regolazione manuale dell'offset temporale.
- **v150 - v151 (Stato Attuale)**:
  - RIFONDAZIONE ARCHITETTURALE TOTALE "UNIFIED LIVING PLAYER":
    - Eliminazione dell'elemento duplicato `#mini` e disattivazione del vecchio morphing problematico.
    - Centralizzazione di tutte le forme del player in un unico nodo vivente `#full`.
    - Transizioni GPU hardware-accelerate prive di scatti tra Mini Bar, Schermo Intero e Barra Laterale.
    - Chiusura a trascinamento naturale e skip orizzontale perfetto.
    - Aggiornamento della cache del Service Worker a `gmusic-v151`.

====================================================================================================
                        FINE DEL DOCUMENTO INTEGRALE — G MUSIC PROJECT CORE
====================================================================================================


---

### Aggiornamento v152: Eliminazione Sidebar, Barra Riproduzione e Schermata Canzone (Preparazione Nuova Barra)
- **Elementi Eliminati / Nascosti**:
  - Eliminata la barra laterale su iPad e desktop (`body.desktop-player-open`, dock handle e dropzone disattivati; `#main` ripristinato al 100% di larghezza continua).
  - Eliminata la barra della canzone in riproduzione (`#mini` e `#full.player-mini` disattivati, `body.has-mini` rimosso).
  - Eliminata la vecchia schermata della canzone a schermo intero (`#full` impostato a `display: none !important;`).
- **Elemento Sub-Bar Conservato a Vuoto / Dormiente**:
  - L'elemento `.player-sub-bar` (`#player-sub-bar`) con tutti i relativi pulsanti (`#ff` Like, `#fq` Coda, `#fl` Playlist, `#fsp` Velocità, `#fz` Timer, `#feq` EQ, `#fdl` Download Drive, `#flyr` Testi, `#fi` Info) è stato preservato intatto nel DOM e nel codice con la funzione `updateSubBar(s)`, pronto a vuoto per essere integrato nella nuova barra.
- **Audio Engine**:
  - Riproduzione audio, coda, preferiti e controlli di sistema MediaSession rimangono perfettamente attivi e funzionanti.


---

### Aggiornamento v153: Eliminazione Fisica Completa di Sidebar, Mini-Bar e Schermata Canzone
- **Eliminati Fisicamente dal DOM e dal Codice**:
  - Rimossi completamente dal file i nodi HTML: `<div id="mini">`, `<div id="full">`, `<div id="lava-detach-stage">`, `<div id="sidebar-dock-dropzone-left">`, `<div id="sidebar-dock-dropzone-right">`.
  - Rimossi i listener di swipe/drag e le funzioni legacy del player/sidebar/zen mode.
  - La libreria (#main) opera a pieno schermo senza restrizioni di larghezza.
- **Elemento Sub-Bar Conservato Pulito nel DOM**:
  - Il nodo `<div id="player-sub-bar" class="player-sub-bar">` con tutti i suoi 9 pulsanti (#ff, #fq, #fl, #fsp, #fz, #feq, #fdl, #flyr, #fi) è mantenuto intatto come elemento standalone a vuoto/non utilizzato, pronto per essere integrato da zero nella nuova barra richiesta dall'utente.
- **Audio Engine Intatto**:
  - La riproduzione dei brani, l'avanzamento, la coda e i controlli multimediali continuano a funzionare regolarmente.


---
## AGGIORNAMENTO SISTEMA DI RIPRODUZIONE UNIFICATO (#np-bar) [v154]
1. **Architettura a elemento unico vivente (#np-bar)**:
   - Sostituisce la frammentazione tra mini-player e full-player precedenti con un unico elemento dinamico ad alte prestazioni.
   - Tre stati fluidi:
     - `mini`: Barra fluttuante posizionata direttamente sopra i tabs inferiori (bottom: calc(64px + safe-area)), altezza ~86px, bordi arrotondati 26px, gradiente miscelato dai colori della palette della copertina (--np-c1, --np-c2, --np-c3, --np-c4). A sinistra copertina quadrata 62x62px, al centro metadati titolo/artista con marquee lento, a destra tasto Pausa/Play seguito dal tasto Skip Avanti.
     - `full`: Vista a schermo intero (100vw x 100dvh). Sfondo con copertina sfumata moderatamente (blur 15px) + Lava Lamp retrostante con 5 blob organici a metaball SVG (#np-lava-goo) che pulsano dinamicamente a ritmo dei bassi via AudioAnalyser. Copertina centrale grande, metadati, barra di seek interattiva avanzata, controlli completi e sub-bar (#player-sub-bar).
     - `sidebar`: Su schermi grandi (>=820px di larghezza), la barra si espande in una sidebar laterale ancorabile con maniglia superiore di trascinamento (#np-dock-handle), anteprima dropzone a sinistra e a destra ("Rilascia qui per spostare a sinistra/destra") e pulsante per passare a tutto schermo.
2. **Scrubber / Seek Bar Interattivo di Precisione**:
   - Thumb a rettangolo arrotondato in stile Liquid Glass (12x22px con raggio 6px), che al tocco/trascinamento si espande delicatamente (20x28px con raggio 8px).
   - Durante il trascinamento il tempo e la barra si aggiornano visivamente in tempo reale senza toccare l'audio: la traccia salta solo ed esclusivamente al rilascio del dito/puntatore.
3. **Pulsanti Liquid Glass senza bordi**:
   - Stile borderless con effetto vetro smerigliato e alone luminoso di luce al tocco.
4. **Rimozione totale di vibrazioni e feedback aptico**:
   - Tutte le chiamate `navigator.vibrate`, taptic iOS e impulsi sonori aptici sono state completamente disattivate.
5. **Ripristino totale dello scrolling della rotellina del mouse**:
   - Risolto il conflitto di overflow tra `html` e `body`.


### AGGIORNAMENTO CORRETTIVO v155 (Ottimizzazione Mobile / iPhone & Fix Integrale)
1. **Rettangolo Seek Bar Orizzontale**:
   - Il thumb dello scrubber della traccia è stato riconfigurato in orientamento orizzontale (`26px x 10px`, che al tocco/trascinamento si espande a `36px x 14px`), centrato sull'asse della barra di riproduzione, eliminando l'orientamento verticale precedente.
2. **Ripristino Riproduzione Audio, Coda e Playlist**:
   - Risolto il blocco ricorsivo che arrestava l'esecuzione JavaScript durante il caricamento brani.
   - Aggiunto sblocco acustico sincrono al primo tocco per iOS/iPhone (`primeIOSAudio`), prevenendo `NotAllowedError` su Safari WebKit.
   - Eliminato il ritardo artificiale di 140ms nel cambio schede (`switchTab`), garantendo caricamento e rendering istantaneo delle playlist e della coda di riproduzione.
3. **Opacità 100% Assoluta del Riproduttore (Nessuna trasparenza né tocchi sottostanti)**:
   - Sia in versione mini barra, fullscreen o sidebar, `#np-bar` e i rispettivi sfondi possiedono un background solido e opaco al 100% (`background-color: #030712 !important;` e gradienti opachi `--np-c1-opaque` fino a `--np-c4-opaque`).
   - `pointer-events: auto !important;` e blocco dello scroll del documento (`body.np-locked-scroll`) impediscono qualsiasi tocco o visione accidentale della schermata e dei brani sottostanti.
4. **Sidebar proporzionata a 1/3 dello schermo con Animazione d'ingresso fluido**:
   - Su schermi desktop/tablet (>=820px), la sidebar laterale occupa esattamente 1/3 dello schermo (`width: calc((100vw - 36px) / 3)`).
   - L'interfaccia principale (`#main`, tabs, header) si ridimensiona automaticamente per occupare i 2/3 rimanenti (`body.np-sidebar-active`).
   - Introdotta animazione d'ingresso fluido con effetto molla (`@keyframes npSidebarPopRight` e `npSidebarPopLeft` con `cubic-bezier(0.16, 1, 0.3, 1)`).
5. **Importazione Locale Limitata Esclusivamente al Formato .MP3**:
   - Tutti gli input file locali hanno attributo `accept=".mp3,audio/mpeg"`.
   - La funzione `handleFiles` filtra rigorosamente i file rifiutando formati non .mp3 con notifica toast dedicata.


### Aggiornamento v157 - Perfezionamento Mobile iPhone, Controlli Riproduzione, Zen Mode, Scrubber e Isolamento Touch

1. **Rimozione dei quadrati/riquadri sotto i pulsanti nella schermata del brano**:
   - Azzerati completamente sfondi (`background: transparent !important`), bordi (`border: none !important`), ombre (`box-shadow: none !important`) e backdrop-filter da tutti i pulsanti del player espanso (`.np-ctl-btn`, `.np-top-btn`) e dalla barra secondaria (`#player-sub-bar .sub-btn`).
   - I pulsanti fluttuano puliti sopra lo sfondo fluido del brano, mantenendo micro-animazioni di scale al tocco.

2. **Scrubber orizzontale Liquid Glass con deformazione elastica al trascinamento**:
   - Il cursore della seek bar (`.np-seek-thumb`) e un rettangolo orizzontale arrotondato (larghezza 26px, altezza 10px).
   - Realizzato in stile Liquid Glass semi-trasparente (`rgba(255, 255, 255, 0.38)` con `backdrop-filter: blur(12px) saturate(180%)`).
   - Quando viene premuto e trascinato, reagisce dinamicamente: si deforma ed estende elasticamente nella direzione del movimento calcolando la velocita di scorrimento (`scaleX` fino a 1.35x e inclinazione `skewX`). Al rilascio ritorna alla forma neutra con animazione a molla.

3. **Modalita Zen / Focus organica**:
   - Rimossa ogni necessita di tasto separato: toccando qualsiasi punto "morto" (la copertina dell'album `#np-cover-box` o lo sfondo) nella schermata espansa, si attiva la modalita Zen.
   - I controlli di riproduzione, la barra del tempo e i pulsanti superiori sfumano dolcemente in trasparenza (`opacity: 0`), mentre la copertina dell'album si espande delicatamente al centro dello schermo. Un secondo tocco in un punto vuoto ripristina istantaneamente l'interfaccia completa.

4. **Ricollegamento Testi (Lyrics) sincronizzati**:
   - Il pulsante `#flyr` nella sotto-barra e collegato a `#np-lyrics-wrap` e `#full-lyrics-container`.
   - Alterna la visualizzazione tra la copertina dell'album e i testi del brano, mantenendo lo scorrimento karaoke sincronizzato in tempo reale tramite `tick()` e `updateLyricsProgress()`.

5. **Risoluzione Controlli Riproduzione (Shuffle, Loop, Play/Pausa)**:
   - **Shuffle**: Rimischia dinamicamente l'array dei brani a venire preservando il brano attualmente in ascolto in posizione 0, e al disinserimento ripristina la sequenza originale.
   - **Loop / Ripetizione**: Cicla correttamente tra 3 stati: Disattivato (`0`), Ripeti tutto (`1`, badge "ALL") e Ripeti singolo brano (`2`, badge "1").
   - **Play/Pausa e sincronizzazione icone**: L'icona SVG tra play e pausa si aggiorna istantaneamente sia al tocco sia tramite eventi nativi audio (`updatePlayState()` integrato con `updateNpControls()`), con priming per bypassare i blocchi audio di iOS WebKit.
   - **Avanzamento traccia (`next()`)**: Rispetta fedelmente la modalita di ripetizione (si ferma alla fine se rep e 0, ripete la traccia se rep e 2, cicla la coda se rep e 1).

6. **Separazione brani Google Drive e Locali (Deduplicazione Libreria)**:
   - Aggiunto un selettore filtro nella toolbar della libreria: `Tutti`, `Solo Locali`, `Solo Google Drive`.
   - In modalita `Tutti`, il motore rimuove automaticamente i duplicati basandosi sulla corrispondenza di titolo, artista e nome file, eliminando la presenza di copie doppie nella schermata Brani.

7. **Coda di Riproduzione e Swipe Rapido delle Tracce**:
   - La scheda Coda (`tab === 'q'`) visualizza con chiarezza: traccia in riproduzione, coda manuale dell'utente (`uq`) riordinabile, e brani successivi del catalogo, con pulsante per svuotare la coda.
   - Rimosso l'attrito eccessivo dello sticky-wall nelle righe dei brani: con uno swipe rapido verso destra (>= 80px) il brano viene immediatamente inserito in coda con notifica toast; con uno swipe verso sinistra (<= -80px) viene mostrato il dialogo di rimozione o cancellazione.

8. **Layout Mini Bar Ottimizzato**:
   - Eliminata ogni sovrapposizione tra pulsanti e metadati: in modalita mini, i pulsanti ausiliari (shuffle, repeat, prev) vengono esclusi dal layout (`display: none !important`), ancorando saldamente Play/Pausa e Skip all'estrema destra (`right: 14px`).
   - I testi di titolo e artista sono vincolati e terminano con ellissi prima dell'area dei controlli, con attivazione del marquee fluido se il testo eccede lo spazio disponibile.

9. **Isolamento Rigoroso dei Touch ed Opaque Player Screen**:
   - Il player a tutto schermo e al 100% opaco (`#0b0f17`), impedendo ogni trasparenza sui contenuti della libreria.
   - Quando la schermata canzone e aperta (`.np-state-full`), `document.body` riceve la classe `np-locked-scroll` che disabilita i pointer-events e il touch-action sulla libreria sottostante (`#main`).
   - Le gesture verticali di swipe sul player chiamano `e.preventDefault()` e `e.stopPropagation()`, garantendo che lo scorrimento verso il basso chiuda la schermata del brano senza muovere o scrollare minimamente la lista sottostante.

10. **Animazioni di Apertura e Chiusura Schermata Brano**:
    - Transizione a molla fluida: apertura dal basso verso l'alto (`@keyframes npFullOpen`) e chiusura morbida verso il basso (`@keyframes npFullClose`).


### Aggiornamento v158 - Risoluzione Rendering Libreria, Barra di Progresso Mini Bar, Testi Fluttuanti, Feedback Tasti e Swipe Skip Brano

1. **Risoluzione crash lista brani e ripristino rendering totale**:
   - Spostata la dichiarazione di `sourceFilter = 'all'` tra le variabili di stato globali iniziali, risolvendo l'errore di Temporal Dead Zone (`ReferenceError`) che interrompeva la funzione `render()`.
   - La lista brani, le playlist, la coda e la navigazione tra le schede sono nuovamente visibili e perfettamente funzionanti.

2. **Riposizionamento Mini Bar e risoluzione sovrapposizione con le schede**:
   - Posizionato `#np-bar.np-state-mini` a `bottom: calc(76px + env(safe-area-inset-bottom, 0px)) !important;`, garantendo uno stacco visivo pulito sopra la barra delle schede inferiori (`.tabs`) sia su iPhone che su desktop.
   - Aggiunto padding inferiore alla libreria (`padding-bottom: calc(180px + env(safe-area-inset-bottom, 0px))`) per consentire lo scorrimento di tutti i brani senza che l'ultimo rimanga coperto dalle barre.

3. **Barra di progressione visiva nella Mini Bar**:
   - Inserita una sottile barra di avanzamento (`.np-mini-progress` e `.np-mini-progress-fill`) di 3px al fondo della mini bar in riproduzione.
   - Non interagibile (`pointer-events: none`), con sfumatura del colore primario della copertina (`var(--np-c1, #38bdf8)`) che mostra in tempo reale la percentuale di riproduzione della canzone.

4. **Testi (Lyrics) fluttuanti senza riquadri e adattivi**:
   - Eliminati sfondi opachi, bordi, ombre e riquadri da `#np-lyrics-wrap` e `.full-lyrics-container`: i testi fluttuano liberi nello spazio della schermata.
   - Dimensionamento responsive: a tutto schermo presentano font ampio e disteso (`clamp(19px, 2.8vw + 10px, 28px)`), mentre nella barra laterale desktop adottano dimensioni compatte (`15px` / `18px`) perfettamente calibrate su 1/3 di schermo.
   - In modalita mini bar inferiore, i testi sono rigorosamente nascosti (`display: none !important;`).

5. **Colore testi sincronizzato con la tonalita media della copertina**:
   - Le righe dei testi inattive ereditano la tonalita della copertina tramite `var(--np-c1)` con opacita calibrata (0.65), mentre la riga attiva risalta in bianco puro con alone glow coordinato.

6. **Testi a scorrimento libero e Click-to-Seek**:
   - Lo scorrimento manuale dei testi disattiva temporaneamente l'auto-centraggio per 2.6 secondi, consentendo all'utente di scorrere e leggere liberamente l'intero testo.
   - Toccando qualsiasi riga con timestamp, la riproduzione salta istantaneamente a quel secondo del brano con notifica a schermo.

7. **Feedback visivo ultra-soddisfacente al tocco dei pulsanti**:
   - Micro-interazione visiva pura (senza vibrazioni): al tocco, i pulsanti Play/Pausa, Skip, Prev, Shuffle e Repeat eseguono un rimbalzo elastico a molla (`scale(0.80) -> scale(1.14) -> scale(1.0)`) con flash luminoso ed emissione glow radiale (`.np-btn-pop`).

8. **Ripristino e affidabilita del tasto Play**:
   - Revisionata la logica di `togglePlay()`: se nessun brano e caricato, avvia automaticamente la prima traccia del catalogo; in caso di URL audio scaduto o mancante, esegue il recupero asincrono immediato riavviando il playback senza blocchi.

9. **Trascinamento fluido della barra laterale (Dock Dragging)**:
   - Risolto il blocco della barra laterale durante il trascinamento: le coordinate seguono in tempo reale la posizione del dito/cursore partendo dall'esatto punto di presa (`--np-drag-x`, `--np-drag-y`), consentendo di spostare liberamente la miniatura tra destra e sinistra.

10. **Modalita Zen con Copertina al Centro, Titolo, Autore e Scrubber sotto**:
    - Toccando un punto vuoto a tutto schermo si attiva la modalita Zen: copertina (o testi) al centro dello schermo, mentre Titolo, Autore e barra di riproduzione interattiva si posizionano armoniosamente sotto di essa. I comandi ausiliari sfumano per un'estetica pulita.

11. **Skip canzone tramite scorrimento orizzontale della copertina**:
    - Implementato il cambio brano tramite swipe orizzontale sulla copertina: swipe a sinistra per il brano successivo, swipe a destra per il precedente, con animazione fluida di uscita e rientro a molla della card.


### Aggiornamento v159 - Risoluzione Tasto Pausa, Swipe Righe Brani, Layout Zen Mode Perfezionato, Rimozione Riquadri Mini Bar e Auto-Centraggio Testi

1. **Risoluzione definitiva del tasto Pausa/Play**:
   - Resa istantanea e sincrona la messa in pausa all'interno di `togglePlay()`: se l'audio e in esecuzione, invoca immediatamente `au.pause()` e aggiorna i controlli senza dipendere da blocchi asincroni.
   - Esclusi tutti i bottoni (`button, .np-ctl-btn, .np-lg-btn, .np-top-btn`) dall'intercettazione dei gesti in `touchmove`, eliminando il problema di WebKit iOS per cui un micro-movimento del dito abortiva l'evento di click.

2. **Ripristino dello Swipe Orizzontale sulle Righe dei Brani (Coda / Eliminazione)**:
   - Sostituito il vecchio controllo rigido che cancellava lo swipe dopo soli 4px verticali: ora il sistema attende 10px di movimento iniziale prima di discriminare la direzione. Se il movimento orizzontale e prevalente (`adx > ady * 1.1`), lo swipe viene attivato fluidamente.
   - Aggiunto `touch-action: pan-y !important;` sulle classi `.row` e `.row-track` per delegare l'asse orizzontale allo script senza interferenze del browser.
   - Soglia di completamento abbassata a 65px per un inserimento in coda (swipe destro) o cancellazione (swipe sinistro) rapido e naturale.

3. **Rimozione dei Riquadri dietro Play e Skip nella Mini Bar**:
   - Azzerati completamente sfondi (`background: transparent !important`), filtri sfocatura e bordi da `#np-play` e `#np-next` in modalita `.np-state-mini`.

4. **Distanziamento Mini Bar per eliminare ogni sovrapposizione**:
   - Portata l'altezza inferiore di `#np-bar.np-state-mini` a `bottom: calc(86px + env(safe-area-inset-bottom, 0px))` (e `84px` su mobile), creando uno spazio netto di oltre 12px al di sopra della barra di navigazione `.tabs`.

5. **Layout Modalita Zen Perfezionato**:
   - Riorganizzata la gerarchia visiva della modalita Zen:
     1. In alto/centro: Copertina (`#np-cover-box`) con scala morbida e ombra cromatica, oppure Testi (`#np-lyrics-wrap`) se attivi.
     2. Al centro: Titolo e Autore (`.np-meta`) posizionati esattamente *tra* la copertina e la barra di progresso.
     3. In basso allo schermo: Barra di progresso interattiva (`.np-seek-area`) ancorata a fondo schermo sopra la safe-area.
   - Tutti i pulsanti di controllo e la top-bar sfumano completamente per una purezza visiva totale.

6. **Eliminazione Lag nelle Animazioni di Pausa, Skip e Transizione Tracce**:
   - Rimossi `filter: drop-shadow(...)` e le letture sincrone del DOM (`void el.offsetWidth` che forzavano il reflow del documento).
   - Le animazioni di pop dei pulsanti e lo scorrimento laterale delle card impiegano `requestAnimationFrame` e transizioni CSS su proprietà GPU (transform e opacity) a 60/120fps fluidi.

7. **Auto-Centraggio Testi dopo 2 Secondi**:
   - Qualsiasi interazione manuale (scroll, tocco, rotellina) su `#full-lyrics-container` sospende l'auto-centraggio.
   - Trascorsi esattamente 2 secondi dall'ultimo tocco, il sistema riallinea dolcemente i testi con la riga in riproduzione (`scrollToActiveLyricLine(true)`).


### Aggiornamento v160 - Modalita Zen con Copertina al Centro, Barra Progressi Stabile, Colore Testi Sincronizzato, Nuovo Tasto Filtro Sorgenti, Swipe Righe e Touch Aura

1. **Modalita Zen con Copertina al Centro Perfetto dello Schermo**:
   - In modalita Zen, la copertina (`#np-cover-box`) e posizionata esattamente al centro dello schermo (`top: calc(45% - 20px); left: 50%; transform: translate(-50%, -50%);`), con ombra cromatica luminosa.
   - Titolo e Autore (`.np-meta`) sono posizionati armoniosamente al di sotto della copertina (`bottom: 88px`).
   - La barra progressi interattiva (`.np-seek-area`) e ancorata stabilmente in basso allo schermo (`bottom: 24px`).
   - Se i testi karaoke sono attivi, occupano lo spazio centrale in piena compatibilita con la modalita Zen.

2. **Stabilita Assoluta della Barra di Progresso con i Testi**:
   - Riorganizzato il flusso di layout di `.np-inner`: `.np-seek-area`, `.np-controls`, `#player-sub-bar` e `.np-meta` sono ancorati fermamente in basso. L'attivazione dei testi (`showLyrics`) non provoca piu alcuno spostamento verso l'alto della barra di riproduzione, che rimane bloccata al suo posto.

3. **Colore Testi Sincronizzato con la Copertina**:
   - Sia i testi inattivi sia la riga attiva assumono le sfumature della copertina (`var(--np-c1)`).
   - La riga attualmente in riproduzione risalta con il colore primario della copertina esaltato da luminescenza e doppio alone glow coordinato (`text-shadow: 0 0 18px var(--np-c1), 0 0 36px var(--np-c2)`).

4. **Nuovo Pulsante Ciclico per Filtro Sorgenti (Locali / Cloud Drive / Tutti)**:
   - Sostituito il menu a tendina con un pulsante rapido e moderno (`#src-toggle-btn`):
     - **Default: Locali** (`mode-local`): badge smeraldo con icona dispositivo e dicitura "Locali".
     - **Tap 1: Cloud Drive** (`mode-drive`): badge blu con icona nuvola e dicitura "Cloud Drive".
     - **Tap 2: Tutti i brani** (`mode-all`): badge viola con icona livelli e dicitura "Tutti i brani" (con deduplicazione automatica).
   - Ogni tocco cicla istantaneamente tra le modalita aggiornando la lista in tempo reale.

5. **Risoluzione Definitiva dello Swipe sulle Righe dei Brani**:
   - Aggiunto il blocco click di sicurezza (`window._rowSwipeJustEnded = performance.now() + 600;`) sia al termine dello swipe a destra (coda) sia a sinistra (eliminazione), impedendo che il rilascio del dito avvii per errore la riproduzione del brano.
   - Aggiornamento istantaneo dell'interfaccia con notifica toast ed animazione della riga che rientra a 0.

6. **Blocco Completo del Passaggio di Scroll all'Apertura/Chiusura del Player**:
   - Durante il trascinamento della mini bar (swipe verso l'alto) o del player a schermo intero (swipe verso il basso), `isDragging` invoca costantemente `e.preventDefault()` e `e.stopPropagation()`.
   - La lista brani sottostante rimane perfettamente immobile senza alcun sobbalzo.

7. **Eliminazione Totale della Sovrapposizione Mini Bar**:
   - Unificata l'altezza di stacco di `#np-bar.np-state-mini` a `bottom: calc(88px + env(safe-area-inset-bottom, 0px))` sia su desktop che su tutti i breakpoint mobile (sostituite tutte le vecchie regole residue a 58px).
   - La mini bar fluttua con uno stacco pulito di oltre 14px sopra i pulsanti della barra `.tabs`.

8. **Trascinamento Libero della Barra Laterale in Tutti i Versi (X e Y)**:
   - Rimosso il vincolo di specificita CSS che bloccava la barra laterale sull'asse orizzontale durante il trascinamento: `#np-bar.np-dock-dragging` si sposta liberamente in tutte le direzioni seguendo la posizione del cursore/dito.

9. **Touch Aura Luminosa Bianca (Halo al tocco/trascinamento)**:
   - Introdotta un'aura luminosa bianca sottile (`#touch-aura`) attiva globalmente su ogni schermata dell'applicazione.
   - Al tocco o durante il trascinamento/pressione prolungata, un alone bianco sfumato ad intensita morbida illumina la posizione del dito e lo segue fedelmente. Totalmente trasparente agli eventi (`pointer-events: none`).


### Aggiornamento v162 - Rifinitura Touch Aura Gaussiana su iPhone, Testi In-Place Senza Spostamento Seekbar, Risoluzione Definitiva Swipe Brani e Proporzioni Schermo Intero

1. **Aura Luminosa (Touch Aura) Ultra-Uniforme e Continua su iPhone e PC**:
   - Riprogettato il gradiente dell'alone luminoso (#touch-aura): sfumatura gaussiana pura, morbidissima ed uniforme dal centro verso i bordi (rgba(255, 255, 255, 0.18) al centro fino a 0% all'esterno con filter: blur(10px)), eliminando completamente qualsiasi bordo o cerchio concentrico.
   - Risolto il tracciamento su iPhone: integrati listener nativi su touchstart, touchmove, touchend e touchcancel sia su window che su document con capture: true, garantendo che l'aura segua costantemente il polpastrello su iOS senza interruzioni.

2. **Posizionamento Perfetto dei Testi In-Place e Barra di Progresso Immobile**:
   - #np-cover-box e #np-lyrics-wrap condividono ora identiche dimensioni geometriche (min(72vw, 32vh, 300px)) all'interno del flusso flex di .np-inner.
   - All'attivazione dei testi (showLyrics), il riquadro dei testi compare esattamente nella medesima posizione e con la stessa altezza della copertina, senza salire 'tutto sopra' ne spingere o tirare la barra di avanzamento (.np-seek-area), che rimane saldamente bloccata in basso.
   - Piena compatibilita in modalita Zen: sia la copertina che i testi si posizionano al centro dello schermo con titolo e barra di avanzamento armoniosamente disposti al di sotto.

3. **Risoluzione Definitiva dello Swipe sulle Righe Brani (Coda ed Eliminazione)**:
   - Rimosso il vecchio meccanismo con soglia eccessiva a 138px e 'sticky wall' che bloccava lo scorrimento delle canzoni.
   - Introdotto un motore di swipe ultra-reattivo sia per touchscreen (iPhone/Android) che per mouse/trackpad:
     - Riconoscimento immediato della direzione dopo 8px.
     - Swipe verso destra (>= 45px): attiva l'indicatore verde smeraldo fluo ed aggiunge immediatamente il brano alla coda (o fissa la playlist), facendo rientrare dolcemente la riga a 0.
     - Swipe verso sinistra (<= -45px): attiva l'indicatore rosso neon ed apre il dialogo di conferma eliminazione brano/playlist, rientrando a 0.
     - Il flag di protezione temporizzato a 650ms previene categoricamente il click accidentale che avviava il brano.

4. **Proporzioni Armoniose e Zero Overflow nella Schermata Canzone**:
   - Impostato #np-bar.np-state-full con altezza rigorosamente vincolata a 100dvh e overflow: hidden !important.
   - Tutte le altezze dei componenti (top-bar 40px, stage centrale dinamico 32vh max 300px, meta 46px, seek 38px, controlli 56px, sub-bar 42px) totalizzano meno di 500px, garantendo che su qualsiasi smartphone (inclusi iPhone compatti) tutti gli elementi entrino comodamente nello schermo senza alcun overflow.


### Aggiornamento v163 - Animazione di Sliding Fluida e Continua per la Modalita Zen

1. **Eliminazione Radicale di Tutti gli Scatti (Zero Instant Snaps)**:
   - Rimosse tutte le regole legacy che applicavano 'display: none !important' o 'position: absolute !important' al toggling della modalita Zen.
   - Tutti i componenti mantengono stabilmente il posizionamento 'position: relative', permettendo al motore di rendering del browser di interpolare tutte le coordinate con transizioni cinematiche a 60/120 fps.

2. **Sliding Sincronizzato di Tutti i Componenti**:
   - **Top Bar (.np-top-bar)**: slida verso l'alto (translateY(-50px)), sfuma dolcemente in opacita e collassa la sua altezza a 0. All'uscita dalla modalita Zen, riespande e slida verso il basso tornando al suo posto.
   - **Controlli di riproduzione (.np-controls)**: slidano verso il basso (translateY(50px) scale(0.92)), sfumano a 0 e collassano in altezza. All'uscita, riespandono e slidano verso l'alto tornando al loro posto.
   - **Sub-bar (#player-sub-bar)**: slida oltre il bordo inferiore dello schermo (translateY(70px) scale(0.90)), sfuma a 0 e collassa. All'uscita, risale armoniosamente.
   - **Copertina (#np-cover-box) e Testi (#np-lyrics-wrap)**: glidano con movimento fluido e continuo verso il centro perfetto dello schermo, espandendosi con curva cubic-bezier(0.16, 1, 0.3, 1) ed intensificando l'alone luminoso circostante.
   - **Titolo/Artista (.np-meta) e Seek Bar (.np-seek-area)**: accompagnano il movimento della copertina, posizionandosi con uno slide aggraziato esattamente sotto la copertina e sul margine inferiore.


### Aggiornamento v164 - Mini Bar con Copertina Garantita, Animazioni Slide Apertura/Chiusura, Skip Brano Fluido, Swipe con Playlist, Dock Drag al 100% e Lampada a Lava Interattiva

1. **Copertina Sempre Visibile nella Mini Bar (Anche con Testi Attivi)**:
   - Risolto il problema per cui, se i testi karaoke erano attivi a schermo intero, chiudendo il player nella mini bar la copertina scompariva. Ora renderNpBar() e toggleNpLyrics() forzano tassativamente '#np-cover-box' visibile ('display: flex !important') quando npState === 'mini', garantendo che la miniatura del brano sia sempre presente.

2. **Soppressione del Messaggio di Sincronizzazione Testi**:
   - Rimosso sia nel markup HTML generato da renderLyricsHtml() sia a livello CSS (.lyrics-sync-warning { display: none !important; }) l'avviso di mancata sincronizzazione audio, mantenendo la visualizzazione dei testi completamente pulita ed elegante.

3. **Trascinamento Barra Laterale Preciso al 100% Sotto il Dito**:
   - Rimosso il fattore di scala arbitrario (* 0.58) in setupNpSidebarDock() che provocava una deviazione del 42% tra il punto toccato e la barra.
   - Calcolo dell'offset di presa 1:1 reale: ora il cursore o il dito rimane esattamente incollato sul punto esatto della maniglia afferrata durante tutto il movimento.

4. **Ripristino Animazione di Scorrimento Skip Brano (Cover Card Slide)**:
   - Reinserite le animazioni direzionali di slide orizzontale a due fasi (.np-card-slide-out-left, .np-card-slide-in-right, ecc.) sia alla pressione dei tasti Skip/Prev sia al trascinamento orizzontale della copertina.
   - Rimosso il blocco '!important' su transform che impediva al motore di animazione e gesture di muovere la copertina.

5. **Swipe Brani Completo: Coda, Elimina e Aggiungi a Playlist**:
   - Ora con uno swipe destro moderato (38px - 95px) la riga rimane agganciata aperta mostrando sia il pulsante verde [+ Coda] sia il pulsante blu/viola [📁 Playlist], consentendo di toccare 'Playlist' per aprire istantaneamente il dialogo di selezione/creazione playlist.
   - Con uno swipe lungo (> 95px) la traccia viene aggiunta direttamente alla coda con rientro automatico. Lo swipe sinistro mantiene l'accesso rapido all'eliminazione.

6. **Animazione di Slide in Apertura e Chiusura dalla Mini Bar**:
   - Introdotte le animazioni cinematiche #np-bar.np-anim-opening (slide-up dal basso a 0.38s) e #np-bar.np-anim-closing (slide-down verso il basso a 0.28s) con curve cubic-bezier(0.16, 1, 0.3, 1), rendendo l'espansione e la contrazione del player dal mini player estremamente fluide e spettacolari.

7. **Lampada a Lava Interattiva al Tocco e al Trascinamento**:
   - Introdotto '#np-lava-touch-blob' ed il modulo setupInteractiveLavaLamp(): toccando o trascinando il dito sulla schermata del brano (copertina, sfondo o punti liberi), un blob liquido luminoso segue istantaneamente il polpastrello deformandosi organicamente.
   - I blob organici della lampada a lava circostanti reagiscono al passaggio del dito illuminandosi intensamente (.np-blob-illuminated con luminosita raddoppiata e bagliore fluo nel colore della traccia) e spostandosi con fisica liquida elastica.


### Aggiornamento v165 - Dock Dragging Senza Salti a Sinistra, Riproduzione e Download Google Drive v3, Lampada a Lava Fluida su Mobile Senza Cerchi, Copertina Mini Bar Centrata, Marquee Veloce, Skip Rapido Anti-Stallo e Toolbar Mobile a Scorrimento

1. **Trascinamento Barra Laterale Senza Salto a Sinistra**:
   - Risolto il bug per cui all\'inizio del trascinamento la barra laterale saltava o partiva forzatamente da sinistra anche quando era ancorata a destra.
   - Le coordinate --np-drag-x e --np-drag-y e la misurazione del bounding box vengono ora lette e applicate PRIMA di aggiungere la classe 
p-dock-dragging, impedendo che il valore predefinito a 0px sposti la barra a sinistra.
   - Pre-evidenziata immediatamente la drop zone corretta in base alla posizione attuale del dock (
pDockSide === \'right\' ? dropR : dropL).
   - Aggiunto setPointerCapture e 
eleasePointerCapture per mantenere l\'aggancio fluido anche durante movimenti rapidi.

2. **Lampada a Lava Fluida su Telefono Senza Cerchi Estranei e con Tocco Ammorbidito**:
   - Rimosso completamente l\'elemento DOM #np-lava-touch-blob e le relative regole CSS: nessun cerchio o disco estraneo appare al tocco.
   - Intercettazione touch prioritaria su smartphone (iOS Safari e Android) tramite listener 	ouchstart e 	ouchmove con { passive: true, capture: true }, evitando che lo stopPropagation delle gesture blocchi l\'interazione della lampada su mobile.
   - Effetto notevolmente ammorbidito: raggio di influenza ridotto a 160px (da 280px), spostamento elastico limitato a massimo 12px (da 40px), scala ridotta a 1.04 (da 1.15) e luminosità dolce a 1.28 con bagliore organico, rendendo l\'interazione sofisticata e naturale.

3. **Riproduzione e Download Google Drive Ufficiali via API v3**:
   - Sostituito il vecchio endpoint non funzionante docs.google.com/uc con chiamate dirette all\'API ufficiale di Google Drive (https://www.googleapis.com/drive/v3/files/?alt=media) con header Authorization: Bearer  e fallback su piKey.
   - Risoluzione universale dell\'ID del file Drive (s.gdriveId || s.fileId || s.id).
   - Salvataggio automatico del file scaricato nella cache IndexedDB (	xAudio), garantendo che una volta scaricato il brano sia riproducibile istantaneamente e completamente offline senza ulteriori consumi di banda o attese.
   - Gestione del rinnovo automatico del token Drive scaduto (errore 401) e ripresa trasparente dello streaming.

4. **Copertina Centrata Perfettamente in Altezza nella Mini Bar**:
   - Corretto il posizionamento di #np-bar.np-state-mini .np-cover-box sia su desktop che nella media query mobile: 	op: 50% !important; transform: translateY(-50%) !important; margin: 0 !important;.
   - La copertina rimane rigorosamente e matematicamente centrata in altezza rispetto all\'intera mini bar su qualsiasi schermo o altezza del viewport.
   - Allineato verticalmente anche il blocco metadati del titolo/artista.

5. **Scorrimento Testo (Marquee) Più Veloce e Dinamico**:
   - Velocizzata l\'animazione @keyframes npMarqueeSlow su .np-marquee-active riducendo il tempo ciclo da 9 secondi a 4.8 secondi e riducendo le pause ai margini dall\'15% all\'8%. Il testo scorre ora con un ritmo vivace e leggibile senza lunghe attese statiche.

6. **Skip Rapido Anti-Stallo e Riproduzione Garantita al 100%**:
   - Risolto il blocco della riproduzione quando si skippano rapidamente le canzoni consecutive.
   - Introdotta la funzione safeSkipLoad(id) con buffer di stabilizzazione a 65ms: ogni tap a raffica aggiorna istantaneamente l\'interfaccia (titolo, artista, copertina, riga evidenziata e animazione card) mentre il motore audio carica in modo pulito l\'ultima traccia selezionata senza sovraccaricare il sottosistema audio.
   - Aggiunto il recupero automatico degli errori di interruzione AbortError nel play() dell\'audio: se una richiesta di riproduzione viene abortita dallo skip rapido e il player resta in pausa, viene eseguito un retry immediato stabilizzato.

7. **Pulsante Filtro Sorgente (Locale/Drive/Tutti) non Schiacciato su Mobile**:
   - Impostato lex: 0 0 auto !important; flex-shrink: 0 !important; white-space: nowrap !important; min-width: max-content !important; padding: 0 14px !important; sulla classe .src-toggle-btn.
   - Aggiunto overflow-x: auto !important; -webkit-overflow-scrolling: touch !important; e lex-shrink: 0 !important; su .bar.bar-toolbar > *, consentendo alla barra degli strumenti di scorrere orizzontalmente in modo fluido su smartphone senza schiacciare o tagliare alcun pulsante.


### Aggiornamento v166 - Sincronizzazione e Cliccabilità Testi Garantita, Lampada a Lava Ultra-Minimal Integrata con Aura Touch, Icona Ergonomica Importa Brani, Pulizia Toast di Sistema e Riproduzione Google Drive Robusta con CDN Diretto

1. **Risoluzione Sincronizzazione ed Attivazione Testi (Lyrics) e Cliccabilità su iPhone e PC**:
   - Risolto il bug critico per cui i testi non si attivavano né andavano a tempo: rimossa la condizione obsoleta `$('#full') && $('#full').style.display === 'flex'` in `prioritizedLyricsLoad()` e `ensureDb()` che impediva l'inserimento dei testi caricati asincronamente in `#full-lyrics-container`.
   - Eliminato il controllo bloccante `dataset.trackId === song.id` (che valutava sempre false poiché `dataset.trackId` non era impostato sul container).
   - In `updateLyricsProgress()`, rimosso l'early return su `curSong.lyricsSyncDisabled` e corretta la verifica della riga attiva: se nel DOM non c'è una riga evidenziata, la classe `.active` viene applicata anche se l'indice corrisponde all'ultimo indice memorizzato.
   - In `renderLyricsHtml()`, se il testo possiede timestamp (`hasTimestamps`), viene sempre generato il markup sincronizzato con `data-time` e `data-idx`.
   - Implementato supporto touch per iPhone con tap detection su `touchend` (< 12px movimento, < 450ms) oltre al `click`, garantendo il salto immediato alla posizione della canzone su iOS senza ritardi né blocchi.
   - In `.lyrics-line` CSS impostato `cursor: pointer !important; pointer-events: auto !important; user-select: none !important; -webkit-tap-highlight-color: transparent !important;`.

2. **Interazione Ultra-Minimal con la Lampada a Lava Integrata nell'Aura Luminosa del Tocco**:
   - Rimosse le intercettazioni touch ridondanti e unificata l'interazione direttamente all'interno di `initTouchAura()`.
   - Quando il player è aperto a schermo intero (`npState === 'full'`), l'aura bianca luminosa calcola la distanza dai blob lavici: a distanza < 110px applica una spinta organica ultra-delicata (massimo 4px, scala 1.02) e bagliore tenue morbido `filter: brightness(1.18) drop-shadow(...)`.
   - Al rilascio del dito o del mouse, tutte le trasformazioni e l'illuminazione si riassestano fluidamente alla normalità.

3. **Pulsante Importa Brani Ridisegnato con Icona SVG e Dimensioni Ergonomiche**:
   - Sostituito il testo ingombrante "Importa brani" con una raffinata icona SVG a tema musicale con segno più.
   - Impostate dimensioni fisse ergonomiche per il tocco (46px x 40px con `border-radius: 12px`), impedendo lo schiacciamento della toolbar su mobile e lasciando ampio spazio per il tasto Google Drive e il selettore sorgenti.

4. **Rimozione dei Toast di Sistema Superflui e Invasivi**:
   - Rimossi tutti i toast fastidiosi per le azioni frequenti: "Testi attivati" / "Copertina mostrata", "Tema ... attivo", "Aggiunto ai Preferiti" / "Rimosso dai Preferiti" (cuore), "Casuale attivato/disattivato", modalità ripetizione, "Velocita: ...x", "Salto a...", "Barra laterale ancorata...", toast del filtro sorgente, e feedback di reset filtri.
   - Mantenuti unicamente i messaggi di sistema essenziali (esito importazioni brani, download offline, errori critici di riproduzione).

5. **Riproduzione Google Drive Risolta e Garantita con CDN Diretto e Caching Locale**:
   - Sostituiti i vecchi link `docs.google.com/uc?export=download` (bloccati da Google con 403 o pagine HTML di redirect) con l'endpoint CDN diretto di Google `https://lh3.googleusercontent.com/d/${fileId}`, riproducibile direttamente dall'elemento `<audio>` senza problemi di CORS o redirect.
   - Implementato in `getTrackAudioUrl()` il download automatico con fallback multi-tier (API v3 con Bearer token -> API key -> CDN diretto Google -> Proxy CORS) e salvataggio automatico del blob audio in IndexedDB (`txAudio`), rendendo i brani Drive disponibili per l'ascolto offline immediato.
   - Aggiornato `importGoogleDriveTracks()` e `downloadDriveTrackOffline()`.


### Aggiornamento v183 - Nuovo Logo Ultra-Minimal & Cute, Rigenerazione Asset Icone PWA/Retina e Restyling Branding Completo

1. **Nuovo Logo Master Vector (`icon.svg`)**:
   - Creato un design iconico, estremamente minimale, pulito e delizioso alla vista ("cute / charming aesthetic").
   - Base a squircle continuo stile iOS/superellisse su sfondo dark glass velluto (`#04060d` / `#141a33`) con delicato bordo frosted glass a filo (`1019x1019`).
   - Al centro, una morbida e giocosa croma musicale (nota con testa bombata inclinata a -18°) con integrato al suo interno un pulito pulsante Play (▶) con angoli arrotondati, sormontata da una stella a 4 punte luminosa `✦` e goccioline armoniche fluttuanti.
   - Gradiente cromatico radioso, moderno e gradevole alla vista: Sky Cyan (`#38bdf8`) → Electric Indigo (`#60a5fa` / `#a855f7`) → Bubblegum Rose (`#f472b6`).

2. **Rigenerazione ad Alta Fedeltà di Tutte le Icone PWA / Mobile**:
   - `icon-512.png` (512x512, PWA standard e maskable)
   - `icon-192.png` (192x192, Android standard e maskable)
   - `apple-touch-icon.png` (180x180, iOS Safari home screen)
   - `favicon.png` (48x48 / 32x32, tab browser e desktop)
   - Rigenerate direttamente dal master vettoriale a risoluzione piena con filtro di ricampionamento sincrono Lanczos di alta precisione.

3. **Restyling Branding Header, Splash Screen e Manifest**:
   - Inserito il nuovo badge logo animato (`.unified-logo-badge`) nell'intestazione unificata (`.header-center-wrap`), con micro-interazione giocosa (zoom 1.08x e rotazione dolce -4° al tocco/hover con bagliore violetto).
   - Tipografia del titolo (`.unified-title` e `.splash-title`) allineata alla palette cromatico-armonica del nuovo logo in modalità scura e chiara.
   - Sostituito il vecchio pattern con disegni di strumenti musicali (`#musicPattern`) con un raffinato pattern di onde sonore minimali (`rect` verticali con altezze armoniche e bordi arrotondati).
   - Aggiornato `manifest.json` con i nuovi token colore coordinati.
   - Cache Service Worker avanzata a `gmusic-v183` in `sw.js` e registration query `sw.js?v=183`.


### Aggiornamento v184 - Logo Ultra-Minimal Piatto a 2 Colori (Zero Effetti)

1. **Riprogettazione Master Vector (`icon.svg`) a 2 Colori Puri**:
   - Eliminati completamente gradienti, bagliori, ombre, sfocature, riflessi glass, bordi, stelle e goccioline.
   - Sfondo pieno piatto `#080c16` e singolo simbolo musicale (croma doppia minimal arrotondata) in tinta piatta `#38bdf8`.

2. **Rigenerazione Asset Raster e Aggiornamento Branding**:
   - Rigenerate da `icon.svg` le icone `icon-512.png` (512x512), `icon-192.png` (192x192), `apple-touch-icon.png` (180x180) e `favicon.png` (48x48).
   - Rimossi `box-shadow`, `.splash-glow`, bordi, gradienti di testo e animazioni di hover/rotazione dal logo e dai titoli in `index.html` (`.splash-logo-wrap`, `.splash-title`, `.unified-logo-badge`, `.unified-title`).
   - Allineati `manifest.json` (`#080c16`), `theme-color` e query di cache-busting (`?v=184`), e aggiornato `sw.js` a `gmusic-v184`.


### Aggiornamento v185 - Logo Smooth & Clean con Effetto Glow

1. **Rifinitura Logo SVG ([icon.svg](icon.svg))**:
   - Mantenuto il design ultra-clean a due tonalità principali (sfondo scuro `#070b14` e simbolo musicale croma doppia in `#38bdf8` con leggera sfumatura `#7dd3fc -> #38bdf8` per maggiore morbidezza visiva).
   - Aggiunto un bagliore diffuso pulito (`#softGlow` + alone radiale morbido `#bgGlow`) attorno alla nota musicale, senza elementi superflui.

2. **Icone Raster e UI Glow**:
   - Rigenerate `icon-512.png`, `icon-192.png`, `apple-touch-icon.png` e `favicon.png`.
   - Aggiunto un glow morbido e coerente su `.splash-logo-wrap`, `.splash-glow`, `.splash-title`, `.unified-logo-badge` e `.unified-title` in `index.html`.
   - Aggiornati `manifest.json` (`#070b14`), query `?v=185` e Service Worker `sw.js` (`gmusic-v185`).


### Aggiornamento v186 - Pulizia Profonda del Progetto & Ottimizzazione Scorrimento e Riproduzione Google Drive su Mobile

1. **Pulizia File Obsoleti e Duplicati nel Repository**:
   - Eliminati tutti i vecchi file duplicati di contesto/documentazione (`project context.md`, `PROJECT_CONTEXT (1).md`, `project_context.md`, `PROJECT_CORE`, `PROJECT_CORE.txt`), mantenendo esclusivamente `PROJECT_CORE.md` e `CODE_MAP.md`.

2. **Rimozione Codice Morto CSS e JS Legacy in [index.html](index.html)**:
   - Rimossi **349** blocchi CSS/keyframe obsoleti relativi al vecchio player dual-DOM dismesso (`#mini`, `#full`, `.player-mini`, `.player-full`, `.dock-dropzone*`, `#lava-detach-stage`, `.lava-lamp`, `.ios-scrubber`, `.desktop-player-left`, `.row-loading-placeholder`, duplicati di `@keyframes` e una parentesi graffa corrotta residua).
   - Rimossi stub, funzioni e listener JS inutilizzati (`preloadAdjacentLyrics`, `renderLoadingPlaceholders`, `getSquareCoverUrl`, `squareCoverCache`, `getEffectiveDuration`, `smoothNext`, `smoothPrev`, `openLyricsChooserModal`, `extractDriveId`, `xfadeMenu`, stub vuoti aptici iOS, stub compatibilità legacy player `#mini`/`#full`).
   - Collegato `#empty-folder-btn` a `openFolderPicker()` e risolto un crash nullo su `$('#full').style.display='none'` durante l'eliminazione del brano in riproduzione dalle playlist.
   - Ridotta la dimensione di `index.html` da ~19.014 righe (~692 KB) a ~15.245 righe (~573 KB).

3. **Ottimizzazione Scorrimento e Buffer 50 Brani Google Drive su Mobile**:
   - **Buffer completo a 50 brani preservato**: mantenuto `MAX_DRIVE_PREVIEWS = 50` (10 coda + 10 visibili a 512 KB + 30 vicini a 256 KB), `MAX_PREVIEW_CONCURRENCY = 2`, `scheduleDrivePreviewBuffer` su scroll/`libObserver` e precaricamento di 3 brani Drive remoti in `preloadAdjacentTracks()`.
   - **Cap rigoroso dei chunk & zero scan superflui**: introdotto `readResponseRangeCap()` sui fallback HTTP `200` che ignorano `Range` (evitando di scaricare 50 interi file multi-MB al posto dei chunk da 512/256 KB), interruzione anticipata dello scan `getVisibleDriveSongIds()` fuori viewport e skip del re-parsing ID3 sui brani già taggati.
   - **Scorrimento a 60fps reali su smartphone**: rimosso `{ passive: false }` dal listener globale `touchmove` su `document` (lasciando `overscroll-behavior-y: none` nativo senza bloccare il compositor), rimosso `will-change: transform` permanente su ogni `.row-track` (attivato solo in `.row.row-swiping .row-track`) e `will-change: transform, opacity` sulle `.row` a riposo, spostato `#touch-aura` su `transform: translate3d(...)` batchato in `requestAnimationFrame` senza repaint blur per-frame né doppio `touchmove`, thumbnail lista `sz=w128` con `decoding="async"`, `contain: layout style;` su `.row`, e `handleStandUpScroll()` a 2 fasi (letture geometriche prima delle scritture) su `#np-bar.np-state-mini`.

4. **Versioning PWA**:
   - Aggiornati query `?v=186` in `index.html` e `CACHE_NAME = 'gmusic-v186'` in [sw.js](sw.js).
- **v187** — Fix caricamento iniziale Drive, eliminazione auto-rimozione brani e warm-up minimo del buffer all'avvio:
   - **Stop auto-rimozione brani dalla libreria**: `removeDeadDriveSong()`, `skipMissingAudioTrack()`, `getTrackAudioUrl()` (`404`/`410`), `downloadDriveTrackOfflineSilent()`, `au.onerror`, `load()` e `togglePlay()` non invocano più `deleteSongFromLibrary()` — in caso di errore temporaneo di rete, token o formato, tutti i brani restano in libreria.
   - **Fix `fetchDrivePreviewChunk()` e autenticazione coalesced**: `ensureDriveToken()` condivide una sola richiesta OAuth silente (`_driveTokenInFlight`), `getDriveToken()` verifica `expireTime` con margine di 15s (`clearDriveToken()`), `fetchDrivePreviewChunk()` usa `ensureDriveToken()` (con retry singolo su `401`), legge correttamente `gmusic_gdrive_config`, aggiunge fallback CORS-safe senza header `Range` (incluso `lh3.googleusercontent.com/d/...`) e valida rigorosamente ogni blob con `buildValidatedAudioBlob()` / `isValidAudioBlob()` affinché eventuali pagine HTML/errori non vengano mai cachate come anteprime audio.
   - **Fallback fluido preview -> stream completo e sicurezza avvio passivo**: introdotta `recoverPreviewPlayback()` se un chunk preview non è decodificabile (es. `.m4a` con atomo `moov` in coda) per passare allo stream completo senza saltare né rimuovere brani; `resume()` usa caricamento passivo sicuro (`_isPassiveResumeLoad` + `{ isPreload: true }`) ed evita cascate di skip all'avvio (`maxTries` ridotto a 3 durante la riproduzione attiva, 0 auto-skip su sessione OAuth scaduta).
   - **Warm-up minimo indispensabile all'avvio (`warmMinimumStartupBuffer`)**: in `init()`, prima di chiudere lo splash (cap massimo `3000ms` solo se online con brani Drive remoti; `0ms` offline o solo locali), aggiorna il token Drive una sola volta e precarica nel buffer fino a `3` brani indispensabili (brano corrente ripreso + successivi/visibili), poi avvia `scheduleDrivePreviewBuffer(150)` per completare il buffer fino a 50 brani (`MAX_DRIVE_PREVIEWS = 50`).
   - Aggiornati query `?v=187` in `index.html` e `CACHE_NAME = 'gmusic-v187'` in [sw.js](sw.js).
- **v188** — Fix avvio Drive OAuth senza eliminazione brani, persistenza preview a schermo bloccato in pausa, download Drive offline con playlist automatica `Offline`, ricerca artista/album dal player, fix `Brani più ascoltati` e skip-back con finestra di 3 secondi:
   - **Google Drive auth all'avvio & zero auto-rimozioni**: pre-caricamento rapido GIS (`ensureGisClientLoaded()`) + tentativo silente `ensureDriveToken()` coalesced all'avvio (`warmMinimumStartupBuffer(4500)` include tutti i brani Drive remoti indipendentemente da `sourceFilter`), rilevamento uniforme con `isDriveTrack(s)`, fallback interattivo singolo `ensureDriveToken({ interactive: true })` quando l'utente avvia manualmente un brano Drive prima dell'accesso, e **zero skip/eliminazioni automatiche** se manca l'accesso Google (`skipMissingAudioTrack()`).
   - **Persistenza preview a schermo bloccato mentre in pausa (`syncPlayerAfterWake`)**: `saveLast()` conserva contesto e posizione anche se il browser ha liberato `<audio>` durante il sonno; gestori `visibilitychange`, `freeze`, `pageshow`, `focus` e guardia `au.onerror` (`document.hidden && au.paused`) mantengono `#np-bar` (mini/sidebar/fullscreen), copertina (con recupero automatico da `txCover` su blob revocati), metadati `mediaSession` e re-idratazione audio passiva al risveglio.
   - **Download Drive funzionante & playlist automatica `Offline`**: corretto il bug `ReferenceError: streamUrl is not defined` in `downloadDriveTrackOffline()`, unificato il fetch validato via `fetchFullDriveAudioBlob()` + `persistDownloadedDriveTrack()`, gestito OAuth `{ interactive: true }` e refresh su `401`, aggiornato `#fdl` (`SVG_CLOUD_CHECK` / `.on`), creata e popolata automaticamente la playlist dedicata `Offline` (`addSongToOfflinePlaylist()` e `syncOfflinePlaylistFromDownloaded()`), con rimozione sincronizzata in `removeDriveTrackOffline()`.
   - **Autore e disco cliccabili nel player (`searchFromNowPlaying`)**: in modalità fullscreen e sidebar, artista e album in `#np-sub-text` sono elementi interattivi `.np-meta-link`; al click filtrano la Libreria (`tab = 'lib'`, `q` impostato sul nome selezionato, reset filtri che nasconderebbero i risultati) e minimizzano fullscreen se aperto.
   - **Fix `Brani più ascoltati`**: rimosso troncamento distruttivo a 90 voci in `tick()`, misurato il tempo reale di ascolto `_listenAccumSec` (escludendo seek, con supporto brani brevi `<35s` e reset al wrap di `rep === 2`), ordinamento con tie-breaker `rec`, aggiornamento live della vista `top` e pulizia su eliminazione brano.
   - **Ripresa posizione precedente su skip entro 3 secondi (`_skipBackSnapshot`)**: `next()` (su skip manuale, non `autoEnd`) salva `{ songId, position, timerId }` con auto-deallocazione via `setTimeout(..., 3000)`; premendo `prev()` entro 3s la traccia precedente riparte dal minutaggio salvato e libera subito la memoria dello snapshot.
   - Aggiornati query `?v=188` in `index.html` e `CACHE_NAME = 'gmusic-v188'` in [sw.js](sw.js).
- **v189** — Fix definitivo tap/click su Artista e Album verso barra di ricerca Libreria (`#sq`):
   - **Sblocco tap touch su mobile (`setupNpGestures`)**: il gesture handler touch su `#np-bar` non chiama più `e.preventDefault()` su micro-movimenti `<= 10px` quando si tocca `.np-meta-link` e attiva `searchFromNowPlaying()` direttamente su `touchend` (con dedupe `_lastMetaSearchTrigger` tra `touchend` e `click`), impedendo inoltre che il tocco nell'area `#np-meta` attivi accidentalmente Zen Mode.
   - **Miglioramento UX, layout & multi-artista (`renderNpBar`, `searchFromNowPlaying`)**: supportati più artisti nella stessa traccia tramite `splitArtists()`, aumentata la zona cliccabile `.np-meta-link` in `full` e `sidebar` (con `z-index: 20` e `pointer-events: auto` anche in `.np-state-sidebar .np-meta`, pausa marquee su hover), corretto lo scroll su `window` (al posto dell'inesistente `#view`), animazione evidenziazione `.search-pulse` su `#sq` e aggiornamento fluido fullscreen -> sidebar su desktop / mini su mobile.
   - Aggiornati query `?v=189` in `index.html` e `CACHE_NAME = 'gmusic-v189'` in [sw.js](sw.js).
- **v190** — Fix ricerca cliccando Artista/Album, accesso Google Drive automatico all'avvio & al primo tocco, svuotamento progressivo memoria RAM/Blob URL e continuità riproduzione/avanzamento a schermo spento dopo pausa:
   - **Fix definitivo ricerca su click/tap di Artista e Album (`SETTORE JS 07`, `SETTORE JS 11`, `SETTORE JS 13`)**: spostata `filterLibraryView()` fuori da `render()` a livello globale (risolvendo il `ReferenceError: filterLibraryView is not defined` che bloccava `searchFromNowPlaying()` prima di eseguire `render()`), riordinato `searchFromNowPlaying()` aggiornando la vista prima di avviare `collapseNpBar()`/`npMorphFullToSidebar()`, aggiunta guardia `closingFullMorph` in `renderNpBar()`, helper `findClosestMetaLink()` e `triggerMetaLinkSearch()` su click `#np-sub-vp`/marquee/touch `setupNpGestures()`, oltre ai link cliccabili `.kv-search-link` per Artista e Album anche dentro la scheda Informazioni `menu(id, 'i')`.
   - **Accesso Google Drive automatico all'avvio e al primo tocco (`SETTORE HTML 01`, `SETTORE JS 03`, `SETTORE JS 13`, `SETTORE JS 14`)**: precaricato lo script GIS in `<head>`, salvato l'account `login_hint` (`gmusic_gdrive_hint` via `/drive/v3/about?fields=user(emailAddress)`), introdotto rinnovo proattivo token 5 minuti prima della scadenza (`scheduleDriveTokenRefresh` + `forceRefresh`), esteso `timeoutMs` a `8000ms` conservando eventuali token arrivati in ritardo, chiamata sincrona a `requestAccessToken` in `ensureDriveToken({ interactive: true })` per preservare la user-activation contro il blocco popup, e aggiunto `setupDriveAutoConnectOnGesture()` in `init()` per connettersi al primo tap ovunque nell'app senza dover cliccare una canzone.
   - **Svuotamento progressivo della memoria RAM & Blob URL (`SETTORE JS 02`, `SETTORE JS 03`, `SETTORE JS 08`, `SETTORE JS 14`)**: ridotta `audioUrlCache` a max `4` brani completi (`MAX_FULL_AUDIO_CACHE = 4`, `MAX_DRIVE_RAM_TRACKS = 3`), unificata la revoca tramite `evictAudioUrl()` (revocando sempre `URL.revokeObjectURL`), aggiunta `pruneUnusedAudioMemory()` richiamata in `load()` e `preloadAdjacentTracks()` (limitato ai prossimi 2 brani imminenti), rimossa ritenzione `blob` in `drivePreviewCache`, aggiunta eviction dei chunk fuori viewport/ricerca in `updateDrivePreviewBuffer()` e subito dopo switch `au.src` in `seamlessAudioHandoff()`, oltre alla pulizia asincrona non bloccante di eventuali blob audio orfani / Drive non scaricati in IndexedDB (`init()`).
   - **Continuità riproduzione e avanzamento automatico a schermo spento dopo pausa (`SETTORE JS 08`, `SETTORE JS 11`)**: rimossa la distruzione di `<audio>` (`au.removeAttribute('src'); au.load()`) in `au.onerror` mentre in pausa a schermo spento per mantenere intatta la sessione hardware `MediaSession`; esecuzione sincrona (0ms, senza `setTimeout`) di `safeSkipLoad()` quando `document.hidden || autoEnd || immediate`; migliorati `ms.setActionHandler('play')` e `togglePlay()` con riattivazione non bloccante `eqCtx`, recupero sincrono immediato da `audioUrlCache`/`drivePreviewCache`, ripristino posizione, handoff preview in background e chiamata proattiva a `preloadAdjacentTracks()`; impostato `au.loop = isIOS ? true : (rep === 2)` in `load()` e `toggleNpRepeat()`, e ampliata la tolleranza in `tick()` per throttling background iOS ed handoff/avanzamento da preview.
   - Aggiornati query `?v=190` in `index.html` e `CACHE_NAME = 'gmusic-v190'` in [sw.js](sw.js).
- **v191** — Code review strutturale e fix di affidabilità (`sw.js` + `index.html`):
   - **Service Worker resiliente ([sw.js](sw.js))**: aggiunto fallback offline `503` sulle `.catch()` fetch non-navigate ed aggiornata cache a `gmusic-v191`.
   - **Race guard e cleanup IndexedDB/Cache (`index.html`)**: guardia sequenza asincrona su `applyLavaCoverColors`, cap a 50 voci su `npCoverColorCache`, attesa completamento transazioni IDB su deduplica brani e cursore copertine con revoca `URL.revokeObjectURL`, controllo `rep === 2` limitato a `autoEnd` in `next()`, verifica `readyState`/`dataset` in `ensureGisClientLoaded` e rinomina banner duplicato equalizzatore a `SETTORE JS 15`.
- **v192** — Persistenza sezione attiva, accesso Google Drive istantaneo all'avvio & continuità audio iOS dopo pausa a schermo spento:
   - **Persistenza sezione e sorgente (`SETTORE JS 01`, `SETTORE JS 07`)**: `sourceFilter` (`gmusic_source_filter`) e `tab` (`gmusic_last_tab`) salvati in `localStorage` (`saveSourceFilter()`, `saveLastTab()`) e ripristinati al bootstrap senza flash di `Locali`; `#src-toggle-btn` renderizzato subito con `mode-${sourceFilter}`.
   - **Accesso Google Drive istantaneo & banner 1-tap (`SETTORE HTML 01`, `SETTORE CSS 05`, `SETTORE JS 03`, `SETTORE JS 07`, `SETTORE JS 13`, `SETTORE JS 14`)**: attributi `onload`/`onerror` sul tag GIS in `<head>`, `kickoffStartupDriveAuth()` lanciato a `0ms` in `init()` in parallelo a IndexedDB (e su evento `online`), invocazione sincrona di `requestGisTokenOnce()` in `ensureDriveToken({ interactive: true })` per preservare sempre la user-activation, sblocco `setupDriveAutoConnectOnGesture()` su Cloud Drive/Tutti prima del termine scansione IDB, e banner compatto `#drive-auth-banner` (`renderDriveAuthBannerHtml()`, `updateDriveAuthBannerUI()`) se Safari blocca popup non richiesti alla scadenza del token da 1 ora.
   - **Continuità audio iOS Lock Screen dopo pausa (`SETTORE JS 02`, `SETTORE JS 08`, `SETTORE JS 11`, `SETTORE JS 15`)**: `audioBlobCache` sincronizzato con `audioUrlCache` + `mintFreshAudioUrlFromBlobCache()` per ri-creare `blob:` URL in `0ms` mantenendo intatto il limite RAM; rimosso `navigator.mediaSession.metadata = null` e `updateMediaSessionMetadata()` su `document.hidden` con caching `_lastMsMetaKey` e guardia `_msActionsBound`; `au.play()` chiamato sincronamente in `ms.setActionHandler('play')` prima di eventuali fallback con watchdog 1200ms `recoverLockscreenAudio()`; `eqInit()` disabilitato su `isIOS` e skip DOM updates in `updatePlayState()`/`tick()` a schermo spento.
   - Aggiornati query `?v=192` in `index.html` e `CACHE_NAME = 'gmusic-v192'` in [sw.js](sw.js).
- **v193** — Fix sincronizzazione testi/lyrics in pausa e scorrimento fluido, singola animazione coda da `#fq` fullscreen e continuità swipe su righe già aperte:
   - **Testi / Lyrics illuminati anche in pausa & scorrimento coordinato (`SETTORE CSS 08`, `SETTORE JS 09`, `SETTORE JS 11`)**: bloccato `font-size`/`line-height`/`padding` su `.lyrics-line.active` (zero reflow e salto righe) con enfasi via `transform: scale(1.06)` + `.past`; aggiunta `syncLyricsView()` in `renderNpBar()`, `toggleNpLyrics()`, `prioritizedLyricsLoad()` e `durationchange` così mettere in pausa non azzera mai il DOM né l'evidenziazione; aggiunto `startLyricsRafLoop()`/`stopLyricsRafLoop()` a 60fps per rilevamento immediato del cambio riga, `scrollToActiveLyricLine()` basato su `requestAnimationFrame` ease-out-cubic + `getBoundingClientRect()` (allineato al 42% dell'altezza, interrompibile istantaneamente con `cancelLyricAutoScroll()`), rilevamento scroll manuale solo su gesture reali (`wheel`, `touchmove`, barra di scorrimento desktop) senza falsi trigger da eventi `scroll` programmatici, aggiornamento live durante lo scrub in `setupNpSeeker()` e dedupe `350ms` in `handleLyricJump()`.
   - **Animazione coda singola dal pulsante `#fq` in fullscreen (`SETTORE JS 11`, `SETTORE JS 13`)**: rimossa la doppia chiamata in `#fq.onclick` passando `{ sourceEl: fq }` a `menu(id, 'q', opts)`; `animateTitleToQueue()` ora usa direttamente `sourceElement.getBoundingClientRect()` quando `sourceElement` non è una `.row` evitando il fallback errato sulle righe dietro lo schermo.
   - **Swipe righe continuo dalla posizione già aperta (`SETTORE JS 07`)**: introdotto `rowBaseOffset` (`getRowBaseOffset()`, `applyRowSwipeDrag()`, `finishRowSwipe()`), mantenimento fluido dell'offset `138px` (destra: Coda/Playlist) o `-74px` (sinistra: Elimina) al nuovo trascinamento sulla stessa riga senza ripartire dal centro, chiusura automatica esclusivamente su scroll verticale (pagina o gesto verticale) o tocco/click fuori dalla riga aperta (`onOutsidePress`) e guardia su `m.ontouchend` contro falsi click a fine swipe.
   - Aggiornati query `?v=193` in `index.html` e `CACHE_NAME = 'gmusic-v193'` in [sw.js](sw.js).
- **v194** — Smart Shuffle Engine percettivo a 3 stadi, telemetria comportamentale persistente e persistenza stato shuffle:
   - **Telemetria comportamentale & stato shuffle (`SETTORE JS 01`, `init()`, `deleteSongFromLibrary()`)**: ripristino di `shuffle` (`localStorage` `'shuf'`) all'avvio con sincronizzazione `#shf` e `#np-shuf` in `updateNpControls()`; aggiunta telemetria persistente `shuffleStats` (`'gmusic_shuffle_stats'`: `{ lp, sk, cp }`) con `_sessionPlayedIds`, `saveShuffleStats()`, `recordTrackCompletion()`, `recordTrackEarlySkip()` e `pruneShuffleStats()` richiamato in `init()` e pulizia su `deleteSongFromLibrary()` (anche da `menu()`).
   - **Segnali di ascolto e skip (`SETTORE JS 08`, `SETTORE JS 11`)**: tracciamento automatico in `tick()` al superamento della soglia ascolto (`cntDone`), in `next()` (incluso ramo `uq.length` ed escluso `failedLoad` / scrub-back dopo `cntDone`) per skip precoci e completamenti, e in `handleTrackEnd()` / `tick()` per i loop `rep === 2`.
   - **Motore Smart Shuffle a 3 stadi (`SETTORE JS 06`)**: mantenuto `shuffleArray()` puro e aggiunti `getTrackArtistKeys()` (multi-artista/collab e isolamento sconosciuti), `getTrackAlbumKey()`, `getGenreMoodBuckets()`, Stadio 1 `computeSmartShuffleWeight()` (penalità recenza `rec` + decay temporale `lp` + cooldown sessione + affinità preferiti/scoperta/overplay + skip rate), Stadio 2 `smartShuffleIds()` (raggruppamento bilanciato Martin Fiedler con Efraimidis-Spirakis, sub-distribuzione album e dithering stratificato), Stadio 3 (ottimizzazione locale a finestra `14` anti-collisione artista/album, continuità genere/mood e anti-monotonia a 3+ brani, con invariante di permutazione esatta).
   - **Collegamento entry point shuffle (`index.html`)**: collegati pulsante toolbar `#shf` (`"Casuale intelligente"`), `play(list, i)`, `toggleNpShuffle(e)`, `syncQueueWithDestination()`, `togglePlay()` e rimescolamento al wrap-around Repeat-All (`rep === 1`) in `next()` con guardia anti-ripetizione al confine.
   - Aggiornati query `?v=194` in `index.html`, `CACHE_NAME = 'gmusic-v194'` in [sw.js](sw.js) e documentazione in [CODE_MAP.md](CODE_MAP.md).
- **v195** — Rimozione sottolineature sui link artista/album e blur di sfondo durante trascinamento sidebar:
   - **Artisti & album senza sottolineatura**: rimossa `text-decoration: underline` da `.np-meta-link` (`SETTORE CSS 07`, inclusi hover) e da `#sheet .kv-search-link` mantenendo intatti click/tap di ricerca e highlight su pressione/hover.
   - **Blur sfondo su trascinamento sidebar**: aggiunto overlay `<div id="np-dock-blur-backdrop" class="np-dock-blur-backdrop">` (`backdrop-filter: blur(18px) saturate(140%)`, sotto alle dropzone `#np-drop-left`/`#np-drop-right` e a `#np-bar.np-dock-dragging`), attivato da `setupNpSidebarDock()` su `pointerdown` e disattivato su `pointerup`/`pointercancel`.
   - Aggiornati query `?v=195` in `index.html` e `CACHE_NAME = 'gmusic-v195'` in [sw.js](sw.js).
