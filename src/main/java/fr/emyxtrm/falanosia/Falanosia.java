package fr.emyxtrm.falanosia;

import fr.emyxtrm.falanosia.boss.BossManager;
import fr.emyxtrm.falanosia.boss.type.GolemDePierre;
import fr.emyxtrm.falanosia.commands.FalanosiaCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class Falanosia extends JavaPlugin {

    private BossManager bossManager;

    @Override
    public void onEnable() {
        // Plugin startup logic
        this.bossManager = new BossManager(this);
        registerBosses();
        registerCommands();

        getLogger().info("Le plugin Falanosia s'est correctement lancé !");
        getLogger().info("Gestionnaire de Boss initialisé.");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        getLogger().info("Le plugin Falanosia s'est correctement arrêté !");
    }

    private void registerBosses() {
        bossManager.registerBoss("golem_de_pierre", GolemDePierre.class);
        getLogger().info("Boss 'Golem de Pierre' enregistré.");
    }

    private void registerCommands() {
        getCommand("falanosia").setExecutor(new FalanosiaCommand(this));
    }

    public BossManager getBossManager() {
        return bossManager;
    }
}
