package cn.nukkit.auth;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Local account authorization is distinct from Minecraft login-chain validation.
 * A provider must validate fresh proof of local account ownership bound to this
 * connection. Never authorize from a name, UUID, IP, or unverified XUID alone.
 * All operations are main-thread only in production.
 */
public final class UnifiedAccountGate {
    private static final boolean ENABLED = Boolean.getBoolean("ryze.unified-name-identity");
    public static final UnifiedAccountGate INSTANCE = new UnifiedAccountGate();

    public record Attempt(String name, UUID accountId, UUID originalId,
                          String verifiedXuid, InetSocketAddress address, String identityKey) {
        public Attempt(String name, UUID accountId, UUID originalId, String verifiedXuid, InetSocketAddress address) {
            this(name, accountId, originalId, verifiedXuid, address, null);
        }
    }

    @FunctionalInterface
    public interface Provider {
        /** Non-blocking; return true only for fresh, connection-bound local authorization. */
        boolean authorize(Attempt attempt);
    }

    private final Map<UUID, Object> active = new HashMap<>();
    private Provider provider;

    public static boolean enabled() { return ENABLED; }

    /** Trusted plugin registration. Closing the handle removes only this provider. */
    public synchronized AutoCloseable install(Provider next) {
        Objects.requireNonNull(next);
        if (provider != null) throw new IllegalStateException("Account provider already installed");
        provider = next;
        return () -> {
            synchronized (this) {
                if (provider == next) provider = null;
            }
        };
    }

    public synchronized boolean authorizeAndReserve(Attempt attempt, Object connection) {
        Objects.requireNonNull(attempt);
        Objects.requireNonNull(connection);
        UUID id = Objects.requireNonNull(attempt.accountId());
        if (provider == null || active.containsKey(id)) return false;
        try {
            if (!provider.authorize(attempt)) return false;
        } catch (RuntimeException unavailable) {
            return false;
        }
        active.put(id, connection);
        return true;
    }

    public synchronized void release(UUID id, Object connection) {
        if (id != null && active.get(id) == connection) active.remove(id);
    }

    public synchronized boolean reserved(UUID id) {
        return active.containsKey(id);
    }

    public synchronized boolean owns(UUID id, Object connection) {
        return id != null && active.get(id) == connection;
    }
}
