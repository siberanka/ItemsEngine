package dev.lone.itemsadder.api.Events;

import dev.lone.itemsadder.api.CustomComplexFurniture;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

@SuppressWarnings("unused")
public class ComplexFurnitureUnsitEvent extends ComplexFurnitureEvent {
    private static final HandlerList HANDLERS = new HandlerList();
    protected ComplexFurnitureUnsitEvent() { super(); }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    @Override public Player getPlayer() { return super.getPlayer(); }
    @Override public String getNamespacedID() { return super.getNamespacedID(); }
    @Override public CustomComplexFurniture getFurniture() { return super.getFurniture(); }
}
