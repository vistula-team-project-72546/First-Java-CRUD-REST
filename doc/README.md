# Validation evidence

The automated test summary is in `automated-tests.txt`. Actual local HTTP responses and a successful file-database restart check are recorded in `http-verification.json`. `runtime-startup.log` records application startup.

Open http://localhost:8080/api-checks.html to run a browser-based REST test console against the real Spring Boot application. The console creates a temporary fictional customer, performs the requests, displays actual status codes and JSON responses, then deletes that record. Screenshots in this directory are captured from this running application, not mock data.

Team collaboration PRs remain pending and must be completed before the final submission.
