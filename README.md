# Operation Oracle

EE5805 TBL2 Java Servlet/JSP web application for an AI-powered Chinese fortune reading.

## What is implemented

- MySQL `users`, `fortune`, and `readings` tables.
- All 96 poems from the TBL2 appendix seeded automatically at application startup.
- BCrypt password hashing, prepared statements, CSRF tokens, session fixation protection, and security headers.
- Registration asks Azure GPT-4o to convert the birthplace time to Beijing time and calculate BaZi.
- A SHA-256 deterministic selector maps `Asia/Shanghai` date + BaZi to one of 96 poems.
- GPT-4o interprets the chosen poem for selected interests in Chinese, English, or Japanese.
- Responsive JSP UI with loading/error states and a local NASA Moon Mosaic asset.

## Run in NetBeans / Tomcat 9

1. Install JDK 17+, Maven, MySQL 8.4 LTS, and Tomcat 9. The project uses `javax.servlet` for Tomcat 9. The course target is Tomcat 9.0.107; the same Servlet 4 application also runs on newer Tomcat 9 releases.
2. Run `database/bootstrap.sql` in MySQL as an administrator. It creates only `oracle_db`; create a dedicated `oracle_app` account and grant it access through MySQL Workbench or another secure credential prompt. The password must never be stored in this repository.
3. Set these environment variables in the Tomcat run configuration:

```text
ORACLE_DB_PASSWORD=<the oracle_app password>
AZURE_OPENAI_API_KEY=<the course-provided key>
```

Database username accepts `ORACLE_DB_USERNAME` (preferred) or the legacy `ORACLE_DB_USER`. Optional Azure configuration is either the complete `AZURE_OPENAI_ENDPOINT`, or `AZURE_OPENAI_BASE_URL` with `AZURE_OPENAI_DEPLOYMENT` and `AZURE_OPENAI_API_VERSION`.

4. Open the project as a Maven project, deploy the generated `target/oracle.war`, and visit `/oracle/`.

The application creates its tables and seeds the 96 poems on startup. If MySQL or the Azure key is unavailable, the app still deploys and displays a configuration error rather than exposing a secret. The public home and registration pages can load without a database; registration and readings require both services.

## Command line

```text
mvn clean test package
```

The output is `target/oracle.war`.

## Five-minute demo

1. Register with a city/country and precise local birth time.
2. Show the stored Four Pillars on the dashboard.
3. Select romance/career and a language, then reveal the live poem.
4. Point out the deterministic number, saved reading, prepared statements, BCrypt hash, and Session-based access filter.
5. Use a second private browser window to show sessions remain separate.

## Project structure

```text
src/main/java/ee5805/oracle
  config  dao  model  service  util  web
src/main/webapp
  WEB-INF/views  assets
database/bootstrap.sql
```

## Tests and known limits

`mvn clean test` covers deterministic selection, Unicode normalization, parallel selector calls, and AI JSON parsing. Full registration and interpretation require a reachable MySQL instance and Azure OpenAI credentials. No API key, database password, private configuration, or local absolute path belongs in the ZIP, WAR, README, or presentation.

## Asset credit

`src/main/webapp/assets/moon-mosaic.jpg` is NASA Scientific Visualization Studio's Moon Mosaic (LRO NAC), downloaded from https://svs.gsfc.nasa.gov/5001/ and bundled locally for offline classroom demos.
