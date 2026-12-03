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
      'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36',
      'Accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,application/json;q=0.8'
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

async function fetchPaginatedPlaylistTracks(id, token, initialTracks = [], initialOffset = 0) {
  const tracks = [...initialTracks];
  let offset = initialOffset;
  let total = null;
  let truncated = false;
  while (total === null || offset < total) {
    const apiUrl = `https://api.spotify.com/v1/playlists/${id}/tracks?limit=100&offset=${offset}&fields=total,next,items(track(name,duration_ms,artists(name)))`;
    const res = await httpsGet(apiUrl, {
      'Authorization': `Bearer ${token}`,
      'Accept': 'application/json'
    }, 2);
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

async function fetchSpotifyData(spotifyUrl) {
  let targetUrl = spotifyUrl;
  // Resolve short links like spotify.link/...
  if (/spotify\.link|spoti\.fi/i.test(targetUrl)) {
    const resolved = await httpsGet(targetUrl, {}, 5);
    if (resolved && resolved.body) {
      const ogMatch = resolved.body.match(/open\.spotify\.com\/(playlist|album)\/([a-zA-Z0-9]+)/);
      if (ogMatch) targetUrl = `https://open.spotify.com/${ogMatch[1]}/${ogMatch[2]}`;
    }
  }

  const match = targetUrl.match(/(playlist|album)\/([a-zA-Z0-9]+)/);
  const entityType = match ? match[1] : null;
  const entityId = match ? match[2] : null;
  const embedUrl = match ? `https://open.spotify.com/embed/${entityType}/${entityId}` : targetUrl;

  // Optional full API path if Spotify app credentials are configured in Vercel env
  const ccToken = await getClientCredentialsToken();
  if (ccToken && entityType === 'playlist' && entityId) {
    try {
      const metaRes = await httpsGet(`https://api.spotify.com/v1/playlists/${entityId}?fields=name`, {
        'Authorization': `Bearer ${ccToken}`,
        'Accept': 'application/json'
      }, 2);
      const paged = await fetchPaginatedPlaylistTracks(entityId, ccToken, [], 0);
      if (paged.tracks.length) {
        let plName = 'Spotify Playlist';
        if (metaRes.status === 200) {
          try { plName = JSON.parse(metaRes.body).name || plName; } catch (e) {}
        }
        return { title: plName, tracks: paged.tracks, total: paged.tracks.length, truncated: paged.truncated };
      }
    } catch (e) {}
  }

  const res = await httpsGet(embedUrl, {}, 4);
  const nextMatch = res.body.match(/<script id="__NEXT_DATA__"[^>]*>([\s\S]*?)<\/script>/);
  if (!nextMatch) {
    throw new Error('NEXT_DATA not found in Spotify embed');
  }
  const nextData = JSON.parse(nextMatch[1]);
  const entity = nextData?.props?.pageProps?.state?.data?.entity;
  if (!entity) {
    throw new Error('Entity not found in Spotify data');
  }

  const plName = entity.title || 'Spotify Playlist';
  let trackList = (entity.trackList || []).map(t => ({
    title: t.title || '',
    artist: t.subtitle || '',
    duration: Math.round((Number(t.duration) || 0) / 1000)
  }));
  let truncated = false;

  if (entityType === 'playlist' && entityId && trackList.length >= 100) {
    const sessToken = nextData?.props?.pageProps?.state?.settings?.session?.accessToken;
    if (sessToken) {
      try {
        const paged = await fetchPaginatedPlaylistTracks(entityId, sessToken, trackList, trackList.length);
        trackList = paged.tracks;
        truncated = paged.truncated;
      } catch (e) {
        truncated = true;
      }
    } else {
      truncated = true;
    }
  }

  return { title: plName, tracks: trackList, total: trackList.length, truncated };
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
    return res.status(500).json({ error: err.message });
  }
};
