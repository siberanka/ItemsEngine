package com.siberanka.itemsengine.bridge;

import static com.siberanka.itemsengine.bridge.ReflectionSupport.invokeFirst;
import static com.siberanka.itemsengine.bridge.ReflectionSupport.invokeInstance;
import static com.siberanka.itemsengine.bridge.ReflectionSupport.invokeStatic;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/**
 * Adapts CraftEngine API generations without linking to a version-specific return descriptor.
 * Reflection lookups stay outside hot loops; registry snapshots are immutable and bounded.
 */
public final class ReflectiveCraftEngineBridge implements CraftEngineBridge {
    private static final String API_PREFIX = "net.momirealms.craftengine.bukkit.api.";
    private static final int MAX_STACK_AMOUNT = 99;
    private static final int MAX_PIXEL_OFFSET = 8_192;
    private static final int MAX_INDEXED_SPRITE_CELLS = 262_144;

    private final Logger logger;
    private final Plugin craftEngine;
    private final ClassLoader classLoader;
    private final Class<?> keyClass;
    private final Class<?> itemsApi;
    private final Class<?> blocksApi;
    private final Class<?> furnitureApi;
    private final Class<?> imagesApi;
    private final Class<?> craftEngineRuntime;
    private final Set<String> warnedCapabilities = ConcurrentHashMap.newKeySet();
    private final Set<String> observedItems = ConcurrentHashMap.newKeySet();
    private final Set<String> observedBlocks = ConcurrentHashMap.newKeySet();
    private final Set<String> observedFurniture = ConcurrentHashMap.newKeySet();

    private volatile Set<String> itemIds = Set.of();
    private volatile Set<String> blockIds = Set.of();
    private volatile Set<String> furnitureIds = Set.of();
    private volatile ImageSnapshot imageSnapshot = new ImageSnapshot(Set.of(), Map.of(), Set.of());

    public ReflectiveCraftEngineBridge(Plugin craftEngine, Logger logger) {
        this.craftEngine = Objects.requireNonNull(craftEngine, "craftEngine");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.classLoader = craftEngine.getClass().getClassLoader();
        this.keyClass = load("net.momirealms.craftengine.core.util.Key", true);
        this.itemsApi = load(API_PREFIX + "CraftEngineItems", true);
        this.blocksApi = load(API_PREFIX + "CraftEngineBlocks", true);
        this.furnitureApi = load(API_PREFIX + "CraftEngineFurniture", false);
        this.imagesApi = load(API_PREFIX + "CraftEngineImages", false);
        this.craftEngineRuntime = load(
                "net.momirealms.craftengine.bukkit.plugin.BukkitCraftEngine", false);
        refresh();
    }

    @Override
    public boolean available() {
        return craftEngine.isEnabled() && keyClass != null && itemsApi != null && blocksApi != null;
    }

    @Override
    public String detectedVersion() {
        return craftEngine.getPluginMeta().getVersion();
    }

    @Override
    public void refresh() {
        itemIds = mergeRegistry(readRegistry(itemsApi, "loadedItems", "items"), observedItems);
        blockIds = mergeRegistry(readRegistry(blocksApi, "loadedBlocks", "blocks"), observedBlocks);
        furnitureIds = mergeRegistry(
                readRegistry(furnitureApi, "loadedFurniture", "furniture"), observedFurniture);
        Set<String> refreshedImages = readRegistry(imagesApi, "loadedImages", "images");
        Map<String, ImageReference> refreshedEmojis = readEmojiImages();
        LinkedHashSet<String> visibleImages = new LinkedHashSet<>(refreshedImages);
        visibleImages.addAll(refreshedEmojis.keySet());
        imageSnapshot = new ImageSnapshot(
                refreshedImages, refreshedEmojis, Collections.unmodifiableSet(visibleImages));
    }

    @Override public Set<String> itemIds() { return itemIds; }
    @Override public Set<String> blockIds() { return blockIds; }
    @Override public Set<String> furnitureIds() { return furnitureIds; }
    @Override public Set<String> imageIds() { return imageSnapshot.visibleIds(); }

    @Override
    public String itemId(ItemStack itemStack) {
        if (!available() || itemStack == null || itemStack.getType().isAir()) {
            return null;
        }
        try {
            Object id = invokeStatic(itemsApi, "getCustomItemId", itemStack);
            String value = idString(id);
            if (value != null) {
                observedItems.add(value);
            }
            return value;
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("item-id", exception);
            return null;
        }
    }

    @Override
    public ItemStack buildItem(String namespacedId, int amount) {
        if (!available() || !validId(namespacedId) || amount < 1 || amount > MAX_STACK_AMOUNT) {
            return null;
        }
        try {
            Object definition = itemDefinition(namespacedId);
            if (definition == null) {
                return null;
            }
            Object built = null;
            for (String method : List.of("buildBukkitItem", "buildItemStack")) {
                try {
                    built = invokeInstance(definition, method);
                    break;
                } catch (ReflectionSupport.BridgeAccessException ignored) {
                    // Try the API spelling used by another CraftEngine generation.
                }
            }
            if (!(built instanceof ItemStack itemStack)) {
                warnOnce("item-build", null);
                return null;
            }
            ItemStack copy = itemStack.clone();
            copy.setAmount(Math.min(amount, copy.getMaxStackSize()));
            observedItems.add(namespacedId);
            return copy;
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("item-build", exception);
            return null;
        }
    }

    @Override
    public BlockData blockData(String namespacedId) {
        if (!available() || !validId(namespacedId)) {
            return null;
        }
        try {
            Object definition = invokeStatic(blocksApi, "byId", key(namespacedId));
            if (definition == null) {
                return null;
            }
            Object state = invokeInstance(definition, "defaultState");
            Object data = invokeStatic(blocksApi, "getBukkitBlockData", state);
            return data instanceof BlockData blockData ? blockData : null;
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("block-data", exception);
            return null;
        }
    }

    @Override
    public String blockId(Block block) {
        if (!available() || block == null) {
            return null;
        }
        try {
            Object state = invokeStatic(blocksApi, "getCustomBlockState", block);
            Object owner = invokeFirst(state, "owner");
            Object definition = invokeFirst(owner, "value");
            Object id = invokeFirst(definition, "id");
            if (id == null) {
                Object holderKey = invokeFirst(owner, "key");
                id = invokeFirst(holderKey, "location");
            }
            String value = idString(id);
            if (value != null) {
                observedBlocks.add(value);
            }
            return value;
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("block-id", exception);
            return null;
        }
    }

    @Override
    public boolean placeBlock(String namespacedId, Location location) {
        if (!available() || !validId(namespacedId) || !validLocation(location)) {
            return false;
        }
        try {
            Object result = invokeStatic(blocksApi, "place", location, key(namespacedId), true);
            if (Boolean.TRUE.equals(result)) {
                observedBlocks.add(namespacedId);
                return true;
            }
            return false;
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("block-place", exception);
            return false;
        }
    }

    @Override
    public boolean removeBlock(Block block) {
        if (!available() || block == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(invokeStatic(blocksApi, "remove", block));
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("block-remove", exception);
            return false;
        }
    }

    @Override
    public List<ItemStack> blockLoot(Block block, ItemStack tool, boolean includeSelf) {
        String id = blockId(block);
        if (id == null) {
            return List.of();
        }
        // CraftEngine's stable API intentionally couples loot generation to authoritative removal.
        // Guessing here could mint a second drop, so only the explicitly requested self item is safe.
        ItemStack self = includeSelf ? buildItem(id, 1) : null;
        return self == null ? List.of() : List.of(self);
    }

    @Override
    public boolean isFurniture(Entity entity) {
        if (!available() || furnitureApi == null || entity == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(invokeStatic(furnitureApi, "isFurniture", entity));
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("furniture-detect", exception);
            return false;
        }
    }

    @Override
    public String furnitureId(Entity entity) {
        if (!isFurniture(entity)) {
            return null;
        }
        try {
            Object furniture = invokeLoadedFurniture(entity);
            String value = idString(invokeFirst(furniture, "id"));
            if (value != null) {
                observedFurniture.add(value);
            }
            return value;
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("furniture-id", exception);
            return null;
        }
    }

    @Override
    public Entity placeFurniture(String namespacedId, Location location) {
        if (!available() || furnitureApi == null || !validId(namespacedId) || !validLocation(location)) {
            return null;
        }
        try {
            Object furniture = invokeStatic(furnitureApi, "place", location, key(namespacedId));
            Object bukkitEntity = invokeFirst(
                    furniture, "getBukkitEntity", "bukkitEntity", "baseEntity", "getEntity");
            if (bukkitEntity instanceof Entity entity) {
                observedFurniture.add(namespacedId);
                return entity;
            }
            return null;
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("furniture-place", exception);
            return null;
        }
    }

    @Override
    public boolean removeFurniture(Entity entity, boolean dropLoot) {
        if (!isFurniture(entity)) {
            return false;
        }
        try {
            Object result = invokeStatic(furnitureApi, "remove", entity, dropLoot, true);
            return result == null || Boolean.TRUE.equals(result);
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("furniture-remove", exception);
            return false;
        }
    }

    @Override
    public String imageText(String namespacedId) {
        ImageTarget target = imageTarget(namespacedId);
        if (target == null) {
            return null;
        }
        try {
            Object codepoint = invokeInstance(
                    target.image(), "codepointAt", target.row(), target.column());
            if (codepoint instanceof Integer integer && Character.isValidCodePoint(integer)) {
                return new String(Character.toChars(integer));
            }
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("image-text", exception);
        }
        return null;
    }

    @Override
    public Component imageComponent(String namespacedId) {
        ImageTarget target = imageTarget(namespacedId);
        if (target == null) {
            return null;
        }
        try {
            Object component = invokeInstance(
                    target.image(), "componentAt", target.row(), target.column());
            if (component instanceof Component adventure) {
                return adventure;
            }
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("image-component", exception);
        }
        String glyph = imageText(namespacedId);
        ImageMetadata metadata = imageMetadata(namespacedId);
        Component component = glyph == null ? null : Component.text(glyph);
        return component == null || metadata == null || metadata.font() == null
                ? component
                : component.font(Key.key(metadata.font()));
    }

    @Override
    public String imageNetworkTag(String namespacedId) {
        ImageSnapshot snapshot = imageSnapshot;
        ImageReference reference;
        if (validId(namespacedId) && !snapshot.directIds().contains(namespacedId)) {
            reference = snapshot.emojiImages().get(namespacedId);
        } else {
            reference = ImageReference.parse(namespacedId);
        }
        if (reference == null || !snapshot.directIds().contains(reference.imageId())) {
            return null;
        }
        StringBuilder tag = new StringBuilder(32)
                .append("<image:")
                .append(reference.imageId());
        if (reference.row() != 0 || reference.column() != 0) {
            tag.append(':').append(reference.row()).append(':').append(reference.column());
        }
        return tag.append('>').toString();
    }

    @Override
    public ImageMetadata imageMetadata(String namespacedId) {
        ImageTarget target = imageTarget(namespacedId);
        if (target == null) {
            return null;
        }
        try {
            Object image = target.image();
            Object bitmap = optionalInvoke(image, "image");
            if (bitmap == null) {
                bitmap = image;
            }
            return new ImageMetadata(
                    optionalInt(image, "codepointAt", -1, target.row(), target.column()),
                    optionalInt(bitmap, "height", 0),
                    optionalInt(bitmap, "ascent", 0),
                    optionalInt(bitmap, "rows", 0),
                    optionalInt(bitmap, "columns", 0),
                    optionalString(bitmap, "font"),
                    optionalString(bitmap, "file"));
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("image-metadata", exception);
            return null;
        }
    }

    @Override
    public String pixelOffset(int pixels) {
        if (!available() || Math.abs((long) pixels) > MAX_PIXEL_OFFSET) {
            return null;
        }
        if (pixels == 0) {
            return "";
        }
        try {
            Object runtime = craftEngineRuntime == null
                    ? craftEngine : invokeStatic(craftEngineRuntime, "instance");
            Object fontManager = invokeFirst(runtime, "fontManager");
            Object value = invokeInstance(fontManager, "createRawOffsets", pixels);
            return value instanceof String text && text.length() <= 1_024 ? text : null;
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("font-offset", exception);
            return null;
        }
    }

    private ImageTarget imageTarget(String requested) {
        if (!available() || imagesApi == null) {
            return null;
        }
        ImageSnapshot snapshot = imageSnapshot;
        ImageReference reference;
        if (validId(requested) && !snapshot.directIds().contains(requested)) {
            reference = snapshot.emojiImages().get(requested);
        } else {
            reference = ImageReference.parse(requested);
        }
        if (reference == null) {
            return null;
        }
        try {
            Object image = invokeStatic(imagesApi, "byId", key(reference.imageId()));
            return image == null ? null : new ImageTarget(image, reference.row(), reference.column());
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("image-lookup", exception);
            return null;
        }
    }

    private Map<String, ImageReference> readEmojiImages() {
        if (craftEngineRuntime == null) {
            return Map.of();
        }
        try {
            Object runtime = invokeStatic(craftEngineRuntime, "instance");
            Object fontManager = invokeFirst(runtime, "fontManager");
            Object value = invokeInstance(fontManager, "emojis");
            if (!(value instanceof Map<?, ?> map)) {
                return Map.of();
            }
            Map<String, ImageReference> renderedReferences = renderedImageReferences();
            Map<String, ImageReference> aliases = new java.util.LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                String id = idString(entry.getKey());
                Object imageValue = optionalInvoke(entry.getValue(), "emojiImage");
                String renderedImage = imageValue instanceof String string ? string : null;
                // Older generations retained the source reference; current CraftEngine stores
                // the rendered MiniMessage glyph. Cover both without parsing third-party markup.
                ImageReference reference = ImageReference.parse(renderedImage);
                if (reference == null) {
                    reference = renderedReferences.get(renderedImage);
                }
                if (id != null && reference != null) {
                    aliases.put(id, reference);
                }
            }
            return Collections.unmodifiableMap(aliases);
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("registry-emojis", exception);
            return Map.of();
        }
    }

    private Map<String, ImageReference> renderedImageReferences() {
        Object loaded = invokeStatic(imagesApi, "loadedImages");
        if (!(loaded instanceof Map<?, ?> images)) {
            return Map.of();
        }
        Map<String, ImageReference> references = new java.util.HashMap<>();
        int indexedCells = 0;
        for (Map.Entry<?, ?> entry : images.entrySet()) {
            String id = idString(entry.getKey());
            Object image = entry.getValue();
            Object bitmap = optionalInvoke(image, "image");
            if (bitmap == null) {
                bitmap = image;
            }
            int rows = optionalInt(bitmap, "rows", 1);
            int columns = optionalInt(bitmap, "columns", 1);
            if (id == null || rows < 1 || columns < 1
                    || (long) rows * columns > MAX_INDEXED_SPRITE_CELLS - indexedCells) {
                continue;
            }
            for (int row = 0; row < rows; row++) {
                for (int column = 0; column < columns; column++) {
                    Object rendered = optionalInvoke(image, "miniMessageAt", row, column);
                    if (rendered instanceof String text) {
                        references.putIfAbsent(text, new ImageReference(id, row, column));
                    }
                }
            }
            indexedCells += rows * columns;
        }
        return references;
    }

    private static Object optionalInvoke(Object receiver, String method, Object... arguments) {
        try {
            return invokeInstance(receiver, method, arguments);
        } catch (ReflectionSupport.BridgeAccessException exception) {
            return null;
        }
    }

    private static int optionalInt(
            Object receiver, String method, int fallback, Object... arguments) {
        Object value = optionalInvoke(receiver, method, arguments);
        return value instanceof Number number ? number.intValue() : fallback;
    }

    private static String optionalString(Object receiver, String method) {
        Object value = optionalInvoke(receiver, method);
        return value == null ? null : value.toString();
    }

    private Object itemDefinition(String namespacedId) {
        if (ReflectionSupport.hasMethod(itemsApi, "byId", 1)) {
            try {
                return invokeStatic(itemsApi, "byId", namespacedId);
            } catch (ReflectionSupport.BridgeAccessException ignored) {
                return invokeStatic(itemsApi, "byId", key(namespacedId));
            }
        }
        return null;
    }

    private Object invokeLoadedFurniture(Entity entity) {
        for (String method : List.of(
                "getLoadedFurnitureByMetaEntity", "getLoadedFurnitureByBaseEntity")) {
            try {
                Object value = invokeStatic(furnitureApi, method, entity);
                if (value != null) {
                    return value;
                }
            } catch (ReflectionSupport.BridgeAccessException ignored) {
                // Try another generation's accessor.
            }
        }
        return null;
    }

    private Object key(String namespacedId) {
        try {
            return invokeStatic(keyClass, "of", namespacedId);
        } catch (ReflectionSupport.BridgeAccessException exception) {
            return invokeStatic(keyClass, "from", namespacedId);
        }
    }

    private Set<String> readRegistry(Class<?> api, String method, String capability) {
        if (api == null) {
            return Set.of();
        }
        try {
            Object value = invokeStatic(api, method);
            if (!(value instanceof Map<?, ?> map)) {
                return Set.of();
            }
            LinkedHashSet<String> ids = new LinkedHashSet<>();
            for (Object key : map.keySet()) {
                String id = idString(key);
                if (id != null) {
                    ids.add(id);
                }
            }
            return Collections.unmodifiableSet(ids);
        } catch (RuntimeException | LinkageError exception) {
            warnOnce("registry-" + capability, exception);
            return Set.of();
        }
    }

    private static Set<String> mergeRegistry(Set<String> registry, Set<String> observed) {
        if (observed.isEmpty()) {
            return registry;
        }
        LinkedHashSet<String> merged = new LinkedHashSet<>(registry);
        merged.addAll(observed);
        return Collections.unmodifiableSet(merged);
    }

    private Class<?> load(String name, boolean required) {
        try {
            return Class.forName(name, false, classLoader);
        } catch (ClassNotFoundException | LinkageError exception) {
            if (required) {
                logger.log(Level.SEVERE, "Required CraftEngine API class is unavailable: " + name, exception);
            }
            return null;
        }
    }

    private void warnOnce(String capability, Throwable exception) {
        if (!warnedCapabilities.add(capability)) {
            return;
        }
        String message = "CraftEngine capability is unavailable; failing closed: " + capability;
        if (exception == null) {
            logger.warning(message);
        } else {
            logger.log(Level.WARNING, message + " (" + exception.getClass().getSimpleName() + ')', exception);
        }
    }

    private static String idString(Object id) {
        if (id == null) {
            return null;
        }
        String value = id.toString();
        return validId(value) ? value : null;
    }

    private static boolean validId(String value) {
        if (value == null || value.length() > 256) {
            return false;
        }
        int colon = value.indexOf(':');
        return colon > 0 && colon < value.length() - 1 && value.indexOf(':', colon + 1) < 0;
    }

    private static boolean validLocation(Location location) {
        return location != null
                && location.getWorld() != null
                && Double.isFinite(location.getX())
                && Double.isFinite(location.getY())
                && Double.isFinite(location.getZ());
    }

    private record ImageTarget(Object image, int row, int column) {}

    private record ImageSnapshot(
            Set<String> directIds,
            Map<String, ImageReference> emojiImages,
            Set<String> visibleIds) {}
}
