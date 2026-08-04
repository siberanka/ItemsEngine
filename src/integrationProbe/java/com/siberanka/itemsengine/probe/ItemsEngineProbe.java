package com.siberanka.itemsengine.probe;

import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.CustomFurniture;
import dev.lone.itemsadder.api.CustomStack;
import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import dev.lone.itemsadder.api.ItemsAdder;
import java.util.Set;
import java.util.stream.Collectors;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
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
        Bukkit.getGlobalRegionScheduler().runDelayed(this, task -> {
            try {
                verifyLoadedApi(alias);
            } catch (RuntimeException | LinkageError exception) {
                fail(exception);
            }
        }, 40);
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

        String emojiId = "default:emoji_smiley";
        require(images.contains(emojiId), "CraftEngine emoji alias is absent: " + emojiId);
        FontImageWrapper emoji = FontImageWrapper.instance(emojiId);
        require(emoji != null && emoji.getString() != null,
                "CraftEngine emoji alias cannot be read as an ItemsAdder font image");
        String emojiGlyph = parse("%img_" + emojiId + '%');
        require(emoji.getString().equals(emojiGlyph), "emoji alias img placeholder differs from API");
        require(emojiGlyph.equals(parse("%img_emoji_smiley%")),
                "bare emoji alias img placeholder differs from namespaced form");
        require(emojiGlyph.equals(parse("%img_default:emojis:0:0%")),
                "sprite-cell img placeholder differs from its CraftEngine emoji alias");
        require(emojiGlyph.equals(FontImageWrapper.replaceFontImages(":emoji_smiley:")),
                "inline ItemsAdder emoji alias differs from PlaceholderAPI output");
        require(emojiGlyph.equals(FontImageWrapper.replaceFontImages(":default:emojis:0:0:")),
                "inline CraftEngine sprite cell differs from its emoji alias");

        String sampleId = uniqueBareCandidate(items);
        require(sampleId != null, "item registry has no unique bare ID");
        CustomStack sample = CustomStack.getInstance(sampleId);
        require(sample != null, "sample item lookup failed: " + sampleId);
        require(sample.getItemStack() != null, "sample item build returned null: " + sampleId);
        require(sample.getItemStack().getType() != Material.AIR, "sample item build returned air: " + sampleId);
        require(sampleId.equals(sample.getNamespacedID()), "sample item identity changed");
        String sampleShortId = bareId(sampleId);
        CustomStack bareSample = CustomStack.getInstance(sampleShortId);
        require(bareSample != null, "bare item lookup failed: " + sampleShortId);
        require(sampleId.equals(bareSample.getNamespacedID()), "bare item identity changed");

        String blockId = uniqueBareCandidate(blocks);
        require(blockId != null, "block registry has no unique bare ID");
        CustomBlock block = CustomBlock.getInstance(blockId);
        require(block != null, "sample block lookup failed: " + blockId);
        require(block.generateBlockData() != null, "sample block data failed: " + blockId);
        CustomBlock bareBlock = CustomBlock.getInstance(bareId(blockId));
        require(bareBlock != null, "bare block lookup failed: " + blockId);
        require(blockId.equals(bareBlock.getNamespacedID()), "bare block identity changed");

        String imageId = uniqueBareCandidate(images);
        require(imageId != null, "image registry has no unique bare ID");
        FontImageWrapper image = FontImageWrapper.instance(imageId);
        require(image != null, "sample image lookup failed: " + imageId);
        require(image.getString() != null, "sample image glyph failed: " + imageId);

        require(PlaceholderAPI.isRegistered("img"), "img expansion is not registered");
        require(PlaceholderAPI.isRegistered("iaplayerstat"), "iaplayerstat expansion is not registered");
        require(PlaceholderAPI.isRegistered("itemsadder"), "itemsadder expansion is not registered");
        String imageGlyph = parse("%img_" + imageId + '%');
        require(image.getString().equals(imageGlyph), "img placeholder returned a different glyph");
        String imageShortId = bareId(imageId);
        require(imageGlyph.equals(parse("%img_" + imageShortId + '%')),
                "unchanged bare img placeholder returned a different glyph");
        String negativeOffset = parse("%img_offset_-16%");
        String positiveOffset = parse("%img_offset_16%");
        String scoreboardOffset = parse("%img_offset_-500%");
        require(!negativeOffset.isEmpty() && !negativeOffset.contains("%img_"),
                "negative pixel offset did not resolve");
        require(!positiveOffset.isEmpty() && !positiveOffset.contains("%img_"),
                "positive pixel offset did not resolve");
        require(!scoreboardOffset.isEmpty() && !scoreboardOffset.contains("%img_"),
                "documented -500 scoreboard offset did not resolve");
        require((negativeOffset + imageGlyph).equals(
                        FontImageWrapper.replaceFontImages(":offset_-16::" + imageShortId + ':')),
                "inline ItemsAdder image/offset syntax differs from PlaceholderAPI output");
        Component inlineComponent = FontImageWrapper.replaceFontImages(
                Component.text(":offset_-16::" + imageShortId + ':'));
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

        World world = Bukkit.getWorlds().getFirst();
        Location spawn = world.getSpawnLocation();
        int y = Math.min(world.getMaxHeight() - 2,
                Math.max(world.getMinHeight() + 1, spawn.getBlockY() + 8));
        Location target = new Location(world, spawn.getBlockX() + 3, y, spawn.getBlockZ() + 3);
        Bukkit.getRegionScheduler().run(this, target, task -> {
            try {
                verifyPlacedBlock(alias, items, blocks, furniture, images,
                        sampleId, blockId, imageId, target);
            } catch (RuntimeException | LinkageError exception) {
                fail(exception);
            }
        });
    }

    @SuppressWarnings("deprecation")
    private void verifyPlacedBlock(
            Plugin alias,
            Set<String> items,
            Set<String> blocks,
            Set<String> furniture,
            Set<String> images,
            String sampleId,
            String blockId,
            String imageId,
            Location target) {
        Block worldBlock = target.getBlock();
        BlockData original = worldBlock.getBlockData().clone();
        boolean customStateInstalled = false;
        try {
            CustomBlock placed = CustomBlock.place(bareId(blockId), target);
            require(placed != null, "CraftEngine block placement failed: " + blockId);
            customStateInstalled = true;

            CustomBlock detected = CustomBlock.byAlreadyPlaced(worldBlock);
            require(detected != null, "anti-xray ItemsAdder block lookup returned null");
            require(blockId.equals(detected.getNamespacedID()),
                    "anti-xray block lookup returned a different identity");
            require(detected.isPlaced(), "detected custom block does not report placed state");
            require(ItemsAdder.isCustomBlock(worldBlock),
                    "legacy anti-xray custom-block predicate returned false");

            require(placed.remove(), "CraftEngine block removal failed: " + blockId);
            customStateInstalled = false;
            require(CustomBlock.byAlreadyPlaced(worldBlock) == null,
                    "removed CraftEngine block remained visible through ItemsAdder API");
        } finally {
            if (customStateInstalled) {
                CustomBlock.remove(target);
            }
            worldBlock.setBlockData(original, false);
        }

        getLogger().info("ITEMSENGINE_PROBE_OK alias=" + alias.getName()
                + " items=" + items.size() + " blocks=" + blocks.size()
                + " furniture=" + furniture.size() + " images=" + images.size()
                + " placeholders=img,iaplayerstat,itemsadder"
                + " emoji=default:emoji_smiley sprite=default:emojis:0:0"
                + " antiXray=placed-block-roundtrip"
                + " item=" + sampleId + " block=" + blockId + " image=" + imageId);
        Bukkit.shutdown();
    }

    private static String uniqueBareCandidate(Set<String> ids) {
        var counts = ids.stream().collect(Collectors.groupingBy(
                ItemsEngineProbe::bareId, Collectors.counting()));
        return ids.stream()
                .filter(id -> counts.getOrDefault(bareId(id), 0L) == 1L)
                .sorted()
                .findFirst()
                .orElse(null);
    }

    private static String bareId(String namespacedId) {
        int separator = namespacedId.indexOf(':');
        return separator < 0 ? namespacedId : namespacedId.substring(separator + 1);
    }

    private static String parse(String input) {
        return PlaceholderAPI.setPlaceholders((OfflinePlayer) null, input);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("ITEMSENGINE_PROBE_FAILED: " + message);
        }
    }

    private void fail(Throwable throwable) {
        getLogger().severe("ITEMSENGINE_PROBE_FAILED: " + throwable);
        throwable.printStackTrace();
        Bukkit.shutdown();
    }
}
