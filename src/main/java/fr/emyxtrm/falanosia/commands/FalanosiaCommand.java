package fr.emyxtrm.falanosia.commands;

import fr.emyxtrm.falanosia.Falanosia;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FalanosiaCommand implements CommandExecutor, TabCompleter {

    private final Falanosia plugin;

    public FalanosiaCommand(Falanosia plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Cette commande ne peut être exécutée que par un joueur."));
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("falanosia.admin")) {
            player.sendMessage(Component.text("Vous n'avez pas la permission d'utiliser cette commande.", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            sendUsage(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();
        if (subCommand.equals("spawn")) {
            handleSpawnCommand(player, args);
        } else {
            sendUsage(player);
        }

        return true;
    }

    private void handleSpawnCommand(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(Component.text("Usage: /falanosia spawn <boss_id>", NamedTextColor.RED));
            return;
        }

        String bossId = args[1].toLowerCase();
        if (!plugin.getBossManager().getRegisteredBossIds().contains(bossId)) {
            player.sendMessage(Component.text("Le boss '" + bossId + "' n'existe pas.", NamedTextColor.RED));
            return;
        }

        plugin.getBossManager().spawnBoss(bossId, player.getLocation());
        player.sendMessage(Component.text("Boss '" + bossId + "' invoqué à votre position !", NamedTextColor.GREEN));
    }

    private void sendUsage(Player player) {
        player.sendMessage(Component.text("--- Aide Falanosia ---", NamedTextColor.GOLD));
        player.sendMessage(Component.text("/falanosia spawn <boss_id>", NamedTextColor.GRAY));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            completions.add("spawn");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("spawn")) {
            completions.addAll(plugin.getBossManager().getRegisteredBossIds());
        }

        // Filter completions based on what the user has already typed
        return completions.stream()
                .filter(s -> s.toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
                .collect(Collectors.toList());
    }
}
