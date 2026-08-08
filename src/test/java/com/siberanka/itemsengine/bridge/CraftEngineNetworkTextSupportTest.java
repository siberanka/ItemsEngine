package com.siberanka.itemsengine.bridge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Map;
import org.junit.jupiter.api.Test;

class CraftEngineNetworkTextSupportTest {
    @Test
    void mapsEverySupportedPacketEventsSurface() {
        Map<String, String> expected = Map.ofEntries(
                Map.entry("SYSTEM_CHAT_MESSAGE", "ClientboundSystemChatPacket"),
                Map.entry("ACTION_BAR", "ClientboundSetActionBarTextPacket"),
                Map.entry("SET_TITLE_TEXT", "ClientboundSetTitleTextPacket"),
                Map.entry("SET_TITLE_SUBTITLE", "ClientboundSetSubtitleTextPacket"),
                Map.entry("OPEN_WINDOW", "ClientboundOpenScreenPacket"),
                Map.entry("PLAYER_LIST_HEADER_AND_FOOTER", "ClientboundTabListPacket"),
                Map.entry("UPDATE_SCORE", "ClientboundSetScorePacket"),
                Map.entry("SCOREBOARD_OBJECTIVE", "ClientboundSetObjectivePacket"),
                Map.entry("TEAMS", "ClientboundSetPlayerTeamPacket"),
                Map.entry("BOSS_BAR", "ClientboundBossEventPacket"),
                Map.entry("PLAYER_INFO_UPDATE", "ClientboundPlayerInfoUpdatePacket"),
                Map.entry("CHAT_MESSAGE", "ClientboundPlayerChatPacket"));

        expected.forEach((packetEvents, craftEngine) -> assertEquals(
                craftEngine,
                CraftEngineNetworkTextSupport.craftEnginePacketName(packetEvents)));
        assertNull(CraftEngineNetworkTextSupport.craftEnginePacketName("UNKNOWN_FUTURE_PACKET"));
    }
}
