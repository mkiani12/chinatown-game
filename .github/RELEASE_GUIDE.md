# GitHub CI/CD & First Release (`v1.0.0`) Guide

## Workflows Included

- **`.github/workflows/android-ci.yml`**: Runs unit tests (`:app:testDebugUnitTest`), builds the Debug APK, and runs Android Lint on every push and pull request to `main`/`master`.
- **`.github/workflows/release.yml`**: Runs on any pushed semantic version tag (`v*.*.*`) or manually via **Actions -> Release Chinatown 1965 -> Run workflow**. It executes unit tests, builds APK (and Play-signed Release APK + AAB when signing secrets are configured), generates `SHA256SUMS.txt`, and publishes a GitHub Release.

## Publishing the First Release (`v1.0.0`)

1. Push this project to your GitHub repository (via **AI Studio -> Push to GitHub** or local git push).
2. Create and push the `v1.0.0` tag:
   ```bash
   git tag -a v1.0.0 -m "Release v1.0.0 — Chinatown 1965"
   git push origin v1.0.0
   ```
   *(Alternatively, open **Actions -> Release Chinatown 1965 -> Run workflow** in GitHub and click **Run workflow** with `tag_name = v1.0.0`.)*

## Optional Repository Secrets (For Play-Store-Signed Release APK & AAB)

In **GitHub Repository -> Settings -> Secrets and variables -> Actions**, you may add:

| Secret Name | Purpose |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | Base64-encoded upload keystore (`base64 -w0 my-upload-key.jks`) with key alias `upload` |
| `STORE_PASSWORD` | Keystore password |
| `KEY_PASSWORD` | Key password for alias `upload` |
| `GOOGLE_SERVICES_JSON_BASE64` | Optional base64-encoded `app/google-services.json` if excluded from Git |

If the release keystore secrets are not yet set, `release.yml` still succeeds and attaches the installable `Chinatown1965-v1.0.0-debug.apk` and `SHA256SUMS.txt`.
