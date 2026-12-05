package cn.nukkit;

import cn.nukkit.auth.LobbyAuthenticationBridge;
import cn.nukkit.network.protocol.ProtocolInfo;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthenticationShellTest {
    @Test void onlyBootstrapAndChunkPacketsAreAllowed() {
        assertTrue(Player.isAuthenticationShellPacket(ProtocolInfo.toNewProtocolID(ProtocolInfo.REQUEST_CHUNK_RADIUS_PACKET)));
        assertTrue(Player.isAuthenticationShellPacket(ProtocolInfo.toNewProtocolID(ProtocolInfo.SET_LOCAL_PLAYER_AS_INITIALIZED_PACKET)));
        assertTrue(Player.isAuthenticationShellPacket(ProtocolInfo.toNewProtocolID(ProtocolInfo.SUB_CHUNK_REQUEST_PACKET)));
        assertFalse(Player.isAuthenticationShellPacket(ProtocolInfo.toNewProtocolID(ProtocolInfo.MOVE_PLAYER_PACKET)));
        assertFalse(Player.isAuthenticationShellPacket(ProtocolInfo.toNewProtocolID(ProtocolInfo.INVENTORY_TRANSACTION_PACKET)));
        assertFalse(Player.isAuthenticationShellPacket(ProtocolInfo.toNewProtocolID(ProtocolInfo.PLAYER_AUTH_INPUT_PACKET)));
        assertFalse(Player.isAuthenticationShellPacket(ProtocolInfo.toNewProtocolID(ProtocolInfo.COMMAND_REQUEST_PACKET)));
        assertFalse(Player.isAuthenticationShellPacket(ProtocolInfo.toNewProtocolID(ProtocolInfo.TEXT_PACKET)));
    }

    @Test void credentialCommandsAreRecognizedWithoutNormalDispatch() {
        assertTrue(LobbyAuthenticationBridge.isCredentialCommand("/login example-password"));
        assertTrue(LobbyAuthenticationBridge.isCredentialCommand("/LobbyCore:Register example-password example-password"));
        assertFalse(LobbyAuthenticationBridge.isCredentialCommand("/op someone"));
        assertFalse(LobbyAuthenticationBridge.isCredentialCommand("/loginother example-password"));
        assertFalse(LobbyAuthenticationBridge.isCredentialCommand(null));
    }
}
