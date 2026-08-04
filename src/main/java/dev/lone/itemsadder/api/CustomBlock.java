package dev.lone.itemsadder.api;

import com.siberanka.itemsengine.ItemsEngineProvider;
import com.siberanka.itemsengine.RegistryIdResolver;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.ItemStack;

/** ItemsAdder-compatible custom block wrapper backed by CraftEngine. */
@SuppressWarnings("unused")
public class CustomBlock extends CustomStack {
    private Block block;

    protected CustomBlock() {}

    private CustomBlock(String namespacedId, ItemStack itemStack, Block block) {
        super(namespacedId, itemStack);
        this.block = block;
    }

    public static Set<String> getNamespacedIdsInRegistry() {
        return ItemsEngineProvider.bridge().blockIds();
    }

    public static boolean isInRegistry(String namespacedId) {
        return resolveId(namespacedId) != null;
    }

    public static CustomBlock getInstance(String namespacedID) {
        String resolved = resolveId(namespacedID);
        if (resolved == null) {
            return null;
        }
        return new CustomBlock(
                resolved, ItemsEngineProvider.bridge().buildItem(resolved, 1), null);
    }

    public static CustomBlock byItemStack(ItemStack itemStack) {
        String id = ItemsEngineProvider.bridge().itemId(itemStack);
        return id == null || !isInRegistry(id) ? null : new CustomBlock(id, itemStack, null);
    }

    public static CustomBlock place(String namespacedID, Location location) {
        CustomBlock custom = getInstance(namespacedID);
        return custom == null ? null : custom.place(location);
    }

    public static CustomBlock byAlreadyPlaced(Block block) {
        String id = ItemsEngineProvider.bridge().blockId(block);
        return id == null
                ? null
                : new CustomBlock(id, ItemsEngineProvider.bridge().buildItem(id, 1), block);
    }

    public static boolean remove(Location location) {
        return location != null && location.getWorld() != null
                && ItemsEngineProvider.bridge().removeBlock(location.getBlock());
    }

    public BlockData generateBlockData() {
        return ItemsEngineProvider.bridge().blockData(namespacedId);
    }

    public BlockData getBaseBlockData() {
        return block == null ? generateBlockData() : block.getBlockData();
    }

    public static BlockData getBaseBlockData(String namespacedId) {
        String resolved = resolveId(namespacedId);
        return resolved == null ? null : ItemsEngineProvider.bridge().blockData(resolved);
    }

    public Block getBlock() {
        return block;
    }

    public boolean isPlaced() {
        return block != null && namespacedId.equals(ItemsEngineProvider.bridge().blockId(block));
    }

    public CustomBlock place(Location location) {
        if (!ItemsEngineProvider.bridge().placeBlock(namespacedId, location)) {
            return null;
        }
        block = location.getBlock();
        return this;
    }

    public boolean remove() {
        if (block == null || !ItemsEngineProvider.bridge().removeBlock(block)) {
            return false;
        }
        block = null;
        return true;
    }

    public boolean playBreakEffect() { return false; }
    public static boolean playBreakEffect(Block block) { return false; }
    public boolean playBreakSound() { return false; }
    public static boolean playBreakSound(Block block) { return false; }
    public boolean playBreakParticles() { return false; }
    public static boolean playBreakParticles(Block block) { return false; }
    public boolean playPlaceSound() { return false; }
    public static boolean playPlaceSound(Block block) { return false; }

    public List<ItemStack> getLoot(boolean includeSelfBlock) {
        return block == null ? List.of() : getLoot(block, null, includeSelfBlock);
    }

    public List<ItemStack> getLoot() {
        return getLoot(true);
    }

    public List<ItemStack> getLoot(ItemStack tool, boolean includeSelfBlock) {
        return block == null ? List.of() : getLoot(block, tool, includeSelfBlock);
    }

    public static List<ItemStack> getLoot(
            Block block, ItemStack tool, boolean includeSelfBlock) {
        return ItemsEngineProvider.bridge().blockLoot(block, tool, includeSelfBlock);
    }

    public int getOriginalLightLevel() {
        return block == null ? 0 : block.getLightLevel();
    }

    public void setCurrentLightLevel(int lightLevel) {
        // CraftEngine does not expose a stable runtime light mutation API.
    }

    public static class Advanced {
        public Advanced() {}

        public static String getInCustomRegion(Location location) {
            return location == null ? null : ItemsEngineProvider.bridge().blockId(location.getBlock());
        }

        public static void placeInCustomRegion(CustomBlock customBlock, Location location) {
            if (customBlock != null) {
                customBlock.place(location);
            }
        }

        public static boolean placeInCustomRegion(String namespacedId, Location location) {
            String resolved = resolveId(namespacedId);
            return resolved != null && ItemsEngineProvider.bridge().placeBlock(resolved, location);
        }

        public static boolean removeFromCustomRegion(Location location) {
            return CustomBlock.remove(location);
        }

        public static void deleteAllCustomBlocksInChunk(Chunk chunk) {}

        public static void deleteAllCustomBlocksInChunk(
                Chunk chunk, boolean removeBlocks, boolean playEffects) {}

        public static List<Location> getAllBlocksLocationsList(Chunk chunk) {
            return List.of();
        }

        public static Map<Location, String> getAllBlocksLocations(Chunk chunk) {
            return Map.of();
        }

        public static void runActionOnBlocks(
                Chunk chunk, BiConsumer<String, Location> action) {}
    }

    private static String resolveId(String requested) {
        return RegistryIdResolver.resolve(ItemsEngineProvider.bridge().blockIds(), requested);
    }
}
