package com.siberanka.itemsengine;

import com.siberanka.itemsengine.bridge.CraftEngineNetworkTextSupport;
import com.siberanka.itemsengine.bridge.ReflectiveCraftEngineBridge;
import com.siberanka.itemsengine.packet.PacketEventsRuntime;
import com.siberanka.itemsengine.placeholder.PlaceholderSupport;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

/** ItemsEngine lifecycle entry point. */
public final class ItemsEnginePlugin extends JavaPlugin {
    private ScheduledTask startupTask;
    private AutoCloseable placeholderSupport;
    private CraftEngineNetworkTextSupport networkTextSupport;
    private PacketEventsRuntime packetEventsRuntime;

    @Override
    public void onLoad() {
        packetEventsRuntime = PacketEventsRuntime.load(this);
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (getConfig().getInt("schema-version", -1) != 1) {
            getLogger().severe("Unsupported config schema; expected schema-version: 1.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        Plugin craftEngine = Bukkit.getPluginManager().getPlugin("CraftEngine");
        if (craftEngine == null || !craftEngine.isEnabled()) {
            getLogger().severe("CraftEngine is required and must be enabled before ItemsEngine.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        ReflectiveCraftEngineBridge bridge = new ReflectiveCraftEngineBridge(craftEngine, getLogger());
        if (!bridge.available()) {
            getLogger().severe("CraftEngine's stable API surface could not be initialized.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        ItemsEngineProvider.install(bridge);
        networkTextSupport = CraftEngineNetworkTextSupport.create(craftEngine, bridge, getLogger());
        boolean packetListenerRegistered = packetEventsRuntime != null
                && packetEventsRuntime.register(networkTextSupport);
        if (!packetListenerRegistered || !packetEventsRuntime.initialize()) {
            getLogger().severe(
                    "Packet text compatibility is disabled because PacketEvents did not initialize safely.");
            if (packetEventsRuntime != null) {
                packetEventsRuntime.close();
            }
        }
        CraftEngineEventForwarder forwarder =
                new CraftEngineEventForwarder(this, bridge, craftEngine.getClass().getClassLoader());
        forwarder.register();
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                placeholderSupport = PlaceholderSupport.register(this);
            } catch (RuntimeException | LinkageError exception) {
                getLogger().log(
                        java.util.logging.Level.WARNING,
                        "PlaceholderAPI integration could not be registered; continuing without it.",
                        exception);
            }
        }

        // The global scheduler is safe on both Paper and Folia for lifecycle-only work.
        startupTask = Bukkit.getGlobalRegionScheduler().run(this, task -> {
            forwarder.synchronizeAfterDependentsLoad();
            getLogger().info(statusLine());
        });
    }

    @Override
    public void onDisable() {
        if (startupTask != null) {
            startupTask.cancel();
            startupTask = null;
        }
        if (placeholderSupport != null) {
            try {
                placeholderSupport.close();
            } catch (Exception exception) {
                getLogger().log(
                        java.util.logging.Level.WARNING,
                        "PlaceholderAPI integration did not close cleanly.",
                        exception);
            }
            placeholderSupport = null;
        }
        if (packetEventsRuntime != null) {
            packetEventsRuntime.close();
            packetEventsRuntime = null;
        }
        if (networkTextSupport != null) {
            networkTextSupport.close();
            networkTextSupport = null;
        }
        ItemsEngineProvider.reset();
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args) {
        if (args.length == 0 || !args[0].toLowerCase(Locale.ROOT).equals("status")) {
            sender.sendMessage("Usage: /" + label + " status");
            return true;
        }
        sender.sendMessage(statusLine());
        return true;
    }

    @Override
    public @NotNull List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String[] args) {
        return args.length == 1 && "status".startsWith(args[0].toLowerCase(Locale.ROOT))
                ? List.of("status")
                : List.of();
    }

    private String statusLine() {
        var bridge = ItemsEngineProvider.bridge();
        return "ItemsEngine " + getPluginMeta().getVersion()
                + " | CraftEngine " + bridge.detectedVersion()
                + " | loaded=" + ItemsEngineProvider.loaded()
                + " placeholders=" + (placeholderSupport != null)
                + " packets="
                + (packetEventsRuntime == null ? "disabled" : packetEventsRuntime.provider())
                + " packets-active="
                + (packetEventsRuntime != null && packetEventsRuntime.active())
                + " inline-surfaces="
                + (networkTextSupport == null ? 0 : networkTextSupport.installedSurfaces())
                + " | items=" + bridge.itemIds().size()
                + " blocks=" + bridge.blockIds().size()
                + " furniture=" + bridge.furnitureIds().size()
                + " images=" + bridge.imageIds().size();
    }
}
