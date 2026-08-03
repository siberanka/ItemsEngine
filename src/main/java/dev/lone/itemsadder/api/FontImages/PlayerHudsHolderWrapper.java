package dev.lone.itemsadder.api.FontImages;

import org.bukkit.entity.Player;

/** Compatibility holder; CraftEngine has no ItemsAdder HUD state equivalent. */
@SuppressWarnings("unused")
public class PlayerHudsHolderWrapper {
    private final Player player;

    public PlayerHudsHolderWrapper(Player player) {
        this.player = player;
    }

    public boolean exists() {
        return player != null && player.isOnline();
    }

    public Player getPlayer() {
        return player;
    }

    public void recalculateOffsets() {}

    public void sendUpdate() {}
}
