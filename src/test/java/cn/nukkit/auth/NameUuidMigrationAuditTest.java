package cn.nukkit.auth;

import cn.nukkit.network.encryption.EncryptionUtils;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class NameUuidMigrationAuditTest {
    @Test
    void neverSilentlyMergesExistingProfiles() {
        UUID online = UUID.randomUUID(), orphan = UUID.randomUUID();
        UUID offline = EncryptionUtils.deriveOfflineIdentity("Steve");
        var result = NameUuidMigrationAudit.preview(List.of(
                new NameUuidMigrationAudit.Entry("Steve", online, "XBOX_AUTHED"),
                new NameUuidMigrationAudit.Entry("steve", offline, "OFFLINE"),
                new NameUuidMigrationAudit.Entry("Alex", online, "XBOX_AUTHED")),
                Set.of(online, offline, orphan), Set.of("legacy.dat"), List.of("invalid"));
        assertEquals(Set.of(offline), result.conflictingTargets());
        assertEquals(Set.of(online), result.ambiguousSources());
        assertEquals(Set.of(orphan), result.orphanProfiles());
        assertTrue(result.requiresReview());
    }
}
