package dev.lone.itemsadder.api.scriptinginternal;

import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/** Safe subset of ItemsAdder's legacy scripting helpers. */
@SuppressWarnings("unused")
public class ScriptingUtils {
    public ScriptingUtils() {}
    public static void msg(Player player, String message, boolean legacy) {
        if (player != null && message != null) { player.sendMessage(message); }
    }
    public static void msg(Player player, String message) { msg(player, message, false); }
    public static void msg(Player player, Component message) {
        if (player != null && message != null) { player.sendMessage(message); }
    }
    public static void log(String message) {}
    public static void _runDelayed(long delay, Runnable runnable) {}
    public static Object cast(Class<?> type, Object value) {
        return type != null && type.isInstance(value) ? value : null;
    }
    public static boolean hasData(PersistentDataContainer container, String namespace, String key) {
        NamespacedKey namespacedKey = key(namespace, key);
        return container != null && namespacedKey != null && container.has(namespacedKey);
    }
    public static void removeData(PersistentDataContainer container, String namespace, String key) {
        NamespacedKey namespacedKey = key(namespace, key);
        if (container != null && namespacedKey != null) { container.remove(namespacedKey); }
    }
    public static byte getDataByte(PersistentDataContainer c, String n, String k, byte f) {
        Byte value = get(c, n, k, PersistentDataType.BYTE);
        return value == null ? f : value;
    }
    public static void setDataByte(PersistentDataContainer c, String n, String k, byte v) {
        set(c, n, k, PersistentDataType.BYTE, v);
    }
    public static short getDataShort(PersistentDataContainer c, String n, String k, short f) {
        Short value = get(c, n, k, PersistentDataType.SHORT);
        return value == null ? f : value;
    }
    public static void setDataShort(PersistentDataContainer c, String n, String k, short v) {
        set(c, n, k, PersistentDataType.SHORT, v);
    }
    public static int getDataInt(PersistentDataContainer c, String n, String k, int f) {
        Integer value = get(c, n, k, PersistentDataType.INTEGER);
        return value == null ? f : value;
    }
    public static void setDataInt(PersistentDataContainer c, String n, String k, int v) {
        set(c, n, k, PersistentDataType.INTEGER, v);
    }
    public static long getDataLong(PersistentDataContainer c, String n, String k, long f) {
        Long value = get(c, n, k, PersistentDataType.LONG);
        return value == null ? f : value;
    }
    public static void setDataLong(PersistentDataContainer c, String n, String k, long v) {
        set(c, n, k, PersistentDataType.LONG, v);
    }
    public static float getDataFloat(PersistentDataContainer c, String n, String k, float f) {
        Float value = get(c, n, k, PersistentDataType.FLOAT);
        return value == null ? f : value;
    }
    public static void setDataFloat(PersistentDataContainer c, String n, String k, float v) {
        set(c, n, k, PersistentDataType.FLOAT, v);
    }
    public static double getDataDouble(PersistentDataContainer c, String n, String k, double f) {
        Double value = get(c, n, k, PersistentDataType.DOUBLE);
        return value == null ? f : value;
    }
    public static void setDataDouble(PersistentDataContainer c, String n, String k, double v) {
        set(c, n, k, PersistentDataType.DOUBLE, v);
    }
    public static boolean getDataBool(PersistentDataContainer c, String n, String k, boolean f) {
        Byte value = get(c, n, k, PersistentDataType.BYTE);
        return value == null ? f : value != 0;
    }
    public static void setDataBool(PersistentDataContainer c, String n, String k, boolean v) {
        set(c, n, k, PersistentDataType.BYTE, (byte) (v ? 1 : 0));
    }
    public static String getDataString(PersistentDataContainer c, String n, String k, String f) {
        String value = get(c, n, k, PersistentDataType.STRING);
        return value == null ? f : value;
    }
    public static void setDataString(PersistentDataContainer c, String n, String k, String v) {
        set(c, n, k, PersistentDataType.STRING, v);
    }

    private static NamespacedKey key(String namespace, String key) {
        try {
            return new NamespacedKey(namespace, key);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
    private static <P, C> C get(PersistentDataContainer c, String n, String k, PersistentDataType<P, C> type) {
        NamespacedKey key = key(n, k);
        return c == null || key == null ? null : c.get(key, type);
    }
    private static <P, C> void set(PersistentDataContainer c, String n, String k,
            PersistentDataType<P, C> type, C value) {
        NamespacedKey key = key(n, k);
        if (c != null && key != null && value != null) { c.set(key, type, value); }
    }
}
