package cn.nukkit.utils;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.UUID;

/** Exact name is the account key. The UUID is only an adapter for wire/API compatibility. */
public final class ExactNameIdentity {
    private static final boolean ENABLED = Boolean.getBoolean("ryze.exact-name-identity");
    private ExactNameIdentity() {}
    public static boolean enabled() { return ENABLED; }

    public static boolean valid(String name) {
        if (name == null || name.isBlank() || !name.equals(name.strip())
                || name.equalsIgnoreCase("console") || name.equalsIgnoreCase("rcon")
                || !StandardCharsets.UTF_8.newEncoder().canEncode(name)
                || name.getBytes(StandardCharsets.UTF_8).length > 100) return false;
        return name.codePoints().noneMatch(cp -> Character.isISOControl(cp)
                || Character.getType(cp) == Character.FORMAT || cp == 167
                || cp == '.' || cp == '/' || cp == 92 || cp == ':' || cp == '#');
    }
    public static String requireValid(String name) {
        if (!valid(name)) throw new IllegalArgumentException("Invalid exact account name");
        return name;
    }
    public static UUID transportId(String name) {
        return UUID.nameUUIDFromBytes(("RyzeExactName:v1:" + requireValid(name)).getBytes(StandardCharsets.UTF_8));
    }
    /** Hex is injective over valid UTF-8 names and safe on case-insensitive filesystems. */
    public static String profileKey(String name) {
        return "exact-v1/" + HexFormat.of().formatHex(requireValid(name).getBytes(StandardCharsets.UTF_8));
    }
    public static boolean isProfileKey(String key) {
        return key != null && key.matches("exact-v1/(?:[0-9a-f]{2}){1,100}");
    }
    public static String nameFromProfileKey(String key) {
        if (!isProfileKey(key)) throw new IllegalArgumentException("Invalid profile key");
        String name = new String(HexFormat.of().parseHex(key.substring("exact-v1/".length())), StandardCharsets.UTF_8);
        if (!profileKey(name).equals(key)) throw new IllegalArgumentException("Noncanonical profile key");
        return name;
    }
    public static String lookupKey(String name) {
        return "\0ryze-name-v1:" + requireValid(name);
    }
    public static String reverseKey(UUID id) {
        return "\0ryze-id-v1:" + id;
    }
}
