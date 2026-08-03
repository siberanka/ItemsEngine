package dev.lone.itemsadder.api.FontImages;

import java.util.Arrays;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/** Minimal textured-inventory adapter using CraftEngine image components in the title. */
@SuppressWarnings("unused")
public class TexturedInventoryWrapper {
    private final Inventory inventory;

    public TexturedInventoryWrapper(
            InventoryHolder owner,
            int size,
            String displayName,
            int titleOffset,
            int textureOffset,
            FontImageWrapper... textures) {
        inventory = Bukkit.createInventory(owner, size, title(displayName, textures));
    }

    public TexturedInventoryWrapper(
            InventoryHolder owner,
            InventoryType type,
            String displayName,
            int titleOffset,
            int textureOffset,
            FontImageWrapper... textures) {
        inventory = Bukkit.createInventory(owner, type, title(displayName, textures));
    }

    public TexturedInventoryWrapper(
            InventoryHolder owner, int size, int textureOffset, FontImageWrapper... textures) {
        this(owner, size, "", 0, textureOffset, textures);
    }

    public TexturedInventoryWrapper(
            InventoryHolder owner,
            InventoryType type,
            int textureOffset,
            FontImageWrapper... textures) {
        this(owner, type, "", 0, textureOffset, textures);
    }

    public TexturedInventoryWrapper(
            InventoryHolder owner,
            InventoryType type,
            String displayName,
            FontImageWrapper texture,
            int titleOffset,
            int textureOffset) {
        this(owner, type, displayName, titleOffset, textureOffset, texture);
    }

    public TexturedInventoryWrapper(
            InventoryHolder owner,
            int size,
            String displayName,
            FontImageWrapper texture,
            int titleOffset,
            int textureOffset) {
        this(owner, size, displayName, titleOffset, textureOffset, texture);
    }

    public TexturedInventoryWrapper(
            InventoryHolder owner, int size, FontImageWrapper texture, int textureOffset) {
        this(owner, size, "", 0, textureOffset, texture);
    }

    public TexturedInventoryWrapper(
            InventoryHolder owner,
            InventoryType type,
            String displayName,
            FontImageWrapper texture) {
        this(owner, type, displayName, 0, 0, texture);
    }

    public TexturedInventoryWrapper(
            InventoryHolder owner,
            InventoryType type,
            String displayName,
            FontImageWrapper texture,
            int textureOffset) {
        this(owner, type, displayName, 0, textureOffset, texture);
    }

    public TexturedInventoryWrapper(
            InventoryHolder owner, int size, String displayName, FontImageWrapper texture) {
        this(owner, size, displayName, 0, 0, texture);
    }

    public TexturedInventoryWrapper(
            InventoryHolder owner,
            int size,
            String displayName,
            FontImageWrapper texture,
            int textureOffset) {
        this(owner, size, displayName, 0, textureOffset, texture);
    }

    public static void setPlayerInventoryTexture(
            Player player, FontImageWrapper texture, String displayName) {}

    public static void setPlayerInventoryTexture(Player player, FontImageWrapper texture) {}

    public static void setPlayerInventoryTexture(
            Player player, FontImageWrapper texture, int textureOffset) {}

    public static void setPlayerInventoryTexture(
            Player player,
            FontImageWrapper texture,
            String displayName,
            int titleOffset,
            int textureOffset) {}

    public Inventory getInternal() {
        return inventory;
    }

    public void showInventory(Player player) {
        if (player != null && Bukkit.isOwnedByCurrentRegion(player)) {
            player.openInventory(inventory);
        }
    }

    private static Component title(String displayName, FontImageWrapper... textures) {
        Component result = Component.empty();
        if (textures != null) {
            for (FontImageWrapper texture : Arrays.asList(textures)) {
                if (texture != null) {
                    result = result.append(texture.asComponent());
                }
            }
        }
        return result.append(Component.text(displayName == null ? "" : displayName));
    }
}
