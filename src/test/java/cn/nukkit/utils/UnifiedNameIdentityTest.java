package cn.nukkit.utils;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UnifiedNameIdentityTest {
    @Test
    void sameNameUsesSameUuidAcrossAuthenticationModes() {
        LoginChainData online = mock(LoginChainData.class, CALLS_REAL_METHODS);
        LoginChainData offline = mock(LoginChainData.class, CALLS_REAL_METHODS);
        UUID xbox = UUID.randomUUID();
        when(online.isXboxAuthed()).thenReturn(true);
        when(online.getClientUUID()).thenReturn(xbox);
        UUID expected = UUID.nameUUIDFromBytes("OfflinePlayer:steve".getBytes(StandardCharsets.UTF_8));
        assertEquals(expected, online.getClientUUID("Steve", true));
        assertEquals(expected, offline.getClientUUID("STEVE", true));
        assertEquals(expected, offline.getClientUUID("steve", false));
        assertEquals(xbox, online.getClientUUID("Steve", false));
        assertNotEquals(expected, online.getClientUUID("Alex", true));
        assertThrows(IllegalStateException.class, () -> offline.getClientUUID(" ", true));
    }
}
