package dev.lone.itemsadder.api.Events;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

/** ItemsAdder-compatible furniture placed event. */
@SuppressWarnings("unused")
public class FurniturePlacedEvent extends FurnitureEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private boolean cancelled;
    protected FurniturePlacedEvent(Player player) { super(player); }
    public FurniturePlacedEvent(Player player, Entity entity, String namespacedId) {
        super(player, entity, namespacedId);
    }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
