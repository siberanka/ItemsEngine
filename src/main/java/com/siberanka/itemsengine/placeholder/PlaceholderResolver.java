package com.siberanka.itemsengine.placeholder;

import com.siberanka.itemsengine.ItemsEngineProvider;
import com.siberanka.itemsengine.bridge.CraftEngineBridge;
import com.siberanka.itemsengine.bridge.ImageMetadata;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.regex.Pattern;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/** Resolves official ItemsAdder placeholders and registry-backed informational extensions. */
public final class PlaceholderResolver {
    private static final int MAX_REGISTRY_ENTRIES = 4_096;
    private static final int MAX_LIST_LENGTH = 32_768;
    private static final Pattern STAT_NAME = Pattern.compile("[a-z0-9._/-]{1,64}");

    private final CraftEngineBridge bridge;
    private final String pluginVersion;
    private volatile Map<String, ItemInfo> itemInfo = Map.of();
    private volatile Map<String, ImageMetadata> imageInfo = Map.of();

    public PlaceholderResolver(CraftEngineBridge bridge, String pluginVersion) {
        this.bridge = bridge;
        this.pluginVersion = pluginVersion;
    }

    public void refresh() {
        LinkedHashMap<String, ItemInfo> items = new LinkedHashMap<>();
        for (String id : bridge.itemIds().stream().limit(MAX_REGISTRY_ENTRIES).toList()) {
            ItemStack item = bridge.buildItem(id, 1);
            if (item != null) {
                items.put(id, itemInfo(item));
            }
        }
        LinkedHashMap<String, ImageMetadata> images = new LinkedHashMap<>();
        for (String id : bridge.imageIds().stream().limit(MAX_REGISTRY_ENTRIES).toList()) {
            ImageMetadata metadata = bridge.imageMetadata(id);
            if (metadata != null) {
                images.put(id, metadata);
            }
        }
        itemInfo = Map.copyOf(items);
        imageInfo = Map.copyOf(images);
    }

    public String image(String parameters) {
        return ItemsAdderText.imagePlaceholder(bridge, parameters);
    }

    public String playerStat(OfflinePlayer offlinePlayer, String parameters) {
        Player player = onlineOwnedPlayer(offlinePlayer);
        String stat = parameters == null ? null : parameters.toLowerCase(Locale.ROOT);
        if (player == null || stat == null || !STAT_NAME.matcher(stat).matches()) {
            return null;
        }
        PersistentDataContainer data = player.getPersistentDataContainer();
        for (NamespacedKey key : new NamespacedKey[] {
            new NamespacedKey("itemsadder", stat),
            new NamespacedKey("itemsengine", "iaplayerstat_" + stat)
        }) {
            String value = numericValue(data, key);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    public String itemsAdder(OfflinePlayer offlinePlayer, String parameters) {
        if (parameters == null || parameters.isEmpty() || parameters.length() > 320) {
            return null;
        }
        String normalized = parameters.toLowerCase(Locale.ROOT);
        String fixed = fixedValue(normalized);
        if (fixed != null) {
            return fixed;
        }
        String value = registryValue(parameters, normalized);
        if (value != null) {
            return value;
        }
        return playerValue(offlinePlayer, normalized);
    }

    private String fixedValue(String parameters) {
        return switch (parameters) {
            case "loaded" -> Boolean.toString(ItemsEngineProvider.loaded());
            case "version" -> pluginVersion;
            case "craftengine_version" -> bridge.detectedVersion();
            case "items_count" -> Integer.toString(bridge.itemIds().size());
            case "blocks_count" -> Integer.toString(bridge.blockIds().size());
            case "furniture_count" -> Integer.toString(bridge.furnitureIds().size());
            case "images_count", "font_images_count" -> Integer.toString(bridge.imageIds().size());
            case "item_ids" -> join(bridge.itemIds());
            case "block_ids" -> join(bridge.blockIds());
            case "furniture_ids" -> join(bridge.furnitureIds());
            case "image_ids", "font_image_ids" -> join(bridge.imageIds());
            case "newline" -> "\n";
            case "space" -> " ";
            default -> null;
        };
    }

    private String registryValue(String original, String normalized) {
        for (RegistryType type : RegistryType.values()) {
            String id = suffix(original, normalized, type.existsPrefix);
            if (id != null) {
                return Boolean.toString(type.ids(bridge).contains(id));
            }
        }

        String id = suffix(original, normalized, "item_material_");
        if (id != null) {
            ItemInfo info = itemInfo.get(id);
            return info == null ? null : info.material;
        }
        id = suffix(original, normalized, "item_name_");
        if (id != null) {
            ItemInfo info = itemInfo.get(id);
            return info == null ? null : info.name;
        }
        id = suffix(original, normalized, "item_max_stack_size_");
        if (id != null) {
            ItemInfo info = itemInfo.get(id);
            return info == null ? null : Integer.toString(info.maxStackSize);
        }
        id = suffix(original, normalized, "item_custom_model_data_");
        if (id != null) {
            ItemInfo info = itemInfo.get(id);
            return info == null || info.customModelData == null
                    ? null : Integer.toString(info.customModelData);
        }

        for (ImageProperty property : ImageProperty.values()) {
            id = suffix(original, normalized, property.prefix);
            if (id != null) {
                return property.value(id, bridge, imageInfo.get(id));
            }
        }
        return null;
    }

    private String playerValue(OfflinePlayer offlinePlayer, String parameters) {
        Player player = onlineOwnedPlayer(offlinePlayer);
        if (player == null) {
            return null;
        }
        ItemStack item = switch (parameters) {
            case "mainhand_id", "main_hand_id" -> player.getInventory().getItemInMainHand();
            case "offhand_id", "off_hand_id" -> player.getInventory().getItemInOffHand();
            default -> null;
        };
        return item == null ? null : bridge.itemId(item);
    }

    private static Player onlineOwnedPlayer(OfflinePlayer offlinePlayer) {
        Player player = offlinePlayer == null ? null : offlinePlayer.getPlayer();
        return player != null && player.isOnline() && Bukkit.isOwnedByCurrentRegion(player)
                ? player : null;
    }

    private static String numericValue(PersistentDataContainer data, NamespacedKey key) {
        Object value = null;
        if (data.has(key, PersistentDataType.DOUBLE)) {
            value = data.get(key, PersistentDataType.DOUBLE);
        } else if (data.has(key, PersistentDataType.FLOAT)) {
            value = data.get(key, PersistentDataType.FLOAT);
        } else if (data.has(key, PersistentDataType.LONG)) {
            value = data.get(key, PersistentDataType.LONG);
        } else if (data.has(key, PersistentDataType.INTEGER)) {
            value = data.get(key, PersistentDataType.INTEGER);
        } else if (data.has(key, PersistentDataType.SHORT)) {
            value = data.get(key, PersistentDataType.SHORT);
        } else if (data.has(key, PersistentDataType.BYTE)) {
            value = data.get(key, PersistentDataType.BYTE);
        } else if (data.has(key, PersistentDataType.STRING)) {
            value = data.get(key, PersistentDataType.STRING);
        }
        return value == null ? null : value.toString();
    }

    private static ItemInfo itemInfo(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        String name = meta != null && meta.displayName() != null
                ? PlainTextComponentSerializer.plainText().serialize(meta.displayName())
                : null;
        Integer customModelData = customModelData(meta);
        return new ItemInfo(
                item.getType().getKey().asString(), name, item.getMaxStackSize(), customModelData);
    }

    private static Integer customModelData(ItemMeta meta) {
        if (meta == null || !meta.hasCustomModelDataComponent()) {
            return null;
        }
        List<Float> values = meta.getCustomModelDataComponent().getFloats();
        if (values.isEmpty()) {
            return null;
        }
        float value = values.getFirst();
        return Float.isFinite(value) && value == Math.rint(value)
                        && value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE
                ? (int) value : null;
    }

    private static String suffix(String original, String normalized, String prefix) {
        return normalized.startsWith(prefix) && original.length() > prefix.length()
                ? original.substring(prefix.length()) : null;
    }

    private static String join(Set<String> values) {
        StringJoiner result = new StringJoiner(",");
        int count = 0;
        for (String value : values.stream().sorted().toList()) {
            if (count++ >= MAX_REGISTRY_ENTRIES
                    || result.length() + value.length() + 1 > MAX_LIST_LENGTH) {
                break;
            }
            result.add(value);
        }
        return result.toString();
    }

    private record ItemInfo(
            String material, String name, int maxStackSize, Integer customModelData) {}

    private enum RegistryType {
        ITEM("item_exists_") {
            @Override Set<String> ids(CraftEngineBridge bridge) { return bridge.itemIds(); }
        },
        BLOCK("block_exists_") {
            @Override Set<String> ids(CraftEngineBridge bridge) { return bridge.blockIds(); }
        },
        FURNITURE("furniture_exists_") {
            @Override Set<String> ids(CraftEngineBridge bridge) { return bridge.furnitureIds(); }
        },
        IMAGE("image_exists_") {
            @Override Set<String> ids(CraftEngineBridge bridge) { return bridge.imageIds(); }
        };

        private final String existsPrefix;

        RegistryType(String existsPrefix) {
            this.existsPrefix = existsPrefix;
        }

        abstract Set<String> ids(CraftEngineBridge bridge);
    }

    private enum ImageProperty {
        UNICODE("image_unicode_") {
            @Override String value(String id, CraftEngineBridge bridge, ImageMetadata metadata) {
                return bridge.imageText(id);
            }
        },
        CODEPOINT("image_codepoint_") {
            @Override String value(String id, CraftEngineBridge bridge, ImageMetadata metadata) {
                return metadata == null || metadata.codepoint() < 0
                        ? null : Integer.toString(metadata.codepoint());
            }
        },
        HEIGHT("image_height_") {
            @Override String value(String id, CraftEngineBridge bridge, ImageMetadata metadata) {
                return metadata == null ? null : Integer.toString(metadata.height());
            }
        },
        ASCENT("image_ascent_") {
            @Override String value(String id, CraftEngineBridge bridge, ImageMetadata metadata) {
                return metadata == null ? null : Integer.toString(metadata.ascent());
            }
        },
        ROWS("image_rows_") {
            @Override String value(String id, CraftEngineBridge bridge, ImageMetadata metadata) {
                return metadata == null ? null : Integer.toString(metadata.rows());
            }
        },
        COLUMNS("image_columns_") {
            @Override String value(String id, CraftEngineBridge bridge, ImageMetadata metadata) {
                return metadata == null ? null : Integer.toString(metadata.columns());
            }
        },
        FONT("image_font_") {
            @Override String value(String id, CraftEngineBridge bridge, ImageMetadata metadata) {
                return metadata == null ? null : metadata.font();
            }
        },
        FILE("image_file_") {
            @Override String value(String id, CraftEngineBridge bridge, ImageMetadata metadata) {
                return metadata == null ? null : metadata.file();
            }
        };

        private final String prefix;

        ImageProperty(String prefix) {
            this.prefix = prefix;
        }

        abstract String value(String id, CraftEngineBridge bridge, ImageMetadata metadata);
    }
}
