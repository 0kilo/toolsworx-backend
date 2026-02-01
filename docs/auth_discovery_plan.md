# Task Plan: MCP authorization discovery

## Goal
Implement the MCP authorization discovery requirements from the draft basic authorization spec (2024-11-05/2025-11-25) by providing protected resource metadata, well-known discovery endpoints, and WWW-Authenticate headers so clients can locate the authorization server and prove access.

## Phases
- [x] Phase 1: Plan and study the MCP authorization spec
- [x] Phase 2: Model the metadata structures and configuration contract
- [x] Phase 3: Wire up the controller/service/entry points for discovery
- [x] Phase 4: Verify behaviors and document any gaps

## Key Questions
1. Which metadata fields does RFC9728 expect inside the well-known document?
2. How do we expose the metadata URL to clients during 401/403 responses?
3. What configuration should drive the default Firebase authorization server details?

## Decisions Made
- Use `toolsworx.auth.discovery` properties to parameterize the metadata document and realm.
- Expose `/.well-known/oauth-protected-resource` for metadata plus a header-based discovery mechanism.

## Errors Encountered
- None yet.

## Status
**Complete** - authorization discovery implementation ready for review.
