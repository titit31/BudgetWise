# Increment 2 verification checklist

This checklist is not the official completion report. Record actual results and capture screenshots; do not submit fabricated evidence. Use a local disposable test account, not personal or production credentials. Do not upload raw reset links, tokens, email contents with tokens, actual .env, database dumps or personal data.

## Before running

1. Stop the previous backend and frontend processes (Ctrl+C in their terminals). Keep MySQL running and back it up. Do not replace `.env`, `.git`, the database, or delete existing records.
2. From `backend`, run `mvn test`. In `frontend`, run `npm run build` (if dependencies are missing, run `npm ci` first). Record test counts and results. Maven must be able to download the new mail starter dependency.
3. Start Mailpit locally as documented in README (SMTP 1025, web UI 8025), run `mvn spring-boot:run` from `backend`, run `npm run dev` from `frontend`, and open http://localhost:5173. Default SMTP settings work with the local Mailpit instance without editing `.env`.

## Live verification / screenshots

| Test | Expected result | Actual |
|---|---|---|
| Register fresh disposable student | Account created, duplicate email rejected | Pending |
| Login, student dashboard, logout | Correct role, secure session and logout | Pending |
| Admin login and dashboard | Admin access; student access to admin APIs rejected | Pending |
| Profile view | Current authenticated account, read-only identity and role | Pending |
| Edit full name, save | Name updates in profile and navbar | Pending |
| Restart backend and re-login | Edited name retained in MySQL | Pending |
| Invalid full name | Validation error; no save | Pending |
| Incorrect current password | Change denied | Pending |
| Password confirmation mismatch | Validation error | Pending |
| Valid password change | Sign out; old password rejected; new password works | Pending |
| Forgot password | Generic confirmation; real SMTP message arrives in local mailbox | Pending |
| Open reset link and set new password | Password reset and login succeeds with new password | Pending |
| Reuse same reset link | Rejected | Pending |
| Expired reset token | Rejected (automated test also covers expiry) | Pending |
| Existing second session after password change/reset | Protected API rejects old session | Pending |
| Google login (only if configured) | Valid Google account profile and correct role; Google-only password instructions | Pending |
| Admin change password and restart | New password retained; old bootstrap password rejected | Pending |

## Evidence for official report

Capture labeled screenshots of profile view/edit success, incorrect current password or mismatched confirmation, change password success, forgot-password confirmation, Mailpit receipt (hide token/link), reset form and success, and old-password rejection/new-password login. Add screenshots to the official template, including at least one validation error. Mark each feature Complete only after verification. Report known limitations (e.g., real SMTP provider not configured; local mailbox testing only; Google OAuth not tested if not configured). Use disposable test account details only; never publish actual personal/admin passwords.

Save the final PDF exactly as `docs/Increment-2-Completion-Report.pdf` and commit it together with the implementation. Template: https://docs.google.com/document/d/1q6QyF1hYgeS7Tc01IxHFBmGFv62502Y1/edit
