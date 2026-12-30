# SnapTrail — Database ER Diagram & Schema Blueprint

This document defines the relational **MySQL** database schema that will back **SnapTrail** starting **Day 2** (Spring Boot JPA Entities).

---

## Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ TRIPS : "shares"
    USERS ||--o{ SAVED_TRIPS : "bookmarks"
    TRIPS ||--o{ SAVED_TRIPS : "is bookmarked in"
    TRIPS ||--|| BUDGET_BREAKDOWNS : "has"
    TRIPS ||--o{ ITINERARY_DAYS : "includes"
    TRIPS ||--o{ CHALLENGES : "documents"
    TRIPS ||--o{ QUESTIONS : "receives"
    USERS ||--o{ QUESTIONS : "asks"
    QUESTIONS ||--o{ ANSWERS : "has"
    USERS ||--o{ ANSWERS : "writes"
    USERS ||--o{ DESTINATION_REQUESTS : "submits"
    USERS ||--o{ MEDIA_PROJECTS : "owns"
    TRIPS |o--o{ MEDIA_PROJECTS : "optionally links to"
    MEDIA_PROJECTS ||--o{ MEDIA_ASSETS : "contains"

    USERS {
        bigint id PK
        varchar name
        varchar email UK
        varchar password_hash
        varchar role "USER | ADMIN"
        datetime created_at
    }

    TRIPS {
        bigint id PK
        bigint user_id FK
        varchar title
        varchar destination
        varchar region_or_country
        int days
        varchar travel_season "SUMMER | MONSOON | WINTER | SPRING | AUTUMN"
        varchar group_type "SOLO | FRIENDS | FAMILY | COUPLE"
        decimal total_budget
        varchar currency "INR"
        text summary
        varchar cover_image_url
        varchar status "PUBLISHED | DRAFT"
        datetime created_at
        datetime updated_at
    }

    BUDGET_BREAKDOWNS {
        bigint id PK
        bigint trip_id FK, UK
        decimal stay_cost
        decimal travel_cost
        decimal food_cost
        decimal activities_cost
        decimal misc_cost
    }

    ITINERARY_DAYS {
        bigint id PK
        bigint trip_id FK
        int day_number
        varchar title
        text activities
        varchar location_notes
    }

    CHALLENGES {
        bigint id PK
        bigint trip_id FK
        varchar category "TRANSPORT | FOOD | STAY | WEATHER | SCAM | BUDGET | OTHER"
        text description
        text how_to_avoid
        varchar severity "LOW | MEDIUM | HIGH"
    }

    SAVED_TRIPS {
        bigint user_id PK, FK
        bigint trip_id PK, FK
        datetime saved_at
    }

    QUESTIONS {
        bigint id PK
        bigint trip_id FK
        bigint user_id FK
        text content
        datetime created_at
    }

    ANSWERS {
        bigint id PK
        bigint question_id FK
        bigint user_id FK
        text content
        datetime created_at
    }

    DESTINATION_REQUESTS {
        bigint id PK
        bigint user_id FK
        varchar destination
        text note
        datetime created_at
    }

    MEDIA_PROJECTS {
        bigint id PK
        bigint user_id FK
        bigint trip_id FK "nullable"
        varchar title
        varchar destination_tag
        varchar visibility "PRIVATE | PUBLIC"
        json ai_suggestions_json
        datetime created_at
    }

    MEDIA_ASSETS {
        bigint id PK
        bigint project_id FK
        varchar image_url
        varchar public_id
        varchar asset_type "PHOTO | VIDEO"
        int sort_order
        datetime uploaded_at
    }
```

---

## Key Relationship Decisions (Day 1 Learning Notes)

1. **`TRIPS` ↔ `BUDGET_BREAKDOWNS` (1-to-1):** Keeping the budget split in its own table (`trip_id` is both Foreign Key and Unique) keeps `TRIPS` lightweight for fast search results while storing detailed breakdowns cleanly.
2. **`TRIPS` ↔ `ITINERARY_DAYS` & `CHALLENGES` (1-to-Many):** A trip can have 2 to 15+ days and any number of real difficulties. Storing each challenge as a row allows filtering and tagging by `category` (`TRANSPORT`, `SCAM`, `WEATHER`, etc.) and `severity`.
3. **`USERS` ↔ `TRIPS` via `SAVED_TRIPS` (Many-to-Many):** A user can bookmark many trips, and one trip can be bookmarked by many users. The composite primary key `(user_id, trip_id)` prevents duplicate bookmarks automatically.
4. **Privacy by Design (`MEDIA_PROJECTS.visibility`):** Personal trip photos uploaded to the Post-Trip Studio live separately from public `TRIPS` and default to `PRIVATE`. The nullable `trip_id` foreign key supports the growth loop (linking a private studio project back to a public trip guide if the user chooses to share their budget & difficulties).
5. **Cold-Start Demand Tracking (`DESTINATION_REQUESTS`):** Captures searches that currently return zero results so we know which destinations to add next.

---

## Planned MySQL Indexes (Added in Week 1, Day 5)

To keep search & filter queries fast as trip records grow:
- `idx_trips_destination` on `TRIPS(destination)`
- `idx_trips_budget` on `TRIPS(total_budget)`
- `idx_trips_filters` on `TRIPS(travel_season, group_type, days)`
- `idx_challenges_trip` on `CHALLENGES(trip_id, category)`
- `idx_questions_trip` on `QUESTIONS(trip_id, created_at)`
