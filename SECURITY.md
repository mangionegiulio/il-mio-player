# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability, XSS vector, credential leak, or privacy issue in **G MUSIC**, please **do not** open a public GitHub issue with exploit details.

Instead:
1. Open a private GitHub Security Advisory on the repository (or contact the maintainer directly via GitHub).
2. Include steps to reproduce, affected file(s)/line range, and potential impact.

## Security Model Notes

- G MUSIC executes entirely client-side in the user's browser except for the optional stateless serverless endpoint [`api/spotify.js`](api/spotify.js).
- OAuth access tokens (Google Drive) and optional user-provided BYOK AI keys remain strictly inside the user's local browser session/storage and are never logged or transmitted to any maintainer server.
- No analytics trackers or hidden telemetry are embedded in the codebase.
