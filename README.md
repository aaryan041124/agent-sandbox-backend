# agent-sandbox-backend-

Minimal stdlib-only Python server (no installs needed).

## Run the server

```
python server.py
```

Listens on `http://127.0.0.1:8000`.

- `GET /api/time` → `{"iso": "2026-01-01T12:00:00.000000+00:00"}` (current UTC time, ISO 8601).
  Responses include `Access-Control-Allow-Origin: *` so a frontend on another origin can read them.
- Any other path returns 404.

```
curl -i http://127.0.0.1:8000/api/time
```

## Run the tests

```
python -m unittest
```
