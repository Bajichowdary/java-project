# Personal Finance Microservices

A Java 17 / Spring Boot 3 personal-finance backend split into five independently deployable services. The services use PostgreSQL, JWT authentication, user-scoped data access, and an API gateway.

## Services

| Service | Port | Responsibility | Database |
|---|---:|---|---|
| Gateway | 8080 | Routes requests and validates JWTs | None |
| Auth | 8081 | Registration, login, password hashing, token issuance | `auth_db` |
| Account | 8082 | Bank account CRUD and summaries | `account_db` |
| Transaction | 8083 | Income/expense ledger and reports | `transaction_db` |
| Budget | 8084 | Budget CRUD, spending totals, alerts | `budget_db` |

Each service is a separate Maven module and Spring Boot process. The services own their data; database references between domains are IDs rather than cross-database foreign keys.

## Run with Docker Compose

Prerequisites: Docker Desktop with Compose.

1. Copy `.env.example` to `.env`.
2. Replace both sample values. `JWT_SECRET` must be at least 32 bytes and must be identical for all services. Keep `.env` private; it is ignored by Git.
3. From this directory, start the platform:

   ```powershell
   docker compose up --build
   ```

The public API gateway is at `http://localhost:8080`. PostgreSQL stores each domain in a separate database. The first startup may take a few minutes while Maven downloads dependencies and the images build.

To stop the services, run `docker compose down`. To also erase local database data, run `docker compose down -v`.

## Authentication and authorization

- `POST /api/v1/auth/register` creates a user with the `USER` role and returns an access token.
- `POST /api/v1/auth/login` verifies the password and returns a JWT.
- Passwords are stored as BCrypt hashes; they are never returned by the API.
- All account, transaction, and budget endpoints require `Authorization: Bearer <token>`.
- Resource services validate the same signed HS256 token independently, so direct service access is also authenticated.
- Every resource query is scoped to the JWT subject. A user cannot read, update, or delete another user's records by changing an ID.
- Admin routes use the `ADMIN` role. New registrations cannot assign themselves elevated roles; operators must grant that role through a controlled account-provisioning process.

Example registration:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/v1/auth/register `
  -ContentType 'application/json' `
  -Body '{"email":"person@example.com","password":"a-long-unique-password"}'
```

Save the returned `accessToken` and send it as a bearer token. Example account creation:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/v1/accounts `
  -Headers @{ Authorization = "Bearer $token" } `
  -ContentType 'application/json' `
  -Body '{"name":"Everyday checking","type":"CHECKING","initialBalance":2500.00,"currency":"USD"}'
```

## API endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/v1/auth/register` | Register and receive a JWT |
| POST | `/api/v1/auth/login` | Sign in and receive a JWT |
| GET | `/api/v1/auth/me` | Get the authenticated user |
| GET/POST | `/api/v1/accounts` | List or create accounts |
| GET/PUT/DELETE | `/api/v1/accounts/{id}` | Read, update, or delete an account |
| GET | `/api/v1/accounts/summary` | Account count and balances grouped by currency |
| GET/POST | `/api/v1/transactions` | List or create ledger entries |
| GET | `/api/v1/transactions/account/{accountId}` | List entries for an account ID |
| GET | `/api/v1/transactions/range?start=YYYY-MM-DD&end=YYYY-MM-DD` | Filter entries by date |
| GET | `/api/v1/transactions/report?start=YYYY-MM-DD&end=YYYY-MM-DD` | Income and expense summary |
| DELETE | `/api/v1/transactions/{id}` | Delete an entry |
| GET/POST | `/api/v1/budgets` | List or create budgets |
| GET/PUT/DELETE | `/api/v1/budgets/{id}` | Read, update, or delete a budget |
| GET | `/api/v1/budgets/active` | List active budgets |
| GET | `/api/v1/budgets/alerts` | List budgets exceeding their limit |
| POST | `/api/v1/budgets/{id}/spending` | Record spending against a budget |

Health checks are available at `/actuator/health` on each service.

## Build and tests

Requires Java 17 and Maven 3.9+ (or use the included Maven wrapper):

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

To run one service outside Docker, set `JWT_SECRET`, `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`, then run:

```powershell
.\mvnw.cmd -pl account-service spring-boot:run
```

## Notes

- PostgreSQL credentials and the JWT signing key in `.env` are local development values. Use a secret manager, distinct credentials, key rotation, TLS, and production-grade PostgreSQL configuration before deployment.
- The transaction service stores an account ID but does not call the account service to verify it or change the account balance. The budget service's spending endpoint is separate; transaction-to-budget updates need an explicit event/integration workflow.
- Hibernate schema update is used for this starter. Adopt a migration tool such as Flyway before production schema changes.
