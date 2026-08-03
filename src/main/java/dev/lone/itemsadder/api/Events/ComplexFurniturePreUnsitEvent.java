package dev.lone.itemsadder.api.Events;

import dev.lone.itemsadder.api.CustomComplexFurniture;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

@SuppressWarnings("unused")
public class ComplexFurniturePreUnsitEvent extends ComplexFurnitureEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private boolean cancelled;
    protected ComplexFurniturePreUnsitEvent() { super(); }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    @Override public Player getPlayer() { return super.getPlayer(); }
    @Override public String getNamespacedID() { return super.getNamespacedID(); }
    @Override public CustomComplexFurniture getFurniture() { return super.getFurniture(); }
}
