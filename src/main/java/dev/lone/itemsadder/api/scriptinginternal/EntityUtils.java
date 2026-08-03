package dev.lone.itemsadder.api.scriptinginternal;

import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataContainer;

@SuppressWarnings("unused")
public class EntityUtils {
    public EntityUtils() {}
    private static PersistentDataContainer data(Entity entity) {
        return entity == null ? null : entity.getPersistentDataContainer();
    }
    public static boolean hasData(Entity e, String n, String k) { return ScriptingUtils.hasData(data(e), n, k); }
    public static void removeData(Entity e, String n, String k) { ScriptingUtils.removeData(data(e), n, k); }
    public static void setDataByte(Entity e, String n, String k, byte v) { ScriptingUtils.setDataByte(data(e), n, k, v); }
    public static byte getDataByte(Entity e, String n, String k, byte f) { return ScriptingUtils.getDataByte(data(e), n, k, f); }
    public static void setDataShort(Entity e, String n, String k, short v) { ScriptingUtils.setDataShort(data(e), n, k, v); }
    public static short getDataShort(Entity e, String n, String k, short f) { return ScriptingUtils.getDataShort(data(e), n, k, f); }
    public static void setDataInt(Entity e, String n, String k, int v) { ScriptingUtils.setDataInt(data(e), n, k, v); }
    public static int getDataInt(Entity e, String n, String k, int f) { return ScriptingUtils.getDataInt(data(e), n, k, f); }
    public static void setDataLong(Entity e, String n, String k, long v) { ScriptingUtils.setDataLong(data(e), n, k, v); }
    public static long getDataLong(Entity e, String n, String k, long f) { return ScriptingUtils.getDataLong(data(e), n, k, f); }
    public static void setDataFloat(Entity e, String n, String k, float v) { ScriptingUtils.setDataFloat(data(e), n, k, v); }
    public static float getDataFloat(Entity e, String n, String k, float f) { return ScriptingUtils.getDataFloat(data(e), n, k, f); }
    public static void setDataDouble(Entity e, String n, String k, double v) { ScriptingUtils.setDataDouble(data(e), n, k, v); }
    public static double getDataDouble(Entity e, String n, String k, double f) { return ScriptingUtils.getDataDouble(data(e), n, k, f); }
    public static void setDataBool(Entity e, String n, String k, boolean v) { ScriptingUtils.setDataBool(data(e), n, k, v); }
    public static boolean getDataBool(Entity e, String n, String k, boolean f) { return ScriptingUtils.getDataBool(data(e), n, k, f); }
    public static void setDataString(Entity e, String n, String k, String v) { ScriptingUtils.setDataString(data(e), n, k, v); }
    public static String getDataString(Entity e, String n, String k, String f) { return ScriptingUtils.getDataString(data(e), n, k, f); }
}
