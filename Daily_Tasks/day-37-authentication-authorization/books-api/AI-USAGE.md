# AI Usage

AI assistance was used to implement and review the Day 37 authentication and
authorization changes, including the database-backed user model, security
configuration, role checks, custom 401/403 JSON responses, and focused security
tests.

The implementation was reviewed against the existing Books API contracts and
tested with the project's Maven test suite. AI-generated changes were checked
for compatibility with the existing DTOs, validation, persistence model,
problem responses, and Java/Spring dependency versions. No production
credentials were generated or added; seeded credentials exist only as test
fixtures in the `test` profile.
