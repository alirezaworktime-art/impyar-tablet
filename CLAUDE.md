# impyar-tablet — IMPYar Android shell (commercial product)

## Rules (always)
- Follow the hot co skill and impyar-backend's `HOT-CO.md`. Answer in Persian, briefly; ask a multiple-choice question with a
  recommendation before every change or release.
- Never type, print or copy a password, key, keystore or patient data. Signing keys live only in GitHub secrets.
- This product only. Do not touch Yazd/alavi (`yazd-*` repos) or the live server without explicit permission.

## How to work
Branch → edit `android/` → `npm test` → `npm run leak-check` → Actions build → install on a test tablet → release.
A change to the bridge (`saveFile` or a new method) must match impyar-frontend; `npm test` cross-checks it when both repos sit side by side.

## Deploy
The deploy plan (branches main → dev → staging → demo / production, targets, GitHub environments, secret and variable names) is the
"Deploy plan" section of impyar-backend `HOT-CO.md`; that file wins. Workflows: `.github/workflows/`. No address, port or key in this repo.

## Refactor
After the first successful deploy: first phase J of hotco-refactorer across all three repos (same branch name, combined golden and md5),
then a separate refactor session per repo. Details: impyar-backend `HOT-CO.md` (that file wins).
