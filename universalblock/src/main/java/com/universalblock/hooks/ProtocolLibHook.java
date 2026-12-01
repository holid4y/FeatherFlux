package com.universalblock.hooks;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.universalblock.UniversalBlock;
import com.universalblock.api.BlockFlag;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Per-recipient filter for scoreboard teams, sounds and particles. */
public final class ProtocolLibHook extends DetectHook {

    private record PlayerSnapshot(UUID uuid, UUID world, int entityId, String name,
                                  double x, double y, double z) {
    }

    private ProtocolManager protocolManager;
    private BukkitTask snapshotTask;
    private volatile Map<UUID, PlayerSnapshot> snapshots = Map.of();
    private double soundRadiusSquared;
    private double particleRadiusSquared;
    private double interactionVisualizerRadiusSquared;

    public ProtocolLibHook(UniversalBlock plugin) {
        super(plugin, "ProtocolLib", Set.of(
                BlockFlag.SOUNDS, BlockFlag.PARTICLES, BlockFlag.SCOREBOARD));
    }

    @Override
    public void enable() {
        try {
            this.protocolManager = ProtocolLibrary.getProtocolManager();
            loadSettings();
            refreshSnapshots();
            this.snapshotTask = Bukkit.getScheduler().runTaskTimer(
                    plugin, this::refreshSnapshots, 1L, 2L);
            registerListener();
            this.enabled = true;
        } catch (Throwable throwable) {
            this.enabled = false;
            plugin.getLogger().warning("Não foi possível habilitar ProtocolLib: "
                    + throwable.getMessage());
        }
    }

    private double clampRadius(double value) {
        if (!Double.isFinite(value)) {
            return 1.5D;
        }
        return Math.max(0.25D, Math.min(value, 4.0D));
    }

    private void loadSettings() {
        double soundRadius = clampRadius(plugin.getConfig()
                .getDouble("integracoes.raio-atribuicao-sons", 1.5D));
        double particleRadius = clampRadius(plugin.getConfig()
                .getDouble("integracoes.raio-atribuicao-particulas", 1.5D));
        double interactionRadius = plugin.getConfig()
                .getDouble("integracoes.raio-atribuicao-interaction-visualizer", 3.0D);
        if (!Double.isFinite(interactionRadius)) {
            interactionRadius = 3.0D;
        }
        interactionRadius = Math.max(0.5D, Math.min(interactionRadius, 6.0D));
        this.soundRadiusSquared = soundRadius * soundRadius;
        this.particleRadiusSquared = particleRadius * particleRadius;
        this.interactionVisualizerRadiusSquared = interactionRadius * interactionRadius;
    }

    @Override
    public void reload() {
        loadSettings();
    }

    private void registerListener() {
        protocolManager.addPacketListener(new PacketAdapter(plugin, ListenerPriority.HIGHEST,
                PacketType.Play.Server.SPAWN_ENTITY,
                PacketType.Play.Server.ENTITY_SOUND,
                PacketType.Play.Server.NAMED_SOUND_EFFECT,
                PacketType.Play.Server.WORLD_PARTICLES,
                PacketType.Play.Server.SCOREBOARD_SCORE,
                PacketType.Play.Server.SCOREBOARD_TEAM) {
            @Override
            public void onPacketSending(PacketEvent event) {
                try {
                    filterPacket(event);
                } catch (Throwable throwable) {
                    plugin.getLogger().fine("Pacote " + event.getPacketType()
                            + " não pôde ser filtrado: " + throwable.getMessage());
                }
            }
        });
    }

    private void filterPacket(PacketEvent event) {
        UUID viewer = event.getPlayer().getUniqueId();
        PacketType type = event.getPacketType();
        if (type == PacketType.Play.Server.SPAWN_ENTITY) {
            filterInteractionVisualizerSpawn(event, viewer);
        } else if (type == PacketType.Play.Server.ENTITY_SOUND) {
            filterEntitySound(event, viewer);
        } else if (type == PacketType.Play.Server.NAMED_SOUND_EFFECT) {
            filterPositional(event, viewer, BlockFlag.SOUNDS, soundRadiusSquared);
        } else if (type == PacketType.Play.Server.WORLD_PARTICLES) {
            filterPositional(event, viewer, BlockFlag.PARTICLES, particleRadiusSquared);
        } else if (type == PacketType.Play.Server.SCOREBOARD_SCORE) {
            filterScore(event, viewer);
        } else if (type == PacketType.Play.Server.SCOREBOARD_TEAM) {
            filterTeam(event, viewer);
        }
    }

    private void filterInteractionVisualizerSpawn(PacketEvent event, UUID viewer) {
        Integer entityId = event.getPacket().getIntegers().readSafely(0);
        if (entityId == null) {
            return;
        }
        InteractionVisualizerHook hook = plugin.getHookManager()
                .getHook(InteractionVisualizerHook.class)
                .filter(InteractionVisualizerHook::isEnabled).orElse(null);
        if (hook != null && hook.isVisualizerEntity(entityId)) {
            filterPositional(event, viewer, BlockFlag.INTERACTION_VISUALIZER,
                    interactionVisualizerRadiusSquared);
        }
    }

    private void filterEntitySound(PacketEvent event, UUID viewer) {
        Integer entityId = event.getPacket().getIntegers().readSafely(0);
        if (entityId == null) {
            return;
        }
        for (PlayerSnapshot target : snapshots.values()) {
            if (target.entityId() == entityId
                    && plugin.getBlockManager().isBlocked(viewer, target.uuid(), BlockFlag.SOUNDS)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    private void filterPositional(PacketEvent event, UUID viewer, BlockFlag flag,
                                  double radiusSquared) {
        double[] position = readPosition(event.getPacket());
        PlayerSnapshot viewerSnapshot = snapshots.get(viewer);
        if (position == null || viewerSnapshot == null) {
            return;
        }
        for (PlayerSnapshot target : snapshots.values()) {
            if (!target.world().equals(viewerSnapshot.world())
                    || !plugin.getBlockManager().isBlocked(viewer, target.uuid(), flag)) {
                continue;
            }
            double dx = target.x() - position[0];
            double dy = target.y() - position[1];
            double dz = target.z() - position[2];
            if (dx * dx + dy * dy + dz * dz <= radiusSquared) {
                event.setCancelled(true);
                return;
            }
        }
    }

    private double[] readPosition(PacketContainer packet) {
        StructureModifier<Double> doubles = packet.getDoubles();
        if (doubles.size() >= 3) {
            Double x = doubles.readSafely(0);
            Double y = doubles.readSafely(1);
            Double z = doubles.readSafely(2);
            if (x != null && y != null && z != null) {
                return new double[]{x, y, z};
            }
        }
        StructureModifier<Integer> integers = packet.getIntegers();
        if (integers.size() >= 3) {
            Integer x = integers.readSafely(0);
            Integer y = integers.readSafely(1);
            Integer z = integers.readSafely(2);
            if (x != null && y != null && z != null) {
                return new double[]{x / 8.0D, y / 8.0D, z / 8.0D};
            }
        }
        return null;
    }

    private void filterScore(PacketEvent event, UUID viewer) {
        String ownerName = event.getPacket().getStrings().readSafely(0);
        if (ownerName != null && isBlockedName(viewer, ownerName, BlockFlag.SCOREBOARD)) {
            event.setCancelled(true);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void filterTeam(PacketEvent event, UUID viewer) {
        StructureModifier<Collection> collections =
                event.getPacket().getSpecificModifier(Collection.class);
        Collection members = collections.readSafely(0);
        if (members == null || members.isEmpty()) {
            return;
        }
        List<Object> filtered = new ArrayList<>();
        for (Object member : members) {
            if (!(member instanceof String name)
                    || !isBlockedName(viewer, name, BlockFlag.SCOREBOARD)) {
                filtered.add(member);
            }
        }
        if (filtered.size() != members.size()) {
            PacketContainer clone = event.getPacket().shallowClone();
            clone.getSpecificModifier(Collection.class).write(0, filtered);
            event.setPacket(clone);
        }
    }

    private boolean isBlockedName(UUID viewer, String name, BlockFlag flag) {
        String normalized = name.toLowerCase(Locale.ROOT);
        for (PlayerSnapshot target : snapshots.values()) {
            if (target.name().equals(normalized)
                    && plugin.getBlockManager().isBlocked(viewer, target.uuid(), flag)) {
                return true;
            }
        }
        return false;
    }

    private void refreshSnapshots() {
        Map<UUID, PlayerSnapshot> updated = new HashMap<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            Location location = player.getLocation();
            updated.put(player.getUniqueId(), new PlayerSnapshot(
                    player.getUniqueId(), player.getWorld().getUID(), player.getEntityId(),
                    player.getName().toLowerCase(Locale.ROOT),
                    location.getX(), location.getY(), location.getZ()));
        }
        snapshots = Map.copyOf(updated);
    }

    @Override
    public void disable() {
        enabled = false;
        if (snapshotTask != null) {
            snapshotTask.cancel();
        }
        if (protocolManager != null) {
            protocolManager.removePacketListeners(plugin);
        }
        snapshots = Map.of();
    }
}
