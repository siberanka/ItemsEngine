package dev.lone.itemsadder.api.Events;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/** Cancellable ItemsAdder-compatible furniture pre-place event. */
@SuppressWarnings("unused")
public class FurniturePlaceEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final String namespacedId;
    private boolean cancelled;

    protected FurniturePlaceEvent(Player player) { this(player, null); }
    public FurniturePlaceEvent(Player player, String namespacedId) {
        super(player);
        this.namespacedId = namespacedId;
    }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    public String getNamespacedID() { return namespacedId; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
