# PulsePay

[![CI](https://github.com/your-org/pulsepay/actions/workflows/ci.yml/badge.svg)](https://github.com/your-org/pulsepay/actions/workflows/ci.yml)
[![Java 21](https://img.shields.io/badge/Java-21-blue.svg)](https://adoptium.net/)
[![Spring Boot 3.4](https://img.shields.io/badge/Spring%20Boot-3.4.4-green.svg)](https://spring.io/projects/spring-boot)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A full-stack payment application demonstrating credit/debit card payments, payment history, and recurring subscriptions using **Spring Boot 3.4**, **JTE templates**, **Datastar** for reactive frontend updates, and **Stripe** payment processing.

![Dashboard](docs/screenshots/dashboard.png)
_Placeholder: Dashboard screenshot_

## Features

-  **Send Money** — Process one-time card payments via Stripe test mode
-  **Payment History** — View complete payment history with Datastar-powered live refresh
-  **Recurring Payments** — Set up monthly or quarterly subscriptions
-  **Dashboard** — Overview of balance, recent activity, and active subscriptions
-  **Authentication** — Session-based login/register with BCrypt password hashing
-  **CSRF Protection** — Enabled by default with secure cookie-based tokens
-  **Responsive UI** — Tailwind CSS, mobile-friendly

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3.4, Java 21 |
| Templates | JTE (Java Template Engine) |
| Frontend Reactivity | [Datastar](https://data-star.dev/) (hypermedia-driven SSE) |
| CSS | Tailwind CSS v4 (self-hosted) |
| Database | PostgreSQL 16 |
| ORM | Spring Data JPA / Hibernate |
| Security | Spring Security + BCrypt |
| Payments | Stripe Java SDK (test mode) |
| Testing | JUnit 5, Mockito, Testcontainers |
| Build | Gradle Kotlin DSL |

## Prerequisites

- Java 21+
- Docker (for PostgreSQL)
- [Stripe test API keys](https://dashboard.stripe.com/test/apikeys) (optional for full payment flow)

## Quick Start

### 1. Clone the repository

```bash
git clone https://github.com/your-org/pulsepay.git
cd pulsepay
```

### 2. Start PostgreSQL

```bash
docker compose up -d
```

### 3. Configure Stripe (optional)

Copy `.env.example` to `.env` and add your Stripe test keys:

```bash
cp .env.example .env
# Edit .env with your keys
```

### 4. Run the application

```bash
./gradlew bootRun
```

Or set Stripe keys inline:

```bash
STRIPE_SECRET_KEY=sk_test_xxx ./gradlew bootRun
```

### 5. Open in browser

Navigate to [http://localhost:8080](http://localhost:8080)

**Demo Accounts:**

| Email | Password |
|---|---|
| admin@pulsepay.com | admin123 |
| demo@pulsepay.com | demo123 |

Or register a new account at `/auth/register`.

## Project Structure

```
src/
├── main/
│   ├── java/com/pulsepay/
│   │   ├── config/          # Security, Stripe configuration
│   │   ├── controller/      # HTTP controllers
│   │   ├── dto/             # Request/response DTOs
│   │   ├── entity/          # JPA entities
│   │   ├── exception/       # Custom exceptions + global handler
│   │   ├── repository/      # Spring Data repositories
│   │   ├── service/         # Business logic
│   │   └── util/            # Datastar SSE helpers
│   ├── resources/
│   │   ├── application.yml  # Main config
│   │   └── static/css/      # Tailwind CSS
│   └── jte/                 # JTE templates
│       ├── layout/          # Base layout
│       ├── pages/           # Page templates
│       │   ├── auth/        # Login, register
│       │   ├── payments/    # Send, history
│       │   └── recurring/   # Setup, list
│       └── components/      # Reusable components
└── test/                    # Unit and integration tests
```

## Testing

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests "com.pulsepay.service.PaymentServiceTest"
```

Integration tests use **Testcontainers** to spin up a real PostgreSQL instance.

## Building

```bash
./gradlew build
```

The build output is at `build/libs/pulsepay-0.0.1-SNAPSHOT.jar`.

## Stripe Test Cards

| Card Number | Result |
|---|---|
| 4242 4242 4242 4242 | Success |
| 4000 0000 0000 0002 | Declined |

See [Stripe test cards](https://stripe.com/docs/testing) for more.

## Environment Variables

| Variable | Required | Default | Description |
|---|---|---|---|
| `STRIPE_SECRET_KEY` | No* | `sk_test_placeholder` | Your Stripe test secret key |
| `STRIPE_WEBHOOK_SECRET` | No | `whsec_placeholder` | Stripe webhook signing secret |

_*Without a real Stripe key, payments will fail gracefully._

## License

MIT — see [LICENSE](LICENSE) for details.
