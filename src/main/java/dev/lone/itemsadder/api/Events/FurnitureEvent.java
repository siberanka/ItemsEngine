package dev.lone.itemsadder.api.Events;

import dev.lone.itemsadder.api.CustomFurniture;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;

/** Shared state for ItemsAdder-compatible furniture events. */
abstract class FurnitureEvent extends PlayerEvent {
    private final Entity entity;
    private final String namespacedId;

    protected FurnitureEvent(Player player) { this(player, null, null); }
    protected FurnitureEvent(Player player, Entity entity, String namespacedId) {
        super(player);
        this.entity = entity;
        this.namespacedId = namespacedId;
    }

    public CustomFurniture getFurniture() { return CustomFurniture.byAlreadySpawned(entity); }
    public String getNamespacedID() { return namespacedId; }
    public Entity getBukkitEntity() { return entity; }
}
