package dev.lone.itemsadder.api.scriptinginternal;

import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;

@SuppressWarnings("unused")
public class PlayerUtils {
    public PlayerUtils() {}
    public static boolean isHeld(Player player, String namespacedId) {
        CustomStack held = player == null ? null : CustomStack.byItemStack(player.getInventory().getItemInMainHand());
        return held != null && namespacedId != null && namespacedId.equals(held.getNamespacedID());
    }
    public static boolean isHeld(Player player, CustomStack stack) {
        return stack != null && isHeld(player, stack.getNamespacedID());
    }
    public static boolean isHeld(Player player, Material material) {
        return player != null && material != null
                && player.getInventory().getItemInMainHand().getType() == material;
    }
    public static boolean setHeld(Player player, String namespacedId) {
        CustomStack stack = CustomStack.getInstance(namespacedId);
        if (player == null || stack == null
                || !player.getInventory().getItemInMainHand().isEmpty()) { return false; }
        player.getInventory().setItemInMainHand(stack.getItemStack());
        return true;
    }
    public static boolean giveItem(Player player, String namespacedId) {
        CustomStack stack = CustomStack.getInstance(namespacedId);
        if (player == null || stack == null) { return false; }
        ItemStack item = stack.getItemStack();
        if (availableCapacity(player, item) < item.getAmount()) { return false; }
        return player.getInventory().addItem(item).isEmpty();
    }
    public static boolean removeItem(Player player, String namespacedId) {
        if (player == null || namespacedId == null) { return false; }
        ItemStack[] contents = player.getInventory().getStorageContents();
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack item = contents[slot];
            CustomStack custom = CustomStack.byItemStack(item);
            if (custom != null && namespacedId.equals(custom.getNamespacedID())) {
                if (item.getAmount() <= 1) { player.getInventory().setItem(slot, null); }
                else { item.setAmount(item.getAmount() - 1); }
                return true;
            }
        }
        return false;
    }
    private static int availableCapacity(Player player, ItemStack candidate) {
        int capacity = 0;
        for (ItemStack current : player.getInventory().getStorageContents()) {
            if (current == null || current.isEmpty()) {
                capacity += candidate.getMaxStackSize();
            } else if (current.isSimilar(candidate)) {
                capacity += Math.max(0, current.getMaxStackSize() - current.getAmount());
            }
            if (capacity >= candidate.getAmount()) { return capacity; }
        }
        return capacity;
    }
    public static Block blockInFront(Player player) { return blockInFront(player, 5); }
    public static Block blockInFront(Player player, int distance) {
        return player == null || distance < 1 ? null : player.getTargetBlockExact(distance);
    }
    public static Entity entityInFront(Player player) { return entityInFront(player, 5); }
    public static Entity entityInFront(Player player, int distance) {
        if (player == null || distance < 1) { return null; }
        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(), player.getEyeLocation().getDirection(), distance,
                entity -> entity != player);
        return result == null ? null : result.getHitEntity();
    }
}
