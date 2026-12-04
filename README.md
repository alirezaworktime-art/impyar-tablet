# impyar-tablet

Android app of **IMPYar** (commercial clinic treatment-plan product) for clinic tablets and phones: a thin **WebView** shell
around the clinic's IMPYar site. Package `ir.impyar.app`, minSdk 21, targetSdk 34, Java, no third-party libraries. New repo
(no history before 2026-12-04). Not related to the Yazd app.

- Opens `impyarHome` (`android/gradle.properties`, today `https://test.impyar.ir/`; per clinic: `-PimpyarHome=https://<clinic>.impyar.ir/`).
- Stays inside that host (https only); other links open in the browser. No network → a retry page.
- `window.ImplantApp.saveFile(base64, name, mime)`: the page (impyar-frontend, `IN_APP`) saves a PDF into Download and opens it.
- Site updates show up at once: nothing of the site is inside the APK.

## Build
Not built on this laptop (no Android SDK). The APK is built by GitHub Actions (workflow to be written in `.github/workflows/`):
`gradle -p android assembleRelease -PversionCode=<n> -PversionName=<x.y> -PimpyarHome=<url>`. A permanent signing key is needed
before the first release to clinics (kept as a GitHub secret, never in the repo).

## Checks
`npm test` → address is https on impyar.ir, bridge name and method match impyar-frontend's calls, manifest https-only.
`npm run leak-check` → secrets in files and history.
