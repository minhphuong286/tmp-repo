# Getting Started

## Prerequisites

- [Docker](https://docs.docker.com/get-docker/) installed and running

---

## Running with Docker

### 1. Create the Docker network (one-time setup)

```bash
docker network create tmp-app-network
```

### 2. Start the application

Run from the project root:

```bash
docker compose -f deployment/docker-compose.yaml up --build
```

Or navigate into the `deployment/` folder first:

```bash
cd deployment
docker compose up --build
```

> The `--build` flag rebuilds the app image from source. You can omit it on subsequent runs if no code has changed.

### 3. Verify it's running

Once started, the app is available at:

```
http://localhost:8080
```

PostgreSQL is available at `localhost:5432` if you need to connect via a DB client (e.g. DBeaver):

| Field    | Value    |
|----------|----------|
| Host     | localhost |
| Port     | 5432     |
| Database | tmpdb    |
| Username | mp       |
| Password | secret   |

---

## Stopping the application

```bash
docker compose -f deployment/docker-compose.yaml down
```

To also remove the database volume (⚠️ deletes all data):

```bash
docker compose -f deployment/docker-compose.yaml down -v
```
