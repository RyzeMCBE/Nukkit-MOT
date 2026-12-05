# Unified name UUID (experimental, direct server)

This is separate from the experimental exact-name branch. Account keys use the existing OfflinePlayer: + Locale.ROOT lowercase UUID formula. The original login-chain identity and XUID remain separate.

The JVM property `-Dryze.unified-name-identity=true` selects this path. It is OFF by default. Install the matching LobbyCore MySQL authentication plugin. Without a provider the gate refuses all connections. Do not activate against production data before audited backups/migration, ownership review and real client tests.

The first connection goes to a separate authentication world using a random temporary UUID, in-memory NBT, no ordinary pre-login/join/quit events, no canonical profile data or rank permissions, and a restricted bootstrap/chunk packet allowlist. /login and /register bypass the normal command map, packet events and raw packet trace logs. The matching LobbyCore validates passwords in MySQL. A successful password check creates a 45-second one-use proof bound to the login-chain key. The client must reconnect without restarting Minecraft and prove possession of the same key on the new secure transport. Clients that rotate their key return to the auth shell; there is no IP/name/device-ID fallback. Test key stability with each client version. This design does not yet promote the same transport connection in place.

Direct RakNet needs encryption; NetherNet needs a proven signaling/transport key binding. Waterdog forwarding is intentionally refused until a separately authenticated forwarding design is implemented. Do not enable on an unprotected proxy backend.

Native profile access requires UUID saves and refuses legacy name files and mismatched/corrupt name-index entries. Existing data must be migrated explicitly; the native/HCF/BetterRanks preview tools are read-only. First registration is denied for known native accounts/OPs; protect existing plugin-only records via reviewed name reservations. Never authorize existing accounts simply by name. Use a separate, disposable world and database for first client tests.

See LobbyCore's authentication test guide. Unit tests cover the UUID derivation, strict name-index checks, shell packet allowlist, proof expiry/replay/capacity and account reservations. Client-level isolation and data persistence are still subject to real integration tests.

## Same-connection profile transition

The trusted LobbyCore plugin now calls `completeInPlace(Player, boolean hub)` after successful MySQL authentication. This reserves the account for the exact live connection, runs pre-login authorization events, detaches the temporary entity from its chunk/world, restores the canonical profile while preserving the runtime entity ID, and publishes the normal login/join lifecycle without another StartGame or transport reconnect. Hub mode starts at the default world spawn and runs LobbyCore's ordinary hotbar initialization. Native saves are suppressed while the profile is being restored. The initial in-place implementation supports destinations in the same dimension; cross-dimension gameplay profile transitions are refused instead of guessing a client state. Legacy reconnect remains available only as an explicit opt-in in the matching plugin. Joint real-client validation is still required.
