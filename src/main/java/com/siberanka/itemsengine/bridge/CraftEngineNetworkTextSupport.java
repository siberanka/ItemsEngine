package com.siberanka.itemsengine.bridge;

import com.siberanka.itemsengine.placeholder.ItemsAdderText;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.plugin.Plugin;

/**
 * Applies ItemsAdder-compatible syntax to PacketEvents' outbound raw packet buffers by using
 * CraftEngine's version-aware component codecs.
 */
public final class CraftEngineNetworkTextSupport implements AutoCloseable {
    private static final int MAX_TEXT_LENGTH = 32_768;
    private static final Pattern ANGLE_TAG = Pattern.compile("<([^<>]{1,512})>");
    private static final Set<String> SIMPLE_COMPONENT_PACKETS = Set.of(
            "ClientboundSystemChatPacket",
            "ClientboundSetActionBarTextPacket",
            "ClientboundSetTitleTextPacket",
            "ClientboundSetSubtitleTextPacket");
    private static final Set<String> SAFE_TAG_NAMES = Set.of(
            "black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple",
            "gold", "gray", "dark_gray", "blue", "green", "aqua", "red", "light_purple",
            "yellow", "white", "reset", "i", "italic", "b", "bold", "u", "underlined",
            "st", "strikethrough", "obf", "obfuscated", "font", "shadow", "image", "shift");
    private static final Set<String> TARGET_PACKETS = Set.of(
            "ClientboundSystemChatPacket",
            "ClientboundSetActionBarTextPacket",
            "ClientboundSetTitleTextPacket",
            "ClientboundSetSubtitleTextPacket",
            "ClientboundOpenScreenPacket",
            "ClientboundTabListPacket",
            "ClientboundSetScorePacket",
            "ClientboundSetObjectivePacket",
            "ClientboundSetPlayerTeamPacket",
            "ClientboundBossEventPacket",
            "ClientboundPlayerInfoUpdatePacket",
            "ClientboundPlayerChatPacket");

    private final RuntimeAdapter adapter;
    private final AtomicBoolean warned = new AtomicBoolean();
    private volatile boolean closed;

    private CraftEngineNetworkTextSupport(RuntimeAdapter adapter) {
        this.adapter = adapter;
    }

    /** Creates a bounded packet transformer and returns a no-op-safe lifecycle handle. */
    public static CraftEngineNetworkTextSupport create(
            Plugin craftEngine, CraftEngineBridge bridge, Logger logger) {
        try {
            ClassLoader loader = craftEngine.getClass().getClassLoader();
            RuntimeAdapter adapter = new RuntimeAdapter(loader, bridge);
            return new CraftEngineNetworkTextSupport(adapter);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            logger.log(
                    Level.WARNING,
                    "CraftEngine does not expose the verified component-codec layout; "
                            + "global inline replacement is disabled.",
                    exception);
            return new CraftEngineNetworkTextSupport(null);
        }
    }

    public int installedSurfaces() {
        return adapter == null || closed ? 0 : TARGET_PACKETS.size();
    }

    /** Rewrites a PacketEvents raw buffer in place and reports whether bytes changed. */
    public boolean rewrite(String packetName, Object rawBuffer, int packetId, Logger logger) {
        if (closed || adapter == null || rawBuffer == null) {
            return false;
        }
        String craftEnginePacket = craftEnginePacketName(packetName);
        if (craftEnginePacket == null) {
            return false;
        }
        try {
            return adapter.rewrite(craftEnginePacket, rawBuffer, packetId);
        } catch (RuntimeException | LinkageError exception) {
            if (warned.compareAndSet(false, true)) {
                logger.log(
                        Level.WARNING,
                        "ItemsAdder network text compatibility failed closed; "
                                + "the original packet remains active.",
                        exception);
            }
            return false;
        }
    }

    static String craftEnginePacketName(String packetName) {
        return switch (packetName) {
            case "SYSTEM_CHAT_MESSAGE" -> "ClientboundSystemChatPacket";
            case "ACTION_BAR" -> "ClientboundSetActionBarTextPacket";
            case "SET_TITLE_TEXT" -> "ClientboundSetTitleTextPacket";
            case "SET_TITLE_SUBTITLE" -> "ClientboundSetSubtitleTextPacket";
            case "OPEN_WINDOW" -> "ClientboundOpenScreenPacket";
            case "PLAYER_LIST_HEADER_AND_FOOTER" -> "ClientboundTabListPacket";
            case "UPDATE_SCORE" -> "ClientboundSetScorePacket";
            case "SCOREBOARD_OBJECTIVE" -> "ClientboundSetObjectivePacket";
            case "TEAMS" -> "ClientboundSetPlayerTeamPacket";
            case "BOSS_BAR" -> "ClientboundBossEventPacket";
            case "PLAYER_INFO_UPDATE" -> "ClientboundPlayerInfoUpdatePacket";
            case "CHAT_MESSAGE" -> "ClientboundPlayerChatPacket";
            default -> null;
        };
    }

    @Override
    public void close() {
        closed = true;
    }

    private static final class RuntimeAdapter {
        private final CraftEngineBridge bridge;
        private final Class<?> adventureHelper;
        private final Class<?> componentUtils;
        private final Class<?> componentProvider;
        private final Class<?> networkContext;
        private final Class<?> playerInfoActionClass;
        private final Object playerInfoActionProxy;
        private final Object playerInfoDisplayNameAction;
        private final Object playerInfoEntryBuilderProxy;
        private final Object playerInfoEntryProxy;
        private final Object playerInfoReaderProxy;
        private final Object playerInfoWriterProxy;
        private final Class<?> packetUtils;
        private final Constructor<?> friendlyBufferConstructor;
        private final boolean team26;

        private RuntimeAdapter(ClassLoader loader, CraftEngineBridge bridge)
                throws ClassNotFoundException, ReflectiveOperationException {
            this.bridge = bridge;
            adventureHelper = Class.forName(
                    "net.momirealms.craftengine.core.util.AdventureHelper", true, loader);
            componentUtils = Class.forName(
                    "net.momirealms.craftengine.bukkit.util.ComponentUtils", true, loader);
            componentProvider = Class.forName(
                    "net.momirealms.craftengine.core.plugin.text.component.ComponentProvider",
                    true,
                    loader);
            networkContext = Class.forName(
                    "net.momirealms.craftengine.core.plugin.context.NetworkTextReplaceContext",
                    true,
                    loader);
            Class<?> versionHelper = Class.forName(
                    "net.momirealms.craftengine.core.util.VersionHelper", true, loader);
            Field team26Field = versionHelper.getField("isOrAbove26_2");
            team26 = team26Field.getBoolean(null);
            packetUtils = Class.forName(
                    "net.momirealms.craftengine.bukkit.util.PacketUtils", true, loader);
            Class<?> byteBufClass = Class.forName("io.netty.buffer.ByteBuf", true, loader);
            Class<?> friendlyBufferClass = Class.forName(
                    "net.momirealms.craftengine.core.util.FriendlyByteBuf", true, loader);
            friendlyBufferConstructor = friendlyBufferClass.getConstructor(byteBufClass);
            String playerInfoProxyName = "net.momirealms.craftengine.proxy.minecraft.network.protocol."
                    + "game.ClientboundPlayerInfoUpdatePacketProxy$";
            Class<?> actionProxyClass = Class.forName(playerInfoProxyName + "ActionProxy", true, loader);
            playerInfoActionClass = (Class<?>) actionProxyClass.getField("CLASS").get(null);
            playerInfoActionProxy = actionProxyClass.getField("INSTANCE").get(null);
            playerInfoDisplayNameAction = actionProxyClass.getField("UPDATE_DISPLAY_NAME").get(null);
            Class<?> entryBuilderProxyClass = Class.forName(
                    playerInfoProxyName + "EntryBuilderProxy", true, loader);
            playerInfoEntryBuilderProxy = entryBuilderProxyClass.getField("INSTANCE").get(null);
            Class<?> entryProxyClass = Class.forName(playerInfoProxyName + "EntryProxy", true, loader);
            playerInfoEntryProxy = entryProxyClass.getField("INSTANCE").get(null);
            Class<?> readerProxyClass = Class.forName(
                    playerInfoProxyName + "ActionProxy$ReaderProxy", true, loader);
            playerInfoReaderProxy = readerProxyClass.getField("INSTANCE").get(null);
            Class<?> writerProxyClass = Class.forName(
                    playerInfoProxyName + "ActionProxy$WriterProxy", true, loader);
            playerInfoWriterProxy = writerProxyClass.getField("INSTANCE").get(null);
        }

        private boolean rewrite(String packet, Object rawBuffer, int packetId) {
            Object buffer;
            try {
                buffer = friendlyBufferConstructor.newInstance(rawBuffer);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Could not wrap PacketEvents' raw buffer", exception);
            }
            int initialReader = (Integer) ReflectionSupport.invokeInstance(buffer, "readerIndex");
            if ("ClientboundPlayerInfoUpdatePacket".equals(packet)) {
                try {
                    return rewritePlayerInfo(buffer, packetId);
                } finally {
                    ReflectionSupport.invokeInstance(buffer, "readerIndex", initialReader);
                }
            }
            List<TagSpan> spans = new ArrayList<>(3);
            try {
                locate(packet, buffer, spans);
                boolean changed = false;
                for (TagSpan span : spans) {
                    Object transformed = transformTag(span.tag());
                    if (transformed != span.tag()) {
                        span.transformed(transformed);
                        changed = true;
                    }
                }
                if (changed) {
                    for (int index = spans.size() - 1; index >= 0; index--) {
                        TagSpan span = spans.get(index);
                        if (span.transformed() != null) {
                            replaceTag(buffer, span);
                        }
                    }
                }
                return changed;
            } finally {
                ReflectionSupport.invokeInstance(buffer, "readerIndex", initialReader);
            }
        }

        private boolean rewritePlayerInfo(Object buffer, int packetId) {
            Object actions = ReflectionSupport.invokeInstance(
                    buffer, "readEnumSet", playerInfoActionClass);
            if (!(actions instanceof Set<?> actionSet)
                    || !actionSet.contains(playerInfoDisplayNameAction)) {
                return false;
            }
            int entryCount = readVarInt(buffer);
            if (entryCount < 0 || entryCount > 4096) {
                throw new IllegalArgumentException("Invalid player-info entry count");
            }
            List<Object> entries = new ArrayList<>(entryCount);
            Object nmsBuffer = ReflectionSupport.invokeStatic(
                    packetUtils, "ensureNMSFriendlyByteBuf", buffer);
            for (int index = 0; index < entryCount; index++) {
                Object profileId = ReflectionSupport.invokeInstance(buffer, "readUUID");
                Object builder = ReflectionSupport.invokeInstance(
                        playerInfoEntryBuilderProxy, "newInstance", profileId);
                for (Object action : actionSet) {
                    Object reader = ReflectionSupport.invokeInstance(
                            playerInfoActionProxy, "getReader", action);
                    ReflectionSupport.invokeInstance(
                            playerInfoReaderProxy, "read$1", reader, builder, nmsBuffer);
                }
                entries.add(ReflectionSupport.invokeInstance(
                        playerInfoEntryBuilderProxy, "build", builder));
            }

            boolean changed = false;
            for (Object entry : entries) {
                Object minecraftComponent = ReflectionSupport.invokeInstance(
                        playerInfoEntryProxy, "getDisplayName", entry);
                if (minecraftComponent == null) {
                    continue;
                }
                String json = (String) ReflectionSupport.invokeStatic(
                        componentUtils, "minecraftToJson", minecraftComponent);
                Object component = ReflectionSupport.invokeStatic(
                        adventureHelper, "jsonToComponent", json);
                Object transformed = transformComponent(component);
                if (transformed == component) {
                    continue;
                }
                Object replacement = ReflectionSupport.invokeStatic(
                        componentUtils, "adventureToMinecraft", transformed);
                ReflectionSupport.invokeInstance(
                        playerInfoEntryProxy, "setDisplayName", entry, replacement);
                changed = true;
            }
            if (!changed) {
                return false;
            }

            ReflectionSupport.invokeInstance(buffer, "clear");
            ReflectionSupport.invokeInstance(buffer, "writeVarInt", packetId);
            ReflectionSupport.invokeInstance(buffer, "writeEnumSet", actions, playerInfoActionClass);
            ReflectionSupport.invokeInstance(buffer, "writeVarInt", entries.size());
            nmsBuffer = ReflectionSupport.invokeStatic(packetUtils, "ensureNMSFriendlyByteBuf", buffer);
            for (Object entry : entries) {
                Object profileId = ReflectionSupport.invokeInstance(
                        playerInfoEntryProxy, "getProfileId", entry);
                ReflectionSupport.invokeInstance(buffer, "writeUUID", profileId);
                for (Object action : actionSet) {
                    Object writer = ReflectionSupport.invokeInstance(
                            playerInfoActionProxy, "getWriter", action);
                    ReflectionSupport.invokeInstance(
                            playerInfoWriterProxy, "write$1", writer, nmsBuffer, entry);
                }
            }
            return true;
        }

        private void locate(String packet, Object buffer, List<TagSpan> spans) {
            if (SIMPLE_COMPONENT_PACKETS.contains(packet)) {
                addTag(buffer, spans);
                return;
            }
            switch (packet) {
                case "ClientboundOpenScreenPacket" -> {
                    readVarInt(buffer);
                    readVarInt(buffer);
                    addTag(buffer, spans);
                }
                case "ClientboundTabListPacket" -> {
                    addTag(buffer, spans);
                    addTag(buffer, spans);
                }
                case "ClientboundSetScorePacket" -> locateScore(buffer, spans);
                case "ClientboundSetObjectivePacket" -> locateObjective(buffer, spans);
                case "ClientboundSetPlayerTeamPacket" -> locateTeam(buffer, spans);
                case "ClientboundBossEventPacket" -> locateBossBar(buffer, spans);
                case "ClientboundPlayerChatPacket" -> locatePlayerChat(buffer, spans);
                default -> {
                    // No-op: an unknown packet is always delegated untouched.
                }
            }
        }

        private void locateScore(Object buffer, List<TagSpan> spans) {
            readUtf(buffer);
            readUtf(buffer);
            readVarInt(buffer);
            if (readBoolean(buffer)) {
                addTag(buffer, spans);
            }
            if (!readBoolean(buffer)) {
                return;
            }
            int format = readVarInt(buffer);
            if (format == 1) {
                readNbt(buffer);
            } else if (format == 2) {
                addTag(buffer, spans);
            }
        }

        private void locateObjective(Object buffer, List<TagSpan> spans) {
            readUtf(buffer);
            int mode = readByte(buffer);
            if (mode != 0 && mode != 2) {
                return;
            }
            addTag(buffer, spans);
            readVarInt(buffer);
            if (!readBoolean(buffer)) {
                return;
            }
            int format = readVarInt(buffer);
            if (format == 1) {
                readNbt(buffer);
            } else if (format == 2) {
                addTag(buffer, spans);
            }
        }

        private void locateTeam(Object buffer, List<TagSpan> spans) {
            readUtf(buffer);
            int method = readByte(buffer);
            if (method != 0 && method != 2) {
                return;
            }
            addTag(buffer, spans);
            if (team26) {
                addTag(buffer, spans);
                addTag(buffer, spans);
                return;
            }
            readByte(buffer);
            readVarInt(buffer);
            readVarInt(buffer);
            readVarInt(buffer);
            addTag(buffer, spans);
            addTag(buffer, spans);
        }

        private void locateBossBar(Object buffer, List<TagSpan> spans) {
            ReflectionSupport.invokeInstance(buffer, "readUUID");
            int action = readVarInt(buffer);
            if (action == 0 || action == 3) {
                addTag(buffer, spans);
            }
        }

        private void locatePlayerChat(Object buffer, List<TagSpan> spans) {
            readVarInt(buffer); // global index on both supported 1.21.11/26.2 bounds
            ReflectionSupport.invokeInstance(buffer, "readUUID");
            readVarInt(buffer);
            if (readBoolean(buffer)) {
                ReflectionSupport.invokeInstance(buffer, "skipBytes", 256);
            }
            ReflectionSupport.invokeInstance(buffer, "readUtf", 256);
            ReflectionSupport.invokeInstance(buffer, "readInstant");
            ReflectionSupport.invokeInstance(buffer, "readLong");
            int lastSeen = readVarInt(buffer);
            if (lastSeen < 0 || lastSeen > 20) {
                throw new IllegalArgumentException("Invalid last-seen message count");
            }
            for (int index = 0; index < lastSeen; index++) {
                if (readVarInt(buffer) == 0) {
                    ReflectionSupport.invokeInstance(buffer, "skipBytes", 256);
                }
            }
            if (readBoolean(buffer)) {
                addTag(buffer, spans);
            }
            int filter = readVarInt(buffer);
            if (filter == 2) {
                ReflectionSupport.invokeInstance(buffer, "readBitSet");
            }
            readVarInt(buffer);
            addTag(buffer, spans);
            if (readBoolean(buffer)) {
                addTag(buffer, spans);
            }
        }

        private Object transformTag(Object tag) {
            Object component = ReflectionSupport.invokeStatic(adventureHelper, "tagToComponent", tag);
            Object transformed = transformComponent(component);
            return transformed == component
                    ? tag
                    : ReflectionSupport.invokeStatic(adventureHelper, "componentToTag", transformed);
        }

        private Object transformComponent(Object component) {
            String plain = (String) ReflectionSupport.invokeStatic(
                    adventureHelper, "plainTextContent", component);
            if (plain == null || plain.isEmpty() || plain.length() > MAX_TEXT_LENGTH
                    || (plain.indexOf(':') < 0 && plain.indexOf('<') < 0)) {
                return component;
            }
            Map<String, String> replacements = new LinkedHashMap<>(
                    ItemsAdderText.networkReplacements(bridge, plain));
            String safeFullText = safeMiniMessage(plain, replacements);
            if (safeFullText != null && Boolean.TRUE.equals(ReflectionSupport.invokeStatic(
                    adventureHelper, "isPureTextComponent", component))) {
                replacements.clear();
                replacements.put(plain, safeFullText);
            }
            if (replacements.isEmpty()) {
                return component;
            }
            Map<String, Object> providers = new LinkedHashMap<>();
            replacements.forEach((token, replacement) -> providers.put(
                    token,
                    ReflectionSupport.invokeStatic(componentProvider, "miniMessage", replacement)));
            Object context = ReflectionSupport.invokeStatic(networkContext, "of", (Object) null);
            Object replaced = ReflectionSupport.invokeStatic(
                    adventureHelper, "replaceText", component, providers, context);
            return replaced;
        }

        private String safeMiniMessage(String plain, Map<String, String> replacements) {
            if (plain.indexOf('<') < 0) {
                return null;
            }
            String normalized = plain;
            for (Map.Entry<String, String> entry : replacements.entrySet()) {
                normalized = normalized.replace(entry.getKey(), entry.getValue());
            }
            Matcher matcher = ANGLE_TAG.matcher(normalized);
            boolean found = false;
            int cursor = 0;
            while (matcher.find()) {
                if (matcher.start() < cursor) {
                    return null;
                }
                found = true;
                String body = matcher.group(1).trim();
                String name = body;
                int separator = body.indexOf(':');
                if (separator >= 0) {
                    name = body.substring(0, separator);
                }
                while (name.startsWith("!") || name.startsWith("/")) {
                    name = name.substring(1);
                }
                String normalizedName = name.toLowerCase(Locale.ROOT);
                if (!(normalizedName.matches("#[0-9a-f]{6}")
                        || SAFE_TAG_NAMES.contains(normalizedName))) {
                    return null;
                }
                cursor = matcher.end();
            }
            return found ? normalized : null;
        }

        private static void addTag(Object buffer, List<TagSpan> spans) {
            int start = (Integer) ReflectionSupport.invokeInstance(buffer, "readerIndex");
            Object tag = readNbt(buffer);
            int end = (Integer) ReflectionSupport.invokeInstance(buffer, "readerIndex");
            if (tag != null) {
                spans.add(new TagSpan(start, end, tag));
            }
        }

        private static void replaceTag(Object buffer, TagSpan span) {
            int writerIndex = (Integer) ReflectionSupport.invokeInstance(buffer, "writerIndex");
            byte[] prefix = new byte[span.start()];
            byte[] suffix = new byte[writerIndex - span.end()];
            ReflectionSupport.invokeInstance(buffer, "getBytes", 0, prefix);
            ReflectionSupport.invokeInstance(buffer, "getBytes", span.end(), suffix);
            ReflectionSupport.invokeInstance(buffer, "clear");
            ReflectionSupport.invokeInstance(buffer, "writeBytes", prefix);
            ReflectionSupport.invokeInstance(buffer, "writeNbt", span.transformed(), false);
            ReflectionSupport.invokeInstance(buffer, "writeBytes", suffix);
        }

        private static Object readNbt(Object buffer) {
            return ReflectionSupport.invokeInstance(buffer, "readNbt", false);
        }

        private static int readVarInt(Object buffer) {
            return (Integer) ReflectionSupport.invokeInstance(buffer, "readVarInt");
        }

        private static int readByte(Object buffer) {
            return ((Byte) ReflectionSupport.invokeInstance(buffer, "readByte")).intValue();
        }

        private static boolean readBoolean(Object buffer) {
            return (Boolean) ReflectionSupport.invokeInstance(buffer, "readBoolean");
        }

        private static String readUtf(Object buffer) {
            return (String) ReflectionSupport.invokeInstance(buffer, "readUtf");
        }
    }

    private static final class TagSpan {
        private final int start;
        private final int end;
        private final Object tag;
        private Object transformed;

        private TagSpan(int start, int end, Object tag) {
            this.start = start;
            this.end = end;
            this.tag = tag;
        }

        private int start() {
            return start;
        }

        private int end() {
            return end;
        }

        private Object tag() {
            return tag;
        }

        private Object transformed() {
            return transformed;
        }

        private void transformed(Object value) {
            transformed = value;
        }
    }

}
