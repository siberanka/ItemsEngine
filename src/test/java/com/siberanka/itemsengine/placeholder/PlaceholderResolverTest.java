package com.siberanka.itemsengine.placeholder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.siberanka.itemsengine.bridge.CraftEngineBridge;
import com.siberanka.itemsengine.bridge.ImageMetadata;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlaceholderResolverTest {
    private PlaceholderResolver resolver;

    @BeforeEach
    void setUp() {
        CraftEngineBridge bridge = mock(CraftEngineBridge.class);
        when(bridge.detectedVersion()).thenReturn("26.7.4");
        when(bridge.itemIds()).thenReturn(Set.of("demo:ruby", "demo:wand"));
        when(bridge.blockIds()).thenReturn(Set.of("demo:ruby_block"));
        when(bridge.furnitureIds()).thenReturn(Set.of("demo:chair"));
        when(bridge.imageIds()).thenReturn(Set.of("demo:smile"));
        when(bridge.imageText("demo:smile")).thenReturn("\uE101");
        when(bridge.imageMetadata("demo:smile"))
                .thenReturn(new ImageMetadata(0xE101, 12, 10, 1, 1, "demo:ui", "smile.png"));
        resolver = new PlaceholderResolver(bridge, "1.1.0");
        resolver.refresh();
    }

    @Test
    void exposesStableRegistryInformation() {
        assertEquals("1.1.0", resolver.itemsAdder(null, "version"));
        assertEquals("26.7.4", resolver.itemsAdder(null, "craftengine_version"));
        assertEquals("2", resolver.itemsAdder(null, "items_count"));
        assertEquals("demo:ruby,demo:wand", resolver.itemsAdder(null, "item_ids"));
        assertEquals("true", resolver.itemsAdder(null, "block_exists_demo:ruby_block"));
        assertEquals("false", resolver.itemsAdder(null, "block_exists_demo:missing"));
    }

    @Test
    void exposesCraftEngineImageMetadataAndFormattingControls() {
        assertEquals("\uE101", resolver.itemsAdder(null, "image_unicode_demo:smile"));
        assertEquals("57601", resolver.itemsAdder(null, "image_codepoint_demo:smile"));
        assertEquals("12", resolver.itemsAdder(null, "image_height_demo:smile"));
        assertEquals("demo:ui", resolver.itemsAdder(null, "image_font_demo:smile"));
        assertEquals("\n", resolver.itemsAdder(null, "newline"));
        assertEquals(" ", resolver.itemsAdder(null, "space"));
        assertNull(resolver.itemsAdder(null, "not_a_real_placeholder"));
    }
}
