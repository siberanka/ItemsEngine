package com.siberanka.itemsengine.placeholder;

import com.siberanka.itemsengine.ItemsEnginePlugin;
import com.siberanka.itemsengine.ItemsEngineProvider;
import dev.lone.itemsadder.api.Events.ItemsAdderLoadDataEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

/** Optional internal PlaceholderAPI expansions matching ItemsAdder's public formats. */
public final class PlaceholderSupport implements AutoCloseable, Listener {
    private final ItemsEnginePlugin plugin;
    private final PlaceholderResolver resolver;
    private final List<PlaceholderExpansion> expansions = new ArrayList<>();

    private PlaceholderSupport(ItemsEnginePlugin plugin) {
        this.plugin = plugin;
        this.resolver = new PlaceholderResolver(
                ItemsEngineProvider.bridge(), plugin.getPluginMeta().getVersion());
    }

    public static PlaceholderSupport register(ItemsEnginePlugin plugin) {
        PlaceholderSupport support = new PlaceholderSupport(plugin);
        support.register("img", support.resolver::image);
        support.register("iaplayerstat", support.resolver::playerStat);
        support.register("itemsadder", support.resolver::itemsAdder);
        Bukkit.getPluginManager().registerEvents(support, plugin);
        support.resolver.refresh();
        return support;
    }

    @EventHandler
    public void onItemsReload(ItemsAdderLoadDataEvent event) {
        resolver.refresh();
    }

    @Override
    public void close() {
        HandlerList.unregisterAll(this);
        for (PlaceholderExpansion expansion : expansions) {
            expansion.unregister();
        }
        expansions.clear();
    }

    private void register(String identifier, ImageFunction function) {
        register(identifier, (player, parameters) -> function.apply(parameters));
    }

    private void register(String identifier, BiFunction<OfflinePlayer, String, String> function) {
        PlaceholderExpansion expansion = new ResolverExpansion(identifier, function);
        if (expansion.register()) {
            expansions.add(expansion);
            plugin.getLogger().info("Registered PlaceholderAPI expansion: " + identifier);
        } else {
            plugin.getLogger().warning(
                    "PlaceholderAPI expansion is already owned by another plugin: " + identifier);
        }
    }

    @FunctionalInterface
    private interface ImageFunction {
        String apply(String parameters);
    }

    private final class ResolverExpansion extends PlaceholderExpansion {
        private final String identifier;
        private final BiFunction<OfflinePlayer, String, String> function;

        private ResolverExpansion(
                String identifier, BiFunction<OfflinePlayer, String, String> function) {
            this.identifier = identifier;
            this.function = function;
        }

        @Override public @NotNull String getIdentifier() { return identifier; }
        @Override public @NotNull String getAuthor() { return "siberanka"; }
        @Override public @NotNull String getVersion() { return plugin.getPluginMeta().getVersion(); }
        @Override public boolean persist() { return true; }

        @Override
        public String onRequest(OfflinePlayer player, @NotNull String parameters) {
            return function.apply(player, parameters);
        }
    }
}
