# Cat Care local runtime

This sandbox composes the API and web source projects for local development. It
does not own production deployment or promotion.

## Start

Install Air once if needed:

```bash
go install github.com/air-verse/air@latest
```

Then start both apps from the repository root:

```bash
make dev
```

`make dev` installs current web dependencies, runs the Go API under Air, and
runs the SolidStart development server. Use `make dev-api` or `make dev-web`
when only one surface is needed.

Endpoints:

- Web: `http://127.0.0.1:5173`
- API: `http://127.0.0.1:8080`
- API readiness: `http://127.0.0.1:8080/healthz`

Configuration:

- `CAT_CARE_API_ADDR` defaults to `127.0.0.1:8080` in the local launcher.
- `CAT_CARE_API_URL` defaults to `http://127.0.0.1:8080` for the SolidStart BFF.
- `CAT_CARE_WEB_PORT` defaults to `5173`.

Stop with `Ctrl-C`. Development state is in-memory and starts fresh with the Go
service.

To reset a running local API and seed the deterministic fixtures (`Mimi` and
`Luna` for the owner demo, and `Nina` for the dual-role veterinarian), run:

```bash
make reset-seed
```

## Try the owner and veterinarian workflows

Use the fixture accounts on the local sign-in screen.

| Workspace | Email | Password |
| --- | --- | --- |
| Owner | `owner@cat.care` | `owner` |
| Veterinarian | `vet@cat.care` | `vet` |

The veterinarian account can switch between its own owner workspace and the
review workspace. To try an assignment:

1. Sign in as the owner and invite `vet@cat.care` from **Account & data**.
2. Sign in as the veterinarian and accept the invitation in the review workspace.
3. Return to the owner account, open a cat profile, and assign Dr. Silva.
4. Open the veterinarian review workspace to see the assigned cat.

Invitations establish the relationship. Assigning the veterinarian on an
individual cat profile grants access to that cat. These accounts and sessions
are for the local demo.

## Validate

```bash
make test
```

The browser test must run while the local composition is available and uses the
real API rather than a browser mock. It uses `/usr/bin/chromium` when available;
set `CAT_CARE_CHROMIUM_PATH` to select another installed Chromium executable.
