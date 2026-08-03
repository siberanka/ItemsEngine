package dev.lone.itemsadder.api;

import com.siberanka.itemsengine.ItemsEngineProvider;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.inventory.ItemStack;

/** Legacy fire facade; only ageable CraftEngine blocks are exposed. */
@SuppressWarnings("unused")
public class CustomFire extends CustomStack {
    private Location location;

    protected CustomFire() {}

    private CustomFire(String id, ItemStack stack, Location location) {
        super(id, stack);
        this.location = location == null ? null : location.clone();
    }

    public static CustomFire getInstance(String namespacedId) {
        ItemStack stack = ItemsEngineProvider.bridge().buildItem(namespacedId, 1);
        return stack == null ? null : new CustomFire(namespacedId, stack, null);
    }

    public static CustomFire byItemStack(ItemStack itemStack) {
        String id = ItemsEngineProvider.bridge().itemId(itemStack);
        return id == null ? null : new CustomFire(id, itemStack, null);
    }

    public static CustomFire place(String namespacedId, Location location) {
        CustomFire fire = getInstance(namespacedId);
        return fire == null ? null : fire.place(location);
    }

    public static CustomFire byAlreadyPlaced(Block block) {
        String id = ItemsEngineProvider.bridge().blockId(block);
        return id == null || !(block.getBlockData() instanceof Ageable)
                ? null
                : new CustomFire(id, ItemsEngineProvider.bridge().buildItem(id, 1), block.getLocation());
    }

    public static boolean remove(Location location) {
        return location != null && ItemsEngineProvider.bridge().removeBlock(location.getBlock());
    }

    public static int getAge(Block block) {
        return block != null && block.getBlockData() instanceof Ageable ageable ? ageable.getAge() : 0;
    }

    public static void setAge(Block block, int age) {
        if (block == null || !(block.getBlockData() instanceof Ageable ageable)) {
            return;
        }
        ageable.setAge(Math.max(0, Math.min(age, ageable.getMaximumAge())));
        block.setBlockData(ageable, true);
    }

    public Location getLocation() {
        return location == null ? null : location.clone();
    }

    public boolean isPlaced() {
        return location != null
                && namespacedId.equals(ItemsEngineProvider.bridge().blockId(location.getBlock()));
    }

    public CustomFire place(Location location) {
        if (!ItemsEngineProvider.bridge().placeBlock(namespacedId, location)) {
            return null;
        }
        this.location = location.clone();
        return this;
    }

    public boolean remove() {
        if (location == null || !remove(location)) {
            return false;
        }
        location = null;
        return true;
    }

    public int getAge() {
        return location == null ? 0 : getAge(location.getBlock());
    }

    public void setAge(int age) {
        if (location != null) {
            setAge(location.getBlock(), age);
        }
    }
}
