package com.siberanka.itemsengine.packet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.siberanka.itemsengine.bridge.CraftEngineNetworkTextSupport;
import java.lang.reflect.Constructor;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class PacketEventsRuntimeTest {
    @Test
    void externalListenerUsesDefaultAdapterAndRewritesRawSendEvent() throws Exception {
        TestApi api = new TestApi();
        Logger logger = Logger.getLogger("PacketEventsRuntimeTest");
        PacketEventsRuntime runtime = runtime(api, logger);
        CraftEngineNetworkTextSupport support = mock(CraftEngineNetworkTextSupport.class);
        Object rawBuffer = new Object();
        when(support.installedSurfaces()).thenReturn(12);
        when(support.rewrite("SYSTEM_CHAT_MESSAGE", rawBuffer, 42, logger)).thenReturn(true);

        assertTrue(runtime.register(support));
        assertTrue(runtime.initialize());
        assertTrue(runtime.active());
        PacketSendEvent event = new PacketSendEvent(rawBuffer);
        api.eventManager.listener.onPacketSend(event);

        verify(support).rewrite("SYSTEM_CHAT_MESSAGE", rawBuffer, 42, logger);
        assertFalse(event.reEncode);
        runtime.close();
        assertSame(api.eventManager.registration, api.eventManager.unregistered);
        assertFalse(runtime.active());
    }

    private static PacketEventsRuntime runtime(Object api, Logger logger) throws Exception {
        Constructor<PacketEventsRuntime> constructor = PacketEventsRuntime.class
                .getDeclaredConstructor(Object.class, boolean.class, String.class, Logger.class);
        constructor.trySetAccessible();
        return constructor.newInstance(api, false, "external@test", logger);
    }

    public static final class TestApi {
        private final EventManager eventManager = new EventManager();

        public EventManager getEventManager() {
            return eventManager;
        }

        public boolean isInitialized() {
            return true;
        }
    }

    public static final class EventManager {
        private final PacketListenerCommon registration = new PacketListenerCommon();
        private PacketListener listener;
        private PacketListenerCommon unregistered;

        public PacketListenerCommon registerListener(
                PacketListener listener, PacketListenerPriority priority) {
            this.listener = listener;
            PacketListenerCommon adapted = listener.asAbstract(priority);
            return adapted == null ? null : registration;
        }

        public void unregisterListener(PacketListenerCommon listener) {
            unregistered = listener;
        }
    }

    public interface PacketListener {
        default PacketListenerCommon asAbstract(PacketListenerPriority priority) {
            return new PacketListenerCommon();
        }

        default void onPacketSend(PacketSendEvent event) {}
    }

    public enum PacketListenerPriority {
        HIGHEST
    }

    public static final class PacketListenerCommon {}

    public enum PacketType {
        SYSTEM_CHAT_MESSAGE
    }

    public static final class PacketSendEvent {
        private final Object rawBuffer;
        private boolean reEncode = true;

        private PacketSendEvent(Object rawBuffer) {
            this.rawBuffer = rawBuffer;
        }

        public PacketType getPacketType() {
            return PacketType.SYSTEM_CHAT_MESSAGE;
        }

        public Object getByteBuf() {
            return rawBuffer;
        }

        public int getPacketId() {
            return 42;
        }

        public void markForReEncode(boolean value) {
            reEncode = value;
        }
    }
}
