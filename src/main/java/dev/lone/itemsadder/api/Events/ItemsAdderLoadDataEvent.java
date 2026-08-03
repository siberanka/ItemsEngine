package dev.lone.itemsadder.api.Events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** ItemsAdder-compatible notification emitted after CraftEngine data becomes available. */
@SuppressWarnings("checkstyle:TypeName")
public class ItemsAdderLoadDataEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final boolean reload;
    private final boolean skipRecipes;

    /** @deprecated Retained for legacy ItemsAdder API consumers. */
    @Deprecated
    public ItemsAdderLoadDataEvent(boolean isReload) {
        this(isReload, false);
    }

    public ItemsAdderLoadDataEvent(boolean isReload, boolean skipRecipes) {
        this.reload = isReload;
        this.skipRecipes = skipRecipes;
    }

    /** ItemsEngine extension for consumers that need the otherwise constructor-only flag. */
    public boolean isReload() {
        return reload;
    }

    /** ItemsEngine extension for consumers that need the otherwise constructor-only flag. */
    public boolean isSkipRecipes() {
        return skipRecipes;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public enum Cause {}
}
