package com.universalblock.commands;

import com.universalblock.UniversalBlock;
import com.universalblock.util.Players;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * /block opens the main GUI, /block <player> goes straight to that player,
 * and /block reload is for admins.
 */
public final class BlockCommand implements CommandExecutor, TabCompleter {

    private final UniversalBlock plugin;

    public BlockCommand(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("universalblock.admin")) {
                plugin.getMessages().send(sender, "sem-permissao");
                return true;
            }
            plugin.reloadConfig();
            plugin.getHookManager().reload();
            plugin.getMessages().send(sender, "reload");
            return true;
        }

        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "apenas-jogadores");
            return true;
        }

        if (args.length == 0) {
            plugin.getGuiManager().openList(player, 0, "");
            return true;
        }

        OfflinePlayer target = Players.resolve(args[0]);
        if (target == null) {
            plugin.getMessages().send(player, "jogador-nao-encontrado", "%jogador%", args[0]);
            return true;
        }
        if (target.getUniqueId().equals(player.getUniqueId())) {
            plugin.getMessages().send(player, "nao-pode-bloquear-si");
            return true;
        }

        plugin.getGuiManager().openSettings(player, target);
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
                .collect(Collectors.toList());
    }
}
