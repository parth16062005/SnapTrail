# SnapTrail — 3-Week (21-Day) Build & Learning Plan

> **SnapTrail** is an end-to-end travel community and content platform bridging **Pre-Trip Planning** (searchable real itineraries, budgets, difficulties faced, and Q&A) and **Post-Trip Social Media Studio** (private photo upload → AI suggestions for collages, carousels, and Reel/video ideas).

**Target Pace:** ~1.5–2 hours/day | **Goal:** Build + Understand every technology + Daily GitHub commits  
**Tech Stack:** `Spring Boot` (REST API, JPA, Security/JWT) · `MySQL` · `React.js` (Vite, Tailwind CSS, Framer Motion) · `Node.js/Express` (Week 3 AI/Media helper service — optional) · `Cloudinary` · `Vision AI API` · `HTML5 Canvas`

---

## System Architecture

```mermaid
flowchart LR
    U["User (Browser)"] --> FE["React.js Frontend (Vite + Tailwind + Framer Motion)"]
    FE -->|"REST API + JWT"| BE["Spring Boot Backend (Java + JPA + Security)"]
    BE --> DB[("MySQL Database")]
    FE -->|"Direct / Signed Upload"| CLD["Cloudinary (Image Storage)"]
    BE -->|"Photo Analysis Request"| AI["AI Service (Node.js/Express or WebClient)"]
    AI --> VIS["Vision LLM API (Suggestions JSON)"]
    FE --> CVS["HTML5 Canvas Engine (Collage & Carousel Export)"]
```

## Git & GitHub Daily Workflow

1. **Repo Structure (Monorepo):**
   - `frontend/` — React.js + Vite + Tailwind CSS + Framer Motion
   - `backend/` — Spring Boot + Maven + MySQL scripts
   - `ai-service/` — *(Week 3, optional)* Node.js/Express service for Vision AI & prompt orchestration
   - `docs/` — ER diagram, Postman collection, architecture notes, screenshots
2. **Branching:** Keep `main` clean and working. Use weekly/feature branches (`week-1/backend`, `week-2/frontend`, `week-3/studio`) and merge via Pull Request at the end of each week.
3. **Commit Convention:** Use clear prefixes every day:
   - `feat:` new feature · `fix:` bug fix · `docs:` README/diagrams · `refactor:` code cleanup · `test:` Postman/unit tests
4. **Security Rule:** Never commit `.env`, `application-local.properties`, DB passwords, Cloudinary secrets, or AI API keys. Add them to `.gitignore` on Day 1.

---

## Week 1 (Days 1–7): Foundation, MySQL & Core Pre-Trip Backend

**Week 1 Milestone:** Working Spring Boot + MySQL backend with Auth, Trip CRUD, Multi-Filter Search, Q&A, Seed Data, and tested Postman collection.

| Day | Build Goal | Tech Concept to Learn | Daily GitHub Commit |
| :--- | :--- | :--- | :--- |
| **Day 1** | Initialize `SnapTrail` repo, folder structure (`frontend/`, `backend/`, `docs/`), `.gitignore`, initial `README.md`, and ER Diagram. | Monorepo layout, Git branching, `.gitignore`, relational database modeling (1-to-Many, normalization). | `docs: init SnapTrail repo, architecture and ER diagram` |
| **Day 2** | Generate Spring Boot project (Web, JPA, MySQL Driver, Validation, Lombok), connect local MySQL, create JPA entities (`User`, `Trip`, `BudgetBreakdown`, `ItineraryDay`, `Challenge`, `Question`, `Answer`, `MediaProject`). | How Spring Boot auto-configuration works, `ORM` & `Hibernate/JPA` mappings (`@OneToMany`, `@ManyToOne`, `@JoinColumn`). | `feat(backend): setup Spring Boot with MySQL and JPA entities` |
| **Day 3** | Build Auth endpoints (`POST /api/auth/register`, `POST /api/auth/login`) with `Spring Security`, `BCrypt` hashing, and `JWT` generation/validation filter. | Stateless auth vs sessions, how `JWT` (Header, Payload, Signature) works, Spring Security `FilterChain`. | `feat(auth): add JWT authentication with Spring Security` |
| **Day 4** | Build Trip CRUD APIs (`POST /api/trips`, `GET /api/trips/{id}`, `PUT /api/trips/{id}`, `DELETE /api/trips/{id}`) + Bookmark toggle, using Request/Response DTOs and `@RestControllerAdvice`. | Why DTOs beat exposing entities directly, Jakarta Validation (`@NotNull`, `@Min`), centralized error handling. | `feat(trips): add Trip CRUD APIs with DTOs and validation` |
| **Day 5** | Build dynamic Search & Filter API (`GET /api/trips?destination=&minBudget=&maxBudget=&days=&season=&groupType=`) with pagination, sorting, and DB indexes on `destination` and `total_budget`. | `Spring Data JPA Specifications` / dynamic queries, pagination (`Pageable`), how MySQL indexing speeds up search. | `feat(search): implement multi-filter trip search and pagination` |
| **Day 6** | Build Community Q&A APIs (`POST /api/trips/{id}/questions`, `POST /api/questions/{id}/answers`) + Destination Request endpoint (when no trips exist) + SQL seed script with 10–15 realistic Indian destination trips (Goa, Manali, Jaipur, Rishikesh, etc.). | REST resource nesting, solving the "cold-start" problem with seed data, `data.sql` / Flyway basics. | `feat(qna): add Q&A APIs, destination requests, and seed data` |
| **Day 7** | Test every endpoint in Postman, export collection into `docs/`, add OpenAPI/Swagger UI (`springdoc-openapi`), review code, and merge `week-1/backend` PR into `main`. | API contract testing, Swagger docs, clean PR review workflow. | `test(api): add Postman collection and Swagger docs` |

---

## Week 2 (Days 8–14): Pre-Trip Frontend UI & Full-Stack Integration

**Week 2 Milestone:** Complete, responsive, animated Pre-Trip web app connected live to Spring Boot + MySQL.

| Day | Build Goal | Tech Concept to Learn | Daily GitHub Commit |
| :--- | :--- | :--- | :--- |
| **Day 8** | Scaffold React app with Vite, Tailwind CSS, Framer Motion, React Router, and Axios instance (with base URL & JWT interceptor). Build Navbar, Footer, and design tokens. | Vite vs CRA, Tailwind utility patterns, Axios request/response interceptors, CORS configuration in Spring Boot. | `feat(frontend): init React + Tailwind + Framer Motion setup` |
| **Day 9** | Build Login & Signup pages, `AuthContext` (store user & token safely), and `<ProtectedRoute>` wrapper for creating trips / bookmarking / studio. | React `Context API`, `useEffect` hydration, client-side route guards, handling `401 Unauthorized` gracefully. | `feat(auth-ui): add Login, Signup, AuthContext and route guards` |
| **Day 10** | Build Home / Search Landing Page with prominent search bar (*"कहाँ जाना चाहते हो?"*), quick destination chips, and clean Filter Bar (budget, days, season, group type). | Controlled forms, debouncing search queries, syncing filter state with URL query params (`useSearchParams`). | `feat(home): build hero search bar and destination filter UI` |
| **Day 11** | Build Search Results Grid — Trip Cards showing destination, days, total budget, and 1-line *"Biggest Challenge"*, smooth Framer Motion transitions, pagination, and *"No Data Found → Request this Destination"* empty state. | Reusable component design, loading skeletons, Framer Motion `layout` & `staggerChildren`, designing helpful empty states. | `feat(search-ui): add trip cards, animations, and empty state` |
| **Day 12** | Build Trip Detail Page — Day-wise itinerary timeline, visual budget breakdown bars (Stay, Travel, Food, Activities), highlighted *"Difficulties & How to Avoid"* section, Bookmark button, and live Community Q&A section. | Data visualization basics (clean Tailwind bars or lightweight chart), optimistic UI updates for Q&A/bookmarks. | `feat(trip-detail): add itinerary, budget chart, challenges and Q&A` |
| **Day 13** | Build 4-Step **"Share Your Trip"** Wizard: (1) Basic Info → (2) Budget Breakdown → (3) Day-wise Plan & Challenge Tags → (4) Cover Photo / Privacy Note. Wire to `POST /api/trips`. | Multi-step form state management, step-level validation, UX techniques to reduce user drop-off. | `feat(wizard): add 4-step Share Your Trip contribution form` |
| **Day 14** | Full Pre-Trip end-to-end QA (mobile & desktop responsiveness, error messages, auth expiry), minor UI polish, and merge `week-2/frontend` PR into `main`. | Responsive breakpoints, debugging Network tab & Spring Boot logs together. | `fix(ui): polish Pre-Trip responsiveness and error handling` |

---

## Week 3 (Days 15–21): Post-Trip Social Media Studio, AI & Final Launch

**Week 3 Milestone:** Working Post-Trip Studio (Private upload → AI suggestions → Downloadable Collage & Carousel + Reel storyboard), growth loop connecting back to Pre-Trip, and portfolio-ready repo.

| Day | Build Goal | Tech Concept to Learn | Daily GitHub Commit |
| :--- | :--- | :--- | :--- |
| **Day 15** | Integrate **Cloudinary** image upload (public trip covers vs **private** Studio photos) and store photo metadata + `visibility` flag (`PUBLIC` / `PRIVATE`) in `MediaProject` table. | Multipart uploads vs signed direct uploads, separating public vs private user media, storing URLs (not blobs) in MySQL. | `feat(media): integrate Cloudinary upload and MediaProject entity` |
| **Day 16** | Build the **AI Content Suggestion Service** (either a lightweight `Node.js/Express` service in `ai-service/` OR Spring Boot `WebClient`) that sends photo metadata/images to a Vision LLM API and returns **structured JSON**: best cover photo, carousel order, collage pairings, Reel/video idea (timing + transitions + music mood), caption & hashtags. | Prompt engineering for strict JSON output, microservice vs monolith call patterns, rate-limiting & fallbacks. | `feat(ai): add Vision AI suggestion endpoint for social posts` |
| **Day 17** | Build **Post-Trip Studio** Entry & Upload UI: drag-and-drop multi-photo uploader (5–15 photos), clear *"Private — only you can see these"* badge, progress indicator, and AI Insights display panel. | HTML5 Drag-and-Drop API, async multi-file upload UX, displaying structured AI results cleanly. | `feat(studio): build private photo uploader and AI insights UI` |
| **Day 18** | Build **Interactive Collage Builder** using `HTML5 Canvas`: 3–4 clean templates (`1:1`, `4:5` grids), auto-fill using AI-paired photos, swap/reorder photos, spacing & background color picker, and **Download High-Res PNG**. | How `HTML5 Canvas` renders images (`drawImage`, aspect-ratio cover-crop math), exporting canvas via `toDataURL` / `toBlob` with CORS headers (`crossOrigin`). | `feat(collage): add HTML5 Canvas collage templates and PNG export` |
| **Day 19** | Build **Carousel Preview & Reel Idea Studio**: interactive `4:5` swipeable carousel mock matching Instagram framing, copyable Caption + Hashtags button, and `9:16` Reel Storyboard cards (clip order, duration in seconds, transition & audio vibe). | Building swipe/slide previews with Framer Motion, clipboard API, designing clean creator-friendly UI. | `feat(carousel): add carousel preview, captions and Reel storyboard` |
| **Day 20** | Add the **Growth Loop** (prompt right inside Studio: *"Share your budget & difficulties in 2 mins to help others"* → pre-fills Trip Wizard destination), global error boundaries, loading skeletons, and full secrets/security audit. | Product growth loops, React Error Boundaries, checking Git history for accidental leaked keys. | `feat(polish): link Studio to Trip Wizard and harden edge cases` |
| **Day 21** | Write portfolio-grade `README.md` (problem, architecture diagram, tech stack, setup guide, screenshots/demo GIF, API summary), tag release `v1.0.0`, merge `week-3/studio` PR into `main`, and draft resume/LinkedIn highlights. | Technical documentation, semantic versioning (`v1.0.0`), presenting projects effectively for interviews. | `docs: finalize README, screenshots and tag SnapTrail v1.0.0` |

---

## Optional Phase 2 Ideas (After Week 3)
- Automated **Reel/Video MP4 export** using `FFmpeg` or `Remotion`
- Interactive **Map view** (Leaflet / Google Maps) for day-wise itineraries
- **Group Trip Planning** & Expense Split calculator
- **Deployment** (Dockerize Spring Boot + React + MySQL)
