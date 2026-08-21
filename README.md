# Passwordless Login System 🔐

A modern, secure, full-stack passwordless authentication system built with **Spring Boot 3 / 4**, **Java 21**, **PostgreSQL**, and **React 19 (Vite)**.

Instead of traditional passwords, users log in seamlessly by receiving a One-Time Password (OTP) via Email, which exchanges for a secure JSON Web Token (JWT) session.

---

## ✨ Features

- 📧 **Passwordless Email OTP Authentication**: Secure, one-time verification code sent directly to user's email.
- 🔑 **JWT Security**: State-of-the-art token-based authentication using `jjwt` for stateless session management.
- 🐘 **PostgreSQL & Spring Data JPA**: Robust persistence layer with automated schema management.
- ⚡ **React 19 + Vite Frontend**: Fast, responsive, and intuitive user interface.
- 🐳 **Docker Compose Ready**: Instant containerized PostgreSQL environment setup.

---

## 🛠️ Tech Stack

### Backend
- **Java 21** & **Spring Boot**
- **Spring Security** (Stateless JWT Authentication)
- **Spring Data JPA** & **PostgreSQL**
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

Navigate to the `backend` directory and start the Spring Boot application:

```bash
cd backend
./mvnw spring-boot:run
```

Copy `backend/.env.example` to `backend/.env`, or set its variables in your shell before starting the backend. `JWT_SECRET`, `GMAIL_USER`, and `GMAIL_APP_PASSWORD` are required. Never commit the resulting secret file.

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

## 📄 License

This project is licensed under the MIT License.
