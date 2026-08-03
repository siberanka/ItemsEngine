package com.siberanka.itemsengine;

import com.siberanka.itemsengine.bridge.CraftEngineBridge;
import dev.lone.itemsadder.api.Events.ItemsAdderFirstLoadEvent;
import dev.lone.itemsadder.api.Events.ItemsAdderLoadDataEvent;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;

final class CraftEngineEventForwarder implements Listener {
    private static final String RELOAD_EVENT =
            "net.momirealms.craftengine.bukkit.api.event.CraftEngineReloadEvent";
    private static final String EVENT_PACKAGE = "net.momirealms.craftengine.bukkit.api.event.";
    private static final Map<String, EventKind> TRANSLATED_EVENTS = translatedEvents();

    private final Plugin plugin;
    private final CraftEngineBridge bridge;
    private final ClassLoader craftEngineClassLoader;
    private final AtomicBoolean firstLoadSent = new AtomicBoolean();

    CraftEngineEventForwarder(
            Plugin plugin, CraftEngineBridge bridge, ClassLoader craftEngineClassLoader) {
        this.plugin = plugin;
        this.bridge = bridge;
        this.craftEngineClassLoader = craftEngineClassLoader;
    }

    void register() {
        registerEvent(RELOAD_EVENT, EventPriority.MONITOR, this::onReload);
        for (Map.Entry<String, EventKind> entry : TRANSLATED_EVENTS.entrySet()) {
            registerEvent(EVENT_PACKAGE + entry.getKey(), EventPriority.NORMAL,
                    event -> translate(entry.getValue(), event));
        }
    }

    private void registerEvent(String className, EventPriority priority, EventConsumer consumer) {
        try {
            Class<?> candidate = Class.forName(className, false, craftEngineClassLoader);
            if (!Event.class.isAssignableFrom(candidate)) {
                plugin.getLogger().warning(className + " is not a Bukkit event; forwarding disabled for it.");
                return;
            }
            @SuppressWarnings("unchecked")
            Class<? extends Event> eventClass = (Class<? extends Event>) candidate;
            EventExecutor executor = (ignored, event) -> consumer.accept(event);
            PluginManager manager = Bukkit.getPluginManager();
            manager.registerEvent(eventClass, this, priority, executor, plugin, false);
        } catch (ClassNotFoundException | LinkageError exception) {
            plugin.getLogger().fine("Optional CraftEngine event unavailable: " + className);
        }
    }

    void synchronizeAfterDependentsLoad() {
        bridge.refresh();
        ItemsEngineProvider.markLoaded();
        emitLoadEvents(!firstLoadSent.compareAndSet(false, true));
    }

    private void onReload(Event event) {
        bridge.refresh();
        ItemsEngineProvider.markLoaded();
        boolean reload = !firstLoadSent.compareAndSet(false, true);
        emitLoadEvents(reload);
    }

    private void translate(EventKind kind, Event source) {
        try {
            if (!(source instanceof PlayerEvent playerEvent)) {
                return;
            }
            List<Event> translated = switch (kind) {
                case BLOCK_PLACE -> List.of(blockPlace(playerEvent));
                case BLOCK_BREAK -> List.of(blockBreak(playerEvent));
                case BLOCK_INTERACT -> List.of(blockInteract(playerEvent));
                case FURNITURE_PRE_PLACE -> furniturePrePlace(playerEvent);
                case FURNITURE_PLACED -> furniturePlaced(playerEvent);
                case FURNITURE_BREAK -> List.of(furnitureBreak(playerEvent));
                case FURNITURE_INTERACT -> List.of(furnitureInteract(playerEvent));
            };
            for (Event event : translated) {
                dispatch(source, event);
            }
        } catch (ReflectiveOperationException | RuntimeException exception) {
            plugin.getLogger().log(Level.WARNING,
                    "Could not translate CraftEngine event " + source.getEventName() + "; it was left unchanged.",
                    exception);
        }
    }

    private static void dispatch(Event source, Event translated) {
        if (source instanceof Cancellable sourceCancellable
                && translated instanceof Cancellable translatedCancellable) {
            boolean alreadyCancelled = sourceCancellable.isCancelled();
            translatedCancellable.setCancelled(alreadyCancelled);
            Bukkit.getPluginManager().callEvent(translated);
            sourceCancellable.setCancelled(alreadyCancelled || translatedCancellable.isCancelled());
        } else {
            Bukkit.getPluginManager().callEvent(translated);
        }
    }

    private Event blockPlace(PlayerEvent event) throws ReflectiveOperationException {
        Block block = value(event, Block.class, "bukkitBlock", "getBlock");
        String id = blockId(event, block);
        EquipmentSlot hand = hand(value(event, Object.class, "hand", "getHand"));
        ItemStack held = heldItem(event.getPlayer(), hand);
        return new dev.lone.itemsadder.api.Events.CustomBlockPlaceEvent(
                event.getPlayer(), id, block, null, held, true);
    }

    private Event blockBreak(PlayerEvent event) throws ReflectiveOperationException {
        Block block = value(event, Block.class, "bukkitBlock", "getBlock");
        return new dev.lone.itemsadder.api.Events.CustomBlockBreakEvent(
                event.getPlayer(), blockId(event, block), block);
    }

    private Event blockInteract(PlayerEvent event) throws ReflectiveOperationException {
        Block block = value(event, Block.class, "bukkitBlock", "getBlock");
        Object rawAction = value(event, Object.class, "action", "getAction");
        Action action = rawAction != null && rawAction.toString().contains("LEFT")
                ? Action.LEFT_CLICK_BLOCK : Action.RIGHT_CLICK_BLOCK;
        EquipmentSlot hand = hand(value(event, Object.class, "hand", "getHand"));
        ItemStack item = value(event, ItemStack.class, "item", "getItem");
        BlockFace face = value(event, BlockFace.class, "clickedFace", "getBlockFace");
        return new dev.lone.itemsadder.api.Events.CustomBlockInteractEvent(
                event.getPlayer(), blockId(event, block), item, action, block, face, hand);
    }

    private List<Event> furniturePrePlace(PlayerEvent event) throws ReflectiveOperationException {
        Object definition = value(event, Object.class, "furniture", "getFurniture");
        String id = definitionId(definition);
        Location location = value(event, Location.class, "location", "getLocation");
        return List.of(
                new dev.lone.itemsadder.api.Events.FurniturePrePlaceEvent(
                        event.getPlayer(), id, location),
                new dev.lone.itemsadder.api.Events.FurniturePlaceEvent(event.getPlayer(), id));
    }

    private List<Event> furniturePlaced(PlayerEvent event) throws ReflectiveOperationException {
        Entity entity = furnitureEntity(event);
        String id = furnitureId(event, entity);
        return List.of(
                new dev.lone.itemsadder.api.Events.FurniturePlacedEvent(event.getPlayer(), entity, id),
                new dev.lone.itemsadder.api.Events.FurniturePlaceSuccessEvent(event.getPlayer(), entity, id));
    }

    private Event furnitureBreak(PlayerEvent event) throws ReflectiveOperationException {
        Entity entity = furnitureEntity(event);
        return new dev.lone.itemsadder.api.Events.FurnitureBreakEvent(
                event.getPlayer(), entity, furnitureId(event, entity));
    }

    private Event furnitureInteract(PlayerEvent event) throws ReflectiveOperationException {
        Entity entity = furnitureEntity(event);
        return new dev.lone.itemsadder.api.Events.FurnitureInteractEvent(
                event.getPlayer(), entity, furnitureId(event, entity), Action.RIGHT_CLICK_BLOCK);
    }

    private String blockId(Object event, Block block) throws ReflectiveOperationException {
        String id = bridge.blockId(block);
        if (id != null) {
            return id;
        }
        return definitionId(value(event, Object.class, "customBlock", "blockDefinition"));
    }

    private String furnitureId(Object event, Entity entity) throws ReflectiveOperationException {
        String id = bridge.furnitureId(entity);
        if (id != null) {
            return id;
        }
        return definitionId(value(value(event, Object.class, "furniture", "getFurniture"),
                Object.class, "config", "definition"));
    }

    private Entity furnitureEntity(Object event) throws ReflectiveOperationException {
        Object furniture = value(event, Object.class, "furniture", "getFurniture");
        return value(furniture, Entity.class, "bukkitEntity", "baseEntity", "entity");
    }

    private static String definitionId(Object definition) throws ReflectiveOperationException {
        Object id = value(definition, Object.class, "id", "key");
        return id == null ? null : id.toString();
    }

    private static EquipmentSlot hand(Object raw) {
        return raw != null && raw.toString().contains("OFF") ? EquipmentSlot.OFF_HAND : EquipmentSlot.HAND;
    }

    private static ItemStack heldItem(Player player, EquipmentSlot hand) {
        ItemStack item = hand == EquipmentSlot.OFF_HAND
                ? player.getInventory().getItemInOffHand() : player.getInventory().getItemInMainHand();
        return item.clone();
    }

    private static <T> T value(Object target, Class<T> expected, String... names)
            throws ReflectiveOperationException {
        if (target == null) {
            return null;
        }
        for (String name : names) {
            try {
                Method method = target.getClass().getMethod(name);
                Object result = method.invoke(target);
                return result == null || !expected.isInstance(result) ? null : expected.cast(result);
            } catch (NoSuchMethodException ignored) {
                // Try the spelling used by another supported CraftEngine generation.
            } catch (InvocationTargetException exception) {
                Throwable cause = exception.getCause();
                if (cause instanceof ReflectiveOperationException reflective) {
                    throw reflective;
                }
                throw new IllegalStateException(cause);
            }
        }
        return null;
    }

    private static Map<String, EventKind> translatedEvents() {
        Map<String, EventKind> events = new LinkedHashMap<>();
        events.put("CustomBlockPlaceEvent", EventKind.BLOCK_PLACE);
        events.put("CustomBlockBreakEvent", EventKind.BLOCK_BREAK);
        events.put("CustomBlockInteractEvent", EventKind.BLOCK_INTERACT);
        events.put("FurnitureAttemptPlaceEvent", EventKind.FURNITURE_PRE_PLACE);
        events.put("FurniturePlaceEvent", EventKind.FURNITURE_PLACED);
        events.put("FurnitureBreakEvent", EventKind.FURNITURE_BREAK);
        events.put("FurnitureInteractEvent", EventKind.FURNITURE_INTERACT);
        return Map.copyOf(events);
    }

    private void emitLoadEvents(boolean reload) {
        if (!reload) {
            Bukkit.getPluginManager().callEvent(new ItemsAdderFirstLoadEvent());
        }
        Bukkit.getPluginManager().callEvent(new ItemsAdderLoadDataEvent(reload, false));
    }

    @FunctionalInterface
    private interface EventConsumer {
        void accept(Event event);
    }

    private enum EventKind {
        BLOCK_PLACE,
        BLOCK_BREAK,
        BLOCK_INTERACT,
        FURNITURE_PRE_PLACE,
        FURNITURE_PLACED,
        FURNITURE_BREAK,
        FURNITURE_INTERACT
    }
}
