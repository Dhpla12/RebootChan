# RebootChan

RebootChan is a Java/Spring Boot anonymous imageboard inspired by classic board/thread culture, with stricter ethics, reportable anonymous identities, and moderator-first safety tools.

## What Is Built

- Anonymous-first boards/channels with classic imageboard thread and reply pages.
- Required image uploads for new threads, optional images for replies.
- Thread-scoped public anonymous IDs, backed by private actor records for reports and moderation.
- Request-based channel creation workflow.
- Earned optional accounts after accepted posting history.
- Admin/mod dashboard for queued posts, reports, channel requests, AutoMod rules, board settings, bans, and audit logs.
- AutoMod-style rules without external AI APIs.
- Explicit-content strict mode: suspicious media is queued for human review, and explicit text/filenames are rejected.
- H2 local database by default, with PostgreSQL dependency included for production-style deployment.

## Run Locally

```bash
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080).

Default moderator login:

```text
username: admin
password: admin123
```

Change the password for any non-local use:

```bash
REBOOTCHAN_ADMIN_PASSWORD='a-long-private-password' mvn spring-boot:run
```

## Free Deployment

This app is a long-running Java/Spring Boot server with a database and uploaded media storage. It is not a good fit for Vercel's normal frontend/serverless deployment model. Use a container host instead.

Recommended free-ish setup:

- Render Free Web Service for the Java app.
- Neon Free Postgres for database and uploaded image storage.

The project includes:

- [Dockerfile](Dockerfile) - production container build
- [compose.yaml](compose.yaml) - local Docker + Postgres setup
- [render.yaml](render.yaml) - Render Blueprint starter
- [application-prod.yml](src/main/resources/application-prod.yml) - production Spring profile

Important free-tier tradeoffs:

- Render Free web services spin down after idle time and take about a minute to wake up.
- Render Free web services lose local filesystem changes on restart/redeploy/spin-down, so production uses `REBOOTCHAN_STORAGE_MODE=DATABASE`.
- Render Free Postgres expires after 30 days, so use Neon Free Postgres for a longer-lived free database.
- Neon Free has storage/compute limits. Keep image uploads small and moderation strict.

### Local Docker Test

```bash
docker compose up --build
```

Open [http://localhost:8080](http://localhost:8080).

Docker Compose admin login:

```text
username: admin
password: admin123456
```

### Render Blueprint

1. Create a free Postgres database at [Neon](https://neon.com).
2. Copy the Neon connection string. It should look like `postgresql://...`.
3. Push this repository to GitHub.
4. Create a Render Blueprint from the repo. Render will read `render.yaml`.
5. Set these Render environment variables:

```text
DATABASE_URL=postgresql://...
REBOOTCHAN_ADMIN_PASSWORD=a-long-private-password
```

Render generates `REBOOTCHAN_IDENTITY_SECRET` automatically.

The Render config uses:

- Docker web service
- free instance type
- external Postgres via `DATABASE_URL`
- database-backed media storage
- `/health` health check

Do not use Render Free Postgres for anything you care about keeping. It expires after 30 days.

## Important Routes

- `/` - board directory
- `/board/{slug}` - board catalog and new thread form
- `/thread/{id}` - thread view and reply form
- `/channels/request` - request a new channel
- `/report/thread/{id}` - report a thread
- `/report/reply/{id}` - report a reply
- `/report/anon/{threadId}/{anonId}` - report a thread-scoped anonymous ID
- `/admin` - moderation console
- `/h2-console` - local database console
- `/health` - deployment health check

## Configuration

Main config lives in [application.yml](src/main/resources/application.yml).

Useful environment variables:

```bash
REBOOTCHAN_IDENTITY_SECRET='replace-me'
REBOOTCHAN_UPLOAD_ROOT='./data/uploads'
REBOOTCHAN_ADMIN_PASSWORD='replace-me'
REBOOTCHAN_MEDIA_REVIEW_MODE='ALL'
REBOOTCHAN_STORAGE_MODE='DATABASE'
DATABASE_URL='postgresql://user:password@host:5432/rebootchan'
```

In production, `DATABASE_URL` can be either `postgresql://...` or `jdbc:postgresql://...`. The app converts hosted Postgres URLs to Spring's JDBC format at startup.

Storage modes:

- `FILESYSTEM` - local development uploads under `data/uploads`.
- `DATABASE` - stores uploaded images in Postgres, which is better for free web hosts with no persistent disk.

Media review modes:

- `ALL` - every upload queues for moderator approval.
- `NEW_ACTORS` - uploads from low-history anonymous identities queue.
- `RISK_ONLY` - media queues only when rules or board settings require it.

## Moderation Notes

This app does not use an external AI moderation API. That is intentional for now. The system uses deterministic rules, rate limits, private actor tracking, manual review queues, and conservative media handling. Because rule-based image moderation cannot truly understand image content, the ethical default is to queue uploads for review instead of auto-publishing them.

For production, keep `REBOOTCHAN_MEDIA_REVIEW_MODE=ALL` until you add a trusted media safety provider or a trained local classifier.

## Verification

```bash
mvn test
```

The app has also been manually verified locally for:

- public board rendering
- thread upload queued by AutoMod
- admin login
- queued thread approval
- visible thread rendering after approval
- thread reports
- anonymous-ID reports
