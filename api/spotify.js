const https = require('https');

function fetchSpotifyData(spotifyUrl) {
  return new Promise((resolve, reject) => {
    let embedUrl = spotifyUrl;
    const match = spotifyUrl.match(/(playlist|album)\/([a-zA-Z0-9]+)/);
    if (match) {
      embedUrl = `https://open.spotify.com/embed/${match[1]}/${match[2]}`;
    }

    const options = {
      headers: {
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
        'Accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8'
      }
    };

    https.get(embedUrl, options, (res) => {
      let data = '';
      res.on('data', chunk => data += chunk);
      res.on('end', () => {
        try {
          const nextMatch = data.match(/<script id="__NEXT_DATA__"[^>]*>([\s\S]*?)<\/script>/);
          if (!nextMatch) {
            return reject(new Error('NEXT_DATA not found in Spotify embed'));
          }
          const nextData = JSON.parse(nextMatch[1]);
          const entity = nextData?.props?.pageProps?.state?.data?.entity;
          if (!entity) {
            return reject(new Error('Entity not found in Spotify data'));
          }

          const plName = entity.title || 'Spotify Playlist';
          const trackList = (entity.trackList || []).map(t => ({
            title: t.title || '',
            artist: t.subtitle || ''
          }));

          resolve({ title: plName, tracks: trackList });
        } catch (err) {
          reject(err);
        }
      });
    }).on('error', reject);
  });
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
