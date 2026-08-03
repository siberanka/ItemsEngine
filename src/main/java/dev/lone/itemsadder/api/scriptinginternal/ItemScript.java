package dev.lone.itemsadder.api.scriptinginternal;

import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

@SuppressWarnings("unused")
public class ItemScript {
    public ItemScript() {}
    public void handleEvent(Plugin plugin, Event event, Player player,
            CustomStack customStack, ItemStack itemStack) {}
}
