package dev.lone.itemsadder.api;

import com.siberanka.itemsengine.ItemsEngineProvider;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.inventory.ItemStack;

/** Compatibility view for CraftEngine blocks that use vanilla ageable block data. */
@SuppressWarnings("unused")
public class CustomCrop {
    private Block block;
    private CustomStack seed;

    public CustomCrop() {}

    private CustomCrop(Block block, CustomStack seed) {
        this.block = block;
        this.seed = seed;
    }

    public static CustomCrop place(String seedId, Location location) {
        if (!ItemsEngineProvider.bridge().placeBlock(seedId, location)) {
            return null;
        }
        return new CustomCrop(location.getBlock(), CustomStack.getInstance(seedId));
    }

    public static CustomCrop byAlreadyPlaced(Block block) {
        String id = ItemsEngineProvider.bridge().blockId(block);
        return id == null || !(block.getBlockData() instanceof Ageable)
                ? null
                : new CustomCrop(block, CustomStack.getInstance(id));
    }

    public static boolean isSeed(ItemStack itemStack) {
        String id = ItemsEngineProvider.bridge().itemId(itemStack);
        return id != null && ItemsEngineProvider.bridge().blockIds().contains(id);
    }

    public static List<ItemStack> getLoot(Block block, ItemStack toolUsed) {
        return ItemsEngineProvider.bridge().blockLoot(block, toolUsed, true);
    }

    public static List<ItemStack> getLoot(Block block) {
        return getLoot(block, null);
    }

    public CustomStack getSeed() {
        return seed;
    }

    public List<ItemStack> getLoot(ItemStack toolUsed) {
        return block == null ? List.of() : getLoot(block, toolUsed);
    }

    public List<ItemStack> getLoot() {
        return getLoot((ItemStack) null);
    }

    public int getAge() {
        return block != null && block.getBlockData() instanceof Ageable ageable ? ageable.getAge() : 0;
    }

    public void setAge(int age) {
        if (block == null || !(block.getBlockData() instanceof Ageable ageable)) {
            return;
        }
        ageable.setAge(Math.max(0, Math.min(age, ageable.getMaximumAge())));
        block.setBlockData(ageable, true);
    }

    public boolean isFullyGrown() {
        return getAge() >= getMaxAge();
    }

    public int getMaxAge() {
        return block != null && block.getBlockData() instanceof Ageable ageable
                ? ageable.getMaximumAge()
                : 0;
    }

    public void setFullyGrown() {
        setAge(getMaxAge());
    }

    public void incrementAge() {
        setAge(getAge() + 1);
    }
}
