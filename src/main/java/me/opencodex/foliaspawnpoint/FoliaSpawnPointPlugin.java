package me.opencodex.foliaspawnpoint;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class FoliaSpawnPointPlugin extends JavaPlugin implements Listener {
    private NamespacedKey firstLoginHandledKey;
    private String worldName;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;
    private int teleportDelayTicks;
    private boolean markBeforeTeleport;
    private boolean setBedSpawnLocation;
    private boolean debug;

    @Override
    public void onEnable() {
        firstLoginHandledKey = new NamespacedKey(this, "first_login_handled");
        saveDefaultConfig();
        reloadSettings();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void reloadConfig() {
        super.reloadConfig();
        reloadSettings();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (data.has(firstLoginHandledKey, PersistentDataType.BYTE)) {
            return;
        }

        if (player.hasPlayedBefore()) {
            markHandled(player);
            return;
        }

        if (markBeforeTeleport) {
            markHandled(player);
        }

        player.getScheduler().runDelayed(this, task -> teleportFirstLoginPlayer(player), null, Math.max(1L, teleportDelayTicks));
    }

    private void teleportFirstLoginPlayer(Player player) {
        if (!player.isOnline()) {
            return;
        }

        Location spawnLocation = createSpawnLocation();
        if (spawnLocation == null) {
            return;
        }

        player.teleportAsync(spawnLocation).thenAccept(success -> player.getScheduler().run(this, task -> {
            if (!success) {
                getLogger().warning("Could not teleport first-login player " + player.getName() + " to configured spawn point.");
                return;
            }

            if (!markBeforeTeleport) {
                markHandled(player);
            }
            if (setBedSpawnLocation) {
                player.setBedSpawnLocation(spawnLocation, true);
            }
            if (debug) {
                getLogger().info("Sent first-login player " + player.getName() + " to " + formatLocation(spawnLocation));
            }
        }, null));
    }

    private void markHandled(Player player) {
        player.getPersistentDataContainer().set(firstLoginHandledKey, PersistentDataType.BYTE, (byte) 1);
    }

    private Location createSpawnLocation() {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            getLogger().warning("Configured spawn world is not loaded: " + worldName);
            return null;
        }
        return new Location(world, x, y, z, yaw, pitch);
    }

    private void reloadSettings() {
        worldName = getConfig().getString("spawn.world", "world");
        x = getConfig().getDouble("spawn.x", 0.5D);
        y = getConfig().getDouble("spawn.y", 64.0D);
        z = getConfig().getDouble("spawn.z", 0.5D);
        yaw = (float) getConfig().getDouble("spawn.yaw", 0.0D);
        pitch = (float) getConfig().getDouble("spawn.pitch", 0.0D);
        teleportDelayTicks = Math.max(1, getConfig().getInt("teleport-delay-ticks", 5));
        markBeforeTeleport = getConfig().getBoolean("mark-before-teleport", false);
        setBedSpawnLocation = getConfig().getBoolean("set-bed-spawn-location", false);
        debug = getConfig().getBoolean("debug", false);
    }

    private String formatLocation(Location location) {
        return location.getWorld().getName() + " "
                + location.getX() + " "
                + location.getY() + " "
                + location.getZ();
    }
}
