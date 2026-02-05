# MCP Authentication Specification

## 1. Protected Resource Discovery
- `GET /.well-known/oauth-protected-resource` returns the RFC9728 payload describing the `/mcp` endpoint, required scope, and discovery metadata URL.
- `GET /.well-known/oauth-protected-resource/mcp` returns the same document but with the `resource` field explicitly built from the `/mcp` path.
- The backend includes the metadata URL in `WWW-Authenticate` when `/mcp` replies 401 so clients can discover it automatically.

## 2. Authorization Server Discovery
- `GET /.well-known/oauth-authorization-server` returns `AuthorizationServerMetadata` (issuer, auth/token endpoints, JWKS URI, supported scopes/claims).
- `GET /.well-known/openid-configuration` mirrors the issuer data in standard OIDC naming so clients can use Firebase’s OAuth2 endpoints.

## 3. MCP Registration Handshake
- `POST /register` (JSON-RPC) responds with MCP version/capabilities plus the backend info needed for inspectors to proceed without hitting 404.
- No authentication required; used by agents (inspector or frontend) as their first step.

## 4. `/mcp` Authentication Behavior
- `POST /mcp` requires authentication. Unauthenticated calls receive `401 Unauthorized` plus headers:
  ```
  WWW-Authenticate: Bearer realm="Toolsworx Backend",
    resource_metadata="https://<host>/.well-known/oauth-protected-resource"
  ```
- Response body is JSON: `{"error":"Unauthorized","message":"..."}`.
- Clients must fetch the metadata URL before retrying with credentials.

## 5. Authentication Methods
1. **Firebase JWT (OAuth2)**
   - Use discovery endpoints to learn issuer, authorization/token endpoints, and JWKS URI.
   - Obtain a scoped Firebase JWT and send `Authorization: Bearer <token>` when talking to `/mcp`.
2. **API Key (preferred for frontend)**
   - Frontend generates/saves API keys into Firebase.
   - Include either `Authorization: ApiKey <key>` or `X-API-Key: <key>` on `/mcp` requests.
   - Backend validates via `FirebaseService.apiKeyExists(...)` and sets an `ApiKeyAuthenticationToken` with `ROLE_API_KEY`.
   - Rate limiter treats API-key-authenticated traffic as “authenticated”.

## 6. Frontend Responsibilities
- Manage API keys within Firebase where the backend expects to find them (enabled keys).
- Hit `/register` to get MCP metadata before `/mcp`.
- On receiving a 401 from `/mcp`, parse the `WWW-Authenticate` header and fetch the `resource_metadata` URL if needed, then retry with the API key (or Firebase JWT).
- Ensure the API key is sent consistently, as described above.

## 7. Notes
- CORS configuration already allows frontend origins.
- The rate limiter bypasses unlimited mode when the `toolsworx.rate-limit.allow-unlimited` flag is true but still classifies API-key sessions as authenticated for quota decisions.
