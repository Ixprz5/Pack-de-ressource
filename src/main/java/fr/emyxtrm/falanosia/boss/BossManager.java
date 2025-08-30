package fr.emyxtrm.falanosia.boss;

import fr.emyxtrm.falanosia.Falanosia;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BossManager implements Listener {

    private final Falanosia plugin;
    private final Map<String, Class<? extends Boss>> registeredBosses = new HashMap<>();
    private final Map<UUID, Boss> activeBosses = new HashMap<>();

    public BossManager(Falanosia plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        startBossTicker();
    }

    public void registerBoss(String id, Class<? extends Boss> bossClass) {
        registeredBosses.put(id.toLowerCase(), bossClass);
    }

    public void spawnBoss(String id, Location location) {
        Class<? extends Boss> bossClass = registeredBosses.get(id.toLowerCase());
        if (bossClass == null) {
            plugin.getLogger().warning("Tentative d'invocation d'un boss inconnu : " + id);
            return;
        }

        try {
            // This will be more complex later with specific constructors
            Boss boss = bossClass.getDeclaredConstructor().newInstance();
            boss.spawn(location);
            activeBosses.put(boss.getEntity().getUniqueId(), boss);
            plugin.getLogger().info("Un boss '" + boss.getName() + "' a été invoqué !");
        } catch (Exception e) {
            plugin.getLogger().severe("Impossible d'invoquer le boss : " + id);
            e.printStackTrace();
        }
    }

    public Boss getBoss(Entity entity) {
        return activeBosses.get(entity.getUniqueId());
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        Boss boss = getBoss(event.getEntity());
        if (boss != null) {
            boss.handleDamage(event);
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        Boss boss = getBoss(event.getEntity());
        if (boss != null) {
            boss.onDeath(event);
            activeBosses.remove(event.getEntity().getUniqueId());
            plugin.getLogger().info("Le boss '" + boss.getName() + "' a été vaincu !");
        }
    }

    private void startBossTicker() {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Using a copy to avoid ConcurrentModificationException if a boss dies during ticking
                for (Boss boss : activeBosses.values()) {
                    if (boss.isAlive()) {
                        boss.onTick();
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 20L); // Run every second (20 ticks)
    }

    public Set<String> getRegisteredBossIds() {
        return registeredBosses.keySet();
    }
}
