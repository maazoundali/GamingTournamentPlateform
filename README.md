# Gaming Tournament Platform

A full-stack competitive gaming tournament management platform built with Spring Boot and Angular. Players can register, form teams, compete in brackets, and climb the global leaderboard.

## Live Demo

| | URL |
|---|---|
| **Frontend** | https://gaming-tournament-plateform.vercel.app |
| **Backend API** | https://tournament-api-typr.onrender.com/api |
| **API Docs (Swagger)** | https://tournament-api-typr.onrender.com/swagger-ui.html |

---

## Tech Stack

### Backend
| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Language |
| Spring Boot | 3.5 | Framework |
| Spring Security | 6 | Authentication & authorization |
| Spring Data JPA / Hibernate | 6.6 | ORM |
| PostgreSQL | 16 | Database |
| JWT (jjwt) | 0.12.3 | Stateless auth tokens |
| Bucket4j | 8.10.1 | Auth endpoint rate limiting |
| SpringDoc OpenAPI | 2.8.8 | Swagger UI & API docs |
| Maven | 3.9 | Build tool |

### Frontend
| Technology | Version | Purpose |
|------------|---------|---------|
| Angular | 21 | Framework (standalone components) |
| TypeScript | 5.9 | Language |
| Angular Material | 21 | UI component library |
| Bootstrap | 5.3 | Layout & utilities |
| Chart.js | 4.5 | Admin dashboard charts |
| RxJS | 7.8 | Reactive data streams |

### Infrastructure
| Service | Purpose |
|---------|---------|
| Render | Backend hosting (Docker) |
| Vercel | Frontend hosting (static) |
| Neon | Managed PostgreSQL (free tier) |
| GitHub Actions | CI/CD pipeline |

---

## Features

### Player
- Glassmorphism login & register with animated background
- Profile management (nickname, country, age, avatar, gender)
- Browse and filter tournaments by status, game, and name
- Create teams, invite players, accept/decline invitations
- **Username autocomplete** when inviting players — type 2+ characters to get live suggestions
- **Notification bell** in the navbar — shows pending invitations with accept/decline without leaving the page
- Personal dashboard with tabs: Overview, Teams, Matches, Invitations, Tournaments
- Dashboard Teams tab separates **Active Teams** (FORMING/READY) from **Past Teams** (ELIMINATED/WINNER)
- Member roster displays **username** as primary identifier with "known as nickname" label
- Match history with scores and results
- Global and per-tournament leaderboards

### Admin
- Full tournament lifecycle: create → open → start → complete
- Tournament format (SOLO/DUO/TRIO/SQUAD) **auto-locks team size** — field is read-only, enforced on backend
- Visual **tournament bracket** with connector lines and champion card
- Match result submission with automatic round advancement
- Game catalog management
- Player management with password reset
- Admin dashboard with animated stat counters and Chart.js charts (tournament status doughnut, top players bar chart)

### UI / UX
- Dark cyberpunk neon theme with CSS design token system
- Material Icons throughout (no emoji icons)
- Animated gradient borders on cards (`conic-gradient` + `@property`)
- Skeleton loading screens on all data-heavy pages
- Page transition fade animation on every route change
- Mobile hamburger menu with slide-in drawer
- Scroll-to-top on navigation
- Animated 404 page with CSS glitch effect
- CSS tooltips on all icon-only action buttons
- Sliding tab indicator animation
- Pulsing live indicator in the footer
- Notification bell with animated badge and slide-in dropdown panel
- Player username autocomplete dropdown with debounced search

### Security & Integrity (Backend)
- BCrypt-12 password hashing
- JWT access tokens (15 min) + refresh tokens (7 days)
- Refresh token JPQL delete prevents duplicate key violations
- `@Modifying` JPQL used for immediate deletes in the same transaction
- Rate limiting: 10 req/min per IP on auth endpoints
- CORS configurable via `APP_CORS_ALLOWED_ORIGINS` environment variable
- Correlation ID filter injects `X-Correlation-ID` into every request
- Spring profiles: `dev` (SQL logging, DDL update) / `prod` (no logging, DDL validate)
- All credentials externalized via environment variables
- Team format enforces correct size server-side (DUO always = 2, etc.)
- Invite capacity guard: accepted + pending members cannot exceed team size
- Players can leave a READY team as long as the tournament is still UPCOMING; team reverts to FORMING

---

## How It Works

1. **Create an account** — register with username, email, nickname and optional profile info
2. **Find a tournament** — browse by game, status or name; check team slots and start date
3. **Build your team** — create a team inside a tournament, invite players by username
4. **Compete** — admin generates matches, submit results round by round
5. **Climb the leaderboard** — points accumulate from wins across all tournaments

---

## Local Development

### Prerequisites
- Java 17+
- Node.js 20+
- PostgreSQL 16
- Maven 3.9+

### Backend

```bash
cd tournament-api

# Create local database
psql -U postgres -c "CREATE USER tournament_user WITH PASSWORD 'tournament123';"
psql -U postgres -c "CREATE DATABASE tournament_db OWNER tournament_user;"

# Run (dev profile active by default)
mvn spring-boot:run
```

API available at `http://localhost:8080`  
Swagger UI: `http://localhost:8080/swagger-ui.html`

### Frontend

```bash
cd tournament-ui
npm install
npm start
```

App available at `http://localhost:4200`

---

## Environment Variables

### Backend

| Variable | Description |
|----------|-------------|
| `SPRING_PROFILES_ACTIVE` | `dev` (default) or `prod` |
| `DB_URL` | JDBC URL e.g. `jdbc:postgresql://host/db?sslmode=require` |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | Hex-encoded HMAC secret (min 32 bytes) |
| `JWT_EXPIRATION` | Access token TTL in ms (default `900000` = 15 min) |
| `JWT_REFRESH_EXPIRATION` | Refresh token TTL in seconds (default `604800` = 7 days) |
| `APP_CORS_ALLOWED_ORIGINS` | Comma-separated allowed origins e.g. `https://app.vercel.app` |

### Frontend

Production API URL: `src/environments/environment.prod.ts`

---

## Project Structure

```
GamingTournamentPlatform/
├── tournament-api/                  # Spring Boot backend
│   ├── src/main/java/com/tournament/
│   │   ├── config/                  # SecurityConfig, OpenApiConfig
│   │   ├── controller/              # 8 REST controllers
│   │   ├── dto/                     # Request / Response DTOs
│   │   ├── entity/                  # JPA entities (single-table inheritance)
│   │   ├── enums/                   # TournamentStatus, TeamStatus, etc.
│   │   ├── exception/               # GlobalExceptionHandler + custom exceptions
│   │   ├── filter/                  # RateLimitFilter, CorrelationIdFilter
│   │   ├── repository/              # Spring Data JPA repositories
│   │   ├── security/                # JwtUtil, JwtAuthFilter, UserDetailsServiceImpl
│   │   └── service/                 # Business logic (9 services)
│   ├── src/main/resources/
│   │   ├── application.properties   # Base config with env var placeholders
│   │   ├── application-dev.properties
│   │   └── application-prod.properties
│   └── Dockerfile                   # Multi-stage Maven → JRE Alpine
│
├── tournament-ui/                   # Angular 21 frontend
│   └── src/app/
│       ├── core/
│       │   ├── guards/              # authGuard, adminGuard, playerGuard
│       │   ├── handlers/            # GlobalErrorHandler
│       │   ├── interceptors/        # auth.interceptor (JWT + token refresh)
│       │   └── services/            # 9 API services + scroll-to-top, notification
│       ├── features/
│       │   ├── auth/                # Login & Register (glassmorphism, 2-column)
│       │   ├── admin/               # Dashboard, manage games/players/tournaments, profile
│       │   ├── player/              # Dashboard, profile
│       │   ├── teams/               # Team create & detail
│       │   └── tournaments/         # Tournament list & detail (with bracket)
│       └── shared/
│           ├── components/
│           │   ├── bracket/         # Tournament bracket visualization
│           │   ├── navbar/          # Responsive navbar with mobile drawer
│           │   ├── footer/          # Footer with How It Works steps
│           │   ├── loading-spinner/ # Custom neon ring spinner
│           │   ├── skeleton-card/   # Shimmer card skeletons
│           │   └── icon/            # Material Icon wrapper component
│           ├── models/              # TypeScript interfaces
│           └── pages/not-found/     # Animated 404 with glitch effect
│
├── docker-compose.yml               # Local full-stack (PostgreSQL + backend + frontend)
├── .env.example                     # Environment variable template
└── .github/workflows/ci.yml         # CI: Maven build + Angular prod build
```

---

## Docker (full stack locally)

```bash
cp .env.example .env
# Fill in DB_PASSWORD and JWT_SECRET

docker compose up
```

Starts PostgreSQL, the Spring Boot API, and the Angular frontend together.

---

## API Overview

| Method | Endpoint | Access |
|--------|----------|--------|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| POST | `/api/auth/refresh` | Public |
| POST | `/api/auth/logout` | Authenticated |
| GET | `/api/tournaments` | Public |
| GET | `/api/games` | Public |
| GET | `/api/players/leaderboard` | Public |
| GET | `/api/players/search?q=` | Authenticated |
| POST | `/api/tournaments` | Admin |
| PATCH | `/api/tournaments/{id}/status` | Admin |
| POST | `/api/tournaments/{id}/generate-matches` | Admin |
| PUT | `/api/matches/{id}/result` | Admin |
| POST | `/api/teams` | Player |
| POST | `/api/teams/{id}/invite` | Player |
| POST | `/api/teams/{id}/accept` | Player |
| GET | `/api/admin/stats` | Admin |

Full interactive documentation: `/swagger-ui.html` on the running backend.
