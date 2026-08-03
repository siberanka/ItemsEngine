package dev.lone.itemsadder.api.Events;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.Action;

/** Cancellable ItemsAdder-compatible furniture interaction event. */
@SuppressWarnings("unused")
public class FurnitureInteractEvent extends FurnitureEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Action action;
    private boolean cancelled;
    protected FurnitureInteractEvent(Player player) { this(player, null, null, null); }
    public FurnitureInteractEvent(Player player, Entity entity, String namespacedId, Action action) {
        super(player, entity, namespacedId);
        this.action = action;
    }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    public Action getAction() { return action; }
}
