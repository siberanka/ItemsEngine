package dev.lone.itemsadder.api.Events;

import com.siberanka.itemsengine.ItemsEngineProvider;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/** ItemsAdder-compatible view of a CraftEngine custom-block interaction. */
@SuppressWarnings("unused")
public class CustomBlockInteractEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final String namespacedId;
    private final ItemStack item;
    private final Action action;
    private final Block block;
    private final BlockFace face;
    private final EquipmentSlot hand;
    private boolean cancelled;

    protected CustomBlockInteractEvent(Player player) {
        this(player, null, null, null, null, null, null);
    }

    public CustomBlockInteractEvent(Player player, String namespacedId, ItemStack item, Action action,
            Block block, BlockFace face, EquipmentSlot hand) {
        super(player);
        this.namespacedId = namespacedId;
        this.item = item == null ? null : item.clone();
        this.action = action;
        this.block = block;
        this.face = face;
        this.hand = hand;
    }

    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
    public ItemStack getCustomBlockItem() {
        return namespacedId == null ? null : ItemsEngineProvider.bridge().buildItem(namespacedId, 1);
    }
    public String getNamespacedID() { return namespacedId; }
    public ItemStack getItem() { return item == null ? null : item.clone(); }
    public Action getAction() { return action; }
    public Block getBlockClicked() { return block; }
    public BlockFace getBlockFace() { return face; }
    public EquipmentSlot getHand() { return hand; }
}
