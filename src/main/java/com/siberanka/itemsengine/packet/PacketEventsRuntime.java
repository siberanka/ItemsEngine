package com.siberanka.itemsengine.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.PacketEventsAPI;
import com.github.retrooper.packetevents.settings.PacketEventsSettings;
import com.siberanka.itemsengine.bridge.CraftEngineNetworkTextSupport;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

/** Selects an installed PacketEvents plugin or an isolated, relocated built-in runtime. */
public final class PacketEventsRuntime implements AutoCloseable {
    private static final String EXTERNAL_API_CLASS =
            "com.github.retrooper.packetevents.PacketEvents";
    private static final String BUILTIN_VERSION = "2.13.0";

    private final Object api;
    private final boolean owned;
    private final String provider;
    private final Logger logger;
    private final AtomicBoolean warned = new AtomicBoolean();
    private Object eventManager;
    private Object listenerRegistration;
    private boolean initialized;
    private boolean closed;

    private PacketEventsRuntime(Object api, boolean owned, String provider, Logger logger) {
        this.api = api;
        this.owned = owned;
        this.provider = provider;
        this.logger = logger;
    }

    /** Performs the provider choice and the load phase required by PacketEvents. */
    public static PacketEventsRuntime load(JavaPlugin owner) {
        Logger logger = owner.getLogger();
        Plugin installed = owner.getServer().getPluginManager().getPlugin("packetevents");
        if (installed != null) {
            try {
                ClassLoader loader = installed.getClass().getClassLoader();
                Class<?> entryPoint = Class.forName(EXTERNAL_API_CLASS, true, loader);
                Object api = entryPoint.getMethod("getAPI").invoke(null);
                if (api == null) {
                    throw new IllegalStateException("installed PacketEvents API is not loaded");
                }
                String version = installed.getPluginMeta().getVersion();
                logger.info("Using server PacketEvents " + version + " for packet integration.");
                return new PacketEventsRuntime(api, false, "external@" + version, logger);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
                logger.log(
                        Level.SEVERE,
                        "A server PacketEvents plugin was detected but its API is incompatible; "
                                + "the built-in copy will not be injected beside it.",
                        exception);
                return new PacketEventsRuntime(null, false, "disabled(external-incompatible)", logger);
            }
        }

        try {
            PacketEventsSettings settings = new PacketEventsSettings()
                    .checkForUpdates(false)
                    .debug(false)
                    .reEncodeByDefault(false);
            PacketEventsAPI<Plugin> api = SpigotPacketEventsBuilder.build(owner, settings);
            PacketEvents.setAPI(api);
            api.load();
            logger.info("Using relocated built-in PacketEvents " + BUILTIN_VERSION
                    + " for packet integration.");
            return new PacketEventsRuntime(api, true, "builtin@" + BUILTIN_VERSION, logger);
        } catch (RuntimeException | LinkageError exception) {
            logger.log(Level.SEVERE, "Built-in PacketEvents could not be loaded.", exception);
            return new PacketEventsRuntime(null, false, "disabled(builtin-load-failed)", logger);
        }
    }

    /** Registers the outbound listener before the owned runtime is initialized. */
    public boolean register(CraftEngineNetworkTextSupport support) {
        if (api == null || closed || support.installedSurfaces() == 0) {
            return false;
        }
        try {
            eventManager = invoke(api, "getEventManager");
            Method registrationMethod = Arrays.stream(eventManager.getClass().getMethods())
                    .filter(method -> method.getName().equals("registerListener"))
                    .filter(method -> method.getParameterCount() == 2)
                    .filter(method -> method.getParameterTypes()[0].getSimpleName()
                            .equals("PacketListener"))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchMethodException("PacketListener registration API"));
            Class<?> listenerType = registrationMethod.getParameterTypes()[0];
            Class<?> priorityType = registrationMethod.getParameterTypes()[1];
            Object priority = enumValue(priorityType, "HIGHEST");
            InvocationHandler handler = (proxy, method, arguments) -> {
                if (method.getDeclaringClass() == Object.class) {
                    return objectMethod(proxy, method, arguments);
                }
                if (!method.getName().equals("onPacketSend")
                        || arguments == null
                        || arguments.length != 1) {
                    return method.isDefault()
                            ? InvocationHandler.invokeDefault(proxy, method, arguments)
                            : null;
                }
                rewrite(support, arguments[0]);
                return null;
            };
            Object listener = Proxy.newProxyInstance(
                    listenerType.getClassLoader(), new Class<?>[] {listenerType}, handler);
            listenerRegistration = registrationMethod.invoke(eventManager, listener, priority);
            if (listenerRegistration == null) {
                throw new IllegalStateException("PacketEvents returned no listener registration");
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            logger.log(Level.SEVERE, "PacketEvents listener registration failed closed.", exception);
            listenerRegistration = null;
            eventManager = null;
            return false;
        }
    }

    /** Completes initialization only for the relocated built-in provider. */
    public boolean initialize() {
        if (api == null || closed) {
            return false;
        }
        try {
            if (owned) {
                invoke(api, "init");
            }
            initialized = Boolean.TRUE.equals(invoke(api, "isInitialized"));
            if (!initialized) {
                logger.severe("Selected PacketEvents provider is not initialized.");
            }
            return initialized;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            logger.log(Level.SEVERE, "PacketEvents provider initialization check failed.", exception);
            return false;
        }
    }

    public String provider() {
        return provider;
    }

    public boolean active() {
        return initialized && listenerRegistration != null && !closed;
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        if (eventManager != null && listenerRegistration != null) {
            try {
                Method unregister = Arrays.stream(eventManager.getClass().getMethods())
                        .filter(method -> method.getName().equals("unregisterListener"))
                        .filter(method -> method.getParameterCount() == 1)
                        .findFirst()
                        .orElseThrow(() -> new NoSuchMethodException("listener unregistration API"));
                unregister.invoke(eventManager, listenerRegistration);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                logger.log(Level.WARNING, "PacketEvents listener did not unregister cleanly.", exception);
            }
        }
        listenerRegistration = null;
        eventManager = null;
        if (owned && api != null) {
            try {
                invoke(api, "terminate");
            } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
                logger.log(Level.WARNING, "Built-in PacketEvents did not terminate cleanly.", exception);
            }
        }
        initialized = false;
    }

    private void rewrite(CraftEngineNetworkTextSupport support, Object event) {
        try {
            Object packetType = invoke(event, "getPacketType");
            if (!(packetType instanceof Enum<?> packetEnum)) {
                return;
            }
            Object rawBuffer = invoke(event, "getByteBuf");
            int packetId = ((Number) invoke(event, "getPacketId")).intValue();
            if (support.rewrite(packetEnum.name().toUpperCase(Locale.ROOT), rawBuffer, packetId, logger)) {
                invoke(event, "markForReEncode", false);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            if (warned.compareAndSet(false, true)) {
                logger.log(
                        Level.WARNING,
                        "PacketEvents text rewriting failed closed; the packet was left active.",
                        exception);
            }
        }
    }

    private static Object invoke(Object target, String name, Object... arguments)
            throws ReflectiveOperationException {
        Method method = Arrays.stream(target.getClass().getMethods())
                .filter(candidate -> candidate.getName().equals(name))
                .filter(candidate -> candidate.getParameterCount() == arguments.length)
                .findFirst()
                .orElseThrow(() -> new NoSuchMethodException(name));
        try {
            method.trySetAccessible();
            return method.invoke(target, arguments);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof ReflectiveOperationException reflective) {
                throw reflective;
            }
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException(cause);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> type, String name) {
        if (!type.isEnum()) {
            throw new IllegalArgumentException(type.getName() + " is not an enum");
        }
        return Enum.valueOf((Class<? extends Enum>) type.asSubclass(Enum.class), name);
    }

    private static Object objectMethod(Object proxy, Method method, Object[] arguments) {
        return switch (method.getName()) {
            case "toString" -> "ItemsEnginePacketEventsListener";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> arguments != null && arguments.length == 1 && proxy == arguments[0];
            default -> null;
        };
    }
}
