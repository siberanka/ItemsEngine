package dev.lone.itemsadder.api.Events;

import com.siberanka.itemsengine.ItemsEngineProvider;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;

/** ItemsAdder-compatible view of a CraftEngine custom-block break. */
@SuppressWarnings("unused")
public class CustomBlockBreakEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final String namespacedId;
    private final Block block;
    private boolean cancelled;

    protected CustomBlockBreakEvent(Player player) { this(player, null, null); }
    public CustomBlockBreakEvent(Player player, String namespacedId, Block block) {
        super(player);
        this.namespacedId = namespacedId;
        this.block = block;
    }

    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    public ItemStack getCustomBlockItem() {
        return namespacedId == null ? null : ItemsEngineProvider.bridge().buildItem(namespacedId, 1);
    }
    public String getNamespacedID() { return namespacedId; }
    public Block getBlock() { return block; }
}
