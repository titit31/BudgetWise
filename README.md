# BudgetWise — A Student Expense and Budget Management System
## Project Development Increments 1 and 2

BudgetWise is a full-stack student financial management platform. Increment 1 establishes authentication and role-based dashboards. Increment 2 adds profile editing, password changes, and email-based password recovery.

---

## 1. Architecture & Technology Stack

- **Frontend**: ReactJS (Vite), React Router v6, Tailwind CSS, Axios, Lucide Icons
- **Backend**: Java 17, Spring Boot 3.3.5, Spring Security 6, Spring Data JPA
- **Database**: MySQL 8.0 (InnoDB, utf8mb4)
- **Security Protocols**:
  - BCrypt password hashing (Cost Factor: 12)
  - HttpOnly & SameSite session cookies (`JSESSIONID`)
  - Cross-Site Request Forgery (CSRF) token protection
  - Configured Cross-Origin Resource Sharing (CORS) with credentials
  - Method-level and endpoint-level Role-Based Access Control (RBAC)
  - Google OAuth 2.0 integration with automatic fallback

---

## 2. Mandatory Increment 1 Modules

### Module 1: User Account Creation
- **Student Registration**: Validates full name, email format, password complexity (minimum 8 characters), and matching password confirmation.
- **Duplicate Prevention**: Rejects duplicate email registrations with HTTP 409 Conflict.
- **Role Assignment**: Newly registered accounts receive `ROLE_STUDENT` by default.
- **Secure Administrator Provisioning**: An initial administrator account is automatically provisioned on startup only if the account does not already exist using BCrypt hashing if `ADMIN_EMAIL` and `ADMIN_PASSWORD` are configured in `.env`. No credentials or passwords are hardcoded in the codebase.

### Module 2: Login and Logout
- **Database Authentication**: Authenticates users against the MySQL database.
- **Session Security**: Issues secure, HttpOnly session cookies with CSRF token verification.
- **Session Termination**: The logout endpoint invalidates the HTTP session and clears security contexts and cookies.
- **Google OAuth 2.0**: Reads client credentials from `.env`. When configured in Google Cloud, students can log in via Google; when unconfigured, the application notifies the user while email/password authentication remains fully operational.

### Module 3: Role-Based Dashboards
- **Student Dashboard**: Shows authenticated student details (name, email, role, authentication provider, registration date) and session security status.
- **Admin Dashboard**: Displays aggregate metrics (total users, registered students, administrators) and a live database-backed directory of all registered accounts.
- **Access Enforcement**: Students attempting to access administrative endpoints or routes receive an immediate HTTP 403 Forbidden.

---

## 3. Prerequisites

Ensure the following tools are installed:
- **Java**: JDK 17 or higher
- **Maven**: Apache Maven 3.8+ (or use the included wrapper)
- **Node.js**: Node 18+ and npm
- **Database**: MySQL Server 8.0 or XAMPP (MariaDB/MySQL) running on port 3306

---

## 4. Environment Configuration

1. For a new installation only, copy the template file to `.env` (do not overwrite an existing `.env`):
   ```powershell
   if (!(Test-Path .env)) { Copy-Item .env.example .env }
   ```
2. Open `.env` and fill in your local MySQL credentials:
   ```properties
   SERVER_PORT=8080
   CLIENT_ORIGIN=http://localhost:5173

   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=budgetwise_db
   DB_USERNAME=root
   DB_PASSWORD=your_mysql_password_here

   ADMIN_EMAIL=admin@budgetwise.local
   ADMIN_PASSWORD=
   ADMIN_NAME=System Administrator

   # Optional Google OAuth 2.0 (from Google Cloud Console)
   GOOGLE_CLIENT_ID=
   GOOGLE_CLIENT_SECRET=
   ```

> **Note**: The backend features a custom `DotenvEnvironmentPostProcessor` that automatically discovers and loads `.env` during startup without logging or exposing any credentials.

---

## 5. MySQL Database Setup

1. Start your local MySQL service (e.g., via MySQL Workbench, Windows Services, or XAMPP Control Panel).
2. Create the database:
   ```sql
   CREATE DATABASE IF NOT EXISTS budgetwise_db
     CHARACTER SET utf8mb4
     COLLATE utf8mb4_unicode_ci;
   ```
*(Hibernate JPA will automatically verify and initialize the schema upon backend startup. An optional manual reference script is also available at `backend/src/main/resources/schema.sql`).*

---

## 6. Running the Applications

### A. Starting the Spring Boot Backend
Open a terminal in the `backend/` directory:
```powershell
cd backend
mvn spring-boot:run
```
The backend starts at `http://localhost:8080`.

### B. Starting the React Frontend
Open a second terminal in the `frontend/` directory:
```powershell
cd frontend
npm ci
npm run dev
```
The frontend starts at `http://localhost:5173`.

---

## 7. Automated Testing

To run the complete automated test suite (including registration, duplicate checks, session authentication, and role authorization):
```powershell
cd backend
mvn test
```
All unit and integration tests use an in-memory database profile to verify functionality without impacting production MySQL data.


## 8. Increment 2: Profile and password management

- Both Student and Administrator can open **Profile** from the navigation bar and edit their own display name. Email, role, and sign-in provider are read-only (email is the existing login and Google identity identifier; changing it would require a separate verified-email flow).
- Local-password accounts can change their password after entering their current password. The new password must match its confirmation, be at least 8 characters and at most 72 UTF-8 bytes, and differ from the old password. BCrypt hashes are stored in MySQL. Sessions with the old credential revision are rejected, and outstanding reset tokens are invalidated.
- Forgot password sends an SMTP message to the saved email, using a 256-bit random, single-use, 15-minute token. Only the SHA-256 token hash is stored in the database. Request responses are generic; IP throttling and a per-account cooldown apply. Google-only accounts use Google's own recovery flow.
- The existing MySQL `users` table receives nullable `reset_token_hash`, `reset_token_expires_at`, `reset_requested_at`, and `credential_revision` columns through Hibernate `ddl-auto: update`. Back up the database before upgrading. Do not drop the database.
- Initial admin provisioning no longer replaces passwords or promotes existing accounts on startup. Set a unique initial admin email and strong password in `.env` only for first-time setup.

### Local recovery demonstration (Mailpit)

The default backend sends mail via SMTP to `127.0.0.1:1025`. Run Mailpit locally before requesting a password reset. This is a real SMTP delivery to a local test mailbox, not Internet email delivery.

- Download the appropriate Windows binary from https://github.com/axllent/mailpit/releases and extract it, then run `mailpit.exe --listen 127.0.0.1:8025 --smtp 127.0.0.1:1025` from its folder. Alternatively, with Docker running:
  ```powershell
  docker run --rm -p 127.0.0.1:1025:1025 -p 127.0.0.1:8025:8025 axllent/mailpit
  ```
- Open http://localhost:8025 in your browser. Create a disposable local account (e.g. `increment2-test@example.local`), request a reset, and open the link in the captured email. Do not expose this mailbox outside your own computer.
- For actual Internet email configure SMTP_HOST, SMTP_PORT, SMTP_USERNAME, SMTP_PASSWORD, SMTP_AUTH, SMTP_STARTTLS and SMTP_FROM in your ignored `.env` with your real SMTP provider. Use provider-supported encrypted SMTP, a verified sender, HTTPS, `SESSION_COOKIE_SECURE=true`, and the correct `CLIENT_ORIGIN` when deployed. Never publish those values or a test mailbox. No third-party email service credentials are provided in this repository.

### Account API

| Method | Endpoint | Access | Request |
|---|---|---|---|
| GET | /api/user/profile | Student/Admin | None |
| PUT | /api/user/profile | Student/Admin | fullName |
| POST | /api/user/change-password | Student/Admin with local password | currentPassword, newPassword, confirmPassword |
| POST | /api/auth/forgot-password | Public, CSRF | email |
| POST | /api/auth/reset-password | Public, CSRF | token, newPassword, confirmPassword |

All new mutating requests require CSRF. Use `/api/auth/csrf` first when testing outside the UI. The account identity for profile operations comes from the authenticated session, never a request user ID.

### Verification

Run `mvn test` in `backend` and `npm run build` in `frontend`. The new automated integration test covers profile updates, role/identity restrictions, CSRF, password mismatch and wrong current password, old-password rejection, reset token hashing, expiry, single use and session revision rejection. The test mocks mail delivery to capture a token; verify actual SMTP delivery separately through Mailpit or a real SMTP provider. See `docs/Increment-2-Verification.md` for the live checklist. Do not report tests as passed until executed.


## Increment 3 — Financial management

Start the backend and frontend as in Increment 2. Keep the existing `budgetwise_db` and `.env`. Hibernate adds the `categories`, `financial_transactions`, and `budgets` tables on startup; no data reset or manual migration is required for the existing local database. Back up important data before schema upgrades. Sign in as a student and open the dashboard. Default categories are created on first access; add income/expenses, filter/edit/delete records, plan budgets, dismiss alerts, view reports, or convert currency. Weekly periods start Monday, monthly periods on the first day. Amounts are stored as fixed-precision PHP decimals. Converted expenses retain source amount/currency, rate, rate update time and PHP amount. A converted record's amount/type cannot be edited; delete and reconvert to change the amount.

### Currency integration
The backend uses the keyless [ExchangeRate-API open endpoint](https://www.exchangerate-api.com/docs/free) with a cached PHP-base response, timeouts and a clear failure response. The application displays only requested conversion results and links to the provider. No API key is required for this endpoint. Rates are estimates, not live bank transaction rates. The backend recalculates a valid rate when saving. Google OAuth and SMTP retain the Increment 2 configuration; configure Google OAuth separately to demonstrate the approved integration. Mailpit is for local demonstration only.

### Verification
`cd backend` then `mvn test`; `cd frontend` then `npm run build`. Use two distinct student accounts for ownership testing. Test positive/negative inputs, budget alerts at 80% and above 100%, and foreign currency conversion and failure. See `docs/Increment-3-Verification.md`. Do not mark any unexecuted test as passed.

## Project Hardening: local verification

Prerequisites: JDK 17+, Maven 3.6+, Node.js and npm. From the project root:

```powershell
cd backend
mvn test
cd ../frontend
npm ci
npm run build
cd ..
```

The test profile uses temporary in-memory H2 databases and does not touch MySQL. The finance tests use authenticated MockMvc principals backed by separate test users; account regression tests use real local login and CSRF. The exchange-rate tests start a local HTTP fixture for successful, malformed, and HTTP 503 responses. The SMTP failure test simulates a mail exception, without exposing real credentials or sending email to the Internet. The test fixture addresses and passwords are not deployed accounts. The actual external provider integrations must also be exercised from the running application, using the manual checks below.

For focused backend testing: `mvn "-Dtest=FinanceHardeningIntegrationTest,ExchangeRateServiceTest,AccountManagementIntegrationTest" test`. The complete `mvn test` command is required before submission. A failure is not a pass; fix the failure before merging.

### Security and external integrations

- The configured `CLIENT_ORIGIN` is the only permitted browser origin. Use the same frontend URL consistently. Configure HTTPS and `SESSION_COOKIE_SECURE=true` in deployment. Idle server sessions expire after 30 minutes by default; the React client discards expired authentication on protected API 401s.
- Request an XSRF cookie from `GET /api/auth/csrf` before POST/PUT/DELETE, including login, registration and logout. React performs this automatically. Do not disable CSRF to make a test pass.
- Google OAuth uses backend-only credentials `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` in an ignored .env/environment. Keep Google redirect URI consistent with the browser-facing OAuth flow. Sign-in failure now redirects to the login screen with a generic recovery message; token and profile requests have explicit 4s connect / 7s read timeouts. Actual sign-in requires a configured Google project and a permitted test account.
- ExchangeRate-API's public PHP endpoint needs no key. Its backend connection/request timeouts are 4s/7s. `EXCHANGE_RATE_ENDPOINT` is an optional trusted backend configuration; leave it at its public default outside local tests. Requests with unavailable/invalid rates fail with 503 and save no converted expense. Valid data is cached for an hour.
- SMTP connection/read/write timeouts are 5s. Configure Mailpit locally or a properly secured real provider for live password-recovery testing. Failure is logged without tokens or addresses. The recovery response is deliberately uniform to avoid account enumeration.
- Finance history and budgets are paginated; categories are capped at 100 per owner. Admin directory and search are paginated (page, size, search; size 1–100). The admin users API returns page results with X-Total-Count / X-Total-Pages.
- Database changes are non-destructive. Existing MySQL foreign keys, unique/non-null constraints, service transactions and entity positive-value validation protect financial records. The schema reference also documents positive CHECK constraints for new databases; adding them to an existing database requires an audited migration, not dropping tables.

See `docs/Hardening-Verification.md` for the manual checks and branch workflow.
