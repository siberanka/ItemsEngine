package dev.lone.itemsadder.api;

import com.siberanka.itemsengine.ItemsEngineProvider;
import java.util.Set;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;

/** ItemsAdder-compatible furniture wrapper backed by CraftEngine furniture. */
@SuppressWarnings("unused")
public class CustomFurniture extends CustomStack {
    private Entity entity;

    protected CustomFurniture() {}

    private CustomFurniture(String namespacedId, Entity entity) {
        super(namespacedId, ItemsEngineProvider.bridge().buildItem(namespacedId, 1));
        this.entity = entity;
    }

    public static Set<String> getNamespacedIdsInRegistry() {
        return ItemsEngineProvider.bridge().furnitureIds();
    }

    public static CustomFurniture byAlreadySpawned(Entity entity) {
        String id = ItemsEngineProvider.bridge().furnitureId(entity);
        return id == null ? null : new CustomFurniture(id, entity);
    }

    public static CustomFurniture byAlreadySpawned(Block block) {
        if (block == null || block.getWorld() == null) {
            return null;
        }
        return block.getWorld().getNearbyEntities(block.getBoundingBox()).stream()
                .map(CustomFurniture::byAlreadySpawned)
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    public static CustomFurniture spawnPreciseNonSolid(String namespacedId, Location location) {
        Entity placed = ItemsEngineProvider.bridge().placeFurniture(namespacedId, location);
        return placed == null ? null : new CustomFurniture(namespacedId, placed);
    }

    public static CustomFurniture spawn(String namespacedId, Block blockLocation) {
        return blockLocation == null
                ? null
                : spawnPreciseNonSolid(namespacedId, blockLocation.getLocation());
    }

    public void remove(boolean dropLoot) {
        if (entity != null && ItemsEngineProvider.bridge().removeFurniture(entity, dropLoot)) {
            entity = null;
        }
    }

    public static void remove(Entity entity, boolean dropLoot) {
        ItemsEngineProvider.bridge().removeFurniture(entity, dropLoot);
    }

    public void teleport(Entity target) {
        if (target != null) {
            teleport(target.getLocation());
        }
    }

    public void teleport(Location location) {
        if (entity != null && location != null && location.getWorld() != null) {
            entity.teleportAsync(location);
        }
    }

    public void replaceFurniture(String namespacedId) {
        replaceFurniture(namespacedId, null);
    }

    public void replaceFurniture(String namespacedId, Color color) {
        if (entity == null) {
            return;
        }
        Location location = entity.getLocation();
        if (ItemsEngineProvider.bridge().removeFurniture(entity, false)) {
            Entity replacement = ItemsEngineProvider.bridge().placeFurniture(namespacedId, location);
            if (replacement != null) {
                entity = replacement;
                this.namespacedId = namespacedId;
                this.itemStack = ItemsEngineProvider.bridge().buildItem(namespacedId, 1);
            }
        }
    }

    public void setColor(Color color) {}

    public int getOriginalLightLevel() {
        return entity == null ? 0 : entity.getLocation().getBlock().getLightLevel();
    }

    public void setCurrentLightLevel(int lightLevel) {}

    public Entity getArmorstand() {
        return entity;
    }

    public Entity getEntity() {
        return entity;
    }
}
