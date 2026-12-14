# DevConnect API — Group B (Lab 01)

Spring Boot REST API for the **Developer** and **Project** modules, using request/response
DTOs at the controller boundary, service-layer mapping and Spring Data JPA (PostgreSQL).

- **Name:** Heramb Suryawanshi
- **Group:** B (starter: `github.com/ayushsharmasst/DevConnectGroupB`)
- **Stack:** Java 17+, Spring Boot 4.1, Spring Data JPA / Hibernate, PostgreSQL
- **Base URL:** `http://localhost:8080`

---

## 1. Setup

### Database (PostgreSQL)

```sql
-- run as a PostgreSQL superuser
CREATE ROLE devconnect_b WITH LOGIN PASSWORD '<choose-a-password>';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```

Tables are created/updated automatically by Hibernate (`spring.jpa.hibernate.ddl-auto=update`):
`developers`, `skills`, `developer_skills`, `projects`, `project_skills`, `project_members`.

### Credentials

No password is committed. `application.properties` reads the connection from environment variables:

| Variable      | Required | Default                                      |
|---------------|----------|----------------------------------------------|
| `DB_PASSWORD` | yes      | (empty)                                      |
| `DB_USERNAME` | no       | `devconnect_b`                               |
| `DB_URL`      | no       | `jdbc:postgresql://localhost:5432/devconnectB` |

### Run

```bash
export DB_PASSWORD='<your password>'
./mvnw spring-boot:run          # or: ./mvnw package && java -jar target/DevConnect-0.0.1-SNAPSHOT.jar
curl http://localhost:8080/health
```

`./mvnw test` also needs `DB_PASSWORD` set (the context-load test connects to the database).

---

## 2. Project structure

```
com.devconnect.DevConnect
├── controller   DeveloperController, ProjectController, SkillController, GlobalExceptionHandler, HealthController
├── dto
│   ├── developer  CreateDeveloperRequestDTO, UpdateDeveloperRequestDTO, PatchDeveloperRequestDTO,
│   │              DeveloperResponseDTO, DeveloperSummaryDTO
│   ├── project    CreateProjectRequestDTO, UpdateProjectRequestDTO, PatchProjectRequestDTO, ProjectResponseDTO
│   └── skill      CreateSkillRequestDTO, SkillSummaryDTO
├── exception    ResourceNotFoundException (→404), DuplicateResourceException (→409)
├── mapper       DeveloperMapper, ProjectMapper, SkillMapper   (entity ⇄ DTO, used only by services)
├── model        Developer, Project, ProjectMember, Skill, ProjectStatus, MemberRole
├── repository   DeveloperRepository, ProjectRepository, SkillRepository
└── service      DeveloperService, ProjectService, SkillService (+ Impl)
```

Flow: **Controller** (binds path/query/body, picks status) → **Service** (rules, ID resolution,
mapping via mappers) → **Repository** (entities only). Entities never cross the controller boundary.

**Model change:** `Project` received a `requiredSkills` many-to-many (`project_skills` join table)
so that project skill search works against a real relationship, plus the getters/setters it was missing.
Everything else in the entity model is unchanged.

---

## 3. Endpoints

### Developers — `/api/v1/developers`

| Method | Path                       | Body                         | Success | Errors |
|--------|----------------------------|------------------------------|---------|--------|
| POST   | `/api/v1/developers`       | `CreateDeveloperRequestDTO`  | 201 + `Location` | 400 invalid, 404 unknown skillId, 409 duplicate |
| GET    | `/api/v1/developers`       | –                            | 200 list / 204 empty | – |
| GET    | `/api/v1/developers/{id}`  | –                            | 200     | 404 |
| PUT    | `/api/v1/developers/{id}`  | `UpdateDeveloperRequestDTO`  | 200     | 400, 404, 409 |
| PATCH  | `/api/v1/developers/{id}`  | `PatchDeveloperRequestDTO`   | 200     | 400, 404, 409 |
| GET    | `/api/v1/developers/search?skill={name}` | –              | 200 list / 204 no match | 400 missing `skill` |
| GET    | `/api/v1/developers/{id}/projects` | –                    | 200 list / 204 none | 404 unknown developer |

### Projects — `/api/v1/projects`

| Method | Path                     | Body                       | Success | Errors |
|--------|--------------------------|----------------------------|---------|--------|
| POST   | `/api/v1/projects`       | `CreateProjectRequestDTO`  | 201 + `Location` | 400, 404 unknown owner/skill, 409 duplicate title |
| GET    | `/api/v1/projects`       | –                          | 200 list / 204 empty | – |
| GET    | `/api/v1/projects/{id}`  | –                          | 200     | 404 |
| PUT    | `/api/v1/projects/{id}`  | `UpdateProjectRequestDTO`  | 200     | 400, 404, 409 |
| PATCH  | `/api/v1/projects/{id}`  | `PatchProjectRequestDTO`   | 200     | 400, 404, 409 |
| GET    | `/api/v1/projects/search?skill={name}` | –            | 200 list / 204 no match | 400 missing `skill` |

### Skills (support) — `/api/v1/skills`

| Method | Path              | Body                    | Success | Errors |
|--------|-------------------|-------------------------|---------|--------|
| POST   | `/api/v1/skills`  | `CreateSkillRequestDTO` | 201     | 400, 409 duplicate name |
| GET    | `/api/v1/skills`  | –                       | 200 / 204 | – |

Skills are referenced by ID from developers and projects, so this small endpoint exists to create them.

**Conventions**
- Empty collections return **204 No Content** (the convention already used in the starter), applied to every list/search endpoint.
- Error bodies are `{"error": "<message>"}`; validation errors are `{"<field>": "<message>", ...}`.
- Skill search is a case-insensitive exact match on the skill name (`?skill=java` matches `Java`).

---

## 4. Request / response contracts

Server-controlled fields — `developerId`, `projectId`, `skillId`, `createdAt`, `updatedAt` — are
**never** accepted in request bodies (unknown JSON fields are ignored) and are preserved on update.

### Developer

**CreateDeveloperRequestDTO** (POST)

| Field | Type | Required | Rules |
|-------|------|----------|-------|
| `name` | string | yes | 2–100 chars |
| `email` | string | yes | valid email, unique |
| `phoneNumber` | string | yes | 10–15 digits, optional leading `+`, unique |
| `bio` | string | yes | not blank, ≤ 255 chars |
| `city` | string | no | ≤ 100 chars |
| `yearsOfExperience` | number | yes | 0–60 |
| `gitHubUrl` | string | no | GitHub **username** (1–39 chars, letters/digits/single hyphens — rule kept from the starter), unique |
| `linkedInUrl` | string | no | ≤ 255 chars, unique |
| `skillIds` | number[] | no | IDs of existing skills; unknown ID → 404 |

**UpdateDeveloperRequestDTO** (PUT — full replacement): same fields and rules as create.
Optional fields that are omitted or `null` are **cleared**; omitted/empty `skillIds` removes all skills.

**PatchDeveloperRequestDTO** (PATCH — partial): every field optional, same format rules when present.
- Omitted field → unchanged.
- **Explicit `null` → treated the same as omitted (unchanged).** PATCH cannot clear a value; use PUT for that.
- Blank strings for `name`/`email`/`bio` → 400.
- `skillIds` present → replaces the whole skill set (`[]` removes all skills).

**DeveloperResponseDTO**

```json
{
  "developerId": 2,
  "name": "Ravi Kumar",
  "email": "ravi@example.com",
  "phoneNumber": "+919812345678",
  "bio": "Backend dev",
  "city": "Hyderabad",
  "yearsOfExperience": 5.0,
  "gitHubUrl": "ravi-k",
  "linkedInUrl": "https://linkedin.com/in/ravik",
  "skills": [{ "skillId": 1, "name": "Java", "category": "Backend" }],
  "createdAt": "2026-12-14T14:27:22.165498",
  "updatedAt": "2026-12-14T14:27:52.823795"
}
```

Projects are not embedded (use `/developers/{id}/projects`), so there is no recursive graph.

**Duplicate rules:** `email`, `phoneNumber`, `gitHubUrl`, `linkedInUrl` must be unique across developers.
On update the check excludes the developer being updated. Violations → **409**.

### Project

**CreateProjectRequestDTO** (POST)

| Field | Type | Required | Rules |
|-------|------|----------|-------|
| `title` | string | yes | not blank, ≤ 150 chars |
| `description` | string | yes | not blank, ≤ 255 chars |
| `status` | enum | no | `OPEN` (default), `IN_PROGRESS`, `COMPLETED`, `CANCELLED` |
| `ownerId` | number | yes | ID of an existing developer; unknown → 404 |
| `skillIds` | number[] | no | IDs of existing skills; unknown → 404 |

**UpdateProjectRequestDTO** (PUT — full replacement): `title`, `description`, `status`, `ownerId` all
required (no default for `status` — a full update states the complete state); omitted/empty `skillIds`
removes all required skills.

**PatchProjectRequestDTO** (PATCH — partial): all fields optional. Omitted **or explicit `null`** →
unchanged. `skillIds` present → replaces the set. A new `ownerId` is resolved through `DeveloperRepository`.

**ProjectResponseDTO**

```json
{
  "projectId": 1,
  "title": "DevConnect API",
  "description": "Spring Boot REST backend",
  "status": "IN_PROGRESS",
  "owner": { "developerId": 2, "name": "Ravi Kumar", "email": "ravi@example.com" },
  "requiredSkills": [{ "skillId": 1, "name": "Java", "category": "Backend" }],
  "memberCount": 1,
  "createdAt": "2026-12-14T14:27:59.759118",
  "updatedAt": "2026-12-14T14:28:05.842014"
}
```

**Duplicate rule:** one owner cannot have two projects with the same title (case-insensitive).
Different owners may reuse a title. Violation → **409**.

### Skill

`CreateSkillRequestDTO`: `name` (required, unique case-insensitive), `category` (required).
`SkillSummaryDTO`: `skillId`, `name`, `category`.

---

## 5. Repository queries

| Repository | Method | Kind |
|------------|--------|------|
| Developer | `findById`, `findAll(Sort)`, `save`, `saveAndFlush` | JpaRepository |
| Developer | `existsByEmailOrPhoneNumber`, `existsByGithubInURL`, `existsByLinkedInURL` | derived |
| Developer | `existsByEmailAndDeveloperIdNot`, `existsByPhoneNumberAndDeveloperIdNot`, `existsByGithubInURLAndDeveloperIdNot`, `existsByLinkedInURLAndDeveloperIdNot` | derived |
| Developer | `findDevelopersBySkill` — `SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)` | JPQL |
| Project | `existsByOwnerDeveloperIdAndTitleIgnoreCase`, `...AndProjectIdNot` | derived |
| Project | `findProjectsBySkill` — `SELECT DISTINCT p FROM Project p JOIN p.requiredSkills s WHERE LOWER(s.name) = LOWER(:skillName)` | JPQL |
| Project | `findProjectsByDeveloperId` — `SELECT DISTINCT p FROM Project p LEFT JOIN p.members m WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId` | JPQL |
| Skill | `findAllById` (resolve `skillIds`), `existsByNameIgnoreCase` | JpaRepository / derived |

`DISTINCT` stops a record from appearing more than once when the join matches several rows. For
example, a developer who owns a project and is also listed as a member of it still gets that project once.

**Projects by developer** returns projects the developer **owns** (`Project.owner`) **or** is a
**member** of (`Project.members → ProjectMember.developer`).

---

## 6. Verification performed

Checks were run with curl against a local PostgreSQL 16 database. The same checks are in the Postman
collection, which also contains the response assertions.

**Developers**
- [x] Create with all fields + skills → 201, `Location` header, server-generated ID/timestamps
- [x] Create with required fields only → 201, optional fields `null`, `skills: []`
- [x] Duplicate email → 409; unknown skillId → 404; invalid body → 400 with field messages
- [x] List → 200; get by ID → 200; unknown ID → 404; non-numeric ID → 400
- [x] PUT → 200, all fields replaced, ID and `createdAt` preserved; PUT with another developer's email → 409; PUT unknown → 404; PUT missing required fields → 400
- [x] PATCH `{city, yearsOfExperience}` → only those changed, name/email/bio/skills untouched
- [x] PATCH with explicit `null`s → nothing changed; PATCH another developer's phone → 409; blank name → 400; unknown ID → 404
- [x] Search `?skill=java` / `?skill=REACT` (case-insensitive) → 200; `?skill=Cobol` → 204

**Projects**
- [x] Create → 201 (status defaults to `OPEN`); with explicit status → 201
- [x] Same title + same owner (different case) → 409; same title + different owner → 201
- [x] Unknown owner → 404; unknown skill → 404; invalid status enum → 400; missing fields → 400
- [x] List / get → 200; unknown ID → 404
- [x] PUT → 200; PUT into a title the owner already uses → 409; PUT unknown → 404; missing status/owner → 400
- [x] PATCH `{status}` → only status changed; PATCH nulls → unchanged; PATCH owner change that collides → 409; unknown owner → 404
- [x] Search by skill (match → 200, no match → 204)
- [x] `/developers/{id}/projects`: owned projects returned; after adding `project_members` rows via SQL, joined projects are returned too, **without duplicates** when the developer is both owner and member; developer with no projects → 204; unknown developer → 404

**Persistence & JSON**
- [x] Restarted the application: all developers, projects and skill links were still returned, and the `developers`, `developer_skills`, `projects`, `project_skills` tables were checked directly in `psql`
- [x] Responses contain only DTO fields: no `ownedProjects`/`enrolledProjects`/`members` collections, no recursive entity graph
- [x] `./mvnw test` (context load) passes

### Postman

Import `postman/DevConnect-GroupB.postman_collection.json` and run the whole collection in order with
the **Collection Runner**. The first request generates a `runId`, so the collection can be re-run against the
same database without hitting duplicate errors. `baseUrl` defaults to `http://localhost:8080`.

---

## 7. Known limitations / not done

- **Project members** have no API (adding/removing members was not part of this lab). The member side of
  "projects by developer" was verified by inserting `project_members` rows directly in SQL.
- **PATCH cannot clear an optional field** (explicit `null` = unchanged). Use PUT to clear values.
- No DELETE endpoints, pagination or authentication (out of scope for this lab).
- Bean Validation and a small `@RestControllerAdvice` are included for clear 400/404/409 responses,
  although the lab did not require them.
