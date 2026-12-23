# Increment 3 — verification and requirement mapping

| SRS ID | Implementation to verify |
|---|---|
| FR-06–10 | Transaction create, edit, delete, category/date/amount validation, chronological history and all-time totals |
| FR-11–15 | Per-user default and custom categories, category assignment/filter, totals |
| FR-16–20 | Weekly/monthly budget CRUD, spent and remaining amount, over-limit warning |
| FR-21–25 | Dashboard totals, date range, recent transactions, refresh after mutations |
| FR-26–30 | 80%/over 100% alerts, in-app dismissal, escalation |
| FR-31–36 | ExchangeRate-API, selected currency, PHP conversion, rate update date, save converted expense, failure message |
| FR-37–41 | Date/category filtering, weekly/monthly summaries, category and daily spending charts, budget usage |

## Local evidence checklist (not yet executed)
1. Run `mvn test` and `npm run build`. Save the final output.
2. Start backend, frontend and MySQL. Login as student. Confirm profile and password features remain accessible.
3. Add income PHP 1,000; create monthly budget PHP 500; add expense PHP 400. Expect income 1,000, expense 400, balance 600, budget 80% alert. Dismiss it. Add expense PHP 150. Expect spending 550 and exceeded alert. Edit/delete transactions and budget, check totals.
4. Create custom category, filter transaction history, open Reports and change date/category. Capture screenshots including a validation error.
5. Currency tab: request USD 10, check displayed actual rate/date, save to a category, verify the saved PHP expense. Disconnect network only if safe and after cached rates expire or use a controlled failure test; never mark untested failure as passed.
6. Log out and sign in as a different student. Verify prior student's records are absent. Log in as admin and confirm admin dashboard works.
7. Restart backend and recheck saved records. In Workbench, run `SHOW TABLES FROM budgetwise_db;` and read only non-sensitive fields if needed.

The original Increment 2 report remains unchanged. Record actual test results and screenshots in the official Increment 3 report, then commit its PDF with code. Google OAuth still requires valid client credentials; production SMTP remains separately configurable.
