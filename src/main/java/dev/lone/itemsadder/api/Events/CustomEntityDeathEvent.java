package dev.lone.itemsadder.api.Events;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@SuppressWarnings("unused")
public class CustomEntityDeathEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final String namespacedId;
    private final LivingEntity entity;
    private final Player killer;
    protected CustomEntityDeathEvent() { this(null, null, null); }
    public CustomEntityDeathEvent(String namespacedId, LivingEntity entity, Player killer) {
        this.namespacedId = namespacedId;
        this.entity = entity;
        this.killer = killer;
    }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    public String getNamespacedID() { return namespacedId; }
    public LivingEntity getEntity() { return entity; }
    public Player getKiller() { return killer; }
}
