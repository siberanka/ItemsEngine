package dev.lone.itemsadder.api.Events;

import dev.lone.itemsadder.api.CustomFurniture;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

@SuppressWarnings("unused")
public class FurniturePreUnsitEvent extends FurnitureEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private boolean cancelled;
    protected FurniturePreUnsitEvent(Player player) { super(player); }
    public FurniturePreUnsitEvent(Player player, Entity entity, String namespacedId) {
        super(player, entity, namespacedId);
    }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    @Override public Entity getBukkitEntity() { return super.getBukkitEntity(); }
    @Override public String getNamespacedID() { return super.getNamespacedID(); }
    @Override public CustomFurniture getFurniture() { return super.getFurniture(); }
}
