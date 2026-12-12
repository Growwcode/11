# Database Schema (MongoDB)

Primary database: MongoDB (local Docker or Atlas).

## Collections (planned)

users, user_sessions, user_consents, admin_users, roles, permissions, sports, competitions, matches, real_teams, players, fantasy_teams, contests, contest_entries, player_performances, score_events, scoring_rules, prediction_questions, prediction_options, prediction_entries, prediction_results, daily_challenges, challenge_questions, challenge_entries, user_streaks, achievements, user_achievements, points_ledger, leaderboard_snapshots, sponsors, sponsor_contracts, campaigns, rewards, reward_claims, reward_funding_records, notifications, support_tickets, audit_logs, data_sync_logs, webhook_events, provider_mappings.

## Phase 1 notes

Indexes, document models, and migrations are introduced with each domain phase. Auto-index creation is enabled in development.

### Critical invariants

- `points_ledger.idempotencyKey` unique
- Contests always persist `entryFee: 0`
- Rewards always reference a funded sponsor campaign
- Soft delete preferred for business records; hard delete only for ephemeral auth data via TTL
