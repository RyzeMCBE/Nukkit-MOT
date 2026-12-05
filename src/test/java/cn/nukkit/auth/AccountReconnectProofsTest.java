package cn.nukkit.auth;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;

class AccountReconnectProofsTest {
    @Test void proofIsBoundToAccountAndKeyAndConsumedOnce() {
        AtomicLong clock = new AtomicLong(100);
        var proofs = new AccountReconnectProofs(clock::get, 45, 2);
        UUID owner = UUID.randomUUID(), other = UUID.randomUUID();
        assertTrue(proofs.issue(owner, "key-owner"));
        assertFalse(proofs.consume(other, "key-owner"));
        assertFalse(proofs.consume(owner, "key-other"));
        assertTrue(proofs.consume(owner, "key-owner"));
        assertFalse(proofs.consume(owner, "key-owner"));
    }

    @Test void proofExpiresAndCapacityIsBounded() {
        AtomicLong clock = new AtomicLong(100);
        var proofs = new AccountReconnectProofs(clock::get, 45, 1);
        UUID owner = UUID.randomUUID(), other = UUID.randomUUID();
        assertFalse(proofs.issue(owner, null));
        assertTrue(proofs.issue(owner, "key-owner"));
        assertFalse(proofs.issue(other, "key-other"));
        clock.set(145);
        assertFalse(proofs.consume(owner, "key-owner"));
        assertTrue(proofs.issue(other, "key-other"));
        proofs.clear();
        assertFalse(proofs.consume(other, "key-other"));
    }
}
