package dev.lone.itemsadder.api.scriptinginternal;

import dev.lone.itemsadder.api.CustomStack;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;

@SuppressWarnings("unused")
public class ItemsUtils {
    public ItemsUtils() {}
    public static boolean isCustom(ItemStack item) { return CustomStack.byItemStack(item) != null; }
    public static CustomStack customStack(String id) { return CustomStack.getInstance(id); }
    public static CustomStack customStack(String id, int amount) {
        CustomStack stack = customStack(id);
        if (stack != null && amount > 0) { stack.getItemStack().setAmount(amount); }
        return stack;
    }
    public static ItemStack newStack(Material material) { return newStack(material, 1); }
    public static ItemStack newStack(Material material, int amount) {
        return material == null || amount < 1 ? null : new ItemStack(material, amount);
    }
    public static boolean hasData(ItemStack i, String n, String k) { return ScriptingUtils.hasData(data(i), n, k); }
    public static void removeData(ItemStack i, String n, String k) { mutate(i, c -> ScriptingUtils.removeData(c, n, k)); }
    public static byte getDataByte(ItemStack i, String n, String k, byte f) { return ScriptingUtils.getDataByte(data(i), n, k, f); }
    public static void setDataByte(ItemStack i, String n, String k, byte v) { mutate(i, c -> ScriptingUtils.setDataByte(c, n, k, v)); }
    public static short getDataShort(ItemStack i, String n, String k, short f) { return ScriptingUtils.getDataShort(data(i), n, k, f); }
    public static void setDataShort(ItemStack i, String n, String k, short v) { mutate(i, c -> ScriptingUtils.setDataShort(c, n, k, v)); }
    public static int getDataInt(ItemStack i, String n, String k, int f) { return ScriptingUtils.getDataInt(data(i), n, k, f); }
    public static void setDataInt(ItemStack i, String n, String k, int v) { mutate(i, c -> ScriptingUtils.setDataInt(c, n, k, v)); }
    public static long getDataLong(ItemStack i, String n, String k, long f) { return ScriptingUtils.getDataLong(data(i), n, k, f); }
    public static void setDataLong(ItemStack i, String n, String k, long v) { mutate(i, c -> ScriptingUtils.setDataLong(c, n, k, v)); }
    public static float getDataFloat(ItemStack i, String n, String k, float f) { return ScriptingUtils.getDataFloat(data(i), n, k, f); }
    public static void setDataFloat(ItemStack i, String n, String k, float v) { mutate(i, c -> ScriptingUtils.setDataFloat(c, n, k, v)); }
    public static double getDataDouble(ItemStack i, String n, String k, double f) { return ScriptingUtils.getDataDouble(data(i), n, k, f); }
    public static void setDataDouble(ItemStack i, String n, String k, double v) { mutate(i, c -> ScriptingUtils.setDataDouble(c, n, k, v)); }
    public static boolean getDataBool(ItemStack i, String n, String k, boolean f) { return ScriptingUtils.getDataBool(data(i), n, k, f); }
    public static void setDataBool(ItemStack i, String n, String k, boolean v) { mutate(i, c -> ScriptingUtils.setDataBool(c, n, k, v)); }
    public static String getDataString(ItemStack i, String n, String k, String f) { return ScriptingUtils.getDataString(data(i), n, k, f); }
    public static void setDataString(ItemStack i, String n, String k, String v) { mutate(i, c -> ScriptingUtils.setDataString(c, n, k, v)); }
    public static boolean hasData(CustomStack s, String n, String k) { return s != null && hasData(s.getItemStack(), n, k); }
    public static byte getDataByte(CustomStack s, String n, String k, byte f) { return getDataByte(item(s), n, k, f); }
    public static void setDataByte(CustomStack s, String n, String k, byte v) { setDataByte(item(s), n, k, v); }
    public static short getDataShort(CustomStack s, String n, String k, short f) { return getDataShort(item(s), n, k, f); }
    public static void setDataShort(CustomStack s, String n, String k, short v) { setDataShort(item(s), n, k, v); }
    public static int getDataInt(CustomStack s, String n, String k, int f) { return getDataInt(item(s), n, k, f); }
    public static void setDataInt(CustomStack s, String n, String k, int v) { setDataInt(item(s), n, k, v); }
    public static long getDataLong(CustomStack s, String n, String k, long f) { return getDataLong(item(s), n, k, f); }
    public static void setDataLong(CustomStack s, String n, String k, long v) { setDataLong(item(s), n, k, v); }
    public static float getDataFloat(CustomStack s, String n, String k, float f) { return getDataFloat(item(s), n, k, f); }
    public static void setDataFloat(CustomStack s, String n, String k, float v) { setDataFloat(item(s), n, k, v); }
    public static double getDataDouble(CustomStack s, String n, String k, double f) { return getDataDouble(item(s), n, k, f); }
    public static void setDataDouble(CustomStack s, String n, String k, double v) { setDataDouble(item(s), n, k, v); }
    public static boolean getDataBool(CustomStack s, String n, String k, boolean f) { return getDataBool(item(s), n, k, f); }
    public static void setDataBool(CustomStack s, String n, String k, boolean v) { setDataBool(item(s), n, k, v); }
    public static String getDataString(CustomStack s, String n, String k, String f) { return getDataString(item(s), n, k, f); }
    public static void setDataString(CustomStack s, String n, String k, String v) { setDataString(item(s), n, k, v); }

    private static ItemStack item(CustomStack stack) { return stack == null ? null : stack.getItemStack(); }
    private static PersistentDataContainer data(ItemStack item) {
        return item == null || !item.hasItemMeta() ? null : item.getItemMeta().getPersistentDataContainer();
    }
    private static void mutate(ItemStack item, Consumer<PersistentDataContainer> action) {
        if (item == null) { return; }
        ItemMeta meta = item.getItemMeta();
        action.accept(meta.getPersistentDataContainer());
        item.setItemMeta(meta);
    }
}
