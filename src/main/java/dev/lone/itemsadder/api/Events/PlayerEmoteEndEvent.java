package dev.lone.itemsadder.api.Events;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@SuppressWarnings("unused")
public class PlayerEmoteEndEvent extends PlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();
    private final String emoteName;
    private final Cause cause;
    public PlayerEmoteEndEvent(Player player, String emoteName, Cause cause) {
        super(player);
        this.emoteName = emoteName;
        this.cause = cause;
    }
    public String getEmoteName() { return emoteName; }
    public Cause getCause() { return cause; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    public enum Cause {}
}
