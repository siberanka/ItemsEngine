package com.siberanka.itemsengine.probe;

import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.CustomFurniture;
import dev.lone.itemsadder.api.CustomStack;
import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import dev.lone.itemsadder.api.ItemsAdder;
import java.util.Set;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

/** Runtime consumer used by the isolated Paper and Folia integration suites. */
public final class ItemsEngineProbe extends JavaPlugin {
    @Override
    public void onEnable() {
        Plugin alias = Bukkit.getPluginManager().getPlugin("ItemsAdder");
        require(alias != null, "ItemsAdder provider alias is absent");
        require("ItemsEngine".equals(alias.getName()), "ItemsAdder alias does not resolve to ItemsEngine");
        require(Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI"),
                "PlaceholderAPI is absent from the integration environment");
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

        require(PlaceholderAPI.isRegistered("img"), "img expansion is not registered");
        require(PlaceholderAPI.isRegistered("iaplayerstat"), "iaplayerstat expansion is not registered");
        require(PlaceholderAPI.isRegistered("itemsadder"), "itemsadder expansion is not registered");
        String imageGlyph = parse("%img_" + imageId + '%');
        require(image.getString().equals(imageGlyph), "img placeholder returned a different glyph");
        String negativeOffset = parse("%img_offset_-16%");
        String positiveOffset = parse("%img_offset_16%");
        require(!negativeOffset.isEmpty() && !negativeOffset.contains("%img_"),
                "negative pixel offset did not resolve");
        require(!positiveOffset.isEmpty() && !positiveOffset.contains("%img_"),
                "positive pixel offset did not resolve");
        require((negativeOffset + imageGlyph).equals(
                        FontImageWrapper.replaceFontImages(":offset_-16::" + imageId + ':')),
                "inline ItemsAdder image/offset syntax differs from PlaceholderAPI output");
        Component inlineComponent = FontImageWrapper.replaceFontImages(
                Component.text(":offset_-16::" + imageId + ':'));
        require((negativeOffset + imageGlyph).equals(
                        PlainTextComponentSerializer.plainText().serialize(inlineComponent)),
                "Adventure inline ItemsAdder syntax differs from PlaceholderAPI output");
        require("true".equals(parse("%itemsadder_loaded%")), "loaded placeholder is false");
        require(Integer.toString(items.size()).equals(parse("%itemsadder_items_count%")),
                "item count placeholder differs from registry");
        require(Integer.toString(blocks.size()).equals(parse("%itemsadder_blocks_count%")),
                "block count placeholder differs from registry");
        require(Integer.toString(images.size()).equals(parse("%itemsadder_images_count%")),
                "image count placeholder differs from registry");
        require(imageGlyph.equals(parse("%itemsadder_image_unicode_" + imageId + '%')),
                "image unicode info placeholder differs from img placeholder");
        require(Integer.parseInt(parse("%itemsadder_image_codepoint_" + imageId + '%')) > 0,
                "image codepoint placeholder is not positive");
        require("\n".equals(parse("%itemsadder_newline%")), "newline placeholder did not resolve");

        getLogger().info("ITEMSENGINE_PROBE_OK alias=" + alias.getName()
                + " items=" + items.size() + " blocks=" + blocks.size()
                + " furniture=" + furniture.size() + " images=" + images.size()
                + " placeholders=img,iaplayerstat,itemsadder"
                + " item=" + sampleId + " block=" + blockId + " image=" + imageId);
        Bukkit.shutdown();
    }

    private static String parse(String input) {
        return PlaceholderAPI.setPlaceholders((OfflinePlayer) null, input);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("ITEMSENGINE_PROBE_FAILED: " + message);
        }
    }
}
