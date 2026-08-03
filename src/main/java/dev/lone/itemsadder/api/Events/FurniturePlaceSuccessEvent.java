package dev.lone.itemsadder.api.Events;

import dev.lone.itemsadder.api.CustomFurniture;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

@SuppressWarnings("unused")
public class FurniturePlaceSuccessEvent extends FurnitureEvent {
    private static final HandlerList HANDLERS = new HandlerList();
    protected FurniturePlaceSuccessEvent(Player player) { super(player); }
    public FurniturePlaceSuccessEvent(Player player, Entity entity, String namespacedId) {
        super(player, entity, namespacedId);
    }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    @Override public Entity getBukkitEntity() { return super.getBukkitEntity(); }
    @Override public String getNamespacedID() { return super.getNamespacedID(); }
    @Override public CustomFurniture getFurniture() { return super.getFurniture(); }
}
