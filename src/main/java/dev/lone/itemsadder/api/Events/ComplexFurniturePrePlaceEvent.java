package dev.lone.itemsadder.api.Events;

import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@SuppressWarnings("unused")
public class ComplexFurniturePrePlaceEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final String namespacedId;
    private boolean cancelled;
    protected ComplexFurniturePrePlaceEvent() { this(null); }
    public ComplexFurniturePrePlaceEvent(String namespacedId) { this.namespacedId = namespacedId; }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    public String getNamespacedID() { return namespacedId; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
