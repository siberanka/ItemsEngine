package com.siberanka.itemsengine.probe;

import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.CustomFurniture;
import dev.lone.itemsadder.api.CustomStack;
import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import dev.lone.itemsadder.api.ItemsAdder;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

/** Runtime consumer used by the isolated Paper and Folia integration suites. */
public final class ItemsEngineProbe extends JavaPlugin {
    @Override
    public void onEnable() {
        Plugin alias = Bukkit.getPluginManager().getPlugin("ItemsAdder");
        require(alias != null, "ItemsAdder provider alias is absent");
        require("ItemsEngine".equals(alias.getName()), "ItemsAdder alias does not resolve to ItemsEngine");
        Bukkit.getGlobalRegionScheduler().runDelayed(this, task -> verifyLoadedApi(alias), 40);
    }

    @SuppressWarnings("deprecation")
    private void verifyLoadedApi(Plugin alias) {
        require(ItemsAdder.areItemsLoaded(), "ItemsAdder load flag is false");

        Set<String> items = CustomStack.getNamespacedIdsInRegistry();
        Set<String> blocks = CustomBlock.getNamespacedIdsInRegistry();
        Set<String> furniture = CustomFurniture.getNamespacedIdsInRegistry();
        Set<String> images = FontImageWrapper.getNamespacedIdsInRegistry();
        require(!items.isEmpty(), "item registry is empty");
        require(!blocks.isEmpty(), "block registry is empty");
        require(!furniture.isEmpty(), "furniture registry is empty");
        require(!images.isEmpty(), "image registry is empty");

        String sampleId = items.iterator().next();
        CustomStack sample = CustomStack.getInstance(sampleId);
        require(sample != null, "sample item lookup failed: " + sampleId);
        require(sample.getItemStack() != null, "sample item build returned null: " + sampleId);
        require(sample.getItemStack().getType() != Material.AIR, "sample item build returned air: " + sampleId);
        require(sampleId.equals(sample.getNamespacedID()), "sample item identity changed");

        String blockId = blocks.iterator().next();
        CustomBlock block = CustomBlock.getInstance(blockId);
        require(block != null, "sample block lookup failed: " + blockId);
        require(block.generateBlockData() != null, "sample block data failed: " + blockId);

        String imageId = images.iterator().next();
        FontImageWrapper image = FontImageWrapper.instance(imageId);
        require(image != null, "sample image lookup failed: " + imageId);
        require(image.getString() != null, "sample image glyph failed: " + imageId);

        getLogger().info("ITEMSENGINE_PROBE_OK alias=" + alias.getName()
                + " items=" + items.size() + " blocks=" + blocks.size()
                + " furniture=" + furniture.size() + " images=" + images.size()
                + " item=" + sampleId + " block=" + blockId + " image=" + imageId);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("ITEMSENGINE_PROBE_FAILED: " + message);
        }
    }
}
