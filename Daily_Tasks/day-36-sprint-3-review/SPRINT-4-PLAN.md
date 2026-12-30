# Proposed Sprint 4 Plan

## Sprint Goal

Complete the smallest useful cross-service foundation: implement Auth REST contracts, add reliable demo/test configuration, and integrate one secured Task Service workflow without expanding unrelated domain areas.

## Prioritized Backlog

| Priority | Story | Rationale |
|---|---|---|
| P0 | Finalize Auth REST API contract | The auth service currently has no controller, so APIs are not usable over HTTP. |
| P0 | Implement registration/login and password-safe DTOs | Auth domain and JWT/security work exists but needs a documented HTTP boundary. |
| P0 | Configure Auth test database isolation | The application test currently depends on PostgreSQL credentials and should run deterministically. |
| P1 | Add Auth Swagger/OpenAPI | Reviewers need an interactive contract consistent with Task Swagger. |
| P1 | Protect Task mutations with authenticated identity | Pairs with Auth JWT support instead of inventing role rules prematurely. |
| P1 | Add a repeatable Kanban demo smoke script | Supports Swagger review and regression checks. |
| P2 | Add project and project-member APIs | The existing API design contains these, but they require a separate domain and database decision. |
| P2 | Improve documentation status tables | Keep proposed and implemented endpoints separated. |

## Acceptance Criteria

### Auth REST API

- A controller exposes only the approved registration and login endpoints.
- Passwords and password hashes never appear in responses.
- DTO validation returns structured JSON.
- Duplicate users return an appropriate conflict response.
- Invalid credentials return an appropriate unauthorized response.
- Controller and security tests pass with H2 or mock dependencies.
- The implemented endpoints appear in Swagger/OpenAPI.

### Task Security Integration

- Protected mutations require a valid bearer token.
- Health and information endpoints retain their demo visibility decision.
- Unauthorized and forbidden responses are documented.
- Existing Task CRUD behavior remains backward-compatible within the approved security scope.

### Demo Smoke Check

- Task Swagger UI and OpenAPI endpoints return HTTP 200.
- The demo creates a disposable task.
- Validation, 404, and stale-version cases are demonstrated.
- The demo scripts use no real credentials or personal data.

### Test Isolation

- Auth tests do not require a developer's local PostgreSQL password.
- Task tests use the existing isolated H2 configuration.
- Both module suites report test counts and no failures or errors.
