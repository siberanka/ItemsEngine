package com.siberanka.itemsengine.bridge;

import java.util.List;
import java.util.Set;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

/** Fail-closed bridge used before initialization and after shutdown. */
public final class UnavailableCraftEngineBridge implements CraftEngineBridge {
    public static final UnavailableCraftEngineBridge INSTANCE = new UnavailableCraftEngineBridge();

    private UnavailableCraftEngineBridge() {}

    @Override public boolean available() { return false; }
    @Override public String detectedVersion() { return "unavailable"; }
    @Override public void refresh() {}
    @Override public Set<String> itemIds() { return Set.of(); }
    @Override public Set<String> blockIds() { return Set.of(); }
    @Override public Set<String> furnitureIds() { return Set.of(); }
    @Override public Set<String> imageIds() { return Set.of(); }
    @Override public String itemId(ItemStack itemStack) { return null; }
    @Override public ItemStack buildItem(String namespacedId, int amount) { return null; }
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
}
