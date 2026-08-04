package com.siberanka.itemsengine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.siberanka.itemsengine.bridge.CraftEngineBridge;
import com.siberanka.itemsengine.bridge.ImageMetadata;
import dev.lone.itemsadder.api.CustomStack;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomStackInvariantTest {
    private final FakeBridge bridge = new FakeBridge();

    @BeforeEach
    void installBridge() {
        ItemsEngineProvider.install(bridge);
        ItemsEngineProvider.markLoaded();
    }

    @AfterEach
    void resetBridge() {
        ItemsEngineProvider.reset();
    }

    @Test
    void repeatedBuildsNeverShareMutableItemState() {
        CustomStack first = CustomStack.getInstance("demo:ruby");
        CustomStack second = CustomStack.getInstance("demo:ruby");

        assertNotSame(first.getItemStack(), second.getItemStack());
        first.getItemStack().setAmount(7);

        assertEquals(1, second.getItemStack().getAmount());
        assertEquals(1, bridge.prototype.getAmount(), "authoritative prototype must stay unchanged");
    }

    @Test
    void uniqueBareIdsResolveToCanonicalCraftEngineIdentity() {
        CustomStack custom = CustomStack.getInstance("ruby");

        assertNotNull(custom);
        assertEquals("demo:ruby", custom.getNamespacedID());
        assertEquals("ruby", custom.getId());
    }

    @Test
    void unknownIdsFailClosedWithoutCreatingItems() {
        assertNull(CustomStack.getInstance("demo:missing"));
        assertNull(CustomStack.getInstance("invalid"));
    }

    private static final class FakeBridge implements CraftEngineBridge {
        private final ItemStack prototype = itemStack(1);

        @Override public boolean available() { return true; }
        @Override public String detectedVersion() { return "test"; }
        @Override public void refresh() {}
        @Override public Set<String> itemIds() { return Set.of("demo:ruby"); }
        @Override public Set<String> blockIds() { return Set.of(); }
        @Override public Set<String> furnitureIds() { return Set.of(); }
        @Override public Set<String> imageIds() { return Set.of(); }
        @Override public String itemId(ItemStack itemStack) { return null; }
        @Override public ItemStack buildItem(String namespacedId, int amount) {
            if (!"demo:ruby".equals(namespacedId) || amount < 1) {
                return null;
            }
            ItemStack result = prototype.clone();
            result.setAmount(amount);
            return result;
        }
        @Override public BlockData blockData(String namespacedId) { return null; }
        @Override public String blockId(Block block) { return null; }
        @Override public boolean placeBlock(String namespacedId, Location location) { return false; }
        @Override public boolean removeBlock(Block block) { return false; }
        @Override public List<ItemStack> blockLoot(Block block, ItemStack tool, boolean includeSelf) { return List.of(); }
        @Override public boolean isFurniture(Entity entity) { return false; }
        @Override public String furnitureId(Entity entity) { return null; }
        @Override public Entity placeFurniture(String namespacedId, Location location) { return null; }
        @Override public boolean removeFurniture(Entity entity, boolean dropLoot) { return false; }
        @Override public String imageText(String namespacedId) { return null; }
        @Override public Component imageComponent(String namespacedId) { return null; }
        @Override public ImageMetadata imageMetadata(String namespacedId) { return null; }
        @Override public String pixelOffset(int pixels) { return null; }

        private static ItemStack itemStack(int initialAmount) {
            AtomicInteger amount = new AtomicInteger(initialAmount);
            ItemStack stack = mock(ItemStack.class);
            when(stack.getAmount()).thenAnswer(ignored -> amount.get());
            doAnswer(invocation -> {
                amount.set(invocation.getArgument(0));
                return null;
            }).when(stack).setAmount(org.mockito.ArgumentMatchers.anyInt());
            when(stack.clone()).thenAnswer(ignored -> itemStack(amount.get()));
            return stack;
        }
    }
}
