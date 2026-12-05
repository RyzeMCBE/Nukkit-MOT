package cn.nukkit.utils;

import cn.nukkit.permission.BanList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ExactNameIdentityTest {
    @TempDir Path directory;
    @Test void exactNamesHaveIndependentProfilesAndIds() {
        assertEquals("exact-v1/52797a654d43", ExactNameIdentity.profileKey("RyzeMC"));
        assertEquals("Ryze MC", ExactNameIdentity.nameFromProfileKey(ExactNameIdentity.profileKey("Ryze MC")));
        assertEquals("ryzemc", ExactNameIdentity.nameFromProfileKey(ExactNameIdentity.profileKey("ryzemc")));
        assertThrows(IllegalArgumentException.class, () -> ExactNameIdentity.nameFromProfileKey("exact-v1/ff"));
        assertNotEquals(ExactNameIdentity.profileKey("RyzeMC"), ExactNameIdentity.profileKey("ryzemc"));
        assertNotEquals(ExactNameIdentity.transportId("RyzeMC"), ExactNameIdentity.transportId("RYZEMC"));
        assertNotEquals(ExactNameIdentity.lookupKey("RyzeMC"), ExactNameIdentity.lookupKey("ryzemc"));
        assertNotEquals(ExactNameIdentity.transportId("Ryze MC"), ExactNameIdentity.transportId("Ryze_MC"));
    }
    @Test void dataFilesRemainSeparateOnCaseInsensitiveFilesystems() throws Exception {
        var serializer = new DefaultPlayerDataSerializer(directory.toString());
        String first = ExactNameIdentity.profileKey("RyzeMC"), second = ExactNameIdentity.profileKey("ryzemc");
        try (var out = serializer.write(first, null)) { out.write(41); }
        try (var out = serializer.write(second, null)) { out.write(42); }
        try (var in = serializer.read(first, null).orElseThrow()) { assertEquals(41,in.read()); }
        try (var in = serializer.read(second, null).orElseThrow()) { assertEquals(42,in.read()); }
    }
    @Test void invalidNamesAreRejectedNotNormalized() {
        assertFalse(ExactNameIdentity.valid("RyzeMC "));
        assertFalse(ExactNameIdentity.valid("CONSOLE"));
        assertThrows(IllegalArgumentException.class, () -> ExactNameIdentity.profileKey("../RyzeMC"));
        assertTrue(ExactNameIdentity.valid("Ryze MC"));
    }
    @Test void nameBansKeepCapitalizationAcrossReloads() {
        String path = directory.resolve("bans.json").toString();
        var bans = new BanList(path,true);
        bans.addBan("RyzeMC");
        assertTrue(bans.isBanned("RyzeMC"));
        assertFalse(bans.isBanned("ryzemc"));
        bans = new BanList(path,true);
        bans.load();
        assertTrue(bans.isBanned("RyzeMC"));
        assertFalse(bans.isBanned("RYZEMC"));
        bans.remove("ryzemc");
        assertTrue(bans.isBanned("RyzeMC"));
    }
}
