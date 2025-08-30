package fr.emyxtrm.falanosia.boss;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;

public abstract class Boss {

    protected String id;
    protected String name;
    protected double maxHealth;
    protected LivingEntity entity;
    protected int phase;
    protected BossBar bossBar;

    public Boss(String id, String name, double maxHealth) {
        this.id = id;
        this.name = name;
        this.maxHealth = maxHealth;
        this.phase = 1;
    }

    public abstract void spawn(Location location);
    public abstract void handleDamage(EntityDamageByEntityEvent event);
    public abstract void onTick();
    public abstract void onDeath(EntityDeathEvent event);

    protected void createBossBar() {
        bossBar = Bukkit.createBossBar(name, BarColor.RED, BarStyle.SOLID);
        bossBar.setProgress(1.0);
        bossBar.setVisible(true);
    }

    protected void updateBossBar() {
        if (bossBar == null || entity == null || !isAlive()) return;

        bossBar.setProgress(Math.max(0.0, entity.getHealth() / maxHealth));
        bossBar.setTitle(this.name + " §7[" + (int)entity.getHealth() + "/" + (int)maxHealth + "HP]");

        for (Player p : entity.getWorld().getPlayers()) {
            if (p.getLocation().distanceSquared(entity.getLocation()) < 1600) { // 40 blocks radius
                bossBar.addPlayer(p);
            } else {
                bossBar.removePlayer(p);
            }
        }
    }

    protected void removeBossBar() {
        if (bossBar != null) {
            bossBar.removeAll();
            bossBar.setVisible(false);
            bossBar = null;
        }
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getMaxHealth() { return maxHealth; }
    public LivingEntity getEntity() { return entity; }
    public boolean isAlive() { return entity != null && !entity.isDead(); }
    public int getPhase() { return phase; }

    protected void setPhase(int phase) {
        this.phase = phase;
        if (bossBar != null) {
            if (phase == 2) {
                bossBar.setColor(BarColor.PURPLE);
            } else {
                bossBar.setColor(BarColor.RED);
            }
        }
    }
}
