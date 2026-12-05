# Unified name UUID (development only)

This is separate from the experimental exact-name branch. Account keys are case-insensitive and use the existing OfflinePlayer: + Locale.ROOT lowercase UUID formula. Original login-chain credentials are preserved separately.

The JVM property `-Dryze.unified-name-identity=true` selects the new path. It is OFF by default. When selected, all connections require a trusted local authorization provider before the canonical UUID is assigned, pre-login events run or native profile data is read. No provider is implemented here: enabling the flag alone rejects every connection. Do not enable on production. Do not install an allow-all provider or authorize by name, IP, UUID or XUID alone.

The provider must verify fresh, connection-bound proof; an asynchronous authentication flow or isolated authentication lobby must be implemented and tested before enabling. The stock client cannot be assumed to accept /login commands before StartGame. Passwords must not appear in raw packet logs or public chat. Existing account names (including operators) must be protected before first registration. For Waterdog deployments a separate trusted forwarding and backend isolation design is required.

Native profile access requires save-player-data-by-uuid and refuses legacy name files and mismatched name-index entries. This is not a complete data migration: back up and audit all native files, XUID/name provenance, HCF references, BetterRanks records and OP/ban/whitelist lists before enabling. Do not automatically merge profiles solely because their names match.

Tests cover the identity derivation and the reservation gate. Full real-client integration, protocol compatibility, failure/timeout behavior and the authentication UI are still required.
