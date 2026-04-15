# EvenNum1 API

Simple Spring Boot API for generating all even numbers from `0` up to a user-provided number.

## Features

- Multiple algorithms: `simple`, `stream`, `bitwise`, and `auto`
- Validation for `upTo` range (`0` to `1_000_000`)
- JSON and XML response support
- Response includes `evenCount` for total number of even values in range
- Unit tests for service and controller logic

## Run locally

```bash
./mvnw spring-boot:run
```

UI route:

- `http://localhost:8080/`
- The page lets you choose `upTo`, algorithm, and `json` or `xml` output.
- It displays `evenCount` and the full API response.

API endpoint:

- `GET /evennum/evenNumbers?upTo=20&algorithm=simple`

`algorithm` values:

- `auto` (default behavior in controller)
- `simple`
- `stream`
- `bitwise`

Response format:

- Default is JSON
- XML is available by sending `Accept: application/xml`

## Quick terminal tests

```bash
curl "http://localhost:8080/evennum/evenNumbers?upTo=20&algorithm=simple"
curl "http://localhost:8080/evennum/evenNumbers?upTo=20&algorithm=stream"
curl "http://localhost:8080/evennum/evenNumbers?upTo=20&algorithm=bitwise"
curl "http://localhost:8080/evennum/evenNumbers?upTo=200000&algorithm=auto"
curl -H "Accept: application/xml" "http://localhost:8080/evennum/evenNumbers?upTo=20&algorithm=simple"
```

Example JSON fields returned:

- `upTo`
- `source`
- `requestedAlgorithm`
- `resolvedAlgorithm`
- `algorithmDisplay`
- `evenCount`
- `evenNumbers`

## Run tests

```bash
./mvnw test
```

## Render deployment

Render does **not** have a native Java runtime, so this project uses Docker.

### One-time setup

1. Push this repo to GitHub (or GitLab).
2. On [render.com](https://render.com), click **New → Web Service**.
3. Connect your repo.
4. Set **Environment** to `Docker` — Render will automatically detect and use the `Dockerfile`.
5. Leave build/start commands blank (the `Dockerfile` handles them).
6. Click **Create Web Service**.

Render injects a `$PORT` environment variable at runtime; the `Dockerfile` passes it to Spring Boot automatically (`--server.port=${PORT:-8080}`).

### Test the Docker image locally before pushing

```bash
docker build -t evennum1 .
docker run -p 8080:8080 evennum1
```

Then hit:

```bash
curl "http://localhost:8080/evennum/evenNumbers?upTo=20&algorithm=simple"
```

