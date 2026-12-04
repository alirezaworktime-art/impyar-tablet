# impyar-tablet

Android app of **IMPYar** (commercial clinic treatment-plan product) for clinic tablets and phones: a thin **WebView** shell
around the clinic's IMPYar site. Package `ir.impyar.app`, minSdk 21, targetSdk 34, Java, no third-party libraries. New repo
(no history before 2026-12-04). Not related to the Yazd app.

- Opens `impyarHome` (`android/gradle.properties`, today `https://staging.impyar.ir/` (owner, 2026-12-04; test.impyar.ir is retired); per clinic: `-PimpyarHome=https://<clinic>.impyar.ir/`).
- Stays inside that host (https only); other links open in the browser. No network → a retry page.
- `window.ImplantApp.saveFile(base64, name, mime)`: the page (impyar-frontend, `IN_APP`) saves a PDF into Download and opens it.
- Site updates show up at once: nothing of the site is inside the APK.

## Build and deploy (like yazd-tablet)
- `android.yml` (Actions → Run workflow, on main): checks, signed APK (one permanent key from the GitHub Environment `android`),
  GitHub release `app-v<version>-<run>`. Inputs: version name and the site the app opens (default staging). Not built on this laptop.
- `deploy.yml`: a push to dev / staging / demo / production runs impyar-backend's deploy (as in yazd; the site build does not include
  this repo, so the server sees the same file and changes nothing). `ci.yml`: checks and leak check on every push.

## Checks
`npm test` → address is https on impyar.ir, bridge name and method match impyar-frontend's calls, manifest https-only.
`npm run leak-check` → secrets in files and history.
