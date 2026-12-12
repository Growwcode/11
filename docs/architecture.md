# PLAYNOVA Architecture

## Overview

PLAYNOVA is a modular monolith for sponsor-funded sports competitions in India.

Applications:

| App | Path | Stack | Port |
|-----|------|-------|------|
| User website | `user-frontend/` | React, Vite, TypeScript, Tailwind | 5173 |
| Admin dashboard | `admin-frontend/` | React, Vite, TypeScript, Tailwind, Recharts | 5174 |
| Backend API | `backend/` | Spring Boot 4.x, Java 21, MongoDB, Redis | 8080 |

## Principles

- Backend is the source of truth for rules, scoring, deadlines, points, and rewards.
- No user deposits, entry fees, odds, wagering, or cash-redeemable points.
- Cash prizes remain disabled until legal approval (`playnova.compliance.cash-prizes-enabled=false`).
- Competitions and reward campaigns require legal approval before publish.
- Asia/Kolkata for display; UTC for storage.

## Module map (backend)

`com.playnova.modules.*` — auth, users, sports, matches, fantasy, contests, predictions, challenges, points, leaderboards, sponsors, campaigns, rewards, notifications, reports, audit.

## Data stores

- **MongoDB** — primary persistence (users, matches, contests, ledger, sponsors, rewards).
- **Redis** — cache, rate limits, leaderboard sorted sets, temporary OTP/session data.

## Phase status

- **Phase 1:** repository foundation, design system shell, Mongo/Redis wiring, global error handling, OpenAPI, Docker Compose, platform health API.
- **Phase 2:** mobile OTP auth, JWT access + rotating refresh cookies, admin BCrypt login, RBAC role seed, user profile APIs, admin user listing.
- **Phase 3:** sports/competitions/teams/players/matches domain, legal publish gates, DEV sports-data provider adapter, admin sync + match ops, user match browsing.
- **Phase 4 (current):** fantasy team builder/validation/lock, free contests (₹0 enforced), Redis contest leaderboards, configurable scoring rules, idempotent score events with C/VC multipliers.
- Later phases: predictions, challenges, sponsors/rewards, analytics, hardening, production cutover.
