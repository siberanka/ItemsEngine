package com.siberanka.itemsengine.placeholder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.siberanka.itemsengine.bridge.CraftEngineBridge;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ItemsAdderTextTest {
    private CraftEngineBridge bridge;

    @BeforeEach
    void setUp() {
        bridge = mock(CraftEngineBridge.class);
        when(bridge.imageIds()).thenReturn(Set.of("demo:smile", "demo:logo"));
        when(bridge.imageText("demo:smile")).thenReturn("\uE101");
        when(bridge.imageText("demo:logo")).thenReturn("\uE102");
        when(bridge.imageComponent("demo:smile")).thenReturn(Component.text("\uE101"));
        when(bridge.pixelOffset(-16)).thenReturn("\uF801");
        when(bridge.pixelOffset(16)).thenReturn("\uF802");
    }

    @Test
    void resolvesNamespacedAndUniqueBareImageNames() {
        assertEquals("\uE101", ItemsAdderText.imagePlaceholder(bridge, "demo:smile"));
        assertEquals("\uE101", ItemsAdderText.imagePlaceholder(bridge, "smile"));
        assertNull(ItemsAdderText.imagePlaceholder(bridge, "missing"));
    }

    @Test
    void resolvesPositiveAndNegativePixelOffsets() {
        assertEquals("\uF801", ItemsAdderText.imagePlaceholder(bridge, "offset_-16"));
        assertEquals("\uF802", ItemsAdderText.imagePlaceholder(bridge, "offset_16"));
        assertNull(ItemsAdderText.imagePlaceholder(bridge, "offset_not-a-number"));
    }

    @Test
    void replacesInlineImagesAndOffsetsWithoutDestroyingUnknownTokens() {
        assertEquals(
                "A\uF801\uE101:unknown:B",
                ItemsAdderText.replaceInline(bridge, "A:offset_-16::smile::unknown:B"));
    }

    @Test
    void replacesInlineImagesAndOffsetsInsideAdventureComponents() {
        Component result = ItemsAdderText.replaceInline(
                bridge, Component.text("A:offset_-16::smile::unknown:B"));
        assertEquals(
                "A\uF801\uE101:unknown:B",
                PlainTextComponentSerializer.plainText().serialize(result));
    }

    @Test
    void ambiguousBareNamesFailClosed() {
        when(bridge.imageIds()).thenReturn(Set.of("first:logo", "second:logo"));
        assertNull(ItemsAdderText.resolveImageId(bridge, "logo"));
        assertEquals(":logo:", ItemsAdderText.replaceInline(bridge, ":logo:"));
    }

    @Test
    void resolvesExactCraftEngineSpriteCellWithoutExpandingTheRegistry() {
        when(bridge.imageIds()).thenReturn(Set.of("demo:sheet"));
        when(bridge.imageText("demo:sheet:2:3")).thenReturn("sprite-cell");

        assertEquals("sprite-cell", ItemsAdderText.imagePlaceholder(bridge, "demo:sheet:2:3"));
        assertEquals("sprite-cell", ItemsAdderText.replaceInline(bridge, ":demo:sheet:2:3:"));
    }
}
