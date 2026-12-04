// Tablet checks (npm test), no Android SDK needed. The APK itself is built by GitHub Actions (.github/workflows, to be written).
//  - the site address is https and on impyar.ir · the bridge name and method match what impyar-frontend calls
//  - manifest: no cleartext, launcher activity, internet permission · versionCode/versionName come from the build
import fs from 'node:fs'; import path from 'node:path'; import { fileURLToPath } from 'node:url';
const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..'), rd = f => fs.readFileSync(path.join(root, f), 'utf8');
let bad = 0; const ok = (c, m) => { console.log((c ? 'ok    ' : 'FAIL  ') + m); if (!c) bad++; };
const home = (rd('android/gradle.properties').match(/^impyarHome=(.+)$/m) || [])[1] || '';
ok(/^https:\/\/([a-z0-9-]+\.)*impyar\.ir\/$/.test(home), 'site address is https on impyar.ir: ' + home);
const java = rd('android/app/src/main/java/ir/impyar/app/MainActivity.java'), man = rd('android/app/src/main/AndroidManifest.xml');
ok(/addJavascriptInterface\(new Bridge\(\), "ImplantApp"\)/.test(java), 'bridge is window.ImplantApp');
ok(/@JavascriptInterface public void saveFile\(String base64, String name, String mime\)/.test(java), 'bridge has saveFile(base64, name, mime)');
ok(/usesCleartextTraffic="false"/.test(man) && /android.intent.category.LAUNCHER/.test(man) && /permission.INTERNET/.test(man), 'manifest: https only, launcher, internet');
const fe = path.resolve(process.env.IMPYAR_FRONTEND || path.join(root, '..', 'impyar-frontend'));
if (fs.existsSync(path.join(fe, 'src/js'))) { const walk = d => fs.readdirSync(d, { withFileTypes: true }).flatMap(e => e.isDirectory() ? walk(path.join(d, e.name)) : [path.join(d, e.name)]);
  const calls = new Set(walk(path.join(fe, 'src/js')).flatMap(f => [...fs.readFileSync(f, 'utf8').matchAll(/ImplantApp\.([A-Za-z]+)/g)].map(m => m[1])));
  ok([...calls].every(c => new RegExp('public [A-Za-z]+ ' + c + '[(]').test(java)), 'every bridge call of impyar-frontend exists here: ' + [...calls].join(', ')); }
else console.log('skip  impyar-frontend not next to this repo (bridge cross-check)');
console.log(bad ? `\n${bad} check(s) FAILED` : '\nTABLET CHECKS ALL OK'); process.exit(bad ? 1 : 0);
