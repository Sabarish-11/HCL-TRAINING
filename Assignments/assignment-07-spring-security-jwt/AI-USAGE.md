# AI Usage

AI assistance was used to help plan and draft this training assignment's Spring Security and JWT structure, test cases, and explanatory documentation. The implementation was kept within the assignment's stated requirements and uses synthetic local credentials.

## Troubleshooting Note

During live endpoint verification, a STUDENT request to `GET /api/admin/students` returned HTTP 401 instead of the expected HTTP 403. The original `AccessDeniedHandler` called `response.sendError(403)`, which triggered an `/error` dispatch. That dispatch was denied and resulted in HTTP 401. The handler was corrected to call `response.setStatus(403)`, avoiding the secondary error dispatch. Temporary Spring Security DEBUG logging was removed after diagnosis. After the fix, all 11 automated tests passed, and live endpoint verification returned the expected statuses: STUDENT and ADMIN login HTTP 200, STUDENT profile HTTP 200, STUDENT admin access HTTP 403, and ADMIN admin access HTTP 200.

The project owner should review the code, understand the security decisions, and run the documented tests before submission. AI-generated suggestions are not a security audit or a substitute for production threat modelling. No real credentials, production tokens, or production signing secrets were used in the source or tests.
