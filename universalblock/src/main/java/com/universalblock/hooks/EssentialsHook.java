package com.universalblock.hooks;

import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.UUID;

/** Uses EssentialsX itself to resolve its aliases and the real /reply target, no guessing. */
public final class EssentialsHook extends DetectHook {

    private final Listener listener = new Listener() {
    };
    private Object essentials;
    private Method getUser;
    private Method matchUser;

    public EssentialsHook(UniversalBlock plugin) {
        super(plugin, "Essentials", Set.of(BlockFlag.PRIVATE_MESSAGES));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void enable() {
        try {
            Plugin resolved = Bukkit.getPluginManager().getPlugin("Essentials");
            if (resolved == null) {
                return;
            }
            this.essentials = resolved;
            this.getUser = resolved.getClass().getMethod("getUser", Player.class);
            for (Method method : resolved.getClass().getMethods()) {
                if (method.getName().equals("matchUser") && method.getParameterCount() == 5) {
                    this.matchUser = method;
                    break;
                }
            }
            ClassLoader loader = resolved.getClass().getClassLoader();
            Class<?> rawEvent = Class.forName(
                    "net.ess3.api.events.PrivateMessagePreSendEvent", true, loader);
            if (!Event.class.isAssignableFrom(rawEvent)) {
                throw new IllegalStateException("PrivateMessagePreSendEvent inválido");
            }
            Bukkit.getPluginManager().registerEvent((Class<? extends Event>) rawEvent, listener,
                    EventPriority.HIGHEST, (ignored, event) -> filterMessage(event),
                    plugin, true);
            this.enabled = true;
        } catch (Throwable throwable) {
            this.enabled = false;
            HandlerList.unregisterAll(listener);
            plugin.getLogger().warning("Não foi possível habilitar EssentialsX: "
                    + throwable.getMessage());
        }
    }

    private void filterMessage(Event event) {
        try {
            Object sender = event.getClass().getMethod("getSender").invoke(event);
            Object recipient = event.getClass().getMethod("getRecipient").invoke(event);
            UUID senderId = uuidOf(sender);
            UUID recipientId = uuidOf(recipient);
            if (senderId == null || recipientId == null
                    || !plugin.getBlockManager().isBlocked(
                    recipientId, senderId, BlockFlag.PRIVATE_MESSAGES)) {
                return;
            }
            if (event instanceof Cancellable cancellable) {
                cancellable.setCancelled(true);
            }
            Player senderPlayer = Bukkit.getPlayer(senderId);
            if (senderPlayer != null) {
                plugin.getMessages().send(senderPlayer, "dm-bloqueada");
            }
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().fine("Mensagem EssentialsX não pôde ser validada: "
                    + exception.getMessage());
        }
    }

    public UUID replyTarget(Player player) {
        if (!enabled) {
            return null;
        }
        try {
            Object user = getUser.invoke(essentials, player);
            Object recipient = user.getClass().getMethod("getReplyRecipient").invoke(user);
            return uuidOf(recipient);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    /** Also resolves EssentialsX nicknames, online players only. */
    public Player resolveOnlineTarget(Player source, String input) {
        if (!enabled || matchUser == null || input == null) {
            return null;
        }
        try {
            Object sourceUser = getUser.invoke(essentials, source);
            Object matched = matchUser.invoke(
                    essentials, Bukkit.getServer(), sourceUser, input, Boolean.FALSE, false);
            UUID uuid = uuidOf(matched);
            return uuid == null ? null : Bukkit.getPlayer(uuid);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    private UUID uuidOf(Object recipient) throws ReflectiveOperationException {
        if (recipient == null) {
            return null;
        }
        Object value = recipient.getClass().getMethod("getUUID").invoke(recipient);
        return value instanceof UUID uuid ? uuid : null;
    }

    @Override
    public void disable() {
        enabled = false;
        HandlerList.unregisterAll(listener);
    }
}
