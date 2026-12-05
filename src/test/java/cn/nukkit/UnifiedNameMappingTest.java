package cn.nukkit;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class UnifiedNameMappingTest {
    @Test
    void refusesCorruptionAndConflictingLegacyMappings() {
        UUID expected = UUID.randomUUID();
        assertTrue(Server.unifiedNameMappingMatches((byte[]) null, expected));
        assertTrue(Server.unifiedNameMappingMatches(
                Server.encodeNameEntry(expected, Server.NameProvenance.OFFLINE), expected));
        assertTrue(Server.unifiedNameMappingMatches(
                Server.encodeNameEntry(expected, Server.NameProvenance.XBOX_AUTHED), expected));
        assertFalse(Server.unifiedNameMappingMatches(
                Server.encodeNameEntry(UUID.randomUUID(), Server.NameProvenance.XBOX_AUTHED), expected));
        assertFalse(Server.unifiedNameMappingMatches(new byte[]{1, 2, 3}, expected));
    }
}
