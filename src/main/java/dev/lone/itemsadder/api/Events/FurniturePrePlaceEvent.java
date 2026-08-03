package dev.lone.itemsadder.api.Events;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@SuppressWarnings("unused")
public class FurniturePrePlaceEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final String namespacedId;
    private final Location location;
    private boolean cancelled;
    protected FurniturePrePlaceEvent(Player player) { this(player, null, null); }
    public FurniturePrePlaceEvent(Player player, String namespacedId, Location location) {
        super(player);
        this.namespacedId = namespacedId;
        this.location = location == null ? null : location.clone();
    }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    public String getNamespacedID() { return namespacedId; }
    public Location getLocation() { return location == null ? null : location.clone(); }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
