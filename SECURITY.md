# Security Policy

## Reporting a Vulnerability
If you discover a security issue in **My Little Server**, please report it privately
via GitHub Security Advisories (or by opening a minimal issue without exploit details
and requesting a private contact channel).

## Security Model Notes
- **Local Economy & Offline Social Cards**: `RackCardCodec` signs offline QR rack cards
  as an anti-tamper convenience for casual sharing, not as a cryptographic identity
  or authentication boundary.
- **No Play Billing / No Real Money**: All in-app currency (Compute Credits) and
  unlocks are local simulation state stored in `rack.json`.
- **Network Access**:
  - Public GitHub activity sync (`GitHubActivityEngine`) uses HTTPS (`api.github.com`)
    with public, read-only endpoints and no authentication tokens.
  - Optional self-hosted update checks (`UpdateChecker`) require an explicit HTTPS
    manifest URL configured by the user.
