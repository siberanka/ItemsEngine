package com.siberanka.itemsengine.bridge;

import java.util.List;
import java.util.Set;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

/** Version-neutral view of the stable CraftEngine API. */
public interface CraftEngineBridge {
    boolean available();

    String detectedVersion();

    void refresh();

    Set<String> itemIds();

    Set<String> blockIds();

    Set<String> furnitureIds();

    Set<String> imageIds();

    String itemId(ItemStack itemStack);

    ItemStack buildItem(String namespacedId, int amount);

    BlockData blockData(String namespacedId);

    String blockId(Block block);

    boolean placeBlock(String namespacedId, Location location);

    boolean removeBlock(Block block);

    List<ItemStack> blockLoot(Block block, ItemStack tool, boolean includeSelf);

    boolean isFurniture(Entity entity);

    String furnitureId(Entity entity);

    Entity placeFurniture(String namespacedId, Location location);

    boolean removeFurniture(Entity entity, boolean dropLoot);

    String imageText(String namespacedId);

    Component imageComponent(String namespacedId);

    /** Returns CraftEngine's packet-safe MiniMessage image tag for an image or alias. */
    default String imageNetworkTag(String namespacedId) {
        return null;
    }

    ImageMetadata imageMetadata(String namespacedId);

    String pixelOffset(int pixels);
}
