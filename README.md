# HireFlow — Job Portal REST API

A production-style backend built with Spring Boot 3.3, demonstrating JWT authentication,
role-based access control, file upload, email notifications, caching, Flyway migrations,
Docker, and OpenAPI documentation.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.3 |
| Security | Spring Security 6 + JWT (jjwt 0.12) |
| Database | H2 (dev) / PostgreSQL (prod) |
| ORM | Spring Data JPA + Hibernate |
| Migrations | Flyway |
| Mapping | MapStruct |
| Cache | Caffeine |
| Email | Spring Mail |
| Docs | Springdoc OpenAPI / Swagger UI |
| Build | Maven |
| Container | Docker + Docker Compose |
| Utilities | Lombok |

---

## Project Structure

```
src/main/java/com/example/hireflow/
├── config/          SecurityConfig, CacheConfig, OpenApiConfig, AuditorAwareImpl
├── controller/      AuthController, CompanyController, JobPostController,
│                    ApplicationController, ResumeController, AdminController
├── dto/
│   ├── request/     RegisterRequest, LoginRequest, CompanyRequest,
│   │                JobPostRequest, ApplicationRequest, UpdateStatusRequest
│   └── response/    AuthResponse, CompanyResponse, JobPostResponse,
│                    ApplicationResponse, AdminStatsResponse
├── exception/       ResourceNotFoundException, UnauthorizedException,
│                    GlobalExceptionHandler
├── mapper/          CompanyMapper, JobPostMapper, ApplicationMapper  (MapStruct)
├── model/           User, Company, JobPost, Application, Resume
│   └── enums/       Role (ADMIN, RECRUITER, CANDIDATE), ApplicationStatus
├── repository/      UserRepository, CompanyRepository, JobPostRepository,
│                    ApplicationRepository, ResumeRepository, JobPostSpecification
├── security/        JwtUtil, JwtAuthFilter
└── service/         AuthService, CompanyService, JobPostService,
                     ApplicationService, ResumeService, EmailService, AdminService
```

---

## Running Locally (Dev — H2, zero setup)

```bash
git clone <repo-url>
cd hireflow
mvn spring-boot:run
```

- App starts at **http://localhost:8080**
- Swagger UI: **http://localhost:8080/swagger-ui.html**
- H2 Console: **http://localhost:8080/h2-console**
  - JDBC URL: `jdbc:h2:mem:hireflowdb`
  - Username: `sa` | Password: *(blank)*

Flyway seeds 5 users, 3 companies, 5 job posts, and 4 applications automatically.

**Seeded credentials** (password for all: `password123`):

| Email | Role |
|---|---|
| admin@hireflow.com | ADMIN |
| alice@techcorp.com | RECRUITER |
| bob@startup.io | RECRUITER |
| riya@gmail.com | CANDIDATE |
| dev@gmail.com | CANDIDATE |

---

## Running with Docker (Prod — PostgreSQL)

```bash
docker compose up --build
```

- App: **http://localhost:8080**
- PostgreSQL: `localhost:5432` / db: `hireflowdb` / user: `postgres` / pass: `postgres`

---

## API Endpoints

### Auth (public)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Create account (ADMIN / RECRUITER / CANDIDATE) |
| POST | `/auth/login` | Returns JWT token |

### Companies (requires JWT)
| Method | Endpoint | Role | Description |
|---|---|---|---|
| POST | `/companies` | RECRUITER | Create company |
| GET | `/companies` | Any | List all companies |
| GET | `/companies/{id}` | Any | Get one company |
| GET | `/companies/mine` | RECRUITER | My companies |
| PUT | `/companies/{id}` | RECRUITER (owner) | Update company |
| DELETE | `/companies/{id}` | RECRUITER / ADMIN | Delete company |

### Job Posts (requires JWT)
| Method | Endpoint | Role | Description |
|---|---|---|---|
| POST | `/jobs` | RECRUITER | Create job post |
| GET | `/jobs` | Any | Search (title, location, salary, page, sort) |
| GET | `/jobs/{id}` | Any | Get one job |
| PUT | `/jobs/{id}` | RECRUITER (owner) | Update job |
| PATCH | `/jobs/{id}/toggle` | RECRUITER (owner) | Toggle active/inactive |
| DELETE | `/jobs/{id}` | RECRUITER / ADMIN | Delete job |

### Applications (requires JWT)
| Method | Endpoint | Role | Description |
|---|---|---|---|
| POST | `/applications/apply/{jobId}` | CANDIDATE | Apply for a job |
| GET | `/applications/mine` | CANDIDATE / RECRUITER | My applications / My job's applications |
| PUT | `/applications/{id}/status` | RECRUITER | Accept or reject |
| DELETE | `/applications/{id}` | CANDIDATE | Withdraw application |

### Resume (requires JWT)
| Method | Endpoint | Role | Description |
|---|---|---|---|
| POST | `/resume` | CANDIDATE | Upload PDF (multipart/form-data, field: `file`) |
| GET | `/resume/{userId}` | Any | Download resume |

### Admin (requires JWT + ADMIN role)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/admin/stats` | Platform-wide statistics |

---

## Quick Test with curl

```bash
# 1. Login
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@techcorp.com","password":"password123"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['token'])")

# 2. Create a job post (RECRUITER)
curl -X POST http://localhost:8080/jobs \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Senior Java Developer","description":"5+ years Spring Boot","location":"Bangalore","minSalary":1200000,"maxSalary":2000000,"companyId":1}'

# 3. Search jobs with filter + pagination
curl "http://localhost:8080/jobs?title=java&location=bangalore&page=0&size=5&sort=createdAt,desc" \
  -H "Authorization: Bearer $TOKEN"

# 4. Apply for a job (login as CANDIDATE first)
CTOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"riya@gmail.com","password":"password123"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['token'])")

curl -X POST http://localhost:8080/applications/apply/1 \
  -H "Authorization: Bearer $CTOKEN" \
  -H "Content-Type: application/json" \
  -d '{"coverLetter":"I love Spring Boot!"}'

# 5. Upload resume (CANDIDATE)
curl -X POST http://localhost:8080/resume \
  -H "Authorization: Bearer $CTOKEN" \
  -F "file=@/path/to/resume.pdf"

# 6. Admin stats
ATOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@hireflow.com","password":"password123"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['token'])")

curl http://localhost:8080/admin/stats \
  -H "Authorization: Bearer $ATOKEN"
```

---

## Key Advanced Features

| Feature | How it works |
|---|---|
| **JWT Auth** | `JwtUtil` generates/validates tokens; `JwtAuthFilter` (OncePerRequestFilter) reads the `Authorization: Bearer` header on every request |
| **RBAC** | `@PreAuthorize("hasRole('RECRUITER')")` on individual methods; `@EnableMethodSecurity` in SecurityConfig |
| **Dynamic Search** | `JobPostSpecification` builds a JPA `Specification<JobPost>` from optional query params — no raw SQL |
| **Pagination** | All list endpoints return `Page<DTO>`; client controls `page`, `size`, `sort` via query params |
| **File Upload** | `MultipartFile` → UUID-prefixed filename → stored on disk; metadata saved in `resumes` table |
| **Async Email** | `@Async` on `EmailService` methods; failures are caught and logged, never break the response |
| **Caching** | `@Cacheable("jobs")` on search, `@CacheEvict` on create/update/delete; Caffeine backed, 10-min TTL |
| **JPA Auditing** | `@CreatedDate`, `@LastModifiedDate`, `@CreatedBy` auto-filled via `AuditorAwareImpl` |
| **Flyway** | `V1__create_tables.sql` creates schema; `V2__seed_data.sql` inserts demo data; `ddl-auto=none` |
| **Spring Profiles** | `dev` = H2 + verbose logging; `prod` = PostgreSQL + env-var credentials |
| **Swagger** | Available at `/swagger-ui.html`; JWT Bearer auth built into the UI header |
| **Docker** | Multi-stage Dockerfile; `docker-compose.yml` wires app + PostgreSQL in one command |

---

## Next Steps (Stretch Goals)

- Add refresh token endpoint (`POST /auth/refresh`)
- Rate limiting with Bucket4j (`POST /auth/login` max 5 attempts/min)
- Integration tests with Testcontainers (spins real PostgreSQL in Docker for tests)
- Deploy to Railway / Render / AWS EC2 and share the live Swagger URL
