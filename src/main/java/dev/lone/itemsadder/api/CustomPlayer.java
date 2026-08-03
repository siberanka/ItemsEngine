package dev.lone.itemsadder.api;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

/** Legacy ItemsAdder custom-player ABI; CraftEngine does not expose this feature. */
@SuppressWarnings("unused")
public class CustomPlayer extends CustomEntity {
    protected CustomPlayer() {}
    public String getPlayerName() { return entity instanceof Player player ? player.getName() : null; }
    @Override public boolean playAnimation(String animation) { return false; }
    @Override public void stopAnimation() {}
    public static CustomPlayer spawn(String namespacedId, Location location) { return null; }
    public static CustomPlayer byAlreadySpawned(Entity entity) { return null; }
    public static void playEmote(Player player, String emote) {}
    public static void stopEmote(Player player) {}
}
