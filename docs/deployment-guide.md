# Deployment Guide

## Local development

```bash
# 1. Infrastructure
docker compose up -d mongodb redis

# 2. Backend
cd backend
./mvnw spring-boot:run

# 3. User website
cd user-frontend
npm install
npm run dev

# 4. Admin dashboard
cd admin-frontend
npm install
npm run dev
```

- User site: http://localhost:5173
- Admin: http://localhost:5174
- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html

## Environment variables

See `backend/.env.example`, `user-frontend/.env.example`, `admin-frontend/.env.example`.

Never put secrets in frontend env vars.

## Production (Phase 10)

- Frontends: Vercel/Netlify/AWS + CDN
- Backend: ECS/EC2 behind Nginx + HTTPS
- MongoDB Atlas
- Redis (ElastiCache or managed Redis)
- S3 + CloudFront for media
- CloudWatch + Sentry
- CI via GitHub Actions (`infrastructure/deployment/github-actions-ci.yml`)

## Rollback

1. Redeploy previous container image tag
2. Keep MongoDB backward-compatible migrations
3. Feature-flag compliance-sensitive flows
