# Oracle demo script

## 0:00 - 0:30

“Oracle turns a birth moment into a structured Four Pillars profile, then combines it with a deterministic classical poem and a live multilingual AI interpretation.”

## 0:30 - 1:20

Create an account. Enter a real city and country, date, and precise local time. Explain that GPT-4o resolves the historical local time zone and returns Beijing time plus BaZi as JSON.

## 1:20 - 2:00

Show the dashboard. Point out that the profile is persisted in MySQL and the session is protected by the `/app/*` authentication filter.

## 2:00 - 3:10

Select two interests and a language. Submit the form. The number is derived from SHA-256 of today's China date and the canonical BaZi, so the same inputs always select the same poem. GPT-4o then interprets only the selected poem and interests.

## 3:10 - 3:40

Repeat the same request on the same Beijing date and BaZi to show the poem number is unchanged. Explain that the reading is saved in `readings`.

## 3:40 - 4:20

Show `users`, `fortune`, and `readings` without displaying passwords, API keys, or private birth data. Then point out the Servlet controllers, prepared statements, BCrypt, CSRF token, Session fixation protection, and environment variables.

## 4:20 - 4:50

Open a second private browser window to demonstrate independent sessions and a different profile. Mention that Tomcat handles concurrent requests and Servlet instances do not store per-user state.

## 4:50 - 5:00

Close with the multilingual output and the entertainment disclaimer.

## Backup plan

If Azure is unavailable, do not invent a result. Show the configuration error and the already-prepared screenshots or a recorded run. If MySQL is unavailable, show the database schema and explain that registration is intentionally blocked until the database is reachable.
