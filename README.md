# Knowledge Base with Version Control

An internal wiki/documentation system built with Spring Boot. Supports immutable article versioning, rollback, and role-based access control.

Think Confluence, but you actually own the version history.

---

## What it does

- **Articles** are logical containers. All content lives in `ArticleVersion` rows — the article itself holds no content.
- **Every edit creates a new version.** Existing versions are never mutated or deleted.
- **Rollback** copies a previous version's content into a new version. No data is overwritten.
- **RBAC** with three roles: VIEWER (default), EDITOR, ADMIN. Role upgrades go through an approval workflow — users request, admins approve.
- **Background schedulers** handle draft cleanup and version archival so the DB doesn't grow unbounded.

---

## Data model

```
User
 └─ role: VIEWER | EDITOR | ADMIN

Article
 └─ (no content — just metadata)

ArticleVersion
 └─ articleId
 └─ versionNumber  (auto-incremented on each edit)
 └─ content        (immutable once written)
 └─ createdAt

RoleUpgradeRequest
 └─ userId
 └─ status: PENDING | APPROVED | REJECTED
```

The `Article` / `ArticleVersion` split is intentional. It keeps the versioning logic simple and makes rollback a pure insert — no UPDATE statements touch version history.

---

## Versioning

**Edit flow:**
1. Fetch current latest version for the article
2. Increment version number
3. Insert new `ArticleVersion` row

**Rollback flow:**
1. Fetch target version by number
2. Copy its content
3. Insert as a new version (latest)

History is always append-only. If something goes wrong mid-rollback, the previous state is untouched.

---

## Auth & permissions

JWT-based, stateless. Role is embedded in the token claim — no DB lookup on each request. Authorization is enforced at the method level via `@PreAuthorize`.

| Role | Can do |
|------|--------|
| VIEWER | Read articles and version history |
| EDITOR | Create articles, edit, rollback |
| ADMIN | Everything + approve role requests + manual role assignment |

A few hard rules baked in:
- New signups are always VIEWER. Role is never taken from client input.
- ADMIN role cannot be assigned through the API (only seeded or set directly in DB).
- EDITOR access requires an explicit admin approval.

---

## Role upgrade workflow

```
User → POST /api/role-requests/editor
Admin → GET  /api/admin/role-requests
Admin → POST /api/admin/role-requests/{id}/approve  (or /reject)
```

Keeps an audit trail of who requested what and when it was actioned.

---

## API

```
# Auth
POST /api/auth/signup
POST /api/auth/login

# Articles
GET    /api/articles
POST   /api/articles
GET    /api/articles/{id}
PUT    /api/articles/{id}
GET    /api/articles/{id}/versions
POST   /api/articles/{id}/rollback/{version}

# Role requests
POST /api/role-requests/editor
GET  /api/admin/role-requests
POST /api/admin/role-requests/{id}/approve
POST /api/admin/role-requests/{id}/reject

# Admin
PUT /api/admin/users/{id}/role
```

Swagger UI available at `/swagger-ui.html` with JWT auth support.

---

## Running locally

**Prerequisites:** Java 17+, MySQL

```bash
git clone <repo-url>
# Set DB credentials in src/main/resources/application.properties
mvn spring-boot:run
```

---

## Tech stack

- Java 17, Spring Boot, Spring Security, Spring Data JPA, Spring Scheduler
- MySQL
- springdoc-openapi (Swagger)

---

## Architecture

Monolithic, modular package structure:

```
user/        → auth, roles, approval workflow
article/     → article + version management  
security/    → JWT filter, RBAC config
scheduler/   → draft cleanup, version archival
config/      → app-level configuration
```

Monolith was a deliberate choice — this is an internal tool, not a distributed system. Simpler to deploy, debug, and hand off.

---

## Known gaps / next steps

- Frontend (WIP)
- Diff view between versions
- Redis cache for hot articles
- Comments / inline annotations
