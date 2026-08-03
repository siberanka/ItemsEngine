package dev.lone.itemsadder.api;

import com.siberanka.itemsengine.ItemsEngineProvider;
import java.util.Set;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

/** Legacy complex-furniture ABI; CraftEngine display furniture is exposed by {@link CustomFurniture}. */
@SuppressWarnings("unused")
public class CustomComplexFurniture {
    private LivingEntity entity;

    public CustomComplexFurniture() {}
    public static Set<String> getNamespacedIdsInRegistry() {
        return ItemsEngineProvider.bridge().furnitureIds();
    }
    public static CustomComplexFurniture byAlreadySpawned(LivingEntity entity) { return null; }
    public static CustomComplexFurniture byAlreadySpawned(Block block) { return null; }
    public static CustomComplexFurniture spawn(
            String namespacedId, Location location, BlockFace facing, boolean small) { return null; }
    public void remove(boolean dropLoot) {
        if (entity != null && ItemsEngineProvider.bridge().removeFurniture(entity, dropLoot)) {
            entity = null;
        }
    }
    public static void remove(LivingEntity entity, boolean dropLoot) {
        ItemsEngineProvider.bridge().removeFurniture(entity, dropLoot);
    }
    public void teleport(Entity target) {
        if (target != null) {
            teleport(target.getLocation());
        }
    }
    public void teleport(Location location) {
        if (entity != null && location != null) {
            entity.teleportAsync(location);
        }
    }
    public void setColor(Color color) {}
    public Integer getOriginalLightLevel() {
        return entity == null ? null : Integer.valueOf(entity.getLocation().getBlock().getLightLevel());
    }
    public Boolean getOriginalIsSolid() { return null; }
    public void setCurrentLightLevel(int lightLevel) {}
    public LivingEntity getEntity() { return entity; }
}
