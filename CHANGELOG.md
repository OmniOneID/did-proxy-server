# Changelog


## [Released] (v3.0.0)

### 🚀 New Features
- First release of the Proxy Server (`did-proxy-server-3.0.0.jar`, port 8097). It relays requests to the Issuer server set in `issuer.url`
- VC issuance relay: `propose-issue-vc`, `request-issue-profile`, `request-issue-vc`, `confirm-issue-vc`
- VC revocation relay: `propose-revoke-vc`, `request-revoke-vc`, `confirm-revoke-vc`
- API and error code documents
- Added support for setting the Issuer URL with `ISSUER_URL`. The default is `http://localhost:8091`.

### 🔧 Changes
- The `V3.0.0` release includes `did-proxy-server-3.0.0.jar`, its SHA-256 checksum and the full commit list.
