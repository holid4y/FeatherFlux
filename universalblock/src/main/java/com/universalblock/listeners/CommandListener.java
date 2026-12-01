package com.universalblock.listeners;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import com.universalblock.hooks.EssentialsHook;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Catches the usual private message, teleport request, trade and party invite commands.
 * It works off command names, so it doesn't need EssentialsX or any specific plugin.
 */
public final class CommandListener implements Listener {

    // Private message commands, target is the first argument.
    private static final Set<String> PM_COMMANDS = Set.of(
            "msg", "tell", "w", "whisper", "m", "pm", "dm", "message",
            "emsg", "etell", "epm", "t");

    // Reply commands, no explicit target.
    private static final Set<String> REPLY_COMMANDS = Set.of("r", "reply", "ereply");

    // Teleport commands, target is the first argument.
    private static final Set<String> TP_COMMANDS = Set.of(
            "tpa", "tpahere", "tpask", "tpaskhere", "call", "tprequest", "tpr");

    // Trade commands, target is the first argument.
    private static final Set<String> TRADE_COMMANDS = Set.of("trade", "tradereq", "tr");

    private final UniversalBlock plugin;

    // Last conversation partner, to resolve reply targets.
    private final Map<UUID, UUID> replyTarget = new ConcurrentHashMap<>();

    public CommandListener(UniversalBlock plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player sender = event.getPlayer();
        String[] parts = event.getMessage().substring(1).trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) {
            return;
        }

        String label = normalizeLabel(parts[0]);

        if (PM_COMMANDS.contains(label)) {
            Player target = arg(sender, parts, 1);
            if (target != null) {
                if (blocked(sender, target, BlockFlag.PRIVATE_MESSAGES)) {
                    event.setCancelled(true);
                    plugin.getMessages().send(sender, "dm-bloqueada");
                } else {
                    // Remember the conversation for reply commands.
                    replyTarget.put(sender.getUniqueId(), target.getUniqueId());
                    replyTarget.put(target.getUniqueId(), sender.getUniqueId());
                }
            }
            return;
        }

        if (REPLY_COMMANDS.contains(label)) {
            UUID targetId = plugin.getHookManager().getHook(EssentialsHook.class)
                    .filter(EssentialsHook::isEnabled)
                    .map(hook -> hook.replyTarget(sender))
                    .orElse(null);
            if (targetId == null) {
                targetId = replyTarget.get(sender.getUniqueId());
            }
            Player target = targetId == null ? null : Bukkit.getPlayer(targetId);
            if (target != null && blocked(sender, target, BlockFlag.PRIVATE_MESSAGES)) {
                event.setCancelled(true);
                plugin.getMessages().send(sender, "dm-bloqueada");
            }
            return;
        }

        if (TP_COMMANDS.contains(label)) {
            Player target = arg(sender, parts, 1);
            if (target != null && blocked(sender, target, BlockFlag.TELEPORT)) {
                event.setCancelled(true);
                plugin.getMessages().send(sender, "tp-bloqueado");
            }
            return;
        }

        if (TRADE_COMMANDS.contains(label)) {
            Player target = arg(sender, parts, 1);
            if (target != null && blocked(sender, target, BlockFlag.TRADE)) {
                event.setCancelled(true);
                plugin.getMessages().send(sender, "trade-bloqueado");
            }
            return;
        }

        // Party invites (/party invite <player>, /pinvite <player>)
        if (label.equals("pinvite") || label.equals("partyinvite")) {
            Player target = arg(sender, parts, 1);
            if (target != null && blocked(sender, target, BlockFlag.PARTY)) {
                event.setCancelled(true);
                plugin.getMessages().send(sender, "party-bloqueado");
            }
        } else if ((label.equals("party") || label.equals("p")) && parts.length > 1
                && parts[1].equalsIgnoreCase("invite")) {
            Player target = arg(sender, parts, 2);
            if (target != null && blocked(sender, target, BlockFlag.PARTY)) {
                event.setCancelled(true);
                plugin.getMessages().send(sender, "party-bloqueado");
            }
        } else if ((label.equals("voicechat") || label.equals("vc")) && parts.length > 1
                && parts[1].equalsIgnoreCase("invite")) {
            Player target = arg(sender, parts, 2);
            if (target != null && blocked(sender, target, BlockFlag.PARTY)) {
                event.setCancelled(true);
                plugin.getMessages().send(sender, "party-bloqueado");
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // Keep the reply map from growing forever.
        UUID quitter = event.getPlayer().getUniqueId();
        replyTarget.remove(quitter);
        replyTarget.entrySet().removeIf(entry -> entry.getValue().equals(quitter));
    }

    /** Strips the namespace ("essentials:msg" -&gt; "msg"). */
    private String normalizeLabel(String raw) {
        String label = raw.toLowerCase(Locale.ROOT);
        int colon = label.indexOf(':');
        return colon >= 0 ? label.substring(colon + 1) : label;
    }

    /** Online player at this argument index, or {@code null}. */
    private Player arg(Player sender, String[] parts, int index) {
        if (parts.length <= index) {
            return null;
        }
        Player exact = Bukkit.getPlayerExact(parts[index]);
        if (exact != null) {
            return exact;
        }
        return plugin.getHookManager().getHook(EssentialsHook.class)
                .filter(EssentialsHook::isEnabled)
                .map(hook -> hook.resolveOnlineTarget(sender, parts[index]))
                .orElse(null);
    }

    /** Cancels if the recipient blocked the sender on this flag. */
    private boolean blocked(Player sender, Player target, BlockFlag flag) {
        if (sender.getUniqueId().equals(target.getUniqueId())) {
            return false;
        }
        return plugin.getBlockManager().isBlocked(
                target.getUniqueId(), sender.getUniqueId(), flag);
    }
}
