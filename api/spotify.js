const https = require('https');

function httpsRequest(url, options = {}, body = null, redirectsLeft = 4) {
  return new Promise((resolve, reject) => {
    const req = https.request(url, options, (res) => {
      if ([301, 302, 303, 307, 308].includes(res.statusCode) && res.headers.location && redirectsLeft > 0) {
        const nextUrl = new URL(res.headers.location, url).toString();
        res.resume();
        return httpsRequest(nextUrl, options, body, redirectsLeft - 1).then(resolve, reject);
      }
      let data = '';
      res.on('data', chunk => { data += chunk; });
      res.on('end', () => resolve({ status: res.statusCode || 0, headers: res.headers, body: data }));
    });
    req.on('error', reject);
    if (body) req.write(body);
    req.end();
  });
}

function httpsGet(url, headers = {}, redirectsLeft = 4) {
  return httpsRequest(url, {
    method: 'GET',
    headers: Object.assign({
      'Accept': 'application/json'
    }, headers)
  }, null, redirectsLeft);
}

async function getClientCredentialsToken() {
  const cid = process.env.SPOTIFY_CLIENT_ID;
  const csec = process.env.SPOTIFY_CLIENT_SECRET;
  if (!cid || !csec) return null;
  try {
    const basic = Buffer.from(`${cid}:${csec}`).toString('base64');
    const body = 'grant_type=client_credentials';
    const res = await httpsRequest('https://accounts.spotify.com/api/token', {
      method: 'POST',
      headers: {
        'Authorization': `Basic ${basic}`,
        'Content-Type': 'application/x-www-form-urlencoded',
        'Content-Length': Buffer.byteLength(body)
      }
    }, body, 2);
    if (res.status === 200) {
      const json = JSON.parse(res.body);
      return json.access_token || null;
    }
  } catch (e) {}
  return null;
}

async function fetchPaginatedPlaylistTracks(id, token) {
  const tracks = [];
  let offset = 0;
  let total = null;
  let truncated = false;
  while (total === null || offset < total) {
    const apiUrl = `https://api.spotify.com/v1/playlists/${id}/tracks?limit=100&offset=${offset}&fields=total,next,items(track(name,duration_ms,artists(name)))`;
    const res = await httpsGet(apiUrl, { 'Authorization': `Bearer ${token}` }, 2);
    if (res.status !== 200) {
      truncated = true;
      break;
    }
    const json = JSON.parse(res.body);
    if (typeof json.total === 'number') total = json.total;
    const items = Array.isArray(json.items) ? json.items : [];
    for (const it of items) {
      const tr = it && it.track;
      if (!tr || !tr.name) continue;
      tracks.push({
        title: tr.name,
        artist: Array.isArray(tr.artists) ? tr.artists.map(a => a && a.name).filter(Boolean).join(', ') : '',
        duration: Math.round((Number(tr.duration_ms) || 0) / 1000)
      });
    }
    if (!json.next || !items.length) break;
    offset += items.length;
    if (offset >= 2000) { truncated = true; break; }
  }
  return { tracks, truncated };
}

async function fetchPaginatedAlbumTracks(id, token) {
  const tracks = [];
  let offset = 0;
  let total = null;
  let truncated = false;
  while (total === null || offset < total) {
    const apiUrl = `https://api.spotify.com/v1/albums/${id}/tracks?limit=50&offset=${offset}`;
    const res = await httpsGet(apiUrl, { 'Authorization': `Bearer ${token}` }, 2);
    if (res.status !== 200) {
      truncated = true;
      break;
    }
    const json = JSON.parse(res.body);
    if (typeof json.total === 'number') total = json.total;
    const items = Array.isArray(json.items) ? json.items : [];
    for (const tr of items) {
      if (!tr || !tr.name) continue;
      tracks.push({
        title: tr.name,
        artist: Array.isArray(tr.artists) ? tr.artists.map(a => a && a.name).filter(Boolean).join(', ') : '',
        duration: Math.round((Number(tr.duration_ms) || 0) / 1000)
      });
    }
    if (!json.next || !items.length) break;
    offset += items.length;
    if (offset >= 1000) { truncated = true; break; }
  }
  return { tracks, truncated };
}

async function fetchSpotifyData(spotifyUrl) {
  const match = String(spotifyUrl || '').match(/(playlist|album)\/([a-zA-Z0-9]+)/);
  if (!match) {
    const err = new Error('URL Spotify non valido: specifica un link di playlist o album');
    err.statusCode = 400;
    throw err;
  }
  const entityType = match[1];
  const entityId = match[2];

  const token = await getClientCredentialsToken();
  if (!token) {
    const err = new Error('Credenziali ufficiali Spotify API non configurate (SPOTIFY_CLIENT_ID / SPOTIFY_CLIENT_SECRET). Usa il caricamento CSV Exportify o incolla i brani manualmente.');
    err.statusCode = 501;
    throw err;
  }

  const metaEndpoint = entityType === 'album'
    ? `https://api.spotify.com/v1/albums/${entityId}?fields=name`
    : `https://api.spotify.com/v1/playlists/${entityId}?fields=name`;
  const metaRes = await httpsGet(metaEndpoint, { 'Authorization': `Bearer ${token}` }, 2);
  let title = entityType === 'album' ? 'Spotify Album' : 'Spotify Playlist';
  if (metaRes.status === 200) {
    try { title = JSON.parse(metaRes.body).name || title; } catch (e) {}
  }

  const paged = entityType === 'album'
    ? await fetchPaginatedAlbumTracks(entityId, token)
    : await fetchPaginatedPlaylistTracks(entityId, token);

  return {
    title,
    tracks: paged.tracks,
    total: paged.tracks.length,
    truncated: paged.truncated
  };
}

module.exports = async (req, res) => {
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'GET, OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type');

  if (req.method === 'OPTIONS') {
    return res.status(200).end();
  }

  const spotifyUrl = req.query.url;
  if (!spotifyUrl) {
    return res.status(400).json({ error: 'Parametro url mancante' });
  }

  try {
    const data = await fetchSpotifyData(spotifyUrl);
    return res.status(200).json(data);
  } catch (err) {
    return res.status(err.statusCode || 500).json({ error: err.message });
  }
};
