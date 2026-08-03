package dev.lone.itemsadder.api.scriptinginternal;

import dev.lone.itemsadder.api.CustomBlock;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/** Legacy scripting ABI. World mutations remain caller-thread operations. */
@SuppressWarnings("unused")
public class WorldUtils {
    public WorldUtils() {}
    public static boolean isCustom(Block block) { return CustomBlock.byAlreadyPlaced(block) != null; }
    public static CustomBlock customBlock(Block block) { return CustomBlock.byAlreadyPlaced(block); }
    public static CustomBlock customBlock(Location location) {
        return location == null || location.getWorld() == null ? null : customBlock(location.getBlock());
    }
    public static Block block(String world, int x, int y, int z) {
        World value = Bukkit.getWorld(world);
        return value == null ? null : value.getBlockAt(x, y, z);
    }
    public static Block block(World world, int x, int y, int z) {
        return world == null ? null : world.getBlockAt(x, y, z);
    }
    public static Block block(Location location) {
        return location == null || location.getWorld() == null ? null : location.getBlock();
    }
    public static void removeBlock(Block block) {
        if (block != null) { CustomBlock.remove(block.getLocation()); }
    }
    public static void placeBlock(Block block, Material material) {
        if (block != null && material != null) { block.setType(material); }
    }
    public static boolean placeBlock(Block block, String namespacedId) {
        return block != null && CustomBlock.place(namespacedId, block.getLocation()) != null;
    }
    public static void placeBlock(Block block, CustomBlock customBlock) {
        if (block != null && customBlock != null) { customBlock.place(block.getLocation()); }
    }
    public static Location location(String world, int x, int y, int z) {
        World value = Bukkit.getWorld(world);
        return value == null ? null : new Location(value, x, y, z);
    }
    public static void breakBlockNaturally(Player player, int x, int y, int z) {
        if (player != null) { breakBlockNaturally(player, player.getWorld().getBlockAt(x, y, z)); }
    }
    public static void breakBlockNaturally(Player player, Block block) {
        if (block != null) { block.breakNaturally(player == null ? null : player.getInventory().getItemInMainHand()); }
    }
    public static void breakBlockNaturally(Block block) { if (block != null) { block.breakNaturally(); } }
    public static void playParticle(Location location, String particle) {}
    public static void playParticle(Location location, String particle, int count) {}
    public static void playParticle(World world, double x, double y, double z, String particle,
            int count, double offsetX, double offsetY, double offsetZ, double extra) {}
    public static void playParticle(Location location, String particle, int count,
            double offsetX, double offsetY, double offsetZ, double extra) {}
    public static void playSound(Location location, String sound) {}
    public static void playSound(Location location, String sound, float volume, float pitch) {}
    public static boolean hasData(Block block, String namespace, String key) { return false; }
    public static void removeData(Block block, String namespace, String key) {}
    public static void setDataByte(Block block, String namespace, String key, byte value) {}
    public static void setDataShort(Block block, String namespace, String key, short value) {}
    public static void setDataInt(Block block, String namespace, String key, int value) {}
    public static void setDataLong(Block block, String namespace, String key, long value) {}
    public static void setDataFloat(Block block, String namespace, String key, float value) {}
    public static void setDataDouble(Block block, String namespace, String key, double value) {}
    public static void setDataBool(Block block, String namespace, String key, boolean value) {}
    public static void setDataString(Block block, String namespace, String key, String value) {}
    public static byte getDataByte(Block block, String namespace, String key, byte fallback) { return fallback; }
    public static short getDataShort(Block block, String namespace, String key, short fallback) { return fallback; }
    public static int getDataInt(Block block, String namespace, String key, int fallback) { return fallback; }
    public static long getDataLong(Block block, String namespace, String key, long fallback) { return fallback; }
    public static float getDataFloat(Block block, String namespace, String key, float fallback) { return fallback; }
    public static double getDataDouble(Block block, String namespace, String key, double fallback) { return fallback; }
    public static boolean getDataBool(Block block, String namespace, String key, boolean fallback) { return fallback; }
    public static String getDataString(Block block, String namespace, String key, String fallback) { return fallback; }
}
