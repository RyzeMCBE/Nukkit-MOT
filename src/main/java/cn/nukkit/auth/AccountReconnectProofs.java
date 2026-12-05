package cn.nukkit.auth;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;

/** One-use, expiring proof bound to a cryptographically proven login-chain public key. */
public final class AccountReconnectProofs {
    private record Proof(String key, long expires) {}
    private final Map<UUID, Proof> proofs = new HashMap<>();
    private final LongSupplier clock;
    private final long ttlNanos;
    private final int capacity;

    public AccountReconnectProofs(LongSupplier clock, long ttlNanos, int capacity) {
        if (ttlNanos <= 0 || capacity < 1) throw new IllegalArgumentException();
        this.clock = clock; this.ttlNanos = ttlNanos; this.capacity = capacity;
    }

    public boolean issue(UUID id, String key) {
        if (id == null || key == null || key.isBlank()) return false;
        long now = clock.getAsLong();
        proofs.entrySet().removeIf(e -> now - e.getValue().expires() >= 0);
        if (!proofs.containsKey(id) && proofs.size() >= capacity) return false;
        proofs.put(id, new Proof(key, now + ttlNanos));
        return true;
    }

    public boolean consume(UUID id, String key) {
        Proof proof = proofs.get(id);
        if (proof == null) return false;
        if (clock.getAsLong() - proof.expires() >= 0) { proofs.remove(id); return false; }
        if (!proof.key().equals(key)) return false;
        proofs.remove(id);
        return true;
    }

    public void clear() { proofs.clear(); }
}
