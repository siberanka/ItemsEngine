package dev.lone.itemsadder.api;

import com.siberanka.itemsengine.ItemsEngineProvider;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/** Legacy ItemsAdder API entry point delegated to CraftEngine-backed wrappers. */
@SuppressWarnings({"deprecation", "unused"})
public class ItemsAdder {
    public ItemsAdder() {}

    @Deprecated
    public static boolean areItemsLoaded() {
        return ItemsEngineProvider.loaded();
    }

    @Deprecated
    public static boolean isCustomItem(ItemStack itemStack) {
        return CustomStack.byItemStack(itemStack) != null;
    }

    @Deprecated
    public static boolean isCustomItem(String customItemName) {
        return CustomStack.isInRegistry(customItemName);
    }

    @Deprecated
    public static ItemStack getCustomItem(String namespacedId) {
        CustomStack custom = CustomStack.getInstance(namespacedId);
        return custom == null ? null : custom.getItemStack();
    }

    @Deprecated
    public static void placeCustomBlock(Location location, ItemStack itemStack) {
        CustomBlock custom = CustomBlock.byItemStack(itemStack);
        if (custom != null) {
            custom.place(location);
        }
    }

    @Deprecated
    public static void removeCustomBlock(Location location) {
        CustomBlock.remove(location);
    }

    @Deprecated
    public static ItemStack getCustomBlockByFaces(
            Material material, HashMap<BlockFace, Boolean> blockFaces) {
        return null;
    }

    @Deprecated
    public static boolean isCustomBlock(Block block) {
        return CustomBlock.byAlreadyPlaced(block) != null;
    }

    @Deprecated
    public static List<ItemStack> getCustomBlockLoot(Block block, boolean includeSelfBlock) {
        return CustomBlock.getLoot(block, null, includeSelfBlock);
    }

    @Deprecated
    public static List<ItemStack> getCustomBlockLoot(Block block) {
        return getCustomBlockLoot(block, true);
    }

    @Deprecated
    public static List<ItemStack> getCustomBlockLoot(
            Block block, ItemStack tool, boolean includeSelfBlock) {
        return CustomBlock.getLoot(block, tool, includeSelfBlock);
    }

    @Deprecated
    public static void placeCustomCrop(Location location, ItemStack seed) {
        String id = ItemsEngineProvider.bridge().itemId(seed);
        if (id != null) {
            CustomCrop.place(id, location);
        }
    }

    @Deprecated
    public static boolean isCustomCrop(Block block) {
        return CustomCrop.byAlreadyPlaced(block) != null;
    }

    @Deprecated
    public static String getCustomSeedNameFromCrop(Block block) {
        CustomCrop crop = CustomCrop.byAlreadyPlaced(block);
        return crop == null || crop.getSeed() == null ? null : crop.getSeed().getNamespacedID();
    }

    @Deprecated
    public static ItemStack getCustomBlock(Block block) {
        CustomBlock custom = CustomBlock.byAlreadyPlaced(block);
        return custom == null ? null : custom.getItemStack();
    }

    @Deprecated
    public static boolean matchCustomItemName(ItemStack itemStack, String namespacedId) {
        CustomStack custom = CustomStack.byItemStack(itemStack);
        return custom != null && custom.getNamespacedID().equals(namespacedId);
    }

    @Deprecated
    public static boolean isFurniture(Entity entity) {
        return ItemsEngineProvider.bridge().isFurniture(entity);
    }

    @Deprecated
    public static String getCustomItemName(ItemStack itemStack) {
        CustomStack custom = CustomStack.byItemStack(itemStack);
        return custom == null ? null : custom.getId();
    }

    @Deprecated
    public static int getCustomItemUsages(ItemStack itemStack) {
        CustomStack custom = CustomStack.byItemStack(itemStack);
        return custom == null ? -999 : custom.getUsages();
    }

    @Deprecated
    public static ItemStack setCustomItemDurability(ItemStack itemStack, int durability) {
        CustomStack custom = CustomStack.byItemStack(itemStack);
        if (custom == null) {
            return itemStack;
        }
        custom.setDurability(durability);
        return custom.getItemStack();
    }

    @Deprecated
    public static ItemStack setCustomItemMaxDurability(ItemStack itemStack, int maxDurability) {
        CustomStack custom = CustomStack.byItemStack(itemStack);
        if (custom == null) {
            return itemStack;
        }
        custom.setMaxDurability(maxDurability);
        return custom.getItemStack();
    }

    @Deprecated
    public static int getCustomItemDurability(ItemStack itemStack) {
        CustomStack custom = CustomStack.byItemStack(itemStack);
        return custom == null ? 0 : custom.getDurability();
    }

    @Deprecated
    public static int getCustomItemMaxDurability(ItemStack itemStack) {
        CustomStack custom = CustomStack.byItemStack(itemStack);
        return custom == null ? 0 : custom.getMaxDurability();
    }

    @Deprecated
    public static List<String> getNamespacedBlocksNamesInConfig(String namespace) {
        if (namespace == null) {
            return List.of();
        }
        String prefix = namespace + ':';
        return ItemsEngineProvider.bridge().blockIds().stream()
                .filter(id -> id.startsWith(prefix))
                .sorted()
                .toList();
    }

    @Deprecated
    public static List<String> getNamespacedBlocksNamesInConfig() {
        return ItemsEngineProvider.bridge().blockIds().stream().sorted().toList();
    }

    @Deprecated
    public static BlockData getCustomBlockBlockData(ItemStack itemStack, boolean realBlockData) {
        String id = ItemsEngineProvider.bridge().itemId(itemStack);
        return id == null ? null : ItemsEngineProvider.bridge().blockData(id);
    }

    @Deprecated
    public static boolean playTotemAnimation(Player player, String namespacedId) {
        return false;
    }

    @Deprecated
    public static void setLiquid(String namespacedId, Location location) {}

    @Deprecated
    public static String getLiquidName(Location location) {
        return null;
    }

    @Deprecated
    public static boolean hasKeepOnDeath(ItemStack itemStack) {
        return false;
    }

    @Deprecated
    public static boolean hasKeepOnDeath(String namespacedId) {
        return false;
    }

    @Deprecated
    public static void applyResourcepack(Player player) {}

    @Deprecated
    public static List<CustomStack> getAllItems() {
        ArrayList<CustomStack> result = new ArrayList<>();
        for (String id : ItemsEngineProvider.bridge().itemIds()) {
            CustomStack item = CustomStack.getInstance(id);
            if (item != null) {
                result.add(item);
            }
        }
        return List.copyOf(result);
    }

    @Deprecated
    public static List<CustomStack> getAllItems(String namespace) {
        if (namespace == null) {
            return List.of();
        }
        String prefix = namespace + ':';
        return getAllItems().stream()
                .filter(item -> item.getNamespacedID().startsWith(prefix))
                .toList();
    }

    @Deprecated
    public static List<CustomStack> getAllItems(Material material) {
        if (material == null) {
            return List.of();
        }
        return getAllItems().stream()
                .filter(item -> item.getItemStack() != null
                        && item.getItemStack().getType() == material)
                .toList();
    }

    @Deprecated
    public static boolean isCustomRecipe(NamespacedKey key) {
        return false;
    }

    @Deprecated
    public static boolean isCustomRecipe(String namespacedId) {
        return false;
    }

    @Deprecated
    public static String getPackUrl(boolean selfHost) {
        return null;
    }

    public static class Advanced {
        private static final int MAX_MODIFIERS_PER_PLUGIN = 256;
        private static final Map<String, InjectedItemModifier> MODIFIERS = new ConcurrentHashMap<>();

        public Advanced() {}

        public static BlockData getBlockDataByInternalId(int internalId) {
            return null;
        }

        public static void injectItemModifier(
                Plugin plugin, String namespace, ModifierHandler handler) {
            if (plugin == null || handler == null || namespace == null || namespace.length() > 64) {
                return;
            }
            long current = MODIFIERS.keySet().stream()
                    .filter(key -> key.startsWith(plugin.getName() + ':'))
                    .count();
            if (current >= MAX_MODIFIERS_PER_PLUGIN) {
                throw new IllegalStateException("Item modifier limit exceeded for " + plugin.getName());
            }
            String key = plugin.getName() + ':' + namespace;
            MODIFIERS.put(key, new InjectedItemModifier(plugin.getName(), namespace, handler));
        }

        public static void injectItemModifier(Plugin plugin, ModifierHandler handler) {
            injectItemModifier(plugin, plugin == null ? "unknown" : plugin.getName().toLowerCase(), handler);
        }

        public static String getItemModelResourceLocation(String namespacedId) {
            CustomStack item = CustomStack.getInstance(namespacedId);
            return item == null ? null : item.getModelPath();
        }

        public interface ModifierHandler {
            ItemStack call(String namespacedId, ItemStack itemStack);
        }

        public static class InjectedItemModifier {
            private final String plugin;
            private final String namespace;
            private final ModifierHandler handler;

            public InjectedItemModifier(
                    String plugin, String namespace, ModifierHandler modifierHandler) {
                this.plugin = plugin;
                this.namespace = namespace;
                this.handler = modifierHandler;
            }

            public void call(String namespacedId, ItemStack itemStack) {
                handler.call(namespacedId, itemStack);
            }

            @Override
            public String toString() {
                return plugin + ':' + namespace;
            }
        }
    }
}
