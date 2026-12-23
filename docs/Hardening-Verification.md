# BudgetWise hardening verification

Use the same local MySQL database. Do not drop or reset it. Run the backend and frontend normally using the instructions in README.md. Do not publish the actual .env or expose test mailboxes.

## Automated validation

- Run `mvn test` in backend. Confirm BUILD SUCCESS, zero failures and errors and at least eight finance tests.
- FinanceHardeningIntegrationTest contains 14 JUnit tests: valid create and balance, invalid amount (400), unauthenticated (401), wrong role (403), another user's record (404), another user's category (404), idempotent retry/conflict, duplicate category (409), budget alerts and duplicate period, invalid pagination (400), actual simulated upstream 503 with no record saved, API 404, and both allowed/disallowed CORS origins.
- ExchangeRateServiceTest checks valid conversion and malformed provider responses using local HTTP fixtures.
- The account regression suite verifies registration, local sign-in, CSRF, authorization, profile updates, password changes, reset token validity and simulated SMTP failure.
- Run `npm run build` in frontend. Record actual results, not expected results.

## Manual checklist (record actual outcome and evidence)

1. Log in as an existing student and test create, edit, delete, history and date/category filters. Record balances before/after. Verify delete confirmation, loading and duplicate submission guard.
2. Create a different student in a separate browser session. Confirm the second student sees only their own categories/transactions/budgets; use automated test results as evidence for tampered IDs.
3. Verify a valid budget with 80% warning and an exceeded alert; dismiss it. In Reports, confirm the full-period budget usage note is visible and accurate.
4. On the Currency tab, get a live quote and save a converted expense. For deterministic failure, use the automated loopback HTTP 503 test, or temporarily set EXCHANGE_RATE_ENDPOINT in the ignored .env to http://127.0.0.1:9/rates, restart only the backend, and request a quote in the UI. Confirm clear failure/no saved row. Restore the original endpoint and restart backend immediately; do not commit .env.
5. Check local password recovery with Mailpit or a configured real SMTP provider. With Mailpit down or provider unreachable, the recovery response remains generic and instructs retry; backend logs failure without credentials, reset link or email address. Verify successful delivery separately.
6. If Google OAuth is not configured, demonstrate disabled/fallback sign-in message and working local account sign-in. If configured, verify real Google login and cancellation/failure redirects to login with a clear message. Do not claim a live Google login pass if no credentials/test identity are available.
7. Log out, then manually navigate to /student/dashboard; access should redirect to /login. Access an unknown React route to confirm Not Found. For session-expiry verification temporarily set SESSION_TIMEOUT=1m locally, restart backend, wait after login without API activity, then refresh or request finance data. Restore default and restart.
8. Sign in as administrator and verify server-paginated directory, all-user search and accurate counts. Sign out again.
9. Verify real secrets are not tracked. Inspect `git status --short` and `git ls-files`. Confirm .env ignored with `git check-ignore .env`. If a secret was ever committed, rotate it; merely deleting a file does not purge Git history.

## Branches and report

Use the existing repository. Create work branches from develop, merge each pull request into develop, and merge develop into main only after tests and the report are ready. Preserve merged branches. Do not commit directly to main. The hardening report must list actual test results, outstanding provider configuration limitations, and the actual PR links or their status. Check the merged public repository in a private browser window before submitting.
