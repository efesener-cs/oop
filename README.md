# User Directory

A JavaFX desktop app that loads PostgreSQL users in the background.
Search by username, ID, or subscription plan. Select **Refresh** to query the database again.
Use **Add user** to create an account, **Edit** to change the selected username or plan,
and **Delete** to remove the selected user after confirmation. Changes are saved to PostgreSQL.

## Run locally

Use JDK 25, Maven and Docker Compose. From the project root, create the local
password file once and start PostgreSQL.

```sh
mkdir -p config
(umask 077 && set -C && openssl rand -hex 32 | sed "s/^/POSTGRES_PASSWORD=/" > config/oop.env)
docker compose up -d --wait postgres
```

The app connects to `127.0.0.1:5433/oop` as `oop`. Compose and Java share
`config/oop.env`. Keep this file for subsequent starts. PostgreSQL runs the
SQL files in `sql/` on first initialization and stores data in a named volume.
Use `docker compose stop` to stop the database and `docker compose start` to resume.

To assign a plan, update `users.subscription_tier` to `BASE`, `PLUS`, `PRO`, or
`ULTRA`. The JavaFX table displays the stored plan and its policy.

| Plan | Monthly price (USD) | Project limit |
| --- | ---: | ---: |
| Base | 0 | 2 |
| Plus | 9 | 10 |
| Pro | 19 | 30 |
| Ultra | 39 | 100 |

Prices and quotas are displayed as plan terms. This directory has no billing
or project creation workflow.

From the project root, run the JavaFX Maven goal.

```sh
mvn javafx:run
```

## OOP in the application

- `User` is an immutable record passed from JDBC to JavaFX.
- `SubscriptionTier` maps each stored code to a concrete `Subscription`.
  The table reads each plan's immutable `PlanTerms` through the shared interface.
- `UserDirectory` accepts a `UserRepository`. Java dispatches
  `findAll()` to the PostgreSQL implementation supplied by `Main`.
- `SearchField` is an enum that pairs each search option with the accessor
  it uses to match users.
- `Database` encapsulates connection setup, and `DBManager` owns SQL,
  row mapping, and JDBC resource cleanup.
