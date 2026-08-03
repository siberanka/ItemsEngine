package dev.lone.itemsadder.api;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

/** Legacy ItemsAdder mob ABI. CraftEngine has no corresponding custom-mob registry. */
@SuppressWarnings("unused")
public class CustomMob {
    public CustomMob() {}
    public static CustomMob spawn(String namespacedId, Location location) { return null; }
    public static CustomMob byAlreadySpawned(Entity entity) { return null; }
    public Entity getEntity() { return null; }
    public EntityType getType() { return null; }
    public String getNamespacedID() { return null; }
    public String getNamespace() { return null; }
    public String getName() { return null; }
    public String getId() { return null; }
}
