# Day 35 – AI Usage Log

## AI Tool

GitHub Copilot

## Purpose

Used AI assistance to review and improve the Task Service OpenAPI
documentation without changing the existing runtime API behavior.

## Work Requested

Copilot was asked to:

1. Inspect the existing Task Service OpenAPI configuration.
2. Review ProblemDetail response documentation.
3. Remove the misleading global HTTP 409 schema example.
4. Add status-specific examples for HTTP 400, 409 and 500.
5. Document the correct response media types.
6. Add regression tests for the OpenAPI documentation.
7. Run the focused test and complete Maven test suite.
8. Avoid committing or pushing changes.

## Files Changed

1. `OpenApiConfiguration.java`
2. `ProblemDetailResponse.java`
3. `TaskResourceControllerTests.java`

## Human Verification

After Copilot completed the changes:

- Reviewed the Git diff.
- Checked the response documentation changes.
- Ran the complete Task Service test suite.
- Verified the running service health endpoint.
- Retrieved the live OpenAPI JSON.
- Verified the HTTP 400, 409 and 500 examples.
- Verified Swagger UI returned HTTP 200.
- Checked the documented path and operation counts.

## Test Results

21 tests passed.

Failures: 0
Errors: 0
Skipped: 0

## Responsible AI Usage

AI was used as a coding and review assistant.

The implementation and test results were inspected and verified
before recording the work as completed.

No AI-generated changes were committed automatically.
