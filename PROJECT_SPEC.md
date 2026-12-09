# SentinelLog Pro — Project Specification

> [!IMPORTANT]
> **Mandatory AI Maintenance Rule:**
> *Whenever any file, route, entity, or UI component is added or modified during development, the AI MUST update the **Status Checklist** and **Architecture Notes** at the bottom of `PROJECT_SPEC.md` before finishing its turn.*

---

## 1. Overview

**SentinelLog Pro** is a Real-Time API Security & Threat Intelligence SaaS built with Java 21 and Spring Boot. It provides live API traffic ingestion, dynamic threat detection, an instant IP firewall filter, real-time SSE telemetry streaming, and an interactive attack simulator wrapped in an obsidian-dark SaaS command center.

---

## 2. Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 21 |
| **Framework** | Spring Boot 3.4+ |
| **Build Tool** | Maven |
| **Security** | Spring Security (Session Auth + `X-API-KEY` Ingestion Auth + IP Blocklist Filter) |
| **Persistence** | Spring Data JPA / Hibernate |
| **Databases** | PostgreSQL (`prod` profile) + H2 in-memory (`dev` profile — runs immediately without external setup) |
| **Templating** | Thymeleaf |
| **Interactivity** | HTMX + Alpine.js |
| **Styling** | Tailwind CSS (CDN) |
| **Data Visualization** | Chart.js (CDN) |

---

## 3. Modern UI/UX Design System

- **Theme:** Deep obsidian dark UI
  - Background: `#09090B`
  - Glass Cards: `#121215` with `backdrop-blur`
  - Borders: `1px solid #27272A` hairline borders
- **Typography (Google Fonts):**
  - UI & Headings: `Plus Jakarta Sans`
  - Monospace (IP addresses, logs, API keys, HTTP badges): `JetBrains Mono`
- **Semantic Accent Palette:**
  - **Emerald (`#10B981`):** Normal / `200 OK` / Healthy
  - **Amber (`#F59E0B`):** Warnings / `429 Too Many Requests` / Latency Spikes
  - **Rose (`#F43F5E`):** Threats / `403 Forbidden` / `500` / Blocked IPs
  - **Indigo (`#6366F1`):** Primary actions, active states, interactive controls
- **Layout & Navigation:**
  - Collapsible left sidebar + persistent top status bar
  - Bento-grid KPI and telemetry cards
  - Slide-over drawers (e.g., Attack Simulator Drawer)
  - Smooth HTMX partial updates (no clunky full-page reloads)

---

## 4. Pages & Core Features

### `/` — Landing Page
- Modern SaaS hero section with SentinelLog Pro value proposition
- Live architecture preview cards (Ingestion Pipeline, Detection Engine, Edge Firewall)
- Direct **"Launch Live Demo"** CTA button

### `/login` & `/register` — Authentication
- Sleek glassmorphic auth pages
- **1-Click Demo Admin Login** button (immediate access as `ADMIN`)
- **1-Click Demo Analyst Login** button (immediate access as `ANALYST`) so recruiters and testers can enter immediately without typing credentials

### `/dashboard` — Command Center
- **Real-Time SSE Live Log Feed:** Server-Sent Events stream updating incoming API requests and security events live
- **KPI Bento Cards:**
  - Total Requests
  - Blocked Threats
  - Avg Latency (ms)
  - Active Rules
- **Chart.js Traffic & Threat Timeline:** Live-updating dual-series chart comparing normal traffic vs. flagged threats
- **Interactive Attack Simulator Drawer:** Slide-over drawer with one-click buttons to simulate:
  - Normal Traffic
  - Brute-Force Login Attack
  - SQLi / Bad Payload
  - Slow Latency Spike

### `/firewall` — IP Threat & Blocklist Manager
- Searchable table of flagged and blocked IPs (live filtering via HTMX)
- One-click **Block IP** / **Unblock IP** actions via HTMX partial swaps
- **Spring Security Filter Enforcement:** Any IP present in the blocklist is immediately rejected with `403 Forbidden` at the filter chain level

### `/rules` — Dynamic Detection Engine & API Keys
- Live sliders/forms to update detection alert thresholds (`thresholdValue`, `windowSeconds`, `enabled`) directly in the database without restarting the server
- **API Key Generator (`X-API-KEY`):** Create, view, and revoke API keys used to authenticate external log ingestion requests

---

## 5. Database Entities

| Entity | Fields |
| :--- | :--- |
| **`User`** | `id`, `username`, `password`, `role` (`ADMIN` / `ANALYST`) |
| **`ApiKey`** | `id`, `label`, `keyValue`, `active`, `createdAt` |
| **`ApiLog`** | `id`, `endpoint`, `method`, `ipAddress`, `statusCode`, `responseTimeMs`, `payloadSummary`, `timestamp` |
| **`SecurityAlert`** | `id`, `alertType`, `ipAddress`, `severity`, `message`, `resolved`, `createdAt` |
| **`BlockedIp`** | `id`, `ipAddress`, `reason`, `blockedBy`, `blockedAt` |
| **`DetectionRule`** | `id`, `ruleKey`, `name`, `thresholdValue`, `windowSeconds`, `enabled` |

---

## 6. Build Checklist & Status Checklist

### Phase 1: Core & Auth
- [x] Initialize Maven project (`pom.xml`) with Java 21 & Spring Boot 3.4+ dependencies
- [x] Configure `application.yml` (`dev` H2 profile + `prod` PostgreSQL profile)
- [x] Implement JPA entities (`User`, `ApiKey`, `ApiLog`, `SecurityAlert`, `BlockedIp`, `DetectionRule`) & repositories
- [x] Seed demo users (`ADMIN` & `ANALYST`), default detection rules, and sample API key on startup
- [x] Configure Spring Security (`SecurityFilterChain`, password encoder, role-based access)
- [x] Build shared obsidian-dark Thymeleaf layout (collapsible sidebar, top status bar, Tailwind/HTMX/Alpine/Chart.js CDNs)
- [x] Build `/` Landing Page, `/login` (with 1-Click Demo Admin & Analyst logins), and `/register`

### Phase 2: Ingestion, Firewall & Rule Engine
- [x] Implement `X-API-KEY` authentication filter/validation for log ingestion endpoints
- [x] Implement IP Blocklist Spring Filter (`403 Forbidden` immediate rejection for blocked IPs)
- [x] Build log ingestion REST endpoint (`POST /api/v1/logs` -> `POST /api/logs`)
- [x] Implement Dynamic Detection Engine evaluating `DetectionRule` thresholds (Brute-Force, SQLi/Bad Payload, Latency Spike, Rate Limit) and generating `SecurityAlert` records
- [x] Build `/firewall` page with HTMX searchable IP table and one-click Block/Unblock actions
- [x] Build `/rules` page with live threshold sliders/forms and `X-API-KEY` generator/management

### Phase 3: Dashboard, SSE & Simulator
- [x] Implement SSE emitter service (`SseEmitter` registry) broadcasting live logs, alerts, and KPI updates
- [x] Build `/dashboard` Command Center with KPI bento cards and live SSE log feed
- [x] Integrate Chart.js Traffic & Threat Timeline with real-time updates
- [x] Build interactive **Attack Simulator Drawer** (Normal Traffic, Brute-Force Login Attack, SQLi/Bad Payload, Slow Latency Spike)

### Phase 4: Tests, Docker & Cloud Deployment
- [x] Write unit and integration tests (Security filters, Detection Engine, Ingestion API, Firewall blocking)
- [x] Create `Dockerfile` and `docker-compose.yml` (App + PostgreSQL)
- [x] Verify production profile build and cloud deployment readiness

---

## 7. Architecture Notes

- **Phase 1 Completed (`2026-12-09`):**
  - **Build & Config:** Added `pom.xml` (Spring Boot `3.4.5`, Java 21, Web, Data JPA, Security, Thymeleaf + Spring Security 6 extras, Validation, H2, PostgreSQL), Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/*`), `.gitignore`, `application.properties` (local file-backed H2 `./data/sentinellog`), and `application-prod.properties` (PostgreSQL via `DATABASE_URL`, `DB_USER`, `DB_PASSWORD`).
  - **Entities (`com.sentinellog.model`):** `Role` (`ADMIN`, `ANALYST`), `User` (`users` table), `ApiKey` (`api_keys`), `ApiLog` (`api_logs`), `SecurityAlert` (`security_alerts`), `BlockedIp` (`blocked_ips`), `DetectionRule` (`detection_rules`).
  - **Repositories (`com.sentinellog.repository`):** `UserRepository`, `ApiKeyRepository`, `ApiLogRepository`, `SecurityAlertRepository`, `BlockedIpRepository`, `DetectionRuleRepository`.
  - **Seeding (`com.sentinellog.config.DataSeeder`):** Seeds `admin`/`admin123` (`ADMIN`), `analyst`/`analyst123` (`ANALYST`), demo API key `sl_live_demo_key_987654321`, 3 default `DetectionRule` rows (`BRUTE_FORCE`, `HIGH_LATENCY`, `RATE_SPIKE`), 15 sample `ApiLog` entries, and 2 sample `SecurityAlert` entries.
  - **Security (`com.sentinellog.security`):** `CustomUserDetailsService` and `SecurityConfig` (`BCryptPasswordEncoder`, public `/`, `/login`, `/register`, `/api/logs/**`, `/h2-console/**`, static assets; protected `/dashboard/**`, `/firewall/**`, `/rules/**`).
  - **Controllers & Views:** `AuthController` (`/`, `/login`, `/register` -> `index.html`, `login.html`, `register.html`), `DashboardController` (`/dashboard` Phase 1 stub), `fragments/layout.html` (obsidian `#09090B` + `#121215` glass cards, `Plus Jakarta Sans` + `JetBrains Mono`, Tailwind/HTMX/Alpine/Chart.js CDNs, collapsible sidebar), `index.html`, `login.html` (1-Click Demo Admin & Demo Analyst buttons), `register.html`, `dashboard.html`. Verified `GET /`, `GET /login`, and `GET /register` return `200 OK` via `WebRoutesTest`.
- **Phase 2 Completed (`2026-12-09`):**
  - **IP Firewall Filter (`com.sentinellog.security.IpFirewallFilter`):** High-priority `OncePerRequestFilter` registered before `UsernamePasswordAuthenticationFilter` in `SecurityConfig` (`@EnableMethodSecurity` enabled). Rejects blocked IPs with `403 Forbidden` and `{"error": "IP blocked by SentinelLog Firewall"}`.
  - **Ingestion & Detection (`com.sentinellog.controller.LogIngestionController`, `ThreatDetectionService`, `SseNotificationService`):** `POST /api/logs` validates `X-API-KEY` against active `ApiKey` rows (`401` if invalid), persists `ApiLog`, broadcasts via `SseEmitter`, and evaluates dynamic `DetectionRule` thresholds (`BRUTE_FORCE`, `HIGH_LATENCY`, `RATE_SPIKE`) + SQLi signatures to raise and broadcast `SecurityAlert`s.
  - **Firewall & Rules UI (`FirewallController`, `RulesController`, `firewall.html`, `rules.html`):** HTMX live-searchable IP table with `ADMIN`-only Block/Unblock (`POST /firewall/block`, `POST /firewall/unblock`), live rule threshold/window/toggle updates (`POST /rules/{id}/update`), and `X-API-KEY` generation/revocation (`POST /rules/keys/generate`, `POST /rules/keys/{id}/revoke`) with one-click copy.
- **Phase 3 Completed (`2026-12-09`):**
  - **Command Center (`/dashboard`, `DashboardController`, `dashboard.html`):** Bento-grid KPI cards (Total Requests, Active Security Alerts, Blocked IPs, Avg Response Time), Chart.js dual-series Traffic & Threat Timeline, HTMX alert resolution (`POST /dashboard/alerts/{id}/resolve`), and live `EventSource` SSE feed.
  - **SSE & Simulator (`StreamController`, `SimulatorController`):** `GET /api/stream` (`text/event-stream`) and `POST /api/simulate/{type}` (`normal`, `brute-force`, `latency`, `rate-spike`) wired to an Alpine.js slide-over Attack Simulator Drawer.
- **Phase 4 Completed (`2026-12-09`):**
  - **Automated Tests:** Added JUnit 5 integration & unit tests (`SentinelLogIntegrationTest`, `WebRoutesTest`) covering `ThreatDetectionService` (alert generation when dynamic thresholds are exceeded), `IpFirewallFilter` (`403 Forbidden` on blocked IPs), and `POST /api/logs` API key validation (`401` / `201`). Verified via `./mvnw test`.
  - **Production Dockerfile & Compose:** Created multi-stage `Dockerfile` (Maven builder stage `maven:3.9-eclipse-temurin-21` -> Alpine runtime `eclipse-temurin:21-jre-alpine` supporting `${PORT:8080}`) and `docker-compose.yml` for local PostgreSQL + app orchestration. Configured `application-prod.properties` with `ddl-auto=update` and `server.port=${PORT:8080}`.
  - **Portfolio Documentation:** Updated `README.md` with project overview, Mermaid architecture diagram, tech stack badges, local setup commands, and demo credentials.
  - **Production & UX Polish:** CSRF ignored on `/api/**`, reliable simulator endpoints bypassing key revocation, fixed-height populated Chart.js timeline, deterministic rule sorting by ID (`findAllByOrderByIdAsc()`) with clean rule titles and Thymeleaf card fragment returns, interactive live API tester on `/rules`, toggleable self-telemetry & background traffic, and HikariCP connection tuning (`max-lifetime=240000`, `minimum-idle=0`) for Neon PostgreSQL.
  - **Production Bug Fixes (`2026-12-09`):** `DataSeeder` now overwrites existing Neon rule `name` columns with clean titles (`BRUTE_FORCE` → "Brute-Force Login Shield", `HIGH_LATENCY` → "High Latency Anomaly", `RATE_SPIKE` → "Rate Spike Detection"); `/rules` HTMX `POST /rules/{id}/update` now uses `hx-target="closest .rule-card"` with `hx-swap="outerHTML"` so saved cards never vanish; `/dashboard` simulator buttons show notification banners and refresh KPIs/Alerts/Logs/Chart via `fetch('/api/dashboard/stats')` after each simulation; Chart.js replaced broken Thymeleaf inline JS with a clean `/api/dashboard/stats` fetch on `DOMContentLoaded` for a populated emerald/rose timeline.
- **Bug Fixes (`2026-12-09`):** Moved `th:each="rule : ${rules}"` in `rules.html` onto a `<th:block>` wrapper around the `ruleCard` fragment root so HTMX `outerHTML` swaps no longer vanish/reorder rule cards; `GET /rules` uses `findAllByOrderByIdAsc()` and `POST /rules/{id}/update` returns `"rules :: ruleCard"` with `model.addAttribute("rule", saved)`. CSRF ignores `/api/**` in `SecurityConfig` so `POST /api/simulate/{type}` never returns `403`. `GET /api/dashboard/stats` returns `totalRequests`, `openAlerts`, `blockedCount`, `avgLatencyMs`, `recentAlerts`, `recentLogs`, `chartLabels`, `normalCounts`, `threatCounts`. `dashboard.html` now calls `window.runBackgroundTick()` (simulate/normal + `loadDashboardStats()` every 3s) instead of a raw `csrfToken` in Alpine `x-init`; `loadDashboardStats()` wraps the fetch in try/catch and initializes Chart.js cleanly on empty arrays; `runSimulation()` checks `if (!res.ok) throw new Error('HTTP ' + res.status)`, shows the toast banner inside the drawer, and calls `await loadDashboardStats()`.
- **Alpine + JS Hoisting Fix (`2026-12-09`):** Replaced raw Alpine `:class="${activePage == '...'} ? 'text-[#6366F1]' : ''"` on the sidebar `<svg>` icons in `fragments/layout.html` with valid Thymeleaf `th:classappend` (drove the production `Alpine Expression Error: Unexpected token '{'`). In `dashboard.html`, hoisted `window.runBackgroundTick`, `window.runSimulation`, `window.loadDashboardStats`, and `window.showSimNotification` into a `<script>` block at the very top of `<main>` (before `x-init` and any Alpine elements run) to fix `window.runBackgroundTick is not a function`; `x-init` now `$watch`es `backgroundTraffic` and starts/stops the 3s interval without ever resetting the toggle; `loadDashboardStats()` is still invoked at the bottom of `<main>` after `<canvas id="trafficChart">` exists so Chart.js draws on load and updates on every simulation click; `runSimulation()` checks `res.ok`, shows the drawer toast, and refreshes stats.
