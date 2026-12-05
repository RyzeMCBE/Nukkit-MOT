package cn.nukkit.auth;

import org.junit.jupiter.api.Test;
import java.net.InetSocketAddress;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class UnifiedAccountGateTest {
    private final UnifiedAccountGate gate = new UnifiedAccountGate();
    private final UUID id = UUID.randomUUID();
    private final UnifiedAccountGate.Attempt attempt =
            new UnifiedAccountGate.Attempt("Steve", id, UUID.randomUUID(), null,
                    new InetSocketAddress("127.0.0.1", 19132));

    @Test
    void missingOrFailingProviderNeverGrantsAccess() throws Exception {
        Object connection = new Object();
        assertFalse(gate.authorizeAndReserve(attempt, connection));
        try (var registration = gate.install(a -> false)) {
            assertFalse(gate.authorizeAndReserve(attempt, connection));
        }
        try (var registration = gate.install(a -> { throw new IllegalStateException(); })) {
            assertFalse(gate.authorizeAndReserve(attempt, connection));
        }
        assertFalse(gate.owns(id, connection));
    }

    @Test
    void duplicateCannotReplaceOwnerOrReleaseItsReservation() throws Exception {
        Object owner = new Object(), duplicate = new Object();
        try (var registration = gate.install(a -> true)) {
            assertTrue(gate.authorizeAndReserve(attempt, owner));
            assertTrue(gate.owns(id, owner));
            assertFalse(gate.authorizeAndReserve(attempt, duplicate));
            gate.release(id, duplicate);
            assertTrue(gate.owns(id, owner));
            gate.release(id, owner);
            assertTrue(gate.authorizeAndReserve(attempt, duplicate));
            gate.release(id, duplicate);
            assertFalse(gate.owns(id, duplicate));
        }
        assertFalse(gate.authorizeAndReserve(attempt, owner));
    }

    @Test
    void providerCannotBeReplacedWithoutUnregistering() throws Exception {
        try (var registration = gate.install(a -> false)) {
            assertThrows(IllegalStateException.class, () -> gate.install(a -> true));
        }
    }
}
