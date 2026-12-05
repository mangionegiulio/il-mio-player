const CACHE_NAME = 'gmusic-v224';
const ASSETS = [
  './',
  './index.html',
  './manifest.json?v=224',
  './icon.svg?v=224',
  './icon-512.png?v=224',
  './icon-192.png?v=224',
  './apple-touch-icon.png?v=224',
  './favicon.png?v=224',
  './jsmediatags.min.js',
  'https://cdnjs.cloudflare.com/ajax/libs/jsmediatags/3.9.5/jsmediatags.min.js'
];

self.addEventListener('install', e => {
  self.skipWaiting();
  e.waitUntil(
    caches.open(CACHE_NAME).then(cache => {
      return Promise.allSettled(
        ASSETS.map(url => cache.add(url).catch(err => console.warn('Cache add failed:', url)))
      );
    })
  );
});

self.addEventListener('activate', e => {
  e.waitUntil(
    caches.keys().then(keys => Promise.all(
      keys.filter(k => k !== CACHE_NAME).map(k => caches.delete(k))
    )).then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', e => {
  const url = e.request.url;
  // Bypassa cache Service Worker per API esterne, streaming Drive e proxy CORS
  if (
    url.includes('/api/') ||
    url.includes('google.com') ||
    url.includes('googleapis.com') ||
    url.includes('googleusercontent.com') ||
    url.includes('corsproxy.io') ||
    url.includes('allorigins.win')
  ) {
    return;
  }
  
  const isAppShellOrAsset =
    e.request.mode === 'navigate' ||
    e.request.destination === 'document' ||
    url.endsWith('index.html') ||
    url.includes('manifest.json') ||
    url.includes('icon.svg') ||
    url.includes('icon-512.png') ||
    url.includes('icon-192.png') ||
    url.includes('apple-touch-icon.png') ||
    url.includes('favicon.png');

  if (isAppShellOrAsset) {
    e.respondWith(
      fetch(e.request).then(res => {
        if (res && res.status === 200) {
          const clone = res.clone();
          caches.open(CACHE_NAME).then(c => c.put(e.request, clone));
        }
        return res;
      }).catch(() => caches.match(e.request).then(c => c || (e.request.mode === 'navigate' || e.request.destination === 'document' ? caches.match('./index.html') : undefined)))
    );
    return;
  }

  e.respondWith(
    caches.match(e.request).then(cached => {
      if (cached) return cached;
      return fetch(e.request).then(res => {
        if (res && res.status === 200) {
          const clone = res.clone();
          caches.open(CACHE_NAME).then(c => c.put(e.request, clone));
        }
        return res;
      }).catch(() => new Response('', { status: 503, statusText: 'Offline' }));
    })
  );
});
