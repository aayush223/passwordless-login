# Passwordless Login System 🔐

A modern, secure, full-stack passwordless authentication system built with **Spring Boot 4**, **Java 21**, **PostgreSQL**, and **React 19 (Vite)**.

Instead of traditional passwords, users log in seamlessly by receiving a One-Time Password (OTP) via Email, which exchanges for a secure JSON Web Token (JWT) session.

---

## ✨ Features

- 📧 **Passwordless Email OTP Authentication**: Secure, one-time verification code sent directly to user's email.
- 🔑 **JWT Security**: State-of-the-art token-based authentication using `jjwt` for stateless session management.
- 🐘 **PostgreSQL, Spring Data JPA & Flyway**: Robust persistence with versioned schema migrations.
- ⚡ **React 19 + Vite Frontend**: Fast, responsive, and intuitive user interface.
- 🐳 **Docker Compose Ready**: Instant containerized PostgreSQL environment setup.

---

## 🛠️ Tech Stack

### Backend
- **Java 21** & **Spring Boot**
- **Spring Security** (Stateless JWT Authentication)
- **Spring Data JPA** & **PostgreSQL**
- **Flyway** database migrations & **Actuator** health checks
- **Spring Starter Mail** (SMTP OTP Delivery)
- **Lombok**

### Frontend
- **React 19**
- **Vite**
- **Oxlint**

### Infrastructure
- **Docker & Docker Compose**

---

## 🚀 Getting Started

### Prerequisites

- Java 21+
- Node.js 18+ & npm
- Docker & Docker Compose

### 1. Database Setup

Spin up the PostgreSQL database container:

```bash
docker-compose up -d
```

### 2. Backend Setup

Copy `backend/.env.example` to `backend/.env`, or set its variables in your shell. `JWT_SECRET`, `GMAIL_USER`, and `GMAIL_APP_PASSWORD` are required. Never commit the resulting secret file.

Navigate to the `backend` directory and start the Spring Boot application:

```bash
cd backend
./mvnw spring-boot:run
```

The backend server will run on `http://localhost:8081`.

### 3. Frontend Setup

Navigate to the `frontend` directory, install dependencies, and run the dev server:

```bash
cd frontend
npm install
npm run dev
```

The frontend application will run on `http://localhost:5173`.

---

## 🔒 API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/send-otp` | Sends a 6-digit verification OTP to specified email |
| `POST` | `/api/auth/verify-otp` | Validates OTP and returns a short-lived JWT |
| `GET` | `/api/auth/me` | Fetches the current user; requires `Authorization: Bearer <token>` |

The frontend keeps the JWT only in memory, so refreshing the page signs the user out. This avoids persisting a credential in browser storage. Configure `CORS_ALLOWED_ORIGINS` to the exact deployed frontend origin (or origins) before deployment, and set `VITE_API_BASE_URL` when the API is not at `http://localhost:8081/api/auth`.

---

## 🔎 Operations

Flyway manages the PostgreSQL schema at startup. Existing databases are safely baselined at version 1 and then receive later migrations; new databases receive the complete schema from scratch. Hibernate validates the migrated schema and no longer changes it automatically.

Use `GET /actuator/health` for an unauthenticated health check. Kubernetes-style liveness and readiness probes are available at `/actuator/health/liveness` and `/actuator/health/readiness`. The remaining Actuator endpoints stay protected.

The backend emits structured ECS JSON logs to stdout. Do not include SMTP credentials, JWTs, OTPs, or email addresses in application logs.

## ✅ Verification

```bash
cd backend
./mvnw test

cd ../frontend
npm run lint
npm run build
```

---

## 📄 License

This project is licensed under the MIT License.
