# PlacementPro
Java 17 / Spring Boot 3.3.5 / Maven / JDBC / Spring Security / HTML CSS JS. Single web service, no Node build required.

## Local IntelliJ
Extract ZIP. Open the PlacementPro folder containing pom.xml. Select JDK 17 (install via IntelliJ if needed), reload Maven, run PlacementProApplication. Open http://localhost:8080. Alternatively with Maven installed run `mvn spring-boot:run`. H2 stores data under data/. Register a demo student. Save academic profile before applying. Admin is optional: set ADMIN_PASSWORD (at least 12 characters) in run configuration environment variables before first launch, then sign in as admin. No default admin password. Changing this variable does not reset an existing admin password.

## Render + Neon
Create a NEW Neon database for this project, separate from PaisaPilot. Use demo data only. Create a new GitHub repository and upload the CONTENTS of this folder, including Dockerfile, pom.xml and src. Do not upload data/, target/, .idea/ or credentials. Render New Web Service: choose repository, Docker, branch main, root directory EMPTY, free instance if available, region near database. Set environment variables:
- DATABASE_URL = jdbc:postgresql://YOUR_NEON_HOST/YOUR_DATABASE?sslmode=require
- DB_USERNAME = your Neon database username
- DB_PASSWORD = your Neon password (private)
- SPRING_PROFILES_ACTIVE = prod
- ADMIN_PASSWORD = a unique strong password at least 12 characters (optional)
Deploy. Docker builds target/placementpro-1.0.0.jar. PORT is read automatically from Render. Open the service URL when Live. No Vercel required.

## Smoke test checklist
Register student, log in, save CGPA 8 / CSE / 0 backlogs, track demo application, take quiz, check progress, preview resume and print to PDF, switch theme, log out. Log in as admin if configured, add demo drive and update application status. Sign in as student and verify status. Verify a second student cannot see first student's applications and cannot access /api/admin/applications. Restart and verify records persist. Demo listings are not real hiring announcements or submissions to employers.

## Scope and limitations
Includes session login, BCrypt password hashes, CSRF protection, student/admin authorization, JDBC parameterized queries, profile, company eligibility, application tracking, admin add drives and update statuses, nine curated MCQs across aptitude/Java/SQL, timer and stored results, resume print, curated interview prompts, two themes. No external AI API, actual code execution, employer integration, email notifications, password reset, or comprehensive question bank. Resume/interview drafts are not persisted. Admin cannot edit/delete companies or manage accounts. This is a demo, not production-ready for real student records; add privacy controls, rate limits, account recovery, security testing and backups before real use. Maven/Docker build and live deployment have not been executed in the generation environment. JavaScript syntax checked. No real credentials included.
