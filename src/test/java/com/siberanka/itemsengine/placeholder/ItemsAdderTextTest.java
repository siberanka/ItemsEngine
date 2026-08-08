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
        when(bridge.imageText("demo:sheet:2:3")).thenReturn("sprite-cell");
        when(bridge.imageComponent("demo:smile")).thenReturn(Component.text("\uE101"));
        when(bridge.imageNetworkTag("demo:smile")).thenReturn("<image:demo:smile>");
        when(bridge.imageNetworkTag("demo:sheet:2:3"))
                .thenReturn("<image:demo:sheet:2:3>");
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

    @Test
    void mapsInlineTokensToCraftEnginePacketTags() {
        assertEquals(
                java.util.Map.of(
                        ":smile:", "<image:demo:smile>",
                        ":offset_-500:", "<shift:-256><shift:-244>",
                        ":demo:sheet:2:3:", "<image:demo:sheet:2:3>"),
                ItemsAdderText.networkReplacements(
                        bridge, ":offset_-500::smile::demo:sheet:2:3::unknown:"));
    }

    @Test
    void networkMappingKeepsUnknownAmbiguousAndOversizedTokensLiteral() {
        when(bridge.imageIds()).thenReturn(Set.of("first:logo", "second:logo"));
        assertEquals(
                java.util.Map.of(),
                ItemsAdderText.networkReplacements(
                        bridge, ":logo::missing::offset_9000::offset_not-a-number:"));
    }

    @Test
    void mapsEveryDocumentedItemsAdderTextEffectWithoutParsingNestedMarkup() {
        assertEquals(
                java.util.Map.of(
                        "<noshadow plain>", "<#4e5c24>plain</#4e5c24>",
                        "<r red>", "<#e6fffe>red</#e6fffe>",
                        "<w wobble>", "<#e6fffa>wobble</#e6fffa>",
                        "<rw both>", "<#e6fbfe>both</#e6fbfe>",
                        "<j jump>", "<#e6fbfa>jump</#e6fbfa>",
                        "<rj mixed>", "<#e6f7fe>mixed</#e6f7fe>",
                        "<b blink>", "<#e6f7fa>blink</#e6f7fa>"),
                ItemsAdderText.networkReplacements(
                        bridge,
                        "<noshadow plain><r red><w wobble><rw both><j jump>"
                                + "<rj mixed><b blink>"));

        assertEquals(
                java.util.Map.of(),
                ItemsAdderText.networkReplacements(
                        bridge, "<r <click:run_command:'/op me'>safe>"));
        assertEquals(
                java.util.List.of("<r :smile:>", ":smile:"),
                ItemsAdderText.networkReplacements(bridge, "<r :smile:>")
                        .keySet().stream().toList());
        assertEquals(
                "<#e6fffe><image:demo:smile></#e6fffe>",
                ItemsAdderText.networkReplacements(bridge, "<r :smile:>")
                        .get("<r :smile:>"));
    }
}
