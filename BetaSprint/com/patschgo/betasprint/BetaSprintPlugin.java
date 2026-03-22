package com.patschgo.betasprint;

import org.bukkit.plugin.java.*;
import org.bukkit.event.*;
import org.bukkit.plugin.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import java.io.*;
import org.bukkit.util.config.*;

public class BetaSprintPlugin extends JavaPlugin
{
    public static double speed;
    public static int heldItemId;
    public static boolean triggerByKey;
    public static boolean requirePermission;
    public static boolean blockInAir;
    public static boolean blockInWater;
    public static int activationDelayTicks;
    public static double energyLostPerSecond;
    public static double energyGainedPerSecond;
    public static boolean requiresCommandEnabled;
    public static int messagesInterval;
    public static String energyLostColor;
    public static String energyGainedColor;
    private final BetaSprintPlayerListener playerListener;
    
    public BetaSprintPlugin() {
        this.playerListener = new BetaSprintPlayerListener();
    }
    
    public void onEnable() {
        final org.bukkit.plugin.PluginManager pm = this.getServer().getPluginManager();
        pm.registerEvent(Event.Type.PLAYER_MOVE, (Listener)this.playerListener, Event.Priority.Normal, (Plugin)this);
        pm.registerEvent(Event.Type.PLAYER_QUIT, (Listener)this.playerListener, Event.Priority.Normal, (Plugin)this);
        pm.registerEvent(Event.Type.PLAYER_TOGGLE_SNEAK, (Listener)this.playerListener, Event.Priority.Normal, (Plugin)this);
        this.loadConfig();
        final BetaSprintPlayerListener listener = this.playerListener;
        this.getServer().getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
            public void run() {
                listener.tickEnergyUpdate(getServer().getOnlinePlayers());
            }
        }, 20L, 20L);
        final PluginDescriptionFile description = this.getDescription();
        System.out.println("[" + description.getName() + "] v" + description.getVersion() + " is enabled!");
    }
    
    public void onDisable() {
        System.out.println("[" + this.getDescription().getName() + "] disabled.");
    }

    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (!command.getName().equalsIgnoreCase("sprint")) {
            return false;
        }
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }
        final Player player = (Player) sender;
        if (args.length == 0) {
            sender.sendMessage("Usage: /sprint <on|off>");
            return true;
        }
        if (args[0].equalsIgnoreCase("on")) {
            this.playerListener.setSprintEnabled(player.getName(), true);
            sender.sendMessage("§aSprinting enabled.");
        } else if (args[0].equalsIgnoreCase("off")) {
            this.playerListener.setSprintEnabled(player.getName(), false);
            sender.sendMessage("§cSprinting disabled.");
        } else {
            sender.sendMessage("Usage: /sprint <on|off>");
        }
        return true;
    }
    
    private void loadConfig() {
        final File file = new File("plugins/BetaSprint");
        if (!file.exists()) {
            file.mkdir();
        }
        final Configuration configuration = new Configuration(new File(file, "config.yml"));
        configuration.load();
        this.setDefaultIfMissing(configuration, "options.speed", (Object)0.6);
        this.setDefaultIfMissing(configuration, "options.energy-lost-per-second", (Object)2.0);
        this.setDefaultIfMissing(configuration, "options.energy-gained-per-second", (Object)1.0);
        this.setDefaultIfMissing(configuration, "options.requires-command-enabled", (Object)false);
        this.setDefaultIfMissing(configuration, "trigger.mode", (Object)"item");
        this.setDefaultIfMissing(configuration, "trigger.item-id", (Object)288);
        this.setDefaultIfMissing(configuration, "trigger.require-permission", (Object)false);
        this.setDefaultIfMissing(configuration, "trigger.block-in-air", (Object)true);
        this.setDefaultIfMissing(configuration, "trigger.block-in-water", (Object)true);
        this.setDefaultIfMissing(configuration, "trigger.activation-delay-ticks", (Object)5);
        this.setDefaultIfMissing(configuration, "messages.interval", (Object)5);
        this.setDefaultIfMissing(configuration, "messages.energy-lost-color", (Object)"f");
        this.setDefaultIfMissing(configuration, "messages.energy-gained-color", (Object)"f");
        configuration.save();
        BetaSprintPlugin.speed = configuration.getDouble("options.speed", 0.6);
        BetaSprintPlugin.energyLostPerSecond = configuration.getDouble("options.energy-lost-per-second", 2.0);
        BetaSprintPlugin.energyGainedPerSecond = configuration.getDouble("options.energy-gained-per-second", 1.0);
        BetaSprintPlugin.requiresCommandEnabled = configuration.getBoolean("options.requires-command-enabled", false);
        final String triggerMode = configuration.getString("trigger.mode", "item");
        BetaSprintPlugin.triggerByKey = "key".equalsIgnoreCase(triggerMode) || "button".equalsIgnoreCase(triggerMode);
        BetaSprintPlugin.heldItemId = configuration.getInt("trigger.item-id", 288);
        BetaSprintPlugin.requirePermission = configuration.getBoolean("trigger.require-permission", false);
        BetaSprintPlugin.blockInAir = configuration.getBoolean("trigger.block-in-air", true);
        BetaSprintPlugin.blockInWater = configuration.getBoolean("trigger.block-in-water", true);
        BetaSprintPlugin.activationDelayTicks = configuration.getInt("trigger.activation-delay-ticks", 0);
        BetaSprintPlugin.messagesInterval = configuration.getInt("messages.interval", 5);
        BetaSprintPlugin.energyLostColor = configuration.getString("messages.energy-lost-color", "f");
        BetaSprintPlugin.energyGainedColor = configuration.getString("messages.energy-gained-color", "f");
    }

    private void setDefaultIfMissing(final Configuration configuration, final String path, final Object value) {
        if (configuration.getProperty(path) == null) {
            configuration.setProperty(path, value);
        }
    }
}
