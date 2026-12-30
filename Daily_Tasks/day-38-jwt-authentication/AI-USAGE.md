# AI Usage — Day 38

## AI-Assisted Work

GitHub Copilot was used to inspect existing JWT and Spring Security implementations, identify missing refresh and ownership behavior, generate initial code and tests, and prepare documentation.

## Human Verification

The implementation was manually reviewed for:

- Five-minute access-token lifetime
- Environment-based signing secrets
- Password and refresh-secret storage
- Refresh reuse and logout semantics
- Missing and invalid JWT claims
- IDOR prevention
- Flyway migration compatibility
- Public ADMIN registration prevention
- Test isolation

## Verification Status

- Standalone Maven tests were run.
- Main Auth and Task Maven suites were run.
- Live PostgreSQL was not assumed; all JWT behavior was verified with H2 or MockMvc tests.
