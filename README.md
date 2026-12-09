<div align="center">

# 🛡️ SentinelLog Pro

### Real-Time API Security & Threat Intelligence Command Center

[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot 3.4+](https://img.shields.io/badge/Spring_Boot-3.4+-6DB33F?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/)
[![HTMX](https://img.shields.io/badge/HTMX-3.3+-336699?style=for-the-badge&logo=htmx&logoColor=white)](https://htmx.org/)
[![Alpine.js](https://img.shields.io/badge/Alpine.js-3.x-8BC0D0?style=for-the-badge&logo=alpine.js&logoColor=black)](https://alpinejs.dev/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-3.x-38BDF8?style=for-the-badge&logo=tailwindcss&logoColor=white)](https://tailwindcss.com/)
[![Chart.js](https://img.shields.io/badge/Chart.js-4.x-FF6384?style=for-the-badge&logo=chart.js&logoColor=white)](https://www.chart.js/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)

</div>

---

## 🌟 Overview

**SentinelLog Pro** is an enterprise-grade, real-time API Security & Threat Intelligence SaaS platform built with **Java 21** and **Spring Boot**. Designed with an obsidian-dark command center UI, it provides live API traffic ingestion, dynamic threat detection rules, instant IP firewall enforcement, real-time SSE telemetry streaming, and an interactive attack simulator.

---

## 🏛️ Architecture & Data Flow

```mermaid
graph TD
    Client["Client / External API Traffic"] -->|"HTTP / POST /api/logs"| Firewall["IP Firewall Filter (403 Blocklist)"]
    Firewall -->|"X-API-KEY Auth Validation"| Ingestion["Log Ingestion REST Controller"]
    Ingestion -->|"Persists & Evaluates"| DB[("H2 / PostgreSQL")]
    Ingestion -->|"Evaluates Thresholds"| Detector["Threat Detection Engine"]
    Detector -->|"Raises Alerts"| DB
    Detector -->|"Broadcasts Telemetry"| SSE["SSE Notification Service"]
    SSE -->|"Live EventSource"| UI["Obsidian Command Center UI / Dashboard"]
    Simulator["Attack Simulator Drawer"] -->|"Simulates Traffic & Attacks"| Ingestion
```

---

## ✨ Core Features

- **🛡️ Edge IP Firewall Filter:** High-priority Spring Security filter that inspects client IPs and instantly rejects blocked IPs with `403 Forbidden` (`{"error": "IP blocked by SentinelLog Firewall"}`).
- **🔑 Secure Log Ingestion (`POST /api/logs`):** Authenticated via `X-API-KEY` header validation, ingesting real-time API logs, response times, and payloads.
- **⚡ Dynamic Threat Detection Engine:** Evaluates incoming requests against customizable database detection rules (`BRUTE_FORCE`, `HIGH_LATENCY`, `RATE_SPIKE`) and SQL injection regex signatures, automatically triggering `SecurityAlert` records.
- **📡 Real-Time SSE Telemetry Stream:** Server-Sent Events (`/api/stream`) broadcasting live logs, security alerts, and KPI metrics directly to the browser without page reloads.
- **📊 Obsidian Command Center (`/dashboard`):** Bento-grid KPI cards, Chart.js dual-series Traffic & Threat Timeline, and an interactive **Attack Simulator Drawer** (Normal Traffic, Brute-Force Login Attack, SQLi / Bad Payload, Slow Latency Spike).
- **⚙️ Management Portals:**
  - `/firewall`: Searchable IP threat table with one-click Block/Unblock actions.
  - `/rules`: Live threshold sliders and API Key generator/revocation manager.

---

## 🚀 Local Setup & Quickstart

### Prerequisites
- **Java 21+** (JDK)
- **Maven 3.9+** (or use included `./mvnw`)

### Running Locally (H2 Dev Profile)
```bash
# Clone repository
git clone https://github.com/yourusername/sentinallog-pro.git
cd sentinallog-pro

# Run using Maven wrapper (uses file-backed H2 database at ./data/sentinellog)
./mvnw spring-boot:run
```
Open **`http://localhost:8080`** in your browser.

### Running with Docker Compose (PostgreSQL Prod Profile)
```bash
docker-compose up --build
```
Access the application at **`http://localhost:8080`**.

---

## 🔑 Demo Credentials & Test Keys

For instant recruiter and tester access, use the 1-Click login buttons on `/login` or log in with:

| Role | Username | Password | Access Level |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` | Full Access (Firewall, Rules, API Keys, Dashboard) |
| **Analyst** | `analyst` | `analyst123` | Monitoring & Telemetry Access |

### Sample Ingestion API Key (`X-API-KEY`):
- `sl_live_demo_key_987654321` *(seeded on startup)*

**Example curl test:**
```bash
curl -X POST http://localhost:8080/api/logs \
  -H "X-API-KEY: sl_live_demo_key_987654321" \
  -H "Content-Type: application/json" \
  -d '{"endpoint": "/api/v1/payments", "method": "POST", "ipAddress": "203.0.113.42", "statusCode": 200, "responseTimeMs": 120, "payloadSummary": "transfer ok"}'
```

---

## 🧪 Automated Testing

Run the full JUnit 5 unit and integration test suite:
```bash
./mvnw test
```

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for details.
