package dev.lone.itemsadder.api.Events;

import com.siberanka.itemsengine.ItemsEngineProvider;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;

/** ItemsAdder-compatible view of a CraftEngine custom-block placement. */
@SuppressWarnings("unused")
public class CustomBlockPlaceEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final String namespacedId;
    private final Block block;
    private final Block placedAgainst;
    private final BlockState replacedBlockState;
    private final ItemStack itemInHand;
    private final boolean canBuild;
    private boolean cancelled;

    protected CustomBlockPlaceEvent(Player player) {
        this(player, null, null, null, null, true);
    }

    public CustomBlockPlaceEvent(Player player, String namespacedId, Block block, Block placedAgainst,
            ItemStack itemInHand, boolean canBuild) {
        super(player);
        this.namespacedId = namespacedId;
        this.block = block;
        this.placedAgainst = placedAgainst;
        this.replacedBlockState = block == null ? null : block.getState();
        this.itemInHand = itemInHand == null ? null : itemInHand.clone();
        this.canBuild = canBuild;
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
    public boolean isCanBuild() { return canBuild; }
    public Block getPlacedAgainst() { return placedAgainst; }
    public BlockState getReplacedBlockState() { return replacedBlockState; }
    public ItemStack getItemInHand() { return itemInHand == null ? null : itemInHand.clone(); }
}
