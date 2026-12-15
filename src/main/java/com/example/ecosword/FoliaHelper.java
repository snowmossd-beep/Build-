package com.example.ecosword;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;

public final class FoliaHelper {
    private static boolean isFolia = false;

    static {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            isFolia = true;
        } catch (ClassNotFoundException ignored) {
            isFolia = false;
        }
    }

    private FoliaHelper() {}

    public static boolean isFolia() {
        return isFolia;
    }

    public static void runEntity(Plugin plugin, Entity entity, Runnable task) {
        if (isFolia) {
            entity.getScheduler().run(plugin, scheduledTask -> task.run(), null);
        } else {
            plugin.getServer().getScheduler().runTask(plugin, task);
        }
    }

    public static void runEntityLater(Plugin plugin, Entity entity, Runnable task, long delayTicks) {
        if (isFolia) {
            entity.getScheduler().runDelayed(plugin, scheduledTask -> task.run(), null, Math.max(1L, delayTicks));
        } else {
            plugin.getServer().getScheduler().runTaskLater(plugin, task, Math.max(1L, delayTicks));
        }
    }

    public static void runLocation(Plugin plugin, Location loc, Runnable task) {
        if (isFolia) {
            plugin.getServer().getRegionScheduler().run(plugin, loc, scheduledTask -> task.run());
        } else {
            plugin.getServer().getScheduler().runTask(plugin, task);
        }
    }

    public static void runAsync(Plugin plugin, Runnable task, long delayMs, long periodMs) {
        if (isFolia) {
            plugin.getServer().getAsyncScheduler().runAtFixedRate(
                    plugin,
                    scheduledTask -> task.run(),
                    Math.max(1L, delayMs),
                    Math.max(1L, periodMs),
                    TimeUnit.MILLISECONDS
            );
        } else {
            long delayTicks = Math.max(1L, delayMs / 50L);
            long periodTicks = Math.max(1L, periodMs / 50L);
            plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, task, delayTicks, periodTicks);
        }
    }
}
