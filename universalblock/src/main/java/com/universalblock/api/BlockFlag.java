package com.universalblock.api;

import org.bukkit.Material;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Each thing a viewer can hide about a target.
 *
 * The bit index is what gets saved, so never reorder these after a release or old data
 * ends up pointing at the wrong flags.
 */
public enum BlockFlag {

    VISIBILITY(0, "Visibilidade", Material.ENDER_EYE, null,
            "Oculta completamente o jogador:",
            "modelo, armadura, animações e nome.",
            "Também ativa Chat, Voz e TAB."),

    CHAT(1, "Chat", Material.PAPER, null,
            "Oculta as mensagens públicas",
            "enviadas por este jogador."),

    PRIVATE_MESSAGES(2, "Mensagens Privadas", Material.WRITABLE_BOOK, null,
            "Bloqueia mensagens privadas",
            "(/msg, /tell, /w, /r) deste jogador."),

    VOICE(3, "Voz", Material.NOTE_BLOCK, "voicechat",
            "Não ouvir este jogador no",
            "Simple Voice Chat."),

    VOICE_GROUPS(4, "Voz em Grupos", Material.JUKEBOX, "voicechat",
            "Não ouvir este jogador mesmo",
            "dentro de grupos de voz."),

    TAB(5, "Lista TAB", Material.NAME_TAG, null,
            "Oculta este jogador da lista",
            "de jogadores (TAB). Também ativa Chat."),

    JOIN_QUIT(6, "Entrada/Saída", Material.OAK_DOOR, null,
            "Oculta mensagens de entrada",
            "e saída deste jogador."),

    DEATH(7, "Mensagens de Morte", Material.SKELETON_SKULL, null,
            "Oculta as mensagens de morte",
            "deste jogador."),

    GSIT(8, "GSit", Material.OAK_STAIRS, "GSit",
            "Oculta poses do GSit:",
            "sentado, deitado e crawl."),

    INTERACTION_VISUALIZER(9, "InteractionVisualizer", Material.ITEM_FRAME, "InteractionVisualizer",
            "Oculta as animações geradas",
            "pelo InteractionVisualizer."),

    AXGRAVES(10, "AxGraves", Material.CHEST, "AxGraves",
            "Oculta as lápides (graves)",
            "deste jogador."),

    TELEPORT(11, "Pedidos de Teleporte", Material.ENDER_PEARL, null,
            "Bloqueia pedidos de teleporte",
            "(/tpa, /tpahere) deste jogador."),

    TRADE(12, "Trocas", Material.EMERALD, null,
            "Bloqueia pedidos de troca",
            "deste jogador (se suportado)."),

    PARTY(13, "Convites de Grupo", Material.FIREWORK_ROCKET, null,
            "Bloqueia convites de grupo",
            "deste jogador (se suportado)."),

    SOUNDS(14, "Sons", Material.BELL, "ProtocolLib",
            "Não reproduzir sons originados",
            "por este jogador (passos, dano...)."),

    PARTICLES(15, "Partículas", Material.BLAZE_POWDER, "ProtocolLib",
            "Não mostrar partículas produzidas",
            "por este jogador."),

    SCOREBOARD(16, "Scoreboard", Material.OAK_SIGN, "ProtocolLib",
            "Oculta informações deste jogador",
            "em scoreboards compatíveis."),

    CONTAINERS(17, "Baús/Containers", Material.TRAPPED_CHEST, "CoreProtect ou GriefPrevention",
            "Impede que você abra/interaja",
            "com baús e containers deste jogador",
            "(via CoreProtect ou GriefPrevention)."),

    CLAIMS(18, "Terrenos", Material.GOLDEN_SHOVEL, "GriefPrevention",
            "Impede que você interaja com",
            "blocos dentro dos terrenos (claims)",
            "deste jogador (via GriefPrevention)."),

    CLAIM_ENTRY(19, "Entrada em Terrenos", Material.IRON_DOOR, "GriefPrevention",
            "Impede que este jogador entre",
            "nos seus terrenos (claims) — e",
            "vice-versa (via GriefPrevention).");

    private final int bit;
    private final String displayName;
    private final Material icon;
    private final String requiredPlugin;
    private final List<String> description;

    /*
     * hidePlayer also removes the profile from the client's player list. Without it, signed chat
     * can fail with "Chat validation error" and Simple Voice Chat already treats the player as gone,
     * so those flags get forced on together to keep the GUI honest about what's actually hidden.
     */
    private static final Set<BlockFlag> VISIBILITY_DEPENDENCIES =
            Set.of(CHAT, VOICE, VOICE_GROUPS, TAB);

    BlockFlag(int bit, String displayName, Material icon, String requiredPlugin, String... description) {
        this.bit = bit;
        this.displayName = displayName;
        this.icon = icon;
        this.requiredPlugin = requiredPlugin;
        this.description = List.of(description);
    }

    /** Bit index used in the saved mask. */
    public int bit() {
        return bit;
    }

    /** {@code 1L << bit}. */
    public long mask() {
        return 1L << bit;
    }

    /** Name shown in the GUI. */
    public String displayName() {
        return displayName;
    }

    /** GUI icon. */
    public Material icon() {
        return icon;
    }

    /** Tooltip lines for the GUI. */
    public List<String> description() {
        return description;
    }

    /**
     * Plugin this flag needs to do anything, or {@code null} if it only uses the Paper API.
     */
    public Optional<String> requiredPlugin() {
        return Optional.ofNullable(requiredPlugin);
    }

    /** Every flag turned on. */
    public static long fullMask() {
        long m = 0L;
        for (BlockFlag flag : values()) {
            m |= flag.mask();
        }
        return m;
    }

    /**
     * Turns on the flags a flag depends on, leaving unknown bits from newer versions alone.
     * Visibility pulls in chat, voice and TAB; TAB pulls in chat so signed chat keeps working.
     */
    public static long normalizeMask(long mask) {
        long normalized = mask;
        if ((normalized & VISIBILITY.mask()) != 0L) {
            for (BlockFlag dependency : VISIBILITY_DEPENDENCIES) {
                normalized |= dependency.mask();
            }
        }
        if ((normalized & TAB.mask()) != 0L) {
            normalized |= CHAT.mask();
        }
        return normalized;
    }

    /**
     * The flag that forces {@code flag} to stay on in this mask, if any.
     */
    public static Optional<BlockFlag> requiredBy(long mask, BlockFlag flag) {
        if ((mask & VISIBILITY.mask()) != 0L && VISIBILITY_DEPENDENCIES.contains(flag)) {
            return Optional.of(VISIBILITY);
        }
        if ((mask & TAB.mask()) != 0L && flag == CHAT) {
            return Optional.of(TAB);
        }
        return Optional.empty();
    }

    /** Case-insensitive lookup by name, for commands and the API. */
    public static Optional<BlockFlag> byName(String name) {
        return Arrays.stream(values())
                .filter(f -> f.name().equalsIgnoreCase(name))
                .findFirst();
    }
}
