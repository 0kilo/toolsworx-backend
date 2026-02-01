# Auth Spec for Toolsworx Front-End

## Goals
- Require Firebase `idToken`s for all MCP clients while keeping per-type rate limits for the HTTP conversion endpoints.
- Keep the login flow as simple as possible: users sign in once with Firebase Auth, retrieve a bearer token, and reuse it for both REST calls and the MCP streamable connection.

## Backend expectations
1. Spring Security will treat `Authorization: Bearer <firebase-id-token>` as proof of authentication.
2. The MCP proxy at `/api/mcp` (and the internal `/mcp` router) only accepts requests that present a valid token signed by your Firebase project.
3. Conversion endpoints (`/api/audio/convert`, `/api/image/convert`, `/api/file/convert`, `/api/video/convert`, `/api/image/filter`) allow anonymous calls but apply the 3-per-type per-24h quota unless a Firebase token is attached, in which case the quota rises to 10 per type.
4. We still support service-level API keys configured in `toolsworx.api-keys`; those bypass rate limiting and remain optional for automation.

## Front-end requirements
1. Configure Firebase Auth as you do now (any supported sign-in provider).
2. After login, call `await firebase.auth().currentUser?.getIdToken()` to grab the current ID token.
3. Include the token on every HTTP request:

   ```http
   Authorization: Bearer eyJhbGciOiJSUzI1NiIsImtpZCI6...
   ```

4. Also include the same `Authorization` header when creating the MCP streamable-http connection (the Spring MCP client expects it on the initial POST). The token can usually be reused until it expires (Firebase tokens last ~1h).

## Using the MCP inspector (or your own agents)
- Point the inspector at `http://localhost:8080/api/mcp` (or whatever base URL you publish). The proxy adds a `Location` header to forward to the internal `/mcp` router.
- Before connecting, ensure you have a valid Firebase token and add it as `Authorization: Bearer ...` when you create the `StreamableHttp` transport.
- If the backend replies with `401 Unauthorized`, refresh the token (`currentUser.getIdToken(true)`), update the header, and retry.
 - When the agent hits `/mcp` without credentials, Spring Security now generates a redirect to the configured frontend login URL (`toolsworx.frontend-login-url`, default `http://localhost:3000/login`). Your agent or frontend should display that URL so the user can complete the Firebase (Google/GitHub) sign-in, then resume the MCP connection with the returned ID token.

## Rate-limiting behavior
| Authentication state | Per-type quota (24h) | Notes |
| --- | --- | --- |
| Anonymous/unauthenticated | 3 conversions | Applies to each category separately (audio, video, document, image). MCP is blocked unless authenticated.
| Authenticated (Firebase token) | 10 conversions | The backend reads the token from the security context and applies the higher limit.

## Environment variables
- `FIREBASE_PROJECT_ID` must match the Firebase project that signs the ID tokens; the backend reads it via `firebase.project-id`.
- Continue providing `firebase.service-account-path` for admin duties (Firestore, job logging, key lookups).
- `toolsworx.frontend-base-url` controls the base URL of your front-end (default `http://localhost:3000`); Spring Security redirects unauthenticated MCP calls to `${frontend-base-url}/login`, which should host your Firebase (Google/GitHub) login UI so the agent can get an ID token before retrying `/mcp`.

## Error handling
- HTTP `401` usually means the token is missing/expired/invalid. Prompt the user to sign in again and reattach the new token.
- HTTP `429` indicates rate limits were hit. The response message is `rate limit exceeded`; the UI should explain the remaining conversion allowance.
