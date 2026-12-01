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
 * /unblock &lt;player&gt; clears everything you blocked on that player.
 */
public final class UnblockCommand implements CommandExecutor, TabCompleter {

    private final UniversalBlock plugin;

    public UnblockCommand(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "apenas-jogadores");
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(plugin.getMessages().get("jogador-nao-encontrado", "%jogador%", "?"));
            return true;
        }

        OfflinePlayer target = Players.resolve(args[0]);
        if (target == null) {
            plugin.getMessages().send(player, "jogador-nao-encontrado", "%jogador%", args[0]);
            return true;
        }

        if (!plugin.getBlockManager().unblockAll(player.getUniqueId(), target.getUniqueId())) {
            plugin.getMessages().send(player, "sem-bloqueios", "%jogador%",
                    target.getName() == null ? args[0] : target.getName());
            return true;
        }
        plugin.getMessages().send(player, "desbloqueado", "%jogador%",
                target.getName() == null ? args[0] : target.getName());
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
