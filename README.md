# BudgetWise — A Student Expense and Budget Management System
## Project Development Increment 1

BudgetWise is a full-stack student financial management platform. Increment 1 establishes the core security, authentication, session management, and role-based dashboard infrastructure.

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
- **Secure Administrator Provisioning**: An initial administrator account is automatically provisioned and synchronized on startup using BCrypt hashing if `ADMIN_EMAIL` and `ADMIN_PASSWORD` are configured in `.env`. No credentials or passwords are hardcoded in the codebase.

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

1. In the project root, copy the template file to `.env`:
   ```powershell
   Copy-Item .env.example .env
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
   ADMIN_PASSWORD=YourSecureAdminPassword123!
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
