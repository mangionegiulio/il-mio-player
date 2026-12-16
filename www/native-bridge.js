/* ==========================================================================
   G MUSIC — NATIVE ANDROID CAPACITOR BRIDGE
   Bridges Web UI / Audio Engine / Google Drive to Kotlin Native Android APIs:
   - GMusicSystemUi       (Edge-to-edge camera cutout & dynamic system bar contrast)
   - GMusicLocalLibrary   (SAF persistent music folder tree + MediaStore + 127.0.0.1 HTTP Range streaming)
   - GMusicMediaSession   (Foreground service, MediaStyle lockscreen notification, AudioFocus, WakeLock)
   - GMusicGoogleAuth     (Native Play Services AuthorizationClient + Chrome Custom Tabs PKCE)
   - GMusicUpdater        (Live OTA + rolling APK release updater from GitHub branch `apk`)
   ========================================================================== */

(function initGMusicNativeBridge() {
  'use strict';

  const cap = typeof window !== 'undefined' ? window.Capacitor : null;
  const isNative = Boolean(
    cap &&
    typeof cap.isNativePlatform === 'function' &&
    cap.isNativePlatform()
  );

  // Allow configuring Vercel API origin outside native APK as well
  const DEFAULT_API_BASE = 'https://il-mio-player.vercel.app';
  function getApiBase() {
    try {
      const saved = (localStorage.getItem('gmusic_vercel_api_base') || '').trim().replace(/\/+$/, '');
      return saved || DEFAULT_API_BASE;
    } catch {
      return DEFAULT_API_BASE;
    }
  }

  window.GMUSIC_REMOTE_API_BASE = isNative ? getApiBase() : '';

  const GMusicNative = {
    isNative,
    versionCode: 0,
    versionName: '2.30.0',
    activeOtaVersion: '2.30.0',
    activeOtaCommit: '',
    isOtaActive: false,
    pendingUpdates: null,
    _initialized: false,
    _lastMsSyncTime: 0,
    _lastMsKey: '',
    _lastPlayStateKey: ''
  };
  window.GMusicNative = GMusicNative;

  if (!isNative) return;

  const P = cap.Plugins || {};
  const SystemUi = P.GMusicSystemUi;
  const LocalLib = P.GMusicLocalLibrary;
  const NativeMedia = P.GMusicMediaSession;
  const NativeAuth = P.GMusicGoogleAuth;
  const Updater = P.GMusicUpdater;
  const CapApp = P.App;
  const CapBrowser = P.Browser;
  const CapHaptics = P.Haptics;
  const CapFilesystem = P.Filesystem;
  const CapShare = P.Share;
  const CapNetwork = P.Network;
  const CapSplash = P.SplashScreen;

  // Mark HTML immediately so edge-to-edge CSS rules apply cleanly
  document.documentElement.classList.add('is-native-android');

  // Unregister any leftover browser Service Worker that might interfere with OTA bundles
  try {
    if ('serviceWorker' in navigator && navigator.serviceWorker.getRegistrations) {
      navigator.serviceWorker.getRegistrations().then(regs => {
        regs.forEach(r => r.unregister().catch(() => {}));
      }).catch(() => {});
    }
  } catch {}

  function safeToast(msg, ms = 2600, tone = '') {
    try {
      if (typeof toast === 'function') toast(msg, ms, tone);
    } catch {}
  }

  // ------------------------------------------------------------------------
  // 1. EDGE-TO-EDGE SYSTEM UI & STATUS BAR CONTRAST SYNC
  // ------------------------------------------------------------------------
  function computeIsLightBackgroundHex(hex) {
    if (!hex || typeof hex !== 'string') return false;
    const h = hex.replace('#', '').trim();
    if (h.length !== 6) return false;
    const r = parseInt(h.slice(0, 2), 16);
    const g = parseInt(h.slice(2, 4), 16);
    const b = parseInt(h.slice(4, 6), 16);
    if (!Number.isFinite(r) || !Number.isFinite(g) || !Number.isFinite(b)) return false;
    const lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
    return lum > 0.62;
  }

  async function refreshAndroidInsets() {
    if (!SystemUi || !SystemUi.getSystemInsets) return;
    try {
      const ins = await SystemUi.getSystemInsets();
      const root = document.documentElement;
      if (ins && Number.isFinite(ins.top)) {
        root.style.setProperty('--android-inset-top', Math.max(0, ins.top) + 'px');
      }
      if (ins && Number.isFinite(ins.bottom)) {
        root.style.setProperty('--android-inset-bottom', Math.max(0, ins.bottom) + 'px');
      }
    } catch {}
  }

  const origSyncStatusBar = typeof syncStatusBarThemeColor === 'function' ? syncStatusBarThemeColor : null;
  let _lastNativeDarkIcons = null;
  if (origSyncStatusBar) {
    window.syncStatusBarThemeColor = function wrappedSyncStatusBarThemeColor() {
      origSyncStatusBar.apply(this, arguments);
      try {
        if (typeof npMorphBusy !== 'undefined' && npMorphBusy) return;
        const meta = document.querySelector('meta[name="theme-color"]');
        const hex = meta ? meta.getAttribute('content') : '#0d0e11';
        const isDarkIcons = computeIsLightBackgroundHex(hex);
        if (_lastNativeDarkIcons === isDarkIcons) return;
        _lastNativeDarkIcons = isDarkIcons;
        if (SystemUi && SystemUi.setSystemBarStyle) {
          SystemUi.setSystemBarStyle({ isDarkContent: isDarkIcons }).catch(() => {});
        }
      } catch {}
    };
  }

  const origDismissSplash = typeof dismissSplash === 'function' ? dismissSplash : null;
  if (origDismissSplash) {
    window.dismissSplash = function wrappedDismissSplash() {
      origDismissSplash.apply(this, arguments);
      if (CapSplash && CapSplash.hide) {
        try { CapSplash.hide({ fadeOutDuration: 260 }).catch(() => {}); } catch {}
      }
    };
  }

  refreshAndroidInsets();
  window.addEventListener('resize', refreshAndroidInsets, { passive: true });
  setTimeout(() => {
    try { window.syncStatusBarThemeColor && window.syncStatusBarThemeColor(); } catch {}
  }, 60);

  // ------------------------------------------------------------------------
  // 2. NATIVE HAPTIC FEEDBACK
  // ------------------------------------------------------------------------
  if (CapHaptics) {
    window.hapticFeedback = function nativeHapticFeedback(kind = 'light') {
      try {
        if (kind === 'selection') {
          if (CapHaptics.selectionChanged) {
            CapHaptics.selectionChanged().catch(() => {});
          } else if (CapHaptics.impact) {
            CapHaptics.impact({ style: 'LIGHT' }).catch(() => {});
          }
          return;
        }
        const styleMap = {
          heavy: 'HEAVY',
          medium: 'MEDIUM',
          light: 'LIGHT'
        };
        const style = styleMap[String(kind || 'light').toLowerCase()] || 'LIGHT';
        if (CapHaptics.impact) {
          CapHaptics.impact({ style }).catch(() => {});
        }
      } catch {}
    };
  }

  // ------------------------------------------------------------------------
  // 3. NATIVE HARDWARE BACK BUTTON & APP LIFECYCLE
  // ------------------------------------------------------------------------
  if (CapApp && CapApp.addListener) {
    CapApp.addListener('backButton', () => {
      try {
        if (typeof hasActiveBackLayer === 'function' && hasActiveBackLayer()) {
          if (typeof performTopmostBackAction === 'function') {
            performTopmostBackAction();
            setTimeout(() => {
              if (typeof syncAppHistoryGuard === 'function') syncAppHistoryGuard();
            }, 45);
            return;
          }
        }
        if (CapApp.minimizeApp) CapApp.minimizeApp().catch(() => {});
      } catch {
        if (CapApp.minimizeApp) CapApp.minimizeApp().catch(() => {});
      }
    });
  }

  // ------------------------------------------------------------------------
  // 4. NATIVE LOCAL MUSIC LIBRARY (SAF FOLDERS + MEDIASTORE + LOOPBACK STREAM)
  // ------------------------------------------------------------------------
  function cleanTitleFallback(tr) {
    if (typeof cleanT === 'function') {
      return cleanT(tr.title) || cleanT((tr.file || '').replace(/\.[^.]+$/, '')) || 'Brano';
    }
    return tr.title || tr.file || 'Brano';
  }

  function cleanArtistFallback(tr) {
    if (typeof cleanA === 'function') {
      return cleanA(tr.artist) || 'Artista sconosciuto';
    }
    return tr.artist || 'Artista sconosciuto';
  }

  function cleanAlbumFallback(tr) {
    if (typeof cleanAl === 'function') {
      return cleanAl(tr.album) || 'Album sconosciuto';
    }
    return tr.album || 'Album sconosciuto';
  }

  async function cacheNativeCoverBlob(songId, coverUrl) {
    if (!songId || !coverUrl) return;
    try {
      const resp = await fetch(coverUrl);
      if (!resp.ok) return;
      const blob = await resp.blob();
      if (!blob || blob.size === 0) return;
      if (typeof coverUrls !== 'undefined' && coverUrls) {
        const prev = coverUrls.get(songId);
        if (prev && prev.startsWith('blob:')) {
          try { URL.revokeObjectURL(prev); } catch {}
        }
        coverUrls.set(songId, URL.createObjectURL(blob));
      }
      if (typeof txCover === 'function') {
        await txCover('readwrite', st => st.put({ id: songId, blob })).catch(() => {});
      }
    } catch {}
  }

  GMusicNative.importNativeTracks = async function importNativeTracks(rawTracks, opts = {}) {
    if (!Array.isArray(rawTracks) || !rawTracks.length) return { added: 0, updated: 0 };
    if (typeof songs === 'undefined' || !Array.isArray(songs)) return { added: 0, updated: 0 };

    const normF = x => String(x || '').replace(/[\xa0\s]+/g, ' ').trim().toLowerCase();
    const byUri = new Map();
    const byFile = new Map();
    for (const s of songs) {
      if (!s) continue;
      if (s.nativeUri) byUri.set(s.nativeUri, s);
      if (s.file && s.source !== 'gdrive') byFile.set(normF(s.file), s);
    }

    let added = 0;
    let updated = 0;
    const toPersist = [];
    const coverJobs = [];

    for (const tr of rawTracks) {
      if (!tr || !tr.uri || !tr.file) continue;
      const fKey = normF(tr.file);
      const existing = byUri.get(tr.uri) || byFile.get(fKey);

      const genClean = typeof cleanG === 'function' ? (cleanG(tr.genre) || '') : (tr.genre || '');
      const gensClean = typeof genreList === 'function' ? genreList(tr.genre) : (genClean ? [genClean] : []);
      const yrClean = typeof yrOf === 'function' ? (yrOf(tr.year) || '') : (tr.year || '');
      const durNum = Number(tr.duration) || 0;

      if (existing) {
        let changed = false;
        if (existing.nativeUri !== tr.uri) { existing.nativeUri = tr.uri; changed = true; }
        if (existing.source !== 'android_native') { existing.source = 'android_native'; changed = true; }
        if (tr.folderUri && existing.folderUri !== tr.folderUri) { existing.folderUri = tr.folderUri; changed = true; }
        if (tr.streamUrl) {
          existing._nativeStreamUrl = tr.streamUrl;
        }
        if ((!existing.duration || existing.duration <= 0) && durNum > 0) {
          existing.duration = durNum;
          changed = true;
        }
        if ((!existing.genre || existing.genre === '') && genClean) {
          existing.genre = genClean;
          existing.genres = gensClean;
          changed = true;
        }
        if (tr.coverUrl && typeof coverUrls !== 'undefined' && !coverUrls.has(existing.id)) {
          coverJobs.push({ id: existing.id, url: tr.coverUrl });
        }
        if (changed) {
          updated++;
          toPersist.push(existing);
        }
      } else {
        const sid = tr.id || ('and_' + Date.now().toString(36) + Math.random().toString(36).slice(2, 7));
        const songObj = {
          id: sid,
          source: 'android_native',
          nativeUri: tr.uri,
          folderUri: tr.folderUri || '',
          file: tr.file,
          size: Number(tr.size) || 0,
          mod: Number(tr.mod) || Date.now(),
          duration: durNum,
          title: cleanTitleFallback(tr),
          artist: cleanArtistFallback(tr),
          album: cleanAlbumFallback(tr),
          year: yrClean,
          genre: genClean,
          genres: gensClean,
          tagV: typeof TAG_V !== 'undefined' ? TAG_V : 2,
          fav: false,
          hasReadTags: true,
          noCover: !tr.coverUrl,
          _nativeStreamUrl: tr.streamUrl || ''
        };
        songs.push(songObj);
        byUri.set(songObj.nativeUri, songObj);
        byFile.set(fKey, songObj);
        toPersist.push(songObj);
        added++;
        if (tr.coverUrl) {
          coverJobs.push({ id: sid, url: tr.coverUrl });
        }
      }
    }

    if (toPersist.length && typeof tx === 'function') {
      try {
        await tx('readwrite', st => {
          for (const s of toPersist) {
            const cleanCopy = Object.assign({}, s);
            delete cleanCopy._nativeStreamUrl;
            st.put(cleanCopy);
          }
        });
      } catch {}
    }

    if ((added > 0 || updated > 0) && typeof render === 'function') {
      render();
    }

    // Populate covers in small batches without blocking playback/scroll
    if (coverJobs.length) {
      (async () => {
        for (let i = 0; i < coverJobs.length; i += 6) {
          const slice = coverJobs.slice(i, i + 6);
          await Promise.all(slice.map(job => cacheNativeCoverBlob(job.id, job.url)));
        }
        if (!opts.silent && typeof render === 'function') render();
      })();
    }

    return { added, updated };
  };

  GMusicNative.pickAndroidMusicFolder = async function pickAndroidMusicFolder() {
    if (!LocalLib || !LocalLib.pickMusicFolder) return;
    try {
      safeToast('Apro selettore cartelle Android...', 1800, 'loading');
      const res = await LocalLib.pickMusicFolder();
      if (!res || res.cancelled) return;
      const list = Array.isArray(res.tracks) ? res.tracks : [];
      if (!list.length) {
        safeToast(`Nessun file audio trovato in "${res.folderName || 'cartella'}"`, 3200);
        return;
      }
      const stats = await GMusicNative.importNativeTracks(list);
      safeToast(
        `${res.folderName || 'Cartella'}: +${stats.added} nuovi brani (${list.length} trovati)`,
        3400,
        'ok'
      );
    } catch (e) {
      safeToast('Errore lettura cartella Android', 3000, 'err');
    }
  };

  GMusicNative.scanAndroidMediaStore = async function scanAndroidMediaStore() {
    if (!LocalLib || !LocalLib.scanDeviceAudio) return;
    try {
      safeToast('Scansione libreria musicale del telefono...', 3200, 'loading');
      const res = await LocalLib.scanDeviceAudio();
      const list = (res && Array.isArray(res.tracks)) ? res.tracks : [];
      if (!list.length) {
        safeToast('Nessun brano musicale trovato su Android', 3200);
        return;
      }
      const stats = await GMusicNative.importNativeTracks(list);
      safeToast(`Libreria Android: +${stats.added} brani (${list.length} totali)`, 3400, 'ok');
    } catch (e) {
      safeToast('Permesso audio negato o libreria non leggibile', 3500, 'err');
    }
  };

  GMusicNative.syncSavedFoldersSilent = async function syncSavedFoldersSilent(showToast = false) {
    if (!LocalLib || !LocalLib.scanSavedFolders) return;
    try {
      if (showToast) safeToast('Sincronizzo cartelle locali...', 2200, 'loading');
      const res = await LocalLib.scanSavedFolders();
      const list = (res && Array.isArray(res.tracks)) ? res.tracks : [];
      const stats = await GMusicNative.importNativeTracks(list, { silent: !showToast });
      if (showToast) {
        safeToast(`Sincronizzate (${stats.added} nuovi, ${list.length} tracce)`, 2800, 'ok');
      }
    } catch {}
  };

  GMusicNative.openAndroidImportModal = async function openAndroidImportModal() {
    if (typeof sheet !== 'function') return GMusicNative.pickAndroidMusicFolder();
    let savedFolders = [];
    try {
      const fRes = LocalLib && LocalLib.getSavedFolders ? await LocalLib.getSavedFolders() : { folders: [] };
      savedFolders = Array.isArray(fRes.folders) ? fRes.folders : [];
    } catch {}

    const foldersHtml = savedFolders.length
      ? `<div class="and-folder-list">` + savedFolders.map((f, idx) => `
          <div class="and-folder-row">
            <span class="and-folder-name">${typeof esc === 'function' ? esc(f.name || f.uri) : (f.name || 'Cartella')}</span>
            <button type="button" data-and-rm="${idx}" style="padding:4px 10px;border-radius:8px;font-size:11px">Rimuovi</button>
          </div>`).join('') + `</div>`
      : `<p style="font-size:12px;color:var(--mut);margin:6px 0">Nessuna cartella persistente collegata.</p>`;

    const e = sheet(`
      <h3>Importa Musica Android</h3>
      <p style="font-size:12.5px;color:var(--mut);margin:0 0 10px;line-height:1.45">
        Streaming nativo diretto dai file del telefono a <b>0 MB di copia</b>, con tag ID3, copertine ed equalizzatore attivi.
      </p>
      <div style="display:flex;flex-direction:column;gap:8px;margin-bottom:10px">
        <button type="button" id="and-imp-saf" class="pri" style="height:44px;font-size:13.5px">Seleziona Cartella Musica (Android)</button>
        <button type="button" id="and-imp-mediastore" style="height:42px;font-size:13px;font-weight:700">Scansiona tutta la musica del telefono</button>
        <button type="button" id="and-imp-files" style="height:40px;font-size:12.5px">Seleziona singoli file audio</button>
      </div>
      <div class="and-native-card">
        <h4>Cartelle collegate (${savedFolders.length})</h4>
        ${foldersHtml}
        ${savedFolders.length ? `<button type="button" id="and-imp-resync" style="width:100%;margin-top:4px;font-size:12px;font-weight:700">Ri-sincronizza cartelle ora</button>` : ''}
      </div>
      <button type="button" id="and-imp-close" style="margin-top:10px">Chiudi</button>
    `);

    const closeBtn = e.querySelector('#and-imp-close');
    if (closeBtn) closeBtn.onclick = () => { e.style.display = 'none'; };

    const safBtn = e.querySelector('#and-imp-saf');
    if (safBtn) safBtn.onclick = () => { e.style.display = 'none'; GMusicNative.pickAndroidMusicFolder(); };

    const msBtn = e.querySelector('#and-imp-mediastore');
    if (msBtn) msBtn.onclick = () => { e.style.display = 'none'; GMusicNative.scanAndroidMediaStore(); };

    const filesBtn = e.querySelector('#and-imp-files');
    if (filesBtn) filesBtn.onclick = () => {
      e.style.display = 'none';
      const fi = document.getElementById('file');
      if (fi) fi.click();
    };

    const resyncBtn = e.querySelector('#and-imp-resync');
    if (resyncBtn) resyncBtn.onclick = () => { e.style.display = 'none'; GMusicNative.syncSavedFoldersSilent(true); };

    e.querySelectorAll('[data-and-rm]').forEach(btn => {
      btn.onclick = async () => {
        const idx = Number(btn.getAttribute('data-and-rm'));
        const target = savedFolders[idx];
        if (!target || !LocalLib || !LocalLib.removeSavedFolder) return;
        await LocalLib.removeSavedFolder({ uri: target.uri }).catch(() => {});
        safeToast('Cartella scollegata', 1800);
        GMusicNative.openAndroidImportModal();
      };
    });
  };

  // Override folder pickers directly to Android SAF & Native Import Sheet
  window.pickLocalDirectory = GMusicNative.pickAndroidMusicFolder;
  window.openFolderPicker = GMusicNative.openAndroidImportModal;

  // Intercept clicks on #imp-wrap-btn (+ button in Feed) to offer Native Android Import options
  document.addEventListener('click', ev => {
    const label = ev.target && ev.target.closest ? ev.target.closest('#imp-wrap-btn') : null;
    if (!label) return;
    ev.preventDefault();
    ev.stopPropagation();
    GMusicNative.openAndroidImportModal();
  }, true);

  // Override getTrackAudioUrl for native Android tracks (`source === 'android_native'` / `nativeUri`)
  const origGetTrackAudioUrl = typeof getTrackAudioUrl === 'function' ? getTrackAudioUrl : null;
  if (origGetTrackAudioUrl) {
    window.getTrackAudioUrl = async function wrappedGetTrackAudioUrl(id, opts = {}) {
      const s = typeof byId === 'function' ? byId(id) : null;
      if (s && s.nativeUri && LocalLib && LocalLib.getStreamUrl) {
        try {
          if (s._nativeStreamUrl) {
            if (typeof audioUrlCache !== 'undefined' && audioUrlCache) {
              audioUrlCache.set(id, s._nativeStreamUrl);
            }
            return s._nativeStreamUrl;
          }
          const res = await LocalLib.getStreamUrl({ uri: s.nativeUri });
          if (res && res.streamUrl) {
            s._nativeStreamUrl = res.streamUrl;
            if (typeof audioUrlCache !== 'undefined' && audioUrlCache) {
              audioUrlCache.set(id, res.streamUrl);
            }
            return res.streamUrl;
          }
        } catch {}
      }
      return origGetTrackAudioUrl.apply(this, arguments);
    };
  }

  // Also ensure sync lookup refreshes loopback URL cache seamlessly
  const origGetTrackAudioUrlSync = typeof getTrackAudioUrlSync === 'function' ? getTrackAudioUrlSync : null;
  if (origGetTrackAudioUrlSync) {
    window.getTrackAudioUrlSync = function wrappedGetTrackAudioUrlSync(id) {
      const existing = origGetTrackAudioUrlSync.apply(this, arguments);
      if (existing) return existing;
      const s = typeof byId === 'function' ? byId(id) : null;
      if (s && s._nativeStreamUrl) return s._nativeStreamUrl;
      return null;
    };
  }

  // ------------------------------------------------------------------------
  // 5. NATIVE FOREGROUND MEDIA SESSION, LOCKSCREEN & AUDIO FOCUS
  // ------------------------------------------------------------------------
  function pushNativeMetadata(s, customCover) {
    if (!NativeMedia || !NativeMedia.updateMetadata || !s) return;
    try {
      const cov = customCover || (typeof getCover === 'function' ? getCover(s) : '') || '';
      const durMs = Math.round(((Number.isFinite(au?.duration) && au.duration > 0) ? au.duration : (Number(s.duration) || 0)) * 1000);
      const albumName = (s.album && s.album !== 'Album sconosciuto' && s.album !== s.title) ? s.album : 'G MUSIC';
      const key = `${s.id}|||${s.title || ''}|||${s.artist || ''}|||${albumName}|||${cov}`;
      if (key === GMusicNative._lastMsKey && durMs === 0) return;
      GMusicNative._lastMsKey = key;

      NativeMedia.updateMetadata({
        title: s.title || s.file || 'G MUSIC',
        artist: s.artist || '',
        album: albumName,
        durationMs: durMs,
        artworkUrl: cov
      }).catch(() => {});
    } catch {}
  }

  function pushNativePlaybackState(force = false) {
    if (!NativeMedia || !NativeMedia.updatePlaybackState) return;
    try {
      const auEl = typeof au !== 'undefined' ? au : document.getElementById('au');
      if (!auEl) return;
      const playing = !auEl.paused;
      const posMs = Math.round((Number.isFinite(auEl.currentTime) ? auEl.currentTime : 0) * 1000);
      const curSong = typeof cur === 'function' ? cur() : null;
      const durMs = Math.round(((Number.isFinite(auEl.duration) && auEl.duration > 0) ? auEl.duration : (Number(curSong?.duration) || 0)) * 1000);
      const rate = Number.isFinite(auEl.playbackRate) && auEl.playbackRate > 0 ? auEl.playbackRate : 1.0;

      const key = `${playing ? 1 : 0}|${Math.round(posMs / 500)}|${durMs}|${rate}`;
      if (!force && key === GMusicNative._lastPlayStateKey) return;
      GMusicNative._lastPlayStateKey = key;

      NativeMedia.updatePlaybackState({
        isPlaying: playing,
        positionMs: posMs,
        durationMs: durMs,
        playbackRate: rate
      }).catch(() => {});
    } catch {}
  }

  const origUpdateMsMeta = typeof updateMediaSessionMetadata === 'function' ? updateMediaSessionMetadata : null;
  if (origUpdateMsMeta) {
    window.updateMediaSessionMetadata = function wrappedUpdateMediaSessionMetadata(s, customCover) {
      origUpdateMsMeta.apply(this, arguments);
      pushNativeMetadata(s, customCover);
    };
  }

  const origUpdatePlayState = typeof updatePlayState === 'function' ? updatePlayState : null;
  if (origUpdatePlayState) {
    window.updatePlayState = function wrappedUpdatePlayState() {
      origUpdatePlayState.apply(this, arguments);
      pushNativePlaybackState(true);
    };
  }

  if (NativeMedia && NativeMedia.addListener) {
    NativeMedia.addListener('mediaAction', ev => {
      if (!ev || !ev.action) return;
      const auEl = typeof au !== 'undefined' ? au : document.getElementById('au');
      try {
        if (ev.action === 'next' && typeof next === 'function') {
          if (typeof cancelActiveMix === 'function') cancelActiveMix();
          if (typeof clearFade === 'function') clearFade();
          if (typeof setAudioVol === 'function') setAudioVol(1);
          next();
        } else if (ev.action === 'prev' && typeof prev === 'function') {
          if (typeof cancelActiveMix === 'function') cancelActiveMix();
          if (typeof clearFade === 'function') clearFade();
          if (typeof setAudioVol === 'function') setAudioVol(1);
          prev(true);
        } else if (ev.action === 'play') {
          if (typeof clearFade === 'function') clearFade();
          if (typeof setAudioVol === 'function') setAudioVol(1);
          if (auEl && auEl.paused) auEl.play().catch(() => {});
          if (typeof updatePlayState === 'function') updatePlayState();
        } else if (ev.action === 'pause') {
          if (typeof cancelActiveMix === 'function') cancelActiveMix();
          if (typeof clearFade === 'function') clearFade();
          if (auEl && !auEl.paused) auEl.pause();
          if (typeof saveLast === 'function') saveLast();
          if (typeof updatePlayState === 'function') updatePlayState();
        } else if (ev.action === 'seekto' && Number.isFinite(Number(ev.seekMs)) && auEl) {
          const targetSec = Math.max(0, Number(ev.seekMs) / 1000);
          const dur = Number.isFinite(auEl.duration) && auEl.duration > 0 ? auEl.duration : 0;
          auEl.currentTime = dur > 0 ? Math.min(targetSec, Math.max(0, dur - 0.3)) : targetSec;
          if (typeof tick === 'function') tick();
          pushNativePlaybackState(true);
        }
      } catch {}
    });
  }

  function bindAudioEventsForNative() {
    const auEl = typeof au !== 'undefined' ? au : document.getElementById('au');
    if (!auEl || auEl._nativeBound) return;
    auEl._nativeBound = true;
    auEl.addEventListener('play', () => pushNativePlaybackState(true));
    auEl.addEventListener('pause', () => pushNativePlaybackState(true));
    auEl.addEventListener('seeked', () => pushNativePlaybackState(true));
    auEl.addEventListener('loadedmetadata', () => {
      const s = typeof cur === 'function' ? cur() : null;
      if (s) pushNativeMetadata(s);
      pushNativePlaybackState(true);
    });
    auEl.addEventListener('timeupdate', () => {
      const now = Date.now();
      if (now - GMusicNative._lastMsSyncTime > 4500) {
        GMusicNative._lastMsSyncTime = now;
        pushNativePlaybackState(false);
      }
    });
  }
  bindAudioEventsForNative();

  // ------------------------------------------------------------------------
  // 6. NATIVE GOOGLE DRIVE AUTH (GMS AUTHORIZATION + WEB LOOPBACK CCT)
  // ------------------------------------------------------------------------
  let _silentAuthInFlight = null;
  let _interactiveAuthInFlight = null;

  function withTimeout(promise, ms, fallbackVal) {
    return new Promise(resolve => {
      let settled = false;
      const t = setTimeout(() => {
        if (!settled) { settled = true; resolve(fallbackVal); }
      }, ms);
      Promise.resolve(promise).then(v => {
        if (!settled) { settled = true; clearTimeout(t); resolve(v); }
      }).catch(err => {
        if (!settled) {
          settled = true;
          clearTimeout(t);
          resolve({ error: (err && err.message) || 'native_exception', needsSha1Setup: true });
        }
      });
    });
  }

  async function requestNativeDriveAuth(opts = {}) {
    if (!NativeAuth || !NativeAuth.authorizeDrive) return null;
    const interactive = Boolean(opts && opts.interactive);
    const preferMethod = (opts && opts.preferMethod) || 'auto';
    if (interactive && _interactiveAuthInFlight) return _interactiveAuthInFlight;
    if (!interactive && _silentAuthInFlight) return _silentAuthInFlight;

    const clientId = (opts && opts.clientId) || (typeof getDriveConfig === 'function' ? getDriveConfig().clientId : '') || '';

    const runner = (async () => {
      try {
        if (interactive) GMusicNative._lastAuthError = '';

        // Explicit 1-tap Play Services mode (or no Web Client ID available)
        if (!interactive || preferMethod === 'gms' || !clientId) {
          const res = await withTimeout(
            NativeAuth.authorizeDrive({ interactive }),
            interactive ? 12000 : 4500,
            { needsSha1Setup: true, error: 'gms_timeout' }
          );
          if (res && res.accessToken) {
            GMusicNative._lastAuthError = '';
            if (typeof saveDriveToken === 'function') saveDriveToken(res.accessToken, res.expiresIn || 3500);
            window._driveAuthExpired = false;
            window._driveAuthNeedsInteraction = false;
            if (typeof scheduleDrivePreviewBuffer === 'function') scheduleDrivePreviewBuffer(50);
            return res.accessToken;
          }
          if (interactive && res && res.error) {
            GMusicNative._lastAuthError = res.needsSha1Setup
              ? `Client Android SHA-1 non configurato (${res.errorCode ?? res.error}). Usa l'Opzione 1 con Client ID Web o aggiungi lo SHA-1 su Cloud Console.`
              : `Accesso Google: ${res.error}`;
          }
          window._driveAuthNeedsInteraction = true;
          if (typeof updateDriveAuthBannerUI === 'function') updateDriveAuthBannerUI();
          return null;
        }

        // Default interactive flow when Web Client ID is provided:
        // 1. Instant silent check if Android SHA-1 grant already exists (<2s, no broken chooser popup!)
        const silentRes = await withTimeout(
          NativeAuth.authorizeDrive({ interactive: false }),
          2000,
          { needsInteraction: true }
        );
        if (silentRes && silentRes.accessToken) {
          GMusicNative._lastAuthError = '';
          if (typeof saveDriveToken === 'function') saveDriveToken(silentRes.accessToken, silentRes.expiresIn || 3500);
          window._driveAuthExpired = false;
          window._driveAuthNeedsInteraction = false;
          if (typeof scheduleDrivePreviewBuffer === 'function') scheduleDrivePreviewBuffer(50);
          return silentRes.accessToken;
        }

        // 2. Go straight to Chrome Custom Tabs + dual-stack loopback OAuth for Web Client ID
        if (NativeAuth.authorizeDriveWebLoopback) {
          safeToast('Apro accesso Google in Chrome...', 2400, 'loading');
          const loopRes = await withTimeout(
            NativeAuth.authorizeDriveWebLoopback({ clientId }),
            180000,
            { error: 'loopback_timeout', method: 'web_loopback' }
          );
          if (loopRes && loopRes.accessToken) {
            GMusicNative._lastAuthError = '';
            if (typeof saveDriveToken === 'function') saveDriveToken(loopRes.accessToken, loopRes.expiresIn || 3500);
            window._driveAuthExpired = false;
            window._driveAuthNeedsInteraction = false;
            if (typeof scheduleDrivePreviewBuffer === 'function') scheduleDrivePreviewBuffer(50);
            return loopRes.accessToken;
          }
          if (loopRes && loopRes.error) {
            GMusicNative._lastAuthError = loopRes.cancelled
              ? 'Scheda Chrome chiusa prima di completare il login. Assicurati di aver aggiunto http://localhost:48271/oauth2callback agli URI autorizzati su Cloud Console.'
              : `Errore OAuth Chrome: ${loopRes.error}`;
          }
        }

        window._driveAuthNeedsInteraction = true;
        if (typeof updateDriveAuthBannerUI === 'function') updateDriveAuthBannerUI();
      } catch (err) {
        if (interactive) {
          GMusicNative._lastAuthError = (err && err.message) || 'Errore sconosciuto login Drive';
        }
      }
      return typeof getDriveToken === 'function' ? getDriveToken() : null;
    })().finally(() => {
      if (interactive) _interactiveAuthInFlight = null;
      else _silentAuthInFlight = null;
    });

    if (interactive) _interactiveAuthInFlight = runner;
    else _silentAuthInFlight = runner;
    return runner;
  }

  window.ensureDriveToken = async function nativeEnsureDriveToken(opts = {}) {
    const forceRefresh = Boolean(opts && opts.forceRefresh);
    const existing = (!forceRefresh && typeof getDriveToken === 'function') ? getDriveToken() : null;
    if (existing) {
      window._driveAuthNeedsInteraction = false;
      return existing;
    }
    return requestNativeDriveAuth(opts);
  };

  window.openGoogleDrivePicker = async function nativeOpenGoogleDrivePicker(clientId, apiKey, plName, forceConsent = false) {
    if (!forceConsent && typeof getDriveToken === 'function') {
      const cached = getDriveToken();
      if (cached && typeof openNativeDriveBrowser === 'function') {
        openNativeDriveBrowser(cached, plName, clientId, apiKey);
        return;
      }
    }
    safeToast('Verifica accesso Google in corso...', 2500, 'loading');
    const tok = await requestNativeDriveAuth({ interactive: true, clientId, preferMethod: 'loopback' });
    if (tok) {
      if (typeof openNativeDriveBrowser === 'function') {
        openNativeDriveBrowser(tok, plName, clientId, apiKey);
      }
      return;
    }
    safeToast(
      GMusicNative._lastAuthError || 'Accesso Google Drive non riuscito. Aggiungi http://localhost:48271/oauth2callback al Client Web.',
      6000,
      'err'
    );
  };

  // Enhance googleDriveImportModal() with clean layout (inputs + primary button at top, Android URI & SHA-1 below)
  const origDriveModal = typeof googleDriveImportModal === 'function' ? googleDriveImportModal : null;
  if (origDriveModal) {
    window.googleDriveImportModal = function wrappedGoogleDriveImportModal() {
      origDriveModal.apply(this, arguments);
      setTimeout(async () => {
        const paneOauth = document.getElementById('gd-pane-oauth');
        const slot = document.getElementById('android-gdrive-native-slot');
        const tabOauth = document.getElementById('gd-tab-oauth');
        const sheetCard = document.querySelector('#sheet > div');
        if (sheetCard) sheetCard.scrollTop = 0;
        if (tabOauth) {
          tabOauth.addEventListener('click', () => {
            if (sheetCard) sheetCard.scrollTop = 0;
          });
        }
        if (paneOauth) {
          // Hide redundant desktop "Origine per Google Cloud Console: https://localhost" box
          const firstDiv = paneOauth.firstElementChild;
          if (firstDiv && firstDiv.id !== 'android-gdrive-native-slot' && /Origine per Google Cloud Console/i.test(firstDiv.textContent || '')) {
            firstDiv.style.display = 'none';
          }
          // Move Android configuration slot AFTER the #gd-launch-picker action row so the button is immediately reachable
          if (slot) paneOauth.appendChild(slot);
        }
        if (!slot) return;

        let sigInfo = {
          packageName: 'com.gmusic.app',
          sha1: 'Caricamento...',
          loopbackRedirectUri: 'http://localhost:48271/oauth2callback'
        };
        try {
          if (NativeAuth && NativeAuth.getAppSignatureSha1) {
            sigInfo = await NativeAuth.getAppSignatureSha1();
          }
        } catch {}
        const loopUri = sigInfo.loopbackRedirectUri || 'http://localhost:48271/oauth2callback';

        const prevErr = document.getElementById('and-gdrive-err-banner');
        if (prevErr) prevErr.remove();
        if (GMusicNative._lastAuthError && paneOauth) {
          const launchBtn = document.getElementById('gd-launch-picker');
          const btnRow = launchBtn ? launchBtn.parentElement : null;
          const errEl = document.createElement('div');
          errEl.id = 'and-gdrive-err-banner';
          errEl.style.cssText = 'margin:0 0 10px;padding:8px 10px;border-radius:10px;background:rgba(239,68,68,0.16);border:1px solid rgba(239,68,68,0.38);color:#fca5a5;font-size:11.5px;line-height:1.4';
          errEl.textContent = GMusicNative._lastAuthError;
          if (btnRow && btnRow.parentNode === paneOauth) paneOauth.insertBefore(errEl, btnRow);
          else paneOauth.insertBefore(errEl, slot);
        }

        const shouldAutoOpen = Boolean(GMusicNative._lastAuthError);
        slot.innerHTML = `
          <details class="and-sha-box" ${shouldAutoOpen ? 'open' : ''}>
            <summary>Configurazione Android · URI Redirect &amp; SHA-1 &rsaquo;</summary>
            <div style="margin-top:10px">
              <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;margin-bottom:4px">
                <b>Opzione 1 · Web Client ID (Consigliata)</b>
                <button type="button" id="and-copy-loopuri" style="padding:3px 9px;border-radius:8px;font-size:11px;font-weight:700">Copia URI</button>
              </div>
              <span style="opacity:0.82">Aggiungi questo URI agli <b>URI di reindirizzamento autorizzati</b> del tuo Web Client ID su Google Cloud:</span>
              <code class="and-sha-code" style="margin-bottom:10px">${typeof esc === 'function' ? esc(loopUri) : loopUri}</code>
              <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;margin-bottom:4px">
                <b>Opzione 2 · Client Android 1-Tap (${typeof esc === 'function' ? esc(sigInfo.packageName) : sigInfo.packageName})</b>
                <button type="button" id="and-copy-sha1" style="padding:3px 9px;border-radius:8px;font-size:11px;font-weight:700">Copia SHA-1</button>
              </div>
              <span style="opacity:0.82">Oppure crea un ID client <b>Android</b> su Cloud Console con questo SHA-1:</span>
              <code class="and-sha-code" style="margin-bottom:8px">${typeof esc === 'function' ? esc(sigInfo.sha1 || 'Non disponibile') : (sigInfo.sha1 || '')}</code>
              <button type="button" id="and-try-gms" style="width:100%;padding:7px 10px;border-radius:10px;font-size:11.5px;font-weight:700">Prova accesso 1-Tap Android (Play Services)</button>
            </div>
          </details>`;
        const cpUriBtn = slot.querySelector('#and-copy-loopuri');
        if (cpUriBtn) {
          cpUriBtn.onclick = async () => {
            try { await navigator.clipboard.writeText(loopUri); } catch {}
            safeToast('URI Loopback copiato negli appunti!', 2200, 'ok');
          };
        }
        const cpBtn = slot.querySelector('#and-copy-sha1');
        if (cpBtn && sigInfo.sha1) {
          cpBtn.onclick = async () => {
            try { await navigator.clipboard.writeText(sigInfo.sha1); } catch {}
            safeToast('SHA-1 copiato negli appunti!', 2200, 'ok');
          };
        }
        const gmsBtn = slot.querySelector('#and-try-gms');
        if (gmsBtn) {
          gmsBtn.onclick = async () => {
            const clientId = document.getElementById('gd-oauth-client-id')?.value?.trim() || '';
            const apiKey = document.getElementById('gd-oauth-api-key')?.value?.trim() || '';
            const plName = document.getElementById('gd-pl-name')?.value?.trim() || 'Google Drive';
            safeToast('Avvio Play Services 1-Tap...', 2000, 'loading');
            const tok = await requestNativeDriveAuth({ interactive: true, clientId, preferMethod: 'gms' });
            if (tok && typeof openNativeDriveBrowser === 'function') {
              openNativeDriveBrowser(tok, plName, clientId, apiKey);
            } else {
              safeToast(GMusicNative._lastAuthError || 'Client Android SHA-1 non ancora autorizzato', 4500, 'err');
            }
          };
        }
      }, 20);
    };
  }

  // ------------------------------------------------------------------------
  // 7. NATIVE EXPORT & SHARE (BACKUP .JSON / .TXT)
  // ------------------------------------------------------------------------
  const origTriggerTextDownload = typeof triggerTextDownload === 'function' ? triggerTextDownload : null;
  window.triggerTextDownload = async function nativeTriggerTextDownload(filename, content, mime = 'application/json;charset=utf-8') {
    if (CapFilesystem && CapFilesystem.writeFile) {
      try {
        const safePath = `GMusic/${filename}`;
        const writeRes = await CapFilesystem.writeFile({
          path: safePath,
          data: String(content || ''),
          directory: 'DOCUMENTS',
          encoding: 'utf8',
          recursive: true
        });
        if (CapShare && CapShare.share && writeRes && writeRes.uri) {
          await CapShare.share({
            title: filename,
            url: writeRes.uri,
            dialogTitle: 'Esporta backup G MUSIC'
          }).catch(() => {});
        }
        safeToast(`Salvato in Documenti/${safePath}`, 3000, 'ok');
        return;
      } catch {}
    }
    if (origTriggerTextDownload) {
      origTriggerTextDownload.apply(this, arguments);
    }
  };

  // ------------------------------------------------------------------------
  // 8. OTA & NATIVE APK AUTO-UPDATER FROM BRANCH `apk` + DEDICATED UI BUTTON
  // ------------------------------------------------------------------------
  const SVG_UPDATE = '<svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round" style="pointer-events:none"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>';
  const RELEASES_PAGE_URL = 'https://github.com/mangionegiulio/il-mio-player/releases/tag/apk-latest';

  function syncUpdateBadgeDots() {
    const active = Boolean(GMusicNative.hasPendingUpdate);
    document.querySelectorAll('.and-update-icon-btn').forEach(btn => {
      btn.classList.toggle('has-update', active);
    });
  }

  function injectAndroidActionButtons() {
    try {
      const feedDeck = document.querySelector('.feed-top-deck');
      if (feedDeck && !document.getElementById('and-feed-update-btn')) {
        const btn = document.createElement('button');
        btn.id = 'and-feed-update-btn';
        btn.type = 'button';
        btn.className = 'feed-icon-act and-update-icon-btn';
        btn.title = 'Ricerca aggiornamenti';
        btn.setAttribute('aria-label', 'Ricerca aggiornamenti');
        btn.innerHTML = SVG_UPDATE;
        btn.onclick = () => GMusicNative.openUpdatesModal();
        const gdl = document.getElementById('gdl');
        if (gdl && gdl.parentNode === feedDeck) feedDeck.insertBefore(btn, gdl.nextSibling);
        else feedDeck.appendChild(btn);
      }

      const plBar = document.querySelector('.bar.pl-list-bar');
      if (plBar && !document.getElementById('and-pl-update-btn')) {
        const btn2 = document.createElement('button');
        btn2.id = 'and-pl-update-btn';
        btn2.type = 'button';
        btn2.className = 'bar-icon-btn and-update-icon-btn';
        btn2.title = 'Ricerca aggiornamenti';
        btn2.setAttribute('aria-label', 'Ricerca aggiornamenti');
        btn2.innerHTML = SVG_UPDATE;
        btn2.onclick = () => GMusicNative.openUpdatesModal();
        const bkp = document.getElementById('bkp');
        if (bkp && bkp.parentNode === plBar) plBar.insertBefore(btn2, bkp.nextSibling);
        else plBar.appendChild(btn2);
      }

      const emptyGd = document.getElementById('empty-gd-btn');
      if (emptyGd && emptyGd.parentElement && !document.getElementById('and-empty-update-btn')) {
        const btn3 = document.createElement('button');
        btn3.id = 'and-empty-update-btn';
        btn3.type = 'button';
        btn3.className = 'and-update-icon-btn';
        btn3.style.cssText = 'padding:13px 18px;font-size:13.5px;border-radius:18px;display:inline-flex;align-items:center;gap:6px';
        btn3.innerHTML = SVG_UPDATE + '<span>Ricerca aggiornamenti</span>';
        btn3.onclick = () => GMusicNative.openUpdatesModal();
        emptyGd.parentElement.appendChild(btn3);
      }
      syncUpdateBadgeDots();
    } catch {}
  }

  const origRender = typeof render === 'function' ? render : null;
  if (origRender) {
    window.render = function wrappedRenderForAndroid() {
      origRender.apply(this, arguments);
      injectAndroidActionButtons();
    };
  }
  const mainElForObs = document.getElementById('main');
  if (mainElForObs && typeof MutationObserver !== 'undefined') {
    const obs = new MutationObserver(() => injectAndroidActionButtons());
    obs.observe(mainElForObs, { childList: true });
  }
  setTimeout(injectAndroidActionButtons, 50);

  function ensureUpdateBannerEl() {
    let el = document.getElementById('android-update-banner');
    if (el) return el;
    el = document.createElement('div');
    el.id = 'android-update-banner';
    document.body.appendChild(el);
    return el;
  }

  function hideUpdateBanner() {
    const el = document.getElementById('android-update-banner');
    if (el) el.classList.remove('visible');
  }

  function renderUpdatesModalStatus(res, errMsg = '') {
    const statusBox = document.getElementById('and-upd-status');
    const actionBtn = document.getElementById('and-upd-action-btn');
    if (!statusBox) return;

    if (errMsg) {
      statusBox.innerHTML = `<span style="color:#fca5a5;font-weight:700">${typeof esc === 'function' ? esc(errMsg) : errMsg}</span>`;
      if (actionBtn) actionBtn.style.display = 'none';
      return;
    }

    if (!res) {
      statusBox.innerHTML = '<span>Controllo aggiornamenti su GitHub (branch <code>apk</code>)...</span>';
      if (actionBtn) actionBtn.style.display = 'none';
      return;
    }

    if (res.hasApkUpdate && res.apkRelease) {
      const rel = res.apkRelease;
      const sizeMb = rel.apkSize ? ` · ${(rel.apkSize / (1024 * 1024)).toFixed(1)} MB` : '';
      const sigWarn = res.signatureMismatch
        ? `<div style="margin-top:6px;padding:7px 9px;border-radius:8px;background:rgba(245,158,11,0.14);border:1px solid rgba(245,158,11,0.35);color:#fcd34d;font-size:11.5px;line-height:1.4"><b>Cambio firma APK (una tantum):</b> fai un Backup, disinstalla la vecchia versione e installa questa nuova build; dai prossimi aggiornamenti l'installazione sarà diretta.</div>`
        : '';
      const otaAltBtn = (res.hasOtaUpdate && res.otaManifest)
        ? `<button type="button" id="and-upd-ota-alt" style="margin-top:6px;width:100%;padding:8px 10px;border-radius:10px;border:1px solid rgba(255,255,255,0.16);background:rgba(255,255,255,0.06);color:inherit;font-size:12px;font-weight:600;cursor:pointer">Oppure applica solo aggiornamento rapido OTA</button>`
        : '';
      statusBox.innerHTML = `
        <b style="color:#10b981;display:block;margin-bottom:3px">Nuova build APK disponibile!</b>
        <span>Versione <b>v${rel.versionName || 'nuova'}</b> (build ${rel.versionCode || ''})${sizeMb}</span>${sigWarn}${otaAltBtn}`;
      if (otaAltBtn) {
        const altBtn = document.getElementById('and-upd-ota-alt');
        if (altBtn) altBtn.onclick = () => GMusicNative.applyOtaNow(res.otaManifest);
      }
      if (actionBtn) {
        actionBtn.style.display = 'block';
        actionBtn.disabled = false;
        actionBtn.textContent = 'Scarica & Installa nuovo APK';
        actionBtn.onclick = () => GMusicNative.installApkNow(rel);
      }
      return;
    }

    if (res.hasOtaUpdate && res.otaManifest) {
      const man = res.otaManifest;
      statusBox.innerHTML = `
        <b style="color:#10b981;display:block;margin-bottom:3px">Aggiornamento rapido OTA disponibile!</b>
        <span>Versione <b>${man.webVersion || 'nuova'}</b> (${man.bundleHash || man.commitSha || 'apk'}) · applicazione immediata senza reinstallare l'APK.</span>`;
      if (actionBtn) {
        actionBtn.style.display = 'block';
        actionBtn.disabled = false;
        actionBtn.textContent = 'Applica aggiornamento rapido ora';
        actionBtn.onclick = () => GMusicNative.applyOtaNow(man);
      }
      return;
    }

    if (!res.otaReachable && !res.releaseReachable) {
      const tokDetails = document.getElementById('and-upd-tok-details');
      if (res.needsAuth) {
        if (tokDetails) tokDetails.open = true;
        statusBox.innerHTML = `<span style="color:#fca5a5">La repository GitHub è <b>privata</b> (HTTP ${res.releaseHttpCode || res.otaHttpCode}). Inserisci qui sotto un <b>Token GitHub</b> di sola lettura (o rendi pubblica la repo su GitHub).</span>`;
      } else {
        statusBox.innerHTML = `<span style="color:#fca5a5">GitHub non raggiungibile (OTA HTTP ${res.otaHttpCode ?? '?'} · Release HTTP ${res.releaseHttpCode ?? '?'}). Controlla la connessione e riprova.</span>`;
      }
      if (actionBtn) actionBtn.style.display = 'none';
      return;
    }

    const latestApkLabel = res.apkRelease ? ` · Ultima release GitHub: v${res.apkRelease.versionName || res.currentVersionName}` : '';
    statusBox.innerHTML = `
      <b style="color:#10b981;display:block;margin-bottom:2px">App aggiornata all'ultima versione</b>
      <span>Installata: <b>v${res.currentVersionName}</b> (build ${res.currentVersionCode})${latestApkLabel}</span>`;
    if (actionBtn) actionBtn.style.display = 'none';
  }

  GMusicNative.openUpdatesModal = async function openUpdatesModal() {
    if (typeof sheet !== 'function') {
      return GMusicNative.checkForUpdates({ quiet: false });
    }
    let info = {
      versionCode: GMusicNative.versionCode || 100,
      versionName: GMusicNative.versionName,
      activeOtaVersion: GMusicNative.activeOtaVersion,
      activeOtaCommit: GMusicNative.activeOtaCommit,
      activeOtaBundleHash: '',
      hasGithubToken: false,
      isOtaActive: GMusicNative.isOtaActive,
      branch: 'apk'
    };
    try {
      if (Updater && Updater.getAppInfo) info = await Updater.getAppInfo();
    } catch {}

    const e = sheet(`
      <h3>Ricerca Aggiornamenti</h3>
      <div class="and-native-card" style="margin-top:0">
        <h4>
          <span>Stato App Android</span>
          <span class="and-badge">Branch: ${info.branch || 'apk'}</span>
        </h4>
        <div class="and-meta-grid">
          <div>APK Build: <b>v${info.versionName} (${info.versionCode})</b></div>
          <div>Web OTA: <b>${info.activeOtaVersion || info.versionName}</b></div>
          <div>Hash locale: <b>${info.activeOtaBundleHash || info.activeOtaCommit || 'integrato'}</b></div>
          <div>Token GitHub: <b id="and-upd-tok-state">${info.hasGithubToken ? 'Configurato' : 'Assente'}</b></div>
        </div>
        <div id="and-upd-status" style="padding:10px 12px;border-radius:12px;background:rgba(155,154,150,0.10);border:1px solid rgba(155,154,150,0.2);font-size:12.5px;line-height:1.45;margin-bottom:10px">
          <span>Controllo aggiornamenti su GitHub (branch <code>apk</code>)...</span>
        </div>
        <div id="and-upd-prog-wrap" style="display:none;margin-bottom:10px">
          <div class="and-progress-track"><div class="and-progress-fill" id="and-upd-fill"></div></div>
        </div>
        <button type="button" id="and-upd-action-btn" class="pri" style="display:none;margin-bottom:8px"></button>
        <div class="and-btn-row">
          <button type="button" id="and-upd-recheck">Ricerca aggiornamenti</button>
          <button type="button" id="and-upd-gh">Apri Release GitHub</button>
          ${info.isOtaActive ? `<button type="button" id="and-upd-reset">Ripristina APK integrato</button>` : ''}
        </div>
        <details id="and-upd-tok-details" class="and-sha-box" style="margin-top:10px">
          <summary>Accesso Repo Privata (Token GitHub) &rsaquo;</summary>
          <div style="margin-top:8px">
            <span style="display:block;opacity:0.82;margin-bottom:6px">Se la repository GitHub è privata, incolla un <b>Fine-Grained PAT</b> con permesso <i>Contents: Read-only</i> su <code>il-mio-player</code>:</span>
            <input id="and-upd-gh-token-in" type="password" placeholder="github_pat_..." style="font-size:12px;font-family:monospace;margin-bottom:6px">
            <div style="display:flex;gap:6px">
              <button type="button" id="and-upd-tok-save" class="pri" style="flex:1;padding:8px 10px;font-size:12px">Salva &amp; Ricerca</button>
              <button type="button" id="and-upd-tok-clear" style="padding:8px 12px;font-size:12px">Rimuovi</button>
            </div>
          </div>
        </details>
      </div>
      <button type="button" id="and-upd-close" style="margin-top:10px">Chiudi</button>
    `);

    const closeBtn = e.querySelector('#and-upd-close');
    if (closeBtn) closeBtn.onclick = () => { e.style.display = 'none'; };

    const recheckBtn = e.querySelector('#and-upd-recheck');
    if (recheckBtn) {
      recheckBtn.onclick = async () => {
        renderUpdatesModalStatus(null);
        const res = await GMusicNative.checkForUpdates({ quiet: true, skipBanner: true });
        if (res) renderUpdatesModalStatus(res);
        else renderUpdatesModalStatus(null, 'Errore controllo aggiornamenti.');
      };
    }

    const tokSaveBtn = e.querySelector('#and-upd-tok-save');
    const tokClearBtn = e.querySelector('#and-upd-tok-clear');
    const tokIn = e.querySelector('#and-upd-gh-token-in');
    const tokState = e.querySelector('#and-upd-tok-state');
    if (tokSaveBtn && Updater && Updater.setGithubToken) {
      tokSaveBtn.onclick = async () => {
        const val = tokIn ? tokIn.value.trim() : '';
        if (!val) { safeToast('Incolla un token GitHub valido', 2400); return; }
        await Updater.setGithubToken({ token: val });
        if (tokIn) tokIn.value = '';
        if (tokState) tokState.textContent = 'Configurato';
        safeToast('Token salvato! Controllo aggiornamenti...', 2000, 'ok');
        renderUpdatesModalStatus(null);
        const r = await GMusicNative.checkForUpdates({ quiet: true, skipBanner: true });
        if (r) renderUpdatesModalStatus(r);
      };
    }
    if (tokClearBtn && Updater && Updater.setGithubToken) {
      tokClearBtn.onclick = async () => {
        await Updater.setGithubToken({ token: '' });
        if (tokState) tokState.textContent = 'Assente';
        safeToast('Token rimosso', 1800);
        renderUpdatesModalStatus(null);
        const r = await GMusicNative.checkForUpdates({ quiet: true, skipBanner: true });
        if (r) renderUpdatesModalStatus(r);
      };
    }

    const ghBtn = e.querySelector('#and-upd-gh');
    if (ghBtn) {
      ghBtn.onclick = () => {
        if (CapBrowser && CapBrowser.open) {
          CapBrowser.open({ url: RELEASES_PAGE_URL }).catch(() => window.open(RELEASES_PAGE_URL, '_blank'));
        } else {
          window.open(RELEASES_PAGE_URL, '_blank');
        }
      };
    }

    const resetBtn = e.querySelector('#and-upd-reset');
    if (resetBtn && Updater && Updater.resetOta) {
      resetBtn.onclick = async () => {
        await Updater.resetOta();
        safeToast('Ripristinata versione integrata nell\'APK', 2400, 'ok');
      };
    }

    const res = await GMusicNative.checkForUpdates({ quiet: true, skipBanner: true });
    if (res) renderUpdatesModalStatus(res);
    else renderUpdatesModalStatus(null, 'Impossibile contattare GitHub. Controlla la connessione.');
  };

  GMusicNative.checkForUpdates = async function checkForUpdates(opts = {}) {
    if (!Updater || !Updater.checkUpdates) return null;
    const quiet = Boolean(opts && opts.quiet);
    const skipBanner = Boolean(opts && opts.skipBanner);
    try {
      if (!quiet) safeToast('Controllo aggiornamenti su branch apk...', 2000, 'loading');
      const res = await Updater.checkUpdates();
      GMusicNative.pendingUpdates = res;
      GMusicNative.versionCode = res.currentVersionCode || GMusicNative.versionCode;
      GMusicNative.versionName = res.currentVersionName || GMusicNative.versionName;
      GMusicNative.activeOtaVersion = res.currentWebVersion || GMusicNative.activeOtaVersion;
      GMusicNative.activeOtaCommit = res.currentCommitSha || '';
      GMusicNative.hasPendingUpdate = Boolean((res.hasApkUpdate && res.apkRelease) || (res.hasOtaUpdate && res.otaManifest));
      syncUpdateBadgeDots();

      if (res.hasApkUpdate && res.apkRelease) {
        if (!skipBanner) showApkUpdateBanner(res.apkRelease);
        return res;
      }
      if (res.hasOtaUpdate && res.otaManifest) {
        if (!skipBanner) showOtaUpdateBanner(res.otaManifest);
        return res;
      }
      if (!quiet) {
        safeToast(`G MUSIC aggiornata (${res.currentWebVersion || res.currentVersionName} · branch apk)`, 2600, 'ok');
      }
      return res;
    } catch (e) {
      if (!quiet) safeToast('Impossibile contattare GitHub (branch apk)', 2800, 'err');
      return null;
    }
  };

  function showOtaUpdateBanner(manifest) {
    const el = ensureUpdateBannerEl();
    el.innerHTML = `
      <div class="and-up-head">
        <div>
          <div class="and-up-title">Aggiornamento rapido disponibile</div>
          <div class="and-up-sub">Versione ${manifest.webVersion || 'nuova'} (${manifest.bundleHash || manifest.commitSha || 'apk'}) dal branch apk</div>
        </div>
        <button type="button" class="and-up-btn-sec" id="and-up-dismiss" style="padding:4px 9px">&times;</button>
      </div>
      <div id="and-up-prog-wrap" style="display:none">
        <div class="and-progress-track"><div class="and-progress-fill" id="and-up-fill"></div></div>
      </div>
      <div class="and-up-actions">
        <button type="button" class="and-up-btn-pri" id="and-up-apply">Aggiorna ora</button>
        <button type="button" class="and-up-btn-sec" id="and-up-later">Dopo</button>
      </div>
    `;
    requestAnimationFrame(() => el.classList.add('visible'));
    el.querySelector('#and-up-dismiss').onclick = hideUpdateBanner;
    el.querySelector('#and-up-later').onclick = hideUpdateBanner;
    el.querySelector('#and-up-apply').onclick = () => GMusicNative.applyOtaNow(manifest);
  }

  function showApkUpdateBanner(rel) {
    const el = ensureUpdateBannerEl();
    const sizeMb = rel.apkSize ? ` · ${(rel.apkSize / (1024 * 1024)).toFixed(1)} MB` : '';
    el.innerHTML = `
      <div class="and-up-head">
        <div>
          <div class="and-up-title">Nuova build APK disponibile</div>
          <div class="and-up-sub">v${rel.versionName || 'nuova'} (build ${rel.versionCode || ''})${sizeMb}</div>
        </div>
        <button type="button" class="and-up-btn-sec" id="and-up-dismiss" style="padding:4px 9px">&times;</button>
      </div>
      <div id="and-up-prog-wrap" style="display:none">
        <div class="and-progress-track"><div class="and-progress-fill" id="and-up-fill"></div></div>
      </div>
      <div class="and-up-actions">
        <button type="button" class="and-up-btn-pri" id="and-up-install">Scarica &amp; Installa APK</button>
        <button type="button" class="and-up-btn-sec" id="and-up-later">Dopo</button>
      </div>
    `;
    requestAnimationFrame(() => el.classList.add('visible'));
    el.querySelector('#and-up-dismiss').onclick = hideUpdateBanner;
    el.querySelector('#and-up-later').onclick = hideUpdateBanner;
    el.querySelector('#and-up-install').onclick = () => GMusicNative.installApkNow(rel);
  }

  GMusicNative.applyOtaNow = async function applyOtaNow(manifest) {
    if (!Updater || !Updater.applyOtaUpdate) return;
    ['and-up-prog-wrap', 'and-upd-prog-wrap'].forEach(id => {
      const w = document.getElementById(id);
      if (w) w.style.display = 'block';
    });
    const btn = document.getElementById('and-up-apply');
    const modalBtn = document.getElementById('and-upd-action-btn');
    if (btn) { btn.disabled = true; btn.textContent = 'Aggiornamento...'; }
    if (modalBtn) { modalBtn.disabled = true; modalBtn.textContent = 'Scaricamento OTA...'; }

    let listener = null;
    try {
      if (Updater.addListener) {
        listener = await Updater.addListener('otaProgress', p => {
          const pct = Number.isFinite(p?.percent) ? p.percent : null;
          if (pct === null) return;
          ['and-up-fill', 'and-upd-fill'].forEach(id => {
            const f = document.getElementById(id);
            if (f) f.style.width = pct + '%';
          });
        });
      }
      await Updater.applyOtaUpdate(manifest ? { manifest } : {});
      GMusicNative.hasPendingUpdate = false;
      syncUpdateBadgeDots();
      safeToast('Aggiornamento applicato! Riavvio UI...', 2000, 'ok');
    } catch (e) {
      const errMsg = (e && e.message) ? String(e.message) : 'Aggiornamento OTA fallito';
      safeToast(errMsg, 4500, 'err');
      const statusEl = document.getElementById('and-upd-status');
      if (statusEl) statusEl.textContent = errMsg;
      if (btn) { btn.disabled = false; btn.textContent = 'Riprova'; }
      if (modalBtn) { modalBtn.disabled = false; modalBtn.textContent = 'Riprova aggiornamento OTA'; }
    } finally {
      try { if (listener && listener.remove) await listener.remove(); } catch {}
    }
  };

  GMusicNative.installApkNow = async function installApkNow(apkRelease) {
    if (!Updater || !Updater.downloadAndInstallApk) return;
    ['and-up-prog-wrap', 'and-upd-prog-wrap'].forEach(id => {
      const w = document.getElementById(id);
      if (w) w.style.display = 'block';
    });
    const btn = document.getElementById('and-up-install');
    const modalBtn = document.getElementById('and-upd-action-btn');
    if (btn) { btn.disabled = true; btn.textContent = 'Download APK...'; }
    if (modalBtn) { modalBtn.disabled = true; modalBtn.textContent = 'Download APK in corso...'; }

    let listener = null;
    try {
      if (Updater.addListener) {
        listener = await Updater.addListener('apkDownloadProgress', p => {
          const pct = Number.isFinite(p?.percent) && p.percent >= 0 ? p.percent : null;
          if (pct === null) return;
          ['and-up-fill', 'and-upd-fill'].forEach(id => {
            const f = document.getElementById(id);
            if (f) f.style.width = pct + '%';
          });
        });
      }
      const res = await Updater.downloadAndInstallApk({
        downloadUrl: apkRelease?.downloadUrl,
        assetApiUrl: apkRelease?.assetApiUrl || '',
        fileName: apkRelease?.apkFileName || 'G-MUSIC-Android.apk'
      });
      if (res && res.needsPermission) {
        safeToast('Consenti l\'installazione da questa app e poi riprova', 4500);
        if (btn) { btn.disabled = false; btn.textContent = 'Riprova installazione'; }
        if (modalBtn) { modalBtn.disabled = false; modalBtn.textContent = 'Riprova installazione APK'; }
      } else {
        hideUpdateBanner();
        if (modalBtn) { modalBtn.disabled = false; modalBtn.textContent = 'Scarica & Installa nuovo APK'; }
      }
    } catch (e) {
      const errMsg = (e && e.message) ? String(e.message) : 'Errore download APK';
      safeToast(errMsg, 4500, 'err');
      const statusEl = document.getElementById('and-upd-status');
      if (statusEl) statusEl.textContent = errMsg;
      if (btn) { btn.disabled = false; btn.textContent = 'Riprova'; }
      if (modalBtn) { modalBtn.disabled = false; modalBtn.textContent = 'Riprova download APK'; }
    } finally {
      try { if (listener && listener.remove) await listener.remove(); } catch {}
    }
  };

  // Inject Android Native Control Center into backupMenu()
  const origBackupMenu = typeof backupMenu === 'function' ? backupMenu : null;
  if (origBackupMenu) {
    window.backupMenu = function wrappedBackupMenu() {
      origBackupMenu.apply(this, arguments);
      setTimeout(async () => {
        const refreshBtn = document.getElementById('b-refresh');
        if (refreshBtn) {
          refreshBtn.textContent = 'Ricerca aggiornamenti (branch apk)';
          refreshBtn.onclick = () => GMusicNative.openUpdatesModal();
        }

        const slot = document.getElementById('android-native-settings-slot');
        if (!slot) return;
        let info = {
          versionCode: GMusicNative.versionCode || 100,
          versionName: GMusicNative.versionName,
          activeOtaVersion: GMusicNative.activeOtaVersion,
          activeOtaCommit: GMusicNative.activeOtaCommit,
          isOtaActive: GMusicNative.isOtaActive,
          branch: 'apk'
        };
        let folderCount = 0;
        try {
          if (Updater && Updater.getAppInfo) info = await Updater.getAppInfo();
          if (LocalLib && LocalLib.getSavedFolders) {
            const fr = await LocalLib.getSavedFolders();
            folderCount = Array.isArray(fr?.folders) ? fr.folders.length : 0;
          }
        } catch {}

        slot.innerHTML = `
          <div class="and-native-card">
            <h4>
              <span>App Android Nativa</span>
              <span class="and-badge">Branch: ${info.branch || 'apk'}</span>
            </h4>
            <div class="and-meta-grid">
              <div>APK Build: <b>v${info.versionName} (${info.versionCode})</b></div>
              <div>Web OTA: <b>${info.activeOtaVersion || info.versionName}${info.activeOtaCommit ? ' · ' + info.activeOtaCommit : ''}</b></div>
              <div>Cartelle SAF: <b>${folderCount}</b></div>
              <div>Modalità OTA: <b>${info.isOtaActive ? 'Attiva' : 'Integrata'}</b></div>
            </div>
            <div class="and-btn-row">
              <button type="button" id="and-cfg-check-up" class="pri">Ricerca aggiornamenti</button>
              <button type="button" id="and-cfg-folders">Cartelle Musica (${folderCount})</button>
              ${info.isOtaActive ? `<button type="button" id="and-cfg-reset-ota">Ripristina bundle APK</button>` : ''}
            </div>
            <div style="margin-top:10px">
              <label for="and-api-base-in" style="display:block;font-size:11px;font-weight:700;color:var(--mut);margin-bottom:4px">Endpoint Vercel (/api/spotify):</label>
              <div style="display:flex;gap:6px">
                <input id="and-api-base-in" type="url" value="${typeof esc === 'function' ? esc(getApiBase()) : getApiBase()}" style="flex:1;font-size:11.5px;margin:0">
                <button type="button" id="and-api-base-save" style="padding:0 12px;font-size:11.5px;font-weight:700">Salva</button>
              </div>
            </div>
          </div>
        `;

        const checkBtn = slot.querySelector('#and-cfg-check-up');
        if (checkBtn) checkBtn.onclick = () => GMusicNative.openUpdatesModal();

        const foldBtn = slot.querySelector('#and-cfg-folders');
        if (foldBtn) foldBtn.onclick = () => GMusicNative.openAndroidImportModal();

        const resetBtn = slot.querySelector('#and-cfg-reset-ota');
        if (resetBtn && Updater && Updater.resetOta) {
          resetBtn.onclick = async () => {
            await Updater.resetOta();
            safeToast('Ripristinata versione integrata nell\'APK', 2400, 'ok');
          };
        }

        const saveApiBtn = slot.querySelector('#and-api-base-save');
        const apiIn = slot.querySelector('#and-api-base-in');
        if (saveApiBtn && apiIn) {
          saveApiBtn.onclick = () => {
            const val = apiIn.value.trim().replace(/\/+$/, '');
            if (!val) return;
            try { localStorage.setItem('gmusic_vercel_api_base', val); } catch {}
            window.GMUSIC_REMOTE_API_BASE = val;
            safeToast('URL API Vercel salvato!', 2000, 'ok');
          };
        }
      }, 20);
    };
  }

  // ------------------------------------------------------------------------
  // 9. BOOT HEALTH CONFIRMATION, FOLDER RESYNC & SILENT UPDATE CHECK
  // ------------------------------------------------------------------------
  window.addEventListener('load', () => {
    setTimeout(async () => {
      try {
        if (Updater && Updater.confirmOtaHealthy) {
          await Updater.confirmOtaHealthy();
        }
        if (Updater && Updater.getAppInfo) {
          const info = await Updater.getAppInfo();
          GMusicNative.versionCode = info.versionCode || 100;
          GMusicNative.versionName = info.versionName || '2.30.0';
          GMusicNative.activeOtaVersion = info.activeOtaVersion || GMusicNative.versionName;
          GMusicNative.activeOtaCommit = info.activeOtaCommit || '';
          GMusicNative.isOtaActive = Boolean(info.isOtaActive);
        }
      } catch {}

      // Background resync of any persisted SAF folders
      GMusicNative.syncSavedFoldersSilent(false);

      // Silent update check from GitHub branch `apk` if online
      try {
        let online = typeof navigator !== 'undefined' ? navigator.onLine : true;
        if (CapNetwork && CapNetwork.getStatus) {
          const st = await CapNetwork.getStatus();
          online = Boolean(st && st.connected);
        }
        if (online) {
          GMusicNative.checkForUpdates({ quiet: true });
        }
      } catch {}
    }, 2800);
  });
})();
