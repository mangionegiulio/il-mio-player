## Summary
Describe the changes made and reference any related issues.

## Checklist
- [ ] Reviewed `.cursorrules` and confirmed **full legal & Terms of Service compliance** (no unofficial scraping, no third-party CORS bypass proxies, no copyrighted media)
- [ ] Confirmed zero secrets, tokens, API keys, or PII are included in the diff
- [ ] Kept changes scoped to the relevant sector(s) documented in `PROJECT_CORE.md`
- [ ] Incremented `CACHE_NAME` in `sw.js` and updated `?v=` query strings in `index.html` (if app assets changed)
- [ ] Verified syntax with `node -c` on `sw.js`, `api/spotify.js`, and inline `<script>` blocks of `index.html`
- [ ] Tested responsiveness on mobile (`<= 430px`) and wide/landscape screens (`>= 900px`)
