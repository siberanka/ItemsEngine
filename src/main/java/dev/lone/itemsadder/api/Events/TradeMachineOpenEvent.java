package dev.lone.itemsadder.api.Events;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

@SuppressWarnings("unused")
public class TradeMachineOpenEvent extends TradeMachineEvent {
    private static final HandlerList HANDLERS = new HandlerList();
    protected TradeMachineOpenEvent(Player player) { super(player); }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
