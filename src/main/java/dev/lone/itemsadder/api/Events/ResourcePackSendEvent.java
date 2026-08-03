package dev.lone.itemsadder.api.Events;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@SuppressWarnings("unused")
public class ResourcePackSendEvent extends PlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();
    private final String url;
    private final String hash;
    private final boolean itemsAdderPack;
    public ResourcePackSendEvent(Player player, String url, String hash, boolean itemsAdderPack) {
        super(player);
        this.url = url;
        this.hash = hash;
        this.itemsAdderPack = itemsAdderPack;
    }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    public String getUrl() { return url; }
    public String getHash() { return hash; }
    public boolean isItemsAdderPack() { return itemsAdderPack; }
}
