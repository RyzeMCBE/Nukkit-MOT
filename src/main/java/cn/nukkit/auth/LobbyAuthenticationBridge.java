package cn.nukkit.auth;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.level.Level;
import cn.nukkit.network.encryption.EncryptionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Experimental direct-server authentication shell. All methods are called on the game thread.
 * The temporary player never owns the canonical account. After password verification the
 * client must reconnect and prove possession of the same key before the real profile is opened.
 */
public final class LobbyAuthenticationBridge {
    private static LobbyAuthenticationBridge instance;
    private final Level level;
    private final BiConsumer<Player, String> commands;
    private final Consumer<Player> joined, disconnected;
    private final Map<Player, Long> stages = new IdentityHashMap<>();
    private final AccountReconnectProofs proofs = new AccountReconnectProofs(System::nanoTime,
            TimeUnit.SECONDS.toNanos(45), 1024);
    private AutoCloseable registration;
    private LobbyAuthenticationBridge(Level level, BiConsumer<Player, String> commands,
                                      Consumer<Player> joined, Consumer<Player> disconnected) {
        this.level = level; this.commands = commands; this.joined = joined; this.disconnected = disconnected;
    }

    public static AutoCloseable install(String world, BiConsumer<Player, String> commands,
                                        Consumer<Player> joined, Consumer<Player> disconnected) {
        Server server = Server.getInstance();
        if (!server.isPrimaryThread() || !UnifiedAccountGate.enabled() || server.isWaterdogCapable()
                || instance != null || !server.savePlayerDataByUuid || !server.shouldSavePlayerData())
            throw new IllegalStateException("Unified auth requires direct Nukkit, UUID saves and game thread");
        Level level = server.getLevelByName(world);
        if (level == null || level == server.getDefaultLevel() || !level.getPlayers().isEmpty())
            throw new IllegalStateException("Use a separate, loaded, empty authentication world");
        var bridge = new LobbyAuthenticationBridge(level, Objects.requireNonNull(commands),
                Objects.requireNonNull(joined), Objects.requireNonNull(disconnected));
        bridge.registration = UnifiedAccountGate.INSTANCE.install(attempt ->
                bridge.proofs.consume(attempt.accountId(), attempt.identityKey()));
        instance = bridge;
        return () -> {
            if (instance != bridge) return;
            instance = null;
            bridge.proofs.clear();
            bridge.registration.close();
            for (Player p : List.copyOf(bridge.stages.keySet()))
                p.close("", "Authentication unavailable");
            bridge.stages.clear();
        };
    }

    public static boolean isAuthWorld(Level level) {
        return instance != null && level == instance.level;
    }

    public static Level begin(Player player, UUID accountId) {
        var bridge = instance;
        if (bridge == null || bridge.stages.size() >= 64 || UnifiedAccountGate.INSTANCE.reserved(accountId)
                || !player.hasSecureLocalAccountTransport()
                || player.getServer().getLevelByName(bridge.level.getName()) != bridge.level) return null;
        bridge.stages.put(player, System.nanoTime() + TimeUnit.MINUTES.toNanos(2));
        return bridge.level;
    }

    public static boolean validStage(Player player) {
        var bridge = instance;
        if (bridge == null) return false;
        Long deadline = bridge.stages.get(player);
        return deadline != null && System.nanoTime() - deadline < 0
                && player.getServer().getLevelByName(bridge.level.getName()) == bridge.level;
    }

    public static void joined(Player player) {
        var bridge = instance;
        if (bridge != null && validStage(player)) {
            try { bridge.joined.accept(player); }
            catch (RuntimeException failure) { player.close("", "Authentication unavailable"); }
        }
    }

    public static void command(Player player, String input) {
        var bridge = instance;
        if (bridge == null || !validStage(player) || !isCredentialCommand(input)) return;
        try { bridge.commands.accept(player, input); }
        catch (RuntimeException failure) { player.close("", "Authentication unavailable"); }
    }

    public static boolean isCredentialCommand(String input) {
        if (input == null) return false;
        String value = input.stripLeading();
        if (value.startsWith("/")) value = value.substring(1);
        int end = 0;
        while (end < value.length() && !Character.isWhitespace(value.charAt(end))) end++;
        String command = value.substring(0, end).toLowerCase(Locale.ROOT);
        int colon = command.lastIndexOf(':');
        if (colon >= 0) command = command.substring(colon + 1);
        return command.equals("login") || command.equals("register");
    }

    /** Called only by the installed trusted plugin after successful MySQL verification. */
    public static boolean complete(Player player) {
        var bridge = instance;
        if (bridge == null || !player.getServer().isPrimaryThread() || !validStage(player)
                || !player.isConnected() || !player.isAuthStaging() || !player.hasSecureLocalAccountTransport()) return false;
        UUID id = EncryptionUtils.deriveOfflineIdentity(player.getName());
        if (UnifiedAccountGate.INSTANCE.reserved(id)) return false;
        String key = player.getLoginChainData().getIdentityPublicKey();
        if (!bridge.proofs.issue(id, key)) return false;
        player.close("", "Autenticado. Vuelve a conectar en 45 segundos sin cerrar Minecraft.");
        return true;
    }

    public static void leave(Player player) {
        var bridge = instance;
        if (bridge != null && bridge.stages.remove(player) != null) {
            try { bridge.disconnected.accept(player); } catch (RuntimeException ignored) {}
        }
    }
}
