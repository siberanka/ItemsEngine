package com.siberanka.itemsengine.bridge;

import com.siberanka.itemsengine.placeholder.ItemsAdderText;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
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
 * Extends CraftEngine's own version-aware text packet handlers with ItemsAdder syntax.
 * The wrapper changes only text components and always delegates packet ownership to CraftEngine.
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

    private final Object listenerArray;
    private final Constructor<?> holderConstructor;
    private final List<Registration> registrations;
    private final AtomicBoolean warned = new AtomicBoolean();
    private volatile boolean closed;

    private CraftEngineNetworkTextSupport(
            Object listenerArray,
            Constructor<?> holderConstructor,
            List<Registration> registrations) {
        this.listenerArray = listenerArray;
        this.holderConstructor = holderConstructor;
        this.registrations = registrations;
    }

    /** Installs bounded wrappers and returns a no-op-safe handle for lifecycle cleanup. */
    public static CraftEngineNetworkTextSupport install(
            Plugin craftEngine, CraftEngineBridge bridge, Logger logger) {
        try {
            ClassLoader loader = craftEngine.getClass().getClassLoader();
            Class<?> managerClass = Class.forName(
                    "net.momirealms.craftengine.bukkit.plugin.network.BukkitNetworkManager",
                    true,
                    loader);
            Class<?> holderClass = Class.forName(
                    "net.momirealms.craftengine.core.plugin.network.listener."
                            + "ByteBufferPacketListenerHolder",
                    true,
                    loader);
            Class<?> listenerClass = Class.forName(
                    "net.momirealms.craftengine.core.plugin.network.listener.ByteBufferPacketListener",
                    true,
                    loader);
            Field listenersField = managerClass.getDeclaredField("s2cPlayPacketListeners");
            listenersField.trySetAccessible();
            Object listenerArray = listenersField.get(null);
            Method idMethod = holderClass.getMethod("id");
            Method listenerMethod = holderClass.getMethod("listener");
            Constructor<?> holderConstructor = holderClass.getConstructor(String.class, listenerClass);
            RuntimeAdapter adapter = new RuntimeAdapter(loader, bridge);
            List<Registration> registrations = new ArrayList<>();

            for (int index = 0; index < Array.getLength(listenerArray); index++) {
                Object holder = Array.get(listenerArray, index);
                if (holder == null) {
                    continue;
                }
                String id = (String) idMethod.invoke(holder);
                if (!TARGET_PACKETS.contains(id)) {
                    continue;
                }
                Object original = listenerMethod.invoke(holder);
                InvocationHandler handler = (proxy, method, arguments) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return objectMethod(proxy, method, arguments);
                    }
                    if (!"onPacketSend".equals(method.getName())
                            || arguments == null
                            || arguments.length != 2) {
                        return invokeOriginal(original, method, arguments);
                    }
                    CraftEngineNetworkTextSupport owner = Holder.CURRENT.get();
                    if (owner == null || owner.closed) {
                        return invokeOriginal(original, method, arguments);
                    }
                    try {
                        adapter.rewrite(id, arguments[0], arguments[1]);
                    } catch (RuntimeException | LinkageError exception) {
                        if (owner.warned.compareAndSet(false, true)) {
                            logger.log(
                                    Level.WARNING,
                                    "ItemsAdder network text compatibility failed closed; "
                                            + "CraftEngine's original packet handler remains active.",
                                    exception);
                        }
                    }
                    return invokeOriginal(original, method, arguments);
                };
                Object wrapper = Proxy.newProxyInstance(loader, new Class<?>[] {listenerClass}, handler);
                Object wrappedHolder = holderConstructor.newInstance(id, wrapper);
                Array.set(listenerArray, index, wrappedHolder);
                registrations.add(new Registration(index, holder, wrappedHolder));
            }

            CraftEngineNetworkTextSupport support = new CraftEngineNetworkTextSupport(
                    listenerArray, holderConstructor, List.copyOf(registrations));
            Holder.CURRENT.set(support);
            logger.info("ItemsAdder network text compatibility enabled for "
                    + registrations.size() + " CraftEngine packet surfaces.");
            return support;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            logger.log(
                    Level.WARNING,
                    "CraftEngine does not expose the verified packet-listener layout; "
                            + "global inline replacement is disabled.",
                    exception);
            return new CraftEngineNetworkTextSupport(null, null, List.of());
        }
    }

    public int installedSurfaces() {
        return registrations.size();
    }

    @Override
    public void close() {
        closed = true;
        if (listenerArray != null && holderConstructor != null) {
            for (Registration registration : registrations) {
                if (Array.get(listenerArray, registration.index()) == registration.wrapper()) {
                    Array.set(listenerArray, registration.index(), registration.originalHolder());
                }
            }
        }
        Holder.CURRENT.compareAndSet(this, null);
    }

    private static Object objectMethod(Object proxy, Method method, Object[] arguments) {
        return switch (method.getName()) {
            case "toString" -> "ItemsEngineNetworkTextListener";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == arguments[0];
            default -> null;
        };
    }

    private static Object invokeOriginal(Object original, Method method, Object[] arguments)
            throws Throwable {
        try {
            return method.invoke(original, arguments);
        } catch (InvocationTargetException exception) {
            throw exception.getCause();
        }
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

        private void rewrite(String packet, Object user, Object event) {
            Object buffer = ReflectionSupport.invokeInstance(event, "getBuffer");
            int initialReader = (Integer) ReflectionSupport.invokeInstance(buffer, "readerIndex");
            if ("ClientboundPlayerInfoUpdatePacket".equals(packet)) {
                try {
                    rewritePlayerInfo(buffer, user, event);
                } finally {
                    ReflectionSupport.invokeInstance(buffer, "readerIndex", initialReader);
                }
                return;
            }
            List<TagSpan> spans = new ArrayList<>(3);
            try {
                locate(packet, buffer, spans);
                boolean changed = false;
                for (TagSpan span : spans) {
                    Object transformed = transformTag(span.tag(), user);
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
                    ReflectionSupport.invokeInstance(event, "setChanged", true);
                }
            } finally {
                ReflectionSupport.invokeInstance(buffer, "readerIndex", initialReader);
            }
        }

        private void rewritePlayerInfo(Object buffer, Object user, Object event) {
            Object actions = ReflectionSupport.invokeInstance(
                    buffer, "readEnumSet", playerInfoActionClass);
            if (!(actions instanceof Set<?> actionSet)
                    || !actionSet.contains(playerInfoDisplayNameAction)) {
                return;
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
                Object transformed = transformComponent(component, user);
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
                return;
            }

            ReflectionSupport.invokeInstance(event, "setChanged", true);
            ReflectionSupport.invokeInstance(buffer, "clear");
            ReflectionSupport.invokeInstance(
                    buffer, "writeVarInt", ReflectionSupport.invokeInstance(event, "packetID"));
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

        private Object transformTag(Object tag, Object user) {
            Object component = ReflectionSupport.invokeStatic(adventureHelper, "tagToComponent", tag);
            Object transformed = transformComponent(component, user);
            return transformed == component
                    ? tag
                    : ReflectionSupport.invokeStatic(adventureHelper, "componentToTag", transformed);
        }

        private Object transformComponent(Object component, Object user) {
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
            Object context = ReflectionSupport.invokeStatic(networkContext, "of", user);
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

    private record Registration(int index, Object originalHolder, Object wrapper) {}

    private static final class Holder {
        private static final java.util.concurrent.atomic.AtomicReference<
                        CraftEngineNetworkTextSupport>
                CURRENT = new java.util.concurrent.atomic.AtomicReference<>();

        private Holder() {}
    }
}
