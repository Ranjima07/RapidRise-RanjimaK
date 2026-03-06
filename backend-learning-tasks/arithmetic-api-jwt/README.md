# Arithmetic API JWT

Spring Boot backend for authenticated arithmetic operations with JWT, PostgreSQL logging, per-user history, and in-memory rate limiting.

## Tech Stack
- Java 17+
- Spring Boot 3
- Spring Web, Spring Security, Spring Data JPA
- JWT (`io.jsonwebtoken`)
- PostgreSQL
- Maven

## Environment Setup
1. Copy `.env.example` to `.env`.
2. Fill real values in `.env` (especially `DB_PASSWORD`, `JWT_SECRET`, `APP_DEFAULT_PASSWORD`).
3. Load vars in PowerShell before running:

```powershell
Get-Content .env | ForEach-Object {
  if ($_ -match '^\s*#' -or $_ -match '^\s*$') { return }
  $name, $value = $_ -split '=', 2
  [System.Environment]::SetEnvironmentVariable($name.Trim(), $value.Trim(), "Process")
}
```

## Run
```powershell
mvn spring-boot:run
```

## Authentication
- `POST /auth/login`
- Body:
```json
{
  "username": "admin",
  "password": "your_app_password"
}
```
- Response returns JWT token.

## Protected Endpoints
- `GET /add?a=10&b=5`
- `GET /subtract?a=10&b=5`
- `GET /multiply?a=10&b=5`
- `GET /divide?a=10&b=5`
- `GET /history`

All require:
`Authorization: Bearer <token>`

## Error Handling
- `400`: division by zero
- `401`: invalid/missing token
- `429`: rate limit exceeded (max 10 operations per user per minute)

## Notes
- `.env` is gitignored and must not be committed.
- `.env.example` is commit-safe and should be kept up to date.
