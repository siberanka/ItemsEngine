package com.siberanka.itemsengine;

import com.siberanka.itemsengine.bridge.CraftEngineBridge;
import com.siberanka.itemsengine.bridge.UnavailableCraftEngineBridge;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/** Static hand-off used by the clean-room ItemsAdder API facade. */
public final class ItemsEngineProvider {
    private static final AtomicBoolean LOADED = new AtomicBoolean();
    private static volatile CraftEngineBridge bridge = UnavailableCraftEngineBridge.INSTANCE;

    private ItemsEngineProvider() {}

    public static CraftEngineBridge bridge() {
        return bridge;
    }

    public static boolean loaded() {
        return LOADED.get() && bridge.available();
    }

    static void install(CraftEngineBridge replacement) {
        bridge = Objects.requireNonNull(replacement, "replacement");
        LOADED.set(false);
    }

    static void markLoaded() {
        LOADED.set(bridge.available());
    }

    static void reset() {
        LOADED.set(false);
        bridge = UnavailableCraftEngineBridge.INSTANCE;
    }
}
