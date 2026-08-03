package dev.lone.itemsadder.api.Events;

import dev.lone.itemsadder.api.CustomComplexFurniture;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

@SuppressWarnings("unused")
abstract class ComplexFurnitureEvent extends Event {
    private final CustomComplexFurniture furniture;
    private final String namespacedId;
    private final Player player;
    protected ComplexFurnitureEvent() { this(null, null, null); }
    protected ComplexFurnitureEvent(
            Player player, CustomComplexFurniture furniture, String namespacedId) {
        this.player = player;
        this.furniture = furniture;
        this.namespacedId = namespacedId;
    }
    public CustomComplexFurniture getFurniture() { return furniture; }
    public String getNamespacedID() { return namespacedId; }
    public Player getPlayer() { return player; }
}
