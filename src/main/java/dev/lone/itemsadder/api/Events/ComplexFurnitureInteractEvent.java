package dev.lone.itemsadder.api.Events;

import dev.lone.itemsadder.api.CustomComplexFurniture;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.Action;

@SuppressWarnings("unused")
public class ComplexFurnitureInteractEvent extends ComplexFurnitureEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Action action;
    private boolean cancelled;
    protected ComplexFurnitureInteractEvent() { this(null); }
    public ComplexFurnitureInteractEvent(Action action) { this.action = action; }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    public Action getAction() { return action; }
    @Override public Player getPlayer() { return super.getPlayer(); }
    @Override public String getNamespacedID() { return super.getNamespacedID(); }
    @Override public CustomComplexFurniture getFurniture() { return super.getFurniture(); }
}
