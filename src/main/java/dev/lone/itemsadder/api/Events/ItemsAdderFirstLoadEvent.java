package dev.lone.itemsadder.api.Events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** Legacy first-load notification, emitted once per ItemsEngine lifecycle. */
public class ItemsAdderFirstLoadEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private String message;

    public ItemsAdderFirstLoadEvent() {}

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
