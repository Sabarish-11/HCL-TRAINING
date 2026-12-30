# Books API

## Authentication and authorization

Authentication verifies the identity making a request; authorization determines
which operations that identity may perform. The API uses HTTP Basic authentication
over TLS in deployed environments and does not provide public user registration.
Production users must be provisioned through a trusted administrative process.

`SecurityFilterChain` in `SecurityConfiguration` disables CSRF for this stateless
REST API, enables HTTP Basic, sets stateless session handling, and requires a
supported role for `/api/**`. Swagger UI and OpenAPI document endpoints remain
public. The chain also defines explicit CORS origins (`localhost:3000` and
`localhost:4200` by default); deployments should configure
`app.security.cors.allowed-origins` with their actual trusted origins rather
than allow all origins.

`DatabaseUserDetailsService` implements `UserDetailsService` and loads users and
their roles from the database. Passwords are stored as BCrypt hashes, never as
plaintext. The `PasswordEncoder` bean handles encoding and matching. The V3
Flyway migration creates `app_users` and `app_user_roles` with unique username
and email constraints and a foreign key from roles to users.

The application supports exactly the `USER` and `ADMIN` roles. Spring Security
maps these roles to authorities named `ROLE_USER` and `ROLE_ADMIN`; role checks
such as `hasRole('ADMIN')` apply the `ROLE_` prefix. `@PreAuthorize` rules on
controller methods provide a second authorization check: both roles can browse
books/authors and borrow books, while only administrators can create, replace,
patch, or delete books.

CSRF protection is disabled because this API uses stateless Basic credentials
and is not using browser-managed session cookies. CORS is separate from
authentication: it controls which browser origins may make cross-origin
requests, not who is authorized. Configure CORS narrowly for each deployment.

The `test` profile seeds `test-user` / `user-password` and `test-admin` /
`admin-password` with BCrypt-encoded passwords. This fixture is limited to test
resources and is not enabled by the production profile.
