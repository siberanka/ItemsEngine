package com.siberanka.itemsengine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.siberanka.itemsengine.bridge.CraftEngineBridge;
import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.CustomFurniture;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RegistryFacadeResolutionTest {
    private CraftEngineBridge bridge;

    @BeforeEach
    void installBridge() {
        bridge = mock(CraftEngineBridge.class);
        ItemsEngineProvider.install(bridge);
    }

    @AfterEach
    void resetBridge() {
        ItemsEngineProvider.reset();
    }

    @Test
    void blockFacadeCanonicalizesUniqueBareIds() {
        BlockData data = mock(BlockData.class);
        when(bridge.blockIds()).thenReturn(Set.of("demo:ruby_ore"));
        when(bridge.blockData("demo:ruby_ore")).thenReturn(data);

        CustomBlock block = CustomBlock.getInstance("ruby_ore");

        assertNotNull(block);
        assertEquals("demo:ruby_ore", block.getNamespacedID());
        assertEquals(data, block.generateBlockData());
    }

    @Test
    void furnitureFacadeCanonicalizesUniqueBareIdsBeforePlacement() {
        Location location = mock(Location.class);
        Entity entity = mock(Entity.class);
        when(bridge.furnitureIds()).thenReturn(Set.of("demo:chair"));
        when(bridge.placeFurniture("demo:chair", location)).thenReturn(entity);

        CustomFurniture furniture = CustomFurniture.spawnPreciseNonSolid("chair", location);

        assertNotNull(furniture);
        assertEquals("demo:chair", furniture.getNamespacedID());
        assertEquals(entity, furniture.getEntity());
    }

    @Test
    void ambiguousBareFacadeIdsFailClosedWithoutMutation() {
        when(bridge.blockIds()).thenReturn(Set.of("first:ore", "second:ore"));
        when(bridge.furnitureIds()).thenReturn(Set.of("first:chair", "second:chair"));

        assertNull(CustomBlock.getInstance("ore"));
        assertNull(CustomFurniture.spawnPreciseNonSolid("chair", mock(Location.class)));
    }
}
