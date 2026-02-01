# Toolsworx

Public Spring Boot backend that mirrors the [unified-service](unified-service) Node stack: document/media/audio/image conversions, currency/crypto rate feeds, rate limiting keyed to Firestore, and the same Spring AI MCP tools used by www.toolsworx.com. Everyone can read the repo; no secrets live here.

---

## License

This project is released under the [MIT License](LICENSE).

## What’s inside

- **Document + media conversions** through `FileConversionService` and `UnifiedApiController`. `/file/convert`, `/image/convert`, `/video/convert`, `/audio/filter`, `/filter`, plus `/download`/`/status` partners replay the legacy queue-based workflows.
- **Rate-limited uploads** – controllers forward `x-api-key`, the public key from `application.properties` triggers the default 3/24h limiter, and Firestore’s `apiKeys` collection unlocks authenticated clients/agents. Optional Cloudflare Turnstile tokens (`turnstileToken` or `cf-turnstile-response`) are verified per request.
- **Rates APIs** – `GET /rates/currency` returns ExchangeRate API snapshots (`base_code`, `time_last_update_unix`, `conversion_rates`, `rates[]`) while `GET /rates/crypto` exposes CoinGecko prices (`gecko_prices`, `prices[]`). A scheduled fetcher (configurable via `toolsworx.currency.refresh-ms` and `toolsworx.crypto.refresh-ms`) refreshes each feed and broadcasts updates over WebSocket `/ws/rates` (`/topic/rates/currency` and `/topic/rates/crypto`). The frontend helpers in `docs/api-client.ts`, `docs/currency_client.tsx`, and `docs/crypto_client.tsx` consume that shape.
- **MCP tooling** – Spring AI registers document/audio/video/image tools via `McpToolsConfiguration` and serves them through the streamable HTTP MCP endpoint (`/mcp`) so agents can convert files without hitting REST upload limits.
- **Observability** – Firestore logging, H2 persistence of `ConversionJob`, and scheduled cleanup keep jobs traceable and retriable.

## Configuration

1. Update `src/main/resources/application.properties` before deploying. The only keys exposed here are `NEXT_PUBLIC_CONVERTER_API_KEY` (used by docs clients) and optional `toolsworx.api-keys`/`toolsworx.public-api-key` overrides.
2. `toolsworx.currency.url` and `toolsworx.crypto.gecko.url` point at the ExchangeRate and CoinGecko APIs; these values can be swapped for other free APIs as long as their JSON shape matches `CurrencyRateSnapshot` and `CryptoRateSnapshot`.
3. Cloudflare Turnstile secrets (if used) configure via `toolsworx.turnstile.secret`.

## Running

```bash
mvn test
mvn spring-boot:run

# docker
docker build -t toolsworx-backend -f Dockerfile .
docker run --rm -p 8080:8080 toolsworx-backend

```

Because this environment cannot reach `repo.maven.apache.org` reliably, `mvn test` currently fails to download `com.google.errorprone:error_prone_annotations:2.18.0`. Re-run the command once the network allows Maven to reach that host.

## Endpoints

- `POST /file/convert` – queue document conversions.
- `POST /video/convert` – queue generic media transcodes.
- `POST /audio/filter`  – audio/image filters with job tracking.
- `/{kind}/status/{jobId}` and `/{kind}/download/{jobId}` mirror the unified-service job lifecycle.
- `GET /rates/currency` and `/rates/crypto` return saved rate snapshots.
- `/ws/rates` WebSocket with `/topic/rates/currency` and `/topic/rates/crypto` topics emits the latest snapshots.
- `/mcp` – streamable MCP server for document/audio/video/image converters.

## Actuator health

With `spring-boot-starter-actuator` enabled you now expose `/actuator/health` plus `/actuator/info`. After starting the app locally (`mvn spring-boot:run` or `java -jar target/toolsworx-0.0.1-SNAPSHOT.jar`):

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/info
```

`health` always shows status/details (DB, disk) because `management.endpoint.health.show-details=always`; `info` reports the metadata defined through Spring Boot `info.*` properties or build data.

## Testing

- Controller/service tests cover conversions (`FileConversionServiceTest`, `AudioConversionServiceTest`, etc.), image filter controllers, MCP wiring, and the new `UnifiedApiController`.
- `mvn test` was executed locally, but it still fails to resolve the Firebase dependency noted above. No tests were skipped manually.

## Additional references

- `docs/api-client.ts`, `docs/currency_client.tsx`, and `docs/crypto_client.tsx` show how the UI consumes the `/api` routes.
- `docs/rates.md` lists the expected ExchangeRate and CoinGecko payloads, matching the Java `RatesController`.


