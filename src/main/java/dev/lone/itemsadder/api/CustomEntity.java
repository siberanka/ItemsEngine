package dev.lone.itemsadder.api;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Consumer;

/** Class-loading-compatible ItemsAdder custom-entity facade; unsupported operations fail closed. */
@SuppressWarnings({"removal", "unused"})
public class CustomEntity {
    protected Entity entity;
    protected String namespacedId;

    public CustomEntity() {}
    public static Set<String> getNamespacedIdsInRegistry() { return Set.of(); }
    public static boolean isInRegistry(String namespacedId) { return false; }
    public static CustomEntity spawn(String namespacedId, Location location) { return null; }
    public static CustomEntity spawn(String namespacedId, Location location, boolean playSound) { return null; }
    public static CustomEntity spawn(String namespacedId, Location location, List<Player> viewers,
            boolean playSound, Consumer<LivingEntity> consumer) { return null; }
    public static CustomEntity spawn(String namespacedId, Location location, boolean playSound,
            boolean showNametag, boolean visible) { return null; }
    public static CustomEntity spawn(String namespacedId, Location location, List<Player> viewers,
            boolean playSound, boolean showNametag, boolean visible, Consumer<LivingEntity> consumer) { return null; }
    public static CustomEntity convert(String namespacedId, LivingEntity entity) { return null; }
    public static CustomEntity convert(String namespacedId, LivingEntity entity, boolean playSound) { return null; }
    public static CustomEntity convert(String namespacedId, LivingEntity entity, boolean playSound,
            boolean showNametag, boolean visible, boolean preserveEquipment) { return null; }
    public static CustomEntity convert(String namespacedId, LivingEntity entity,
            List<Player> viewers, boolean playSound) { return null; }
    public static CustomEntity byAlreadySpawned(Entity entity) { return null; }
    public static boolean isCustomEntity(Entity entity) { return false; }
    public static boolean isCustomEntity(UUID uuid) { return false; }
    public Entity getEntity() { return entity; }
    public EntityType getType() { return entity == null ? null : entity.getType(); }
    public Location getLocation() { return entity == null ? null : entity.getLocation(); }
    public void teleport(Location location) {
        if (entity != null && location != null) {
            entity.teleportAsync(location);
        }
    }
    public String getNamespacedID() { return namespacedId; }
    public String getNamespace() { return part(0); }
    public String getId() { return part(1); }
    public void respawn(Player player) {}
    public void addViewer(Player player) {}
    public void removeViewer(Player player) {}
    public void setFrustumCulling(boolean enabled) {}
    public boolean getFrustumCulling() { return false; }
    public boolean playAnimation(String animation, Runnable whenDone) { return false; }
    public boolean playAnimation(String animation) { return false; }
    public void stopAnimation() {}
    public boolean isPlayingAnimation(String animation) { return false; }
    public static boolean hasAnimation(String namespacedId, String animation) { return false; }
    public boolean hasAnimation(String animation) { return false; }
    public static List<String> getAnimationsNames(String namespacedId) { return List.of(); }
    public List<String> getAnimationsNames() { return List.of(); }
    public void destroy() {}
    public void playDamageEffect(boolean playSound) {}
    public void setColorAllBones(int color) {}
    public void setEnchantedAllBones(boolean enchanted) {}
    public boolean hasMountBones() { return false; }
    public boolean addPassenger(LivingEntity passenger) { return false; }
    public static void removePassenger(LivingEntity passenger) {}
    public Set<LivingEntity> getPassengers() { return Set.of(); }
    public boolean hasPassenger(LivingEntity passenger) { return false; }
    public boolean hasPassenger() { return false; }
    public Set<Bone> getBones() { return Set.of(); }
    public Set<MountBone> getMountBones() { return Set.of(); }
    public Bone getBone(String name) { return null; }
    public MountBone getMountBoneByPassenger(LivingEntity passenger) { return null; }
    public List<ItemStack> getLoot() { return List.of(); }
    public List<ItemStack> getLoot(ItemStack tool) { return List.of(); }
    public static List<ItemStack> getLoot(LivingEntity entity, ItemStack tool) { return List.of(); }

    private String part(int index) {
        if (namespacedId == null) { return null; }
        int separator = namespacedId.indexOf(':');
        if (separator < 0) { return null; }
        return index == 0 ? namespacedId.substring(0, separator) : namespacedId.substring(separator + 1);
    }

    public static class Bone {
        public Bone() {}
        public String getName() { return null; }
        public int getOrdinal() { return 0; }
        public int getId() { return 0; }
        public Location getLocation() { return null; }
        public int getColor() { return 0; }
        public void setColor(int color) {}
        public boolean getEnchanted() { return false; }
        public void setEnchanted(boolean enchanted) {}
    }

    public static class MountBone extends Bone {
        public LivingEntity getPassenger() { return null; }
        public boolean setPassenger(LivingEntity passenger) { return false; }
        public void removePassenger() {}
        public void setLocked(boolean locked) {}
        public boolean isLocked() { return false; }
        public void setCanControl(boolean canControl) {}
        public boolean canControl() { return false; }
    }
}
