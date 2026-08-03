package dev.lone.itemsadder.api.Events;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

/** Cancellable ItemsAdder-compatible furniture break event. */
@SuppressWarnings("unused")
public class FurnitureBreakEvent extends FurnitureEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private boolean cancelled;
    protected FurnitureBreakEvent(Player player) { super(player); }
    public FurnitureBreakEvent(Player player, Entity entity, String namespacedId) {
        super(player, entity, namespacedId);
    }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
