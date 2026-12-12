# API Documentation

Base path: `/api/v1`

Interactive docs (when backend is running):

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api/docs`

## Response envelope

```json
{
  "success": true,
  "message": "Request completed successfully",
  "data": {},
  "timestamp": "2026-03-21T10:00:00Z",
  "correlationId": "uuid"
}
```

## Phase 1 endpoints

### GET `/api/v1/platform/health`

Returns service status, MongoDB/Redis probe results, version, timezone, and compliance flags.

### Actuator

- `GET /actuator/health`
- `GET /actuator/info`

## Phase 2 auth endpoints

- `POST /api/v1/auth/send-otp`
- `POST /api/v1/auth/verify-otp`
- `POST /api/v1/auth/admin/login`
- `POST /api/v1/auth/refresh` (HTTP-only refresh cookie)
- `POST /api/v1/auth/logout`
- `GET /api/v1/auth/me`
- `GET|PATCH /api/v1/users/me`
- `GET /api/v1/users/me/activity|points|achievements`
- `GET /api/v1/admin/users` (SUPER_ADMIN / SUPPORT_EXECUTIVE)

Dev OTP fixed code: `123456` (never returned by API; logged server-side only in dev).

## Phase 3 sports endpoints

Public:
- `GET /api/v1/sports`
- `GET /api/v1/competitions?sportId=`
- `GET /api/v1/matches` / `featured` / `{id}` / `{id}/players` / `{id}/score`
- `GET /api/v1/teams?sportId=`
- `GET /api/v1/players?sportId=`

Admin:
- `GET/PATCH /api/v1/admin/sports`
- `POST /api/v1/admin/sports/{code}/sync`
- `GET/POST /api/v1/admin/matches` (+ approve/publish/status/score)
- `GET/POST/PATCH /api/v1/admin/players`
- `GET/POST /api/v1/admin/teams`
- `GET/POST /api/v1/admin/competitions`

Sports data currently uses the clearly marked `DEV` adapter. Replace with a licensed provider before production.

## Phase 4 fantasy endpoints

- `POST /api/v1/fantasy/teams` / `PUT /{id}` / `GET` / `GET /{id}`
- `POST /api/v1/fantasy/teams/validate`
- `POST /api/v1/fantasy/teams/{id}/lock`
- `GET /api/v1/contests` / `{id}` / `{id}/leaderboard`
- `POST /api/v1/contests/{id}/join` `{ fantasyTeamId }` (auth, entryFee must be 0)
- `GET /api/v1/leaderboards/fantasy`
- Admin: `POST/GET /api/v1/admin/contests`, approve/publish/pause/cancel
- Admin scoring: `POST /api/v1/admin/matches/{id}/score-events`, `.../recalculate-fantasy`
