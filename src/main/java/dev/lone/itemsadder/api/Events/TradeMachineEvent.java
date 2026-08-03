package dev.lone.itemsadder.api.Events;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.MerchantRecipe;

@SuppressWarnings("unused")
public abstract class TradeMachineEvent extends PlayerEvent {
    private String namespacedId;
    private String title;
    private String permission;
    private List<MerchantRecipe> recipes = List.of();
    protected TradeMachineEvent(Player player) { super(player); }
    protected TradeMachineEvent(Player player, String namespacedId, String title, String permission) {
        super(player);
        this.namespacedId = namespacedId;
        this.title = title;
        this.permission = permission;
    }
    public String getNamespacedID() { return namespacedId; }
    public String getTitle() { return title; }
    public String getPermission() { return permission; }
    public List<MerchantRecipe> getRecipes() { return List.copyOf(recipes); }
    public void setRecipes(List<MerchantRecipe> recipes) {
        this.recipes = recipes == null ? List.of() : new ArrayList<>(recipes);
    }
    public enum Type {}
}
