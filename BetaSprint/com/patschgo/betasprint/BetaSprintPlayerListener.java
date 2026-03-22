package com.patschgo.betasprint;

import org.bukkit.event.player.*;
import org.bukkit.entity.*;
import org.bukkit.*;
import org.bukkit.inventory.*;
import java.util.*;

public class BetaSprintPlayerListener extends PlayerListener
{
    private final Map<String, Double>  playerEnergy;
    private final Map<String, Boolean> playerExhausted;
    private final Set<String>          activeSprintersThisTick;
    private final Map<String, Long>    lastActivationAt;
    private final Set<String>          sprintDisabled;
    private final Set<String>          keyTriggerActive;
    private final Map<String, Long>    lastSneakPressedAt;
    private int tickCount;

    public BetaSprintPlayerListener() {
        this.playerEnergy            = new HashMap<String, Double>();
        this.playerExhausted         = new HashMap<String, Boolean>();
        this.activeSprintersThisTick = new HashSet<String>();
        this.lastActivationAt        = new HashMap<String, Long>();
        this.sprintDisabled          = new HashSet<String>();
        this.keyTriggerActive        = new HashSet<String>();
        this.lastSneakPressedAt      = new HashMap<String, Long>();
        this.tickCount               = 0;
    }

    public void onPlayerToggleSneak(final PlayerToggleSneakEvent event) {
        if (!BetaSprintPlugin.triggerByKey) {
            return;
        }
        if (!event.isSneaking()) {
            return;
        }
        final String playerName = event.getPlayer().getName();
        if (this.keyTriggerActive.contains(playerName)) {
            this.keyTriggerActive.remove(playerName);
            this.lastSneakPressedAt.remove(playerName);
            return;
        }
        final long now = System.currentTimeMillis();
        final Long previousPressedAt = this.lastSneakPressedAt.get(playerName);
        if (previousPressedAt != null && now - previousPressedAt.longValue() <= 2000L) {
            this.keyTriggerActive.add(playerName);
            this.lastSneakPressedAt.remove(playerName);
        } else {
            this.lastSneakPressedAt.put(playerName, Long.valueOf(now));
        }
    }

    public void onPlayerMove(final PlayerMoveEvent playerMoveEvent) {
        final Player player = playerMoveEvent.getPlayer();
        if (this.sprintDisabled.contains(player.getName())) {
            return;
        }
        if (BetaSprintPlugin.requirePermission && !player.hasPermission("betasprint.use")) {
            return;
        }
        if (!this.isTriggerActive(player)) {
            return;
        }
        if (BetaSprintPlugin.blockInAir && this.isInAir(player)) {
            return;
        }
        if (BetaSprintPlugin.blockInWater && this.isInWater(player)) {
            return;
        }
        final Location from = playerMoveEvent.getFrom();
        final Location to = playerMoveEvent.getTo();
        if (to == null) {
            return;
        }
        if (from.getBlockX() == to.getBlockX() && from.getBlockZ() == to.getBlockZ()) {
            return;
        }
        if (!this.canActivateSprintNow(player)) {
            return;
        }
        if (this.isExhausted(player)) {
            return;
        }
        player.setVelocity(player.getLocation().getDirection().multiply(BetaSprintPlugin.speed).setY(0));
        this.lastActivationAt.put(player.getName(), Long.valueOf(System.currentTimeMillis()));
        this.activeSprintersThisTick.add(player.getName());
    }

    public void onPlayerQuit(final PlayerQuitEvent event) {
        final String name = event.getPlayer().getName();
        this.playerEnergy.remove(name);
        this.playerExhausted.remove(name);
        this.activeSprintersThisTick.remove(name);
        this.lastActivationAt.remove(name);
        this.sprintDisabled.remove(name);
        this.keyTriggerActive.remove(name);
        this.lastSneakPressedAt.remove(name);
    }

    public void setKeyTriggerActive(final String playerName, final boolean enabled) {
        if (enabled) {
            this.keyTriggerActive.add(playerName);
        } else {
            this.keyTriggerActive.remove(playerName);
        }
    }

    public void setSprintEnabled(final String playerName, final boolean enabled) {
        if (enabled) {
            this.sprintDisabled.remove(playerName);
        } else {
            this.sprintDisabled.add(playerName);
        }
    }

    public void tickEnergyUpdate(final Player[] onlinePlayers) {
        this.tickCount++;
        final boolean showMessage = (this.tickCount % BetaSprintPlugin.messagesInterval == 0);
        for (final Player player : onlinePlayers) {
            final String name = player.getName();
            double energy = this.getEnergy(name);
            if (this.activeSprintersThisTick.contains(name)) {
                energy = Math.max(0.0, energy - BetaSprintPlugin.energyLostPerSecond);
                this.playerEnergy.put(name, Double.valueOf(energy));
                if (energy <= 0.0) {
                    this.playerExhausted.put(name, Boolean.valueOf(true));
                    player.sendMessage("\u00a74Stamina: 0% - You Must Rest!");
                } else if (showMessage) {
                    player.sendMessage("\u00a7" + BetaSprintPlugin.energyLostColor + "Stamina: " + this.format(energy) + "%");
                }
            } else if (energy < 100.0) {
                energy = Math.min(100.0, energy + BetaSprintPlugin.energyGainedPerSecond);
                this.playerEnergy.put(name, Double.valueOf(energy));
                if (energy >= 100.0) {
                    if (Boolean.TRUE.equals(this.playerExhausted.get(name))) {
                        this.playerExhausted.put(name, Boolean.valueOf(false));
                    }
                    player.sendMessage("§" + BetaSprintPlugin.energyGainedColor + "Stamina: 100%");
                } else if (showMessage) {
                    player.sendMessage("§" + BetaSprintPlugin.energyGainedColor + "Stamina: " + this.format(energy) + "%");
                }
            }
        }
        this.activeSprintersThisTick.clear();
    }

    private double getEnergy(final String playerName) {
        final Double e = this.playerEnergy.get(playerName);
        return (e == null) ? 100.0 : e.doubleValue();
    }

    private boolean isExhausted(final Player player) {
        final Boolean e = this.playerExhausted.get(player.getName());
        return (e != null) && e.booleanValue();
    }

    private String format(final double energy) {
        return String.valueOf(Math.round(energy * 10.0) / 10.0);
    }

    private boolean canActivateSprintNow(final Player player) {
        final int delayTicks = BetaSprintPlugin.activationDelayTicks;
        if (delayTicks <= 0) {
            return true;
        }
        final long delayMillis = delayTicks * 50L;
        final Long lastActivated = this.lastActivationAt.get(player.getName());
        if (lastActivated == null) {
            return true;
        }
        return System.currentTimeMillis() - lastActivated.longValue() >= delayMillis;
    }

    private boolean isHoldingRequiredItem(final Player player) {
        final ItemStack itemInHand = player.getItemInHand();
        return itemInHand != null && itemInHand.getTypeId() == BetaSprintPlugin.heldItemId;
    }

    private boolean isTriggerActive(final Player player) {
        if (BetaSprintPlugin.triggerByKey) {
            return this.keyTriggerActive.contains(player.getName());
        }
        return this.isHoldingRequiredItem(player);
    }

    private boolean isInWater(final Player player) {
        final Location location = player.getLocation();
        final int feetTypeId = player.getWorld().getBlockAt(location.getBlockX(), location.getBlockY(), location.getBlockZ()).getTypeId();
        final int headTypeId = player.getWorld().getBlockAt(location.getBlockX(), location.getBlockY() + 1, location.getBlockZ()).getTypeId();
        return feetTypeId == 8 || feetTypeId == 9 || headTypeId == 8 || headTypeId == 9;
    }

    private boolean isInAir(final Player player) {
        final Location location = player.getLocation();
        final int belowTypeId = player.getWorld().getBlockAt(location.getBlockX(), location.getBlockY() - 1, location.getBlockZ()).getTypeId();
        return belowTypeId == 0;
    }
}
