package fr.emyxtrm.falanosia.boss.type;

import fr.emyxtrm.falanosia.boss.Boss;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import fr.emyxtrm.falanosia.boss.Boss;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.Random;

public class GolemDePierre extends Boss {

    private int tickCounter = 0;

    public GolemDePierre() {
        // id, name, maxHealth
        super("golem_de_pierre", "§8Golem de Pierre", 500.0);
    }

    @Override
    public void spawn(Location location) {
        this.entity = location.getWorld().spawn(location, IronGolem.class, golem -> {
            golem.customName(Component.text(this.name));
            golem.setCustomNameVisible(true);
            golem.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(this.maxHealth);
            golem.setHealth(this.maxHealth);
            golem.getAttribute(Attribute.GENERIC_ARMOR).setBaseValue(10.0);
        });
        createBossBar();
    }

    @Override
    public void handleDamage(EntityDamageByEntityEvent event) {
        // The boss bar health will be updated in the next tick by onTick()
        if (this.phase == 1 && entity.getHealth() <= (maxHealth / 2)) {
            this.setPhase(2);

            entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_IRON_GOLEM_REPAIR, 2F, 0.5F);
            entity.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, entity.getLocation(), 1);

            entity.getWorld().getPlayers().forEach(p -> {
                if (p.getLocation().distanceSquared(entity.getLocation()) < 900) { // 30x30 blocks
                    p.sendMessage(Component.text(this.name + "§c entre en rage !", NamedTextColor.RED));
                }
            });

            ((IronGolem) entity).addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, PotionEffect.INFINITE_DURATION, 0));
        }
    }

    @Override
    public void onTick() {
        if (!isAlive()) return;
        updateBossBar();
        tickCounter++;

        // Attaque spéciale en phase 2 (toutes les 8 secondes)
        if (this.phase == 2 && tickCounter % 8 == 0) {
            shockwaveAttack();
        }
    }

    private void shockwaveAttack() {
        Location center = entity.getLocation();
        center.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1F, 1F);
        center.getWorld().spawnParticle(Particle.CRIT, center, 100, 3, 1, 3, 0.1);

        entity.getNearbyEntities(5, 5, 5).forEach(e -> {
            if (e instanceof Player) {
                Player p = (Player) e;
                p.damage(10.0, entity);
                p.sendMessage(Component.text("Vous êtes repoussé par l'onde de choc !", NamedTextColor.GRAY));
                // Petit effet de recul
                p.setVelocity(p.getLocation().toVector().subtract(center.toVector()).normalize().multiply(0.5).setY(0.3));
            }
        });
    }

    @Override
    public void onDeath(EntityDeathEvent event) {
        removeBossBar();
        event.getDrops().clear();
        event.setDroppedExp(200);

        // --- Table de butin ---
        Location loc = entity.getLocation();
        Random rand = new Random();

        // Butin garanti: 1-3 Diamants
        loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.DIAMOND, rand.nextInt(3) + 1));

        // 25% de chance: 1 Fragment de Netherite
        if (rand.nextDouble() < 0.25) {
            loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.NETHERITE_SCRAP));
        }

        // 5% de chance: Épée spéciale
        if (rand.nextDouble() < 0.05) {
            ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
            ItemMeta meta = sword.getItemMeta();
            meta.displayName(Component.text("Trancheuse de Golem", NamedTextColor.RED));
            meta.lore(Arrays.asList(
                    Component.text("Une lame spécialement forgée pour", NamedTextColor.GRAY),
                    Component.text("briser la pierre la plus dure.", NamedTextColor.GRAY)
            ));
            meta.addEnchant(Enchantment.DAMAGE_ALL, 6, true);
            sword.setItemMeta(meta);
            loc.getWorld().dropItemNaturally(loc, sword);
        }

        // Annonce de la mort
        entity.getWorld().getPlayers().forEach(p -> {
            if (p.getLocation().distanceSquared(entity.getLocation()) < 2500) { // 50x50 blocks
                p.sendMessage(Component.text(this.name + " §aété vaincu !", NamedTextColor.GREEN));
            }
        });
    }
}
