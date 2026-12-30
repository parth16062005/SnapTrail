# SnapTrail

> **Plan smarter from real trails. Post better from your snaps.**

**SnapTrail** is an end-to-end travel community and content platform that bridges both the **pre-trip** and **post-trip** experience. Before traveling, users can search any destination to explore real, structured experiences shared by past travelers—including itineraries, detailed budget breakdowns, actual challenges faced, and community Q&A. After the trip, users can privately upload their photos to receive smart social media suggestions, ready-to-use collage and carousel layouts, and Reel/video ideas for platforms like Instagram.

Technically, **SnapTrail** is built using **Spring Boot** (RESTful APIs) and **MySQL** for a reliable, structured backend and database, paired with **React.js** (Tailwind CSS and Framer Motion) and flexible **MERN (`Node.js`/`Express.js`)** services where needed, with room to seamlessly integrate AI and media-processing APIs as the project evolves.

---

## Key Features

### Pre-Trip: Searchable Travel Knowledge Base
- **Destination Search & Multi-Filter Discovery:** Filter real trips by destination, budget range, number of days, season, and travel group type (`SOLO`, `FRIENDS`, `FAMILY`, `COUPLE`).
- **Structured Budget Breakdown:** Clear cost splits across stay, travel, food, activities, and miscellaneous expenses.
- **Difficulties & Mistakes to Avoid:** Practical, honest challenges faced by travelers along with tips to avoid them.
- **Community Q&A:** Ask and answer questions directly on any shared trip.
- **Destination Request Fallback:** When no trip exists for a searched place, users can request it so the platform tracks real demand.

### Post-Trip: Private Social Media Studio
- **Privacy-First Photo Uploads:** Keep personal trip photos `PRIVATE` by default while still generating content ideas.
- **AI Content Suggestions:** Get recommendations for the best cover photo, carousel sequence, collage pairings, Reel/video storyboard ideas, captions, and hashtags.
- **Client-Side Collage & Carousel Export:** Build and export Instagram-ready `1:1` and `4:5` layouts right in the browser using HTML5 Canvas.
- **Community Growth Loop:** Optionally share your own trip budget and challenges in 2 minutes right from the studio.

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

---

## Repository Structure

```text
SnapTrail/
├── backend/        # Spring Boot REST API (Java, JPA, Spring Security, MySQL)
├── frontend/       # React.js + Vite + Tailwind CSS + Framer Motion
├── docs/           # ER diagram, 3-week plan, Postman collection, architecture notes
└── .gitignore      # Protects build artifacts, node_modules, and secrets
```

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend (Core)** | Java, Spring Boot, Spring Web, Spring Data JPA, Spring Security (JWT) |
| **Database** | MySQL |
| **Frontend** | React.js, Vite, Tailwind CSS, Framer Motion, Axios |
| **Media & AI (Week 3)** | Cloudinary, Vision LLM API, optional Node.js/Express AI service, HTML5 Canvas |
| **Tools** | Git, GitHub, Postman, Maven, Swagger/OpenAPI |

---

## Documentation & Roadmap

- [3-Week (21-Day) Build & Learning Plan](docs/3_week_plan.md)
- [Database ER Diagram & Schema Blueprint](docs/er_diagram.md)

| Week | Focus | Milestone |
| :--- | :--- | :--- |
| **Week 1** | Backend & Database | Spring Boot + MySQL, Auth (JWT), Trip CRUD, Search & Filters, Q&A, Seed Data |
| **Week 2** | Frontend UI | React + Tailwind + Framer Motion Pre-Trip UI & full-stack integration |
| **Week 3** | Post-Trip Studio | Cloudinary private uploads, AI suggestions, Canvas collage/carousel export & launch |

---

## Git Workflow

- `main` always stays clean and working.
- Active development happens on weekly/feature branches (`week-1/backend`, `week-2/frontend`, `week-3/studio`).
- Commits follow Conventional Commits (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`).
- Local setup instructions will be updated as each service is initialized (`Day 2` & `Day 8`).
