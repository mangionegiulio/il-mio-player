# Contributing to G MUSIC

Thank you for your interest in improving **G MUSIC**!

## Development Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/mangionegiulio/il-mio-player.git
   cd il-mio-player
   ```
2. Serve locally over `http://localhost` (e.g., `npx serve .` or `python -m http.server 8080`).
3. Review [`PROJECT_CORE.md`](PROJECT_CORE.md) and [`.cursorrules`](.cursorrules) before editing `index.html`.

## Mandatory Pre-Push Checklist

Every pull request must comply with the rules in [`.cursorrules`](.cursorrules):
- **Legal & ToS Compliance:** No unofficial HTML scraping, no hidden embed/token extraction, no third-party CORS bypass proxies, and no copyrighted audio/assets.
- **No Secrets:** Never commit API keys, OAuth client secrets, or personal credentials.
- **PWA Cache Bump:** Increment `CACHE_NAME` in `sw.js` and update matching `?v=XXX` references in `sw.js` and `index.html` whenever frontend assets change.
- **Syntax Checks:** Verify `sw.js`, `api/spotify.js`, and every inline `<script>` block inside `index.html` pass `node -c` cleanly.
- **Responsive Testing:** Verify mobile portrait (`<= 430px`), iPad/tablet (`>= 820px` sidebar mode), and desktop (`>= 1280px`) layouts render cleanly without clipping or fixed-bar drift.
