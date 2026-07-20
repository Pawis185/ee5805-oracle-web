# Oracle Final Verification

Verification date: 2026-07-20 (Asia/Singapore)

## 1. Environment

| Item | Result |
|---|---|
| OS | Windows 11 amd64 |
| Java | OpenJDK 21.0.11 |
| Maven | Apache Maven 3.9.9 |
| Servlet container | Apache Tomcat 9.0.120, Servlet 4; course target remains Tomcat 9.0.107 |
| Database | MySQL Community Server 8.4.10, isolated project instance on `127.0.0.1:13307` |
| Browser | Microsoft Edge executable used through Playwright; exact browser version was not exposed by the local executable command |
| URL | `http://localhost:8080/oracle/` |

The isolated MySQL instance uses a project-only data directory and temporary runtime credentials. The default local MySQL port was not modified.

## 2. Build

Command:

```text
.tools\\apache-maven-3.9.9\\bin\\mvn.cmd clean test package -DskipTests=false
```

Result: PASS. Eight tests ran, zero failures, zero errors. Final WAR: `target/oracle.war`.

## 3. Database

The Tomcat startup log reports `Oracle database schema and 96 fortunes are ready.` Read-only checks against the isolated instance confirmed:

- Tables: `fortune`, `readings`, `users`
- Fortune rows: 96
- Fortune index range: 1 to 96, 96 distinct values
- Server/table text: UTF-8/`utf8mb4`
- Reading foreign keys: `fk_readings_user` and `fk_readings_fortune`
- Initial users: 0
- Initial readings: 0

The latest successful run created two users in the current test flow, with two readings for user A and two readings for user B after the Markdown-cleanup recheck. Earlier aborted browser-selector runs also left two additional QA-A profiles without readings in the isolated database.

## 4. Azure OpenAI

Executed successfully against the course endpoint after the user supplied `Api Key.txt`. The file contained two surrounding curly quotes; they were removed in memory only and the file was not modified. A no-personal-data preflight returned HTTP 200. The full browser run completed two BaZi calls and three interpretation calls: user A in Chinese and user B in English.

The code supports the existing complete `AZURE_OPENAI_ENDPOINT`, or a base URL plus `AZURE_OPENAI_DEPLOYMENT` and `AZURE_OPENAI_API_VERSION`. It validates HTTP status, retries 429/5xx twice, rejects empty messages, strips JSON code fences, validates Beijing UTC+08:00, and validates an eight-character BaZi profile.

## 5. Functional tests

| ID | Test case | Expected | Actual | Result | Evidence |
|---|---|---|---|---|---|
| F-01 | GET home | 200 and meaningful Oracle page | 200, correct title | PASS | Playwright response and screenshot |
| F-02 | Unauthenticated dashboard | Redirect to login | `/app/dashboard` redirected to `/login` | PASS | Playwright URL check |
| F-03 | Registration form | CSRF token present | Hidden token present | PASS | DOM inspection |
| F-04 | Missing CSRF | Reject request | HTTP 403 | PASS | Playwright fetch |
| F-05 | Future birth time | Reject before AI | HTTP 400 with future-time message | PASS | Playwright fetch |
| F-06 | Missing Azure key | Clear configuration error | HTTP 400 with Azure configuration message | PASS | Playwright fetch |
| F-07 | MySQL startup | Create schema and seed | Three tables and 96 rows | PASS | Tomcat log and MySQL queries |
| F-08 | Azure registration | Save user and BaZi | Two users saved with Beijing time and non-empty BaZi | PASS | Browser flow and MySQL query |
| F-09 | Fortune interpretation | Save multilingual reading | Chinese and English output saved; response lengths 521 and 1463 | PASS | Browser flow and MySQL query |
| F-10 | POST refresh | Do not repeat AI call | Result reload kept the same page and index; new request saved one additional reading | PASS | Browser flow and reading counts |

## 6. Security tests

| Area | Result |
|---|---|
| BCrypt | PASS; password hashes use BCrypt cost 12 |
| SQL injection | PASS by source review; all application queries use `PreparedStatement` |
| XSS output | PASS by source review; user-visible values use JSTL `c:out` |
| CSRF | PASS; missing token returned 403 in live Tomcat test |
| Session fixation | PASS by source review; login invalidates previous session before creating a new one |
| Logout | PASS by source review; calls `invalidate()` |
| API key scan | PASS; no course key or hardcoded API key in source/WAR/ZIP; runtime key stayed in memory |
| Password logging | PASS by source review; no password logging |

## 7. Concurrency

The selector test executed 100 parallel calls and confirmed identical results for identical Beijing date/BaZi input. The two browser contexts remained independent during the successful A/B run: each profile had a different BaZi, and user A's logout redirected only user A to login. Servlet instances hold only stateless DAO/service objects; per-user data is kept in Session/local variables.

## 8. Fixed issues

- `AppConfig.java`: accepts preferred `ORACLE_DB_USERNAME`, preserves `ORACLE_DB_USER`, and supports Azure base/deployment/version configuration.
- `AzureOpenAiService.java`: added bounded retry for 429/5xx, empty-response checks, JSON code-fence handling, and safer status errors.
- `BaziService.java`: rejects future dates and validates an eight-character BaZi response.
- `FortuneInterpretationService.java`: includes Beijing date and rejects empty interpretations.
- `FortuneSelector.java`: normalizes full-width spaces and retains unsigned SHA-256 selection.
- `FortuneInterpretationService.java`: removes Markdown heading/list markers before JSP rendering so AI formatting tokens are not shown to users.
- `RegisterServlet.java` / `LoginServlet.java`: logged-in users are redirected; future-date and missing-Azure messages are clear.
- `FortuneServlet.java` / new `ResultServlet.java`: switched to POST-Redirect-GET so browser refresh does not repeat AI calls or duplicate a reading.
- `WebSupport.java`: safely handles absent sessions and centralizes the last-result Session key.
- `database/bootstrap.sql`: no longer stores a database password; it creates only the database.
- `README.md` / `DEMO.md`: updated variables, secure database setup, actual limits, and a truthful backup plan.

## 9. Remaining limitations

- Tomcat 9.0.120 was used for local validation; the course asks for 9.0.107, which uses the same `javax.servlet` API contract for this project.
- The exact Microsoft Edge version was not available from the local command path.

## 10. Final submission checklist

- `Oracle-NetBeans-Project.zip`: regenerated from the final source
- `target/oracle.war`: regenerated by Maven after the final source changes
- `Oracle-Presentation.pptx`
- `README.md`
- `DEMO.md`
- `FINAL-VERIFICATION.md`

Formal submission status: **YES** for the software deliverables. Before class, replace the isolated test database settings with the team's MySQL/Tomcat environment variables and do not copy `Api Key.txt` into the ZIP, WAR, PPT, or Git history.
