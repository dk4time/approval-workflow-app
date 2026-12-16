# Approval Workflow API — httponly-cookie-csrf

Runnable Spring Boot 3.5.7 / Java 21 / MongoDB project aligned to the two uploaded HTML guides and their two-collection data model.

## Stack and security
- Spring Web, Spring Data MongoDB, Validation, Spring Security, JJWT 0.12.6, springdoc OpenAPI.
- Authentication: HttpOnly cookie JWT + CSRF double-submit cookie (`XSRF-TOKEN` / `X-XSRF-TOKEN`)
- MongoDB root collections: **only `users` and `requests`**. SLA, decision, user snapshots and history are embedded in request documents.

## Start
Requires JDK 21, Maven 3.9+, Docker (or local MongoDB).

```bash
docker compose up -d
# import once into an empty approval_flow_db
mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=users --jsonArray --file=sample-data/users.json
mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=requests --jsonArray --file=sample-data/requests.json
# use a strong Base64-encoded secret in real deployments
export JWT_SECRET="$(openssl rand -base64 48)"
mvn spring-boot:run
```

API: `http://localhost:8080` · Swagger: `http://localhost:8080/swagger-ui/index.html` · OpenAPI: `/v3/api-docs`.

## Authentication test
1. GET `/api/auth/csrf`; send the returned token as `X-XSRF-TOKEN` on every POST/PUT/PATCH/DELETE.
2. POST `/api/auth/login`; browser receives HttpOnly `accessToken` cookie. Do not paste JWT into Swagger.
3. Same-origin browser requests include cookie automatically. For local HTTP use COOKIE_SECURE=false; HTTPS production must use true.
4. POST `/api/auth/logout` clears browser cookie. Stateless copied JWT remains valid until expiry.

Register a controlled test user using `POST /api/auth/register` with `{"name":"Demo User","email":"demo@example.com","password":"ChangeMe123!"}`. Registration always assigns `USER`; clients cannot choose roles, active status, counters or password hashes. Imported password hashes must be confirmed BCrypt before attempting to log in with those users. No plaintext credentials are included.

## Implemented endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register USER |
| POST | `/api/auth/login` | Authenticate |
| GET | `/api/auth/csrf` | CSRF token (cookie variant) |
| POST | `/api/auth/logout` | Clear cookie (cookie variant) |
| GET | `/api/users` | Paginated safe user DTOs (ADMIN) |
| GET | `/api/users/{{id}}` | Get one safe user DTO (ADMIN) |
| PUT | `/api/users/{id}` | Update name/email |
| PATCH | `/api/users/{id}/active` | Activate/deactivate |
| POST | `/api/requests` | Create DRAFT request |
| GET | `/api/requests` | Filter and paginate |
| GET | `/api/requests/{id}` | Get request |
| PUT | `/api/requests/{id}` | Update own DRAFT |
| POST | `/api/requests/{id}/submit` | Submit DRAFT |
| POST | `/api/requests/{id}/approve` | Approve PENDING/ESCALATED |
| POST | `/api/requests/{id}/reject` | Reject PENDING/ESCALATED |
| PATCH | `/api/requests/{id}/assign/{reviewerId}` | Admin assigns reviewer |

## Important design notes
- `User` maps to `users`; `ApprovalRequest` maps to `requests`. Spring Data stores enums as their names. `Instant` maps to BSON Date.
- `passwordHash` is never present in a response DTO. User and reviewer identities are derived from the authenticated principal, not request bodies.
- `RequestNumberService` uses a year plus UUID suffix (no counter collection and no unsafe `count()+1`); unique indexes are declared on `users.email` and `requests.requestNo`.
- Request list filtering is implemented in memory for a compact teaching example; replace with MongoTemplate criteria/pagination for large collections.
- User activeRequestCount is retained in the schema but not automatically maintained by all lifecycle operations in this teaching baseline. Multi-document consistency and MongoDB replica-set transactions require a separate production design.
- Workflow permissions/transitions are implemented as a starter policy: USER owns their requests; REVIEWER/ADMIN can decide and escalate assigned requests after SLA breach; ADMIN assigns, closes and archives. Soft deletion is restricted to DRAFT requests. Confirm business rules before production.
- `COOKIE_SECURE=false` is local HTTP only. Set true behind HTTPS. The cookie variant's CSRF token is separate from the HttpOnly JWT.

## Layer map
`controller` → `service` → `repository` → MongoDB; `dto` defines API contracts; `mapper` converts persistence models to DTOs; `security` owns principal/JWT/filter/config; `exception` owns global error mapping; `model` contains the two documents and embedded types.
