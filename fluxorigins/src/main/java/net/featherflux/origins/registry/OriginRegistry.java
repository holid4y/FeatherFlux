package net.featherflux.origins.registry;

import net.featherflux.origins.api.Origin;
import net.featherflux.origins.api.Origin.PowerInfo;
import net.featherflux.origins.api.PowerType;
import net.featherflux.origins.api.TickCadence;
import net.featherflux.origins.power.origins.bat.BatGlidePower;
import net.featherflux.origins.power.origins.bat.CaveMobilityPower;
import net.featherflux.origins.power.origins.bear.CumbersomeClawsPower;
import net.featherflux.origins.power.origins.bear.HibernationPower;
import net.featherflux.origins.power.origins.bear.MightyPawsPower;
import net.featherflux.origins.power.origins.deer.NaturalRunnerPower;
import net.featherflux.origins.power.origins.demon.HellPactPower;
import net.featherflux.origins.power.origins.demon.HolyVulnerabilityPower;
import net.featherflux.origins.power.origins.demon.InfernalVisualsPower;
import net.featherflux.origins.power.origins.dragon.DragonAuraPower;
import net.featherflux.origins.power.origins.dragon.DragonBreathPower;
import net.featherflux.origins.power.origins.dragon.RebornMagicPower;
import net.featherflux.origins.power.origins.equine.EquineProgressionPower;
import net.featherflux.origins.power.origins.equine.GallopPower;
import net.featherflux.origins.power.origins.equine.IndoorClumsyPower;
import net.featherflux.origins.power.origins.equine.RearKickPower;
import net.featherflux.origins.power.origins.equine.TrailRunnerPower;
import net.featherflux.origins.power.origins.fox.HuntPower;
import net.featherflux.origins.power.origins.fox.PouncePower;
import net.featherflux.origins.power.origins.goat.GoatGrazePower;
import net.featherflux.origins.power.origins.goat.LeapPower;
import net.featherflux.origins.power.origins.gryphon.FreshAirPower;
import net.featherflux.origins.power.origins.moth.DrawnToLightPower;
import net.featherflux.origins.power.origins.moth.FlutterGlidePower;
import net.featherflux.origins.power.origins.moth.FriendOfBeesPower;
import net.featherflux.origins.power.origins.moth.MothVisualsPower;
import net.featherflux.origins.power.origins.moth.PollinatorPower;
import net.featherflux.origins.power.origins.otter.FinsPower;
import net.featherflux.origins.power.origins.otter.LandStridePower;
import net.featherflux.origins.power.origins.otter.LikeWaterPower;
import net.featherflux.origins.power.origins.otter.WaterDependencyPower;
import net.featherflux.origins.power.origins.otter.WetEyesPower;
import net.featherflux.origins.power.origins.rat.EvasionPower;
import net.featherflux.origins.power.origins.owl.DayDazedPower;
import net.featherflux.origins.power.origins.owl.EcholocationPower;
import net.featherflux.origins.power.origins.owl.NightHunterPower;
import net.featherflux.origins.power.origins.owl.SilentFlightPower;
import net.featherflux.origins.power.origins.rabbit.PredatorScentPower;
import net.featherflux.origins.power.origins.rabbit.RabbitDashPower;
import net.featherflux.origins.power.origins.raccoon.NightScavengerPower;
import net.featherflux.origins.power.origins.raccoon.RaccoonProgressionPower;
import net.featherflux.origins.power.origins.raccoon.RaccoonScurryPower;
import net.featherflux.origins.power.origins.raccoon.ScavengersLuckPower;
import net.featherflux.origins.power.origins.raccoon.SneakyPawsPower;
import net.featherflux.origins.power.origins.raccoon.ThiefPower;
import net.featherflux.origins.power.origins.redpanda.ClimberPower;
import net.featherflux.origins.power.origins.redpanda.FluffyTailPower;
import net.featherflux.origins.power.origins.redpanda.ForagerPower;
import net.featherflux.origins.power.origins.redpanda.RedPandaProgressionPower;
import net.featherflux.origins.power.origins.shark.ApexSwimmerPower;
import net.featherflux.origins.power.origins.shark.BloodSensePower;
import net.featherflux.origins.power.origins.shark.DrySkinPower;
import net.featherflux.origins.power.origins.shark.FeedingRushPower;
import net.featherflux.origins.power.origins.shark.LandClumsyPower;
import net.featherflux.origins.power.origins.shark.PredatorBitePower;
import net.featherflux.origins.power.origins.shark.SharkProgressionPower;
import net.featherflux.origins.power.origins.skunk.NightRoamerPower;
import net.featherflux.origins.power.origins.skunk.SkunkProgressionPower;
import net.featherflux.origins.power.origins.skunk.StinkSprayPower;
import net.featherflux.origins.power.origins.skunk.WarningStripesPower;
import net.featherflux.origins.power.origins.wolf.AlphaHowlPower;
import net.featherflux.origins.power.origins.wolf.CarnivoresBitePower;
import net.featherflux.origins.power.origins.wolf.DayNightSpeedPower;
import net.featherflux.origins.power.origins.wolf.HuntersSensePower;
import net.featherflux.origins.power.origins.wolf.NightFangsPower;
import net.featherflux.origins.power.origins.wolf.RendingStrikePower;
import net.featherflux.origins.power.origins.human.HumanProgressionPower;
import net.featherflux.origins.power.origins.otter.OtterProgressionPower;
import net.featherflux.origins.power.origins.deer.DeerProgressionPower;
import net.featherflux.origins.power.origins.bat.BatProgressionPower;
import net.featherflux.origins.power.origins.rat.RatProgressionPower;
import net.featherflux.origins.power.origins.rat.ScurryPower;
import net.featherflux.origins.power.origins.demon.DemonProgressionPower;
import net.featherflux.origins.power.origins.fox.FoxProgressionPower;
import net.featherflux.origins.power.origins.bear.BearProgressionPower;
import net.featherflux.origins.power.origins.rabbit.RabbitProgressionPower;
import net.featherflux.origins.power.origins.goat.GoatProgressionPower;
import net.featherflux.origins.power.origins.feline.FelineProgressionPower;
import net.featherflux.origins.power.origins.owl.OwlProgressionPower;
import net.featherflux.origins.power.origins.gryphon.GryphonProgressionPower;
import net.featherflux.origins.power.origins.dragon.DragonProgressionPower;
import net.featherflux.origins.power.origins.moth.MothProgressionPower;
import net.featherflux.origins.power.shared.AmphibiousPower;
import net.featherflux.origins.power.shared.ArmorMaterialRestrictPower;
import net.featherflux.origins.power.shared.ArmorSlotRestrictPower;
import net.featherflux.origins.power.shared.AttributeModifierPower;
import net.featherflux.origins.power.shared.BiomeEffectPower;
import net.featherflux.origins.power.shared.BiomeParticlePower;
import net.featherflux.origins.power.shared.CarnivoreDietPower;
import net.featherflux.origins.power.shared.DamageImmunityPower;
import net.featherflux.origins.power.shared.DamageMultiplierPower;
import net.featherflux.origins.power.shared.DietPower;
import net.featherflux.origins.power.shared.DimensionAttributePower;
import net.featherflux.origins.power.shared.ElytraFlightPower;
import net.featherflux.origins.power.shared.ExhaustionPower;
import net.featherflux.origins.power.shared.FallDamageThresholdPower;
import net.featherflux.origins.power.shared.FireImmunityPower;
import net.featherflux.origins.power.shared.FlightLaunchPower;
import net.featherflux.origins.power.shared.HerbivoreDietPower;
import net.featherflux.origins.power.shared.LightArmorOnlyPower;
import net.featherflux.origins.power.shared.NightVisionPower;
import net.featherflux.origins.power.shared.NoFallDamagePower;
import net.featherflux.origins.power.shared.NoShieldPower;
import net.featherflux.origins.power.shared.NutritionPower;
import net.featherflux.origins.power.shared.PermanentEffectPower;
import net.featherflux.origins.power.shared.PotionImmunityPower;
import net.featherflux.origins.power.shared.SilentStepsPower;
import net.featherflux.origins.power.shared.TimidityPower;
import net.featherflux.origins.power.shared.TrashGourmetPower;
import net.featherflux.origins.power.shared.WaterSpeedPenaltyPower;
import net.featherflux.origins.util.FoodUtil;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World.Environment;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Biome;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds and stores the 21 origins, in display order (Human first). */
public class OriginRegistry {

    private static final Set<Biome> FOREST_BIOMES = Set.of(
            Biome.FOREST, Biome.TAIGA, Biome.OLD_GROWTH_BIRCH_FOREST, Biome.OLD_GROWTH_PINE_TAIGA,
            Biome.OLD_GROWTH_SPRUCE_TAIGA, Biome.GROVE, Biome.WINDSWEPT_FOREST, Biome.MEADOW);

    // Deer roam wider than the dense forests the bear claims: also savannas and swamps.
    private static final Set<Biome> DEER_HABITAT = Set.of(
            Biome.FOREST, Biome.FLOWER_FOREST, Biome.BIRCH_FOREST, Biome.DARK_FOREST,
            Biome.TAIGA, Biome.OLD_GROWTH_BIRCH_FOREST, Biome.OLD_GROWTH_PINE_TAIGA,
            Biome.OLD_GROWTH_SPRUCE_TAIGA, Biome.GROVE, Biome.WINDSWEPT_FOREST, Biome.MEADOW,
            Biome.SAVANNA, Biome.SAVANNA_PLATEAU, Biome.WINDSWEPT_SAVANNA,
            Biome.SWAMP, Biome.MANGROVE_SWAMP);

    private static final Set<Biome> COLD_BIOMES = Set.of(
            Biome.SNOWY_PLAINS, Biome.ICE_SPIKES, Biome.SNOWY_TAIGA, Biome.SNOWY_BEACH,
            Biome.FROZEN_RIVER, Biome.FROZEN_OCEAN, Biome.DEEP_FROZEN_OCEAN, Biome.GROVE, Biome.JAGGED_PEAKS, Biome.FROZEN_PEAKS);

    private final Map<String, Origin> origins = new LinkedHashMap<>();

    public OriginRegistry() {
        registerAll();
    }

    public Origin get(String id) {
        return id == null ? null : origins.get(id.toLowerCase());
    }

    public Collection<Origin> all() {
        return origins.values();
    }

    private void register(Origin origin) {
        // Per-origin kill switch: origins.<id>.enabled: false hides the origin entirely (GUI,
        // /origin set, selection). Players with a disabled saved origin are asked to reselect.
        if (!net.featherflux.origins.FluxOrigins.instance().getConfig()
                .getBoolean("origins." + origin.id() + ".enabled", true)) {
            net.featherflux.origins.FluxOrigins.instance().log()
                    .info("Origin '" + origin.id() + "' disabled in config.yml — not registered.");
            return;
        }
        origins.put(origin.id(), origin);
    }

    private static PotionEffect effect(PotionEffectType type, int duration, int amplifier) {
        return new PotionEffect(type, duration, amplifier, true, false, false);
    }

    // Config accessors for balance values under origins.<id>.*, read at registry construction,
    // so /origin reload (which rebuilds the registry after reloadConfig) picks up changes.
    private static int cfgInt(String path, int def) {
        return net.featherflux.origins.FluxOrigins.instance().getConfig().getInt(path, def);
    }

    private static int cfgInt(String path, int def, int min, int max) {
        int raw = cfgInt(path, def);
        int safe = Math.max(min, Math.min(max, raw));
        if (raw != safe) {
            warnInvalidConfig(path, raw, safe, min + ".." + max);
        }
        return safe;
    }

    private static double cfgDouble(String path, double def) {
        return net.featherflux.origins.FluxOrigins.instance().getConfig().getDouble(path, def);
    }

    private static double cfgDouble(String path, double def, double min, double max) {
        double raw = cfgDouble(path, def);
        double safe = Double.isFinite(raw) ? Math.max(min, Math.min(max, raw)) : def;
        if (!Double.isFinite(raw) || Double.compare(raw, safe) != 0) {
            warnInvalidConfig(path, raw, safe, min + ".." + max);
        }
        return safe;
    }

    private static boolean cfgBool(String path, boolean def) {
        return net.featherflux.origins.FluxOrigins.instance().getConfig().getBoolean(path, def);
    }

    private static void warnInvalidConfig(String path, Object raw, Object safe, String expected) {
        net.featherflux.origins.FluxOrigins.instance().log().warn("Invalid config value " + path
                + "=" + raw + " (expected " + expected + "); using " + safe + ".");
    }

    private void registerAll() {
        registerHuman();
        registerOtter();
        registerDeer();
        registerBat();
        registerRat();
        registerDemon();
        registerWolf();
        registerFox();
        registerBear();
        registerRabbit();
        registerGoat();
        registerFeline();
        registerOwl();
        registerGryphon();
        registerDragon();
        registerMoth();
        registerRedPanda();
        registerShark();
        registerRaccoon();
        registerEquine();
        registerSkunk();
    }

    private void registerHuman() {
        register(new Origin("human", "Humano",
                "http://textures.minecraft.net/texture/b3fbd454b599df593f57101bfca34e67d292a8861213d2202bb575da7fd091ac",
                Material.PLAYER_HEAD,
                List.of(new HumanProgressionPower("human:progression")),
                List.of()));
    }

    private void registerOtter() {
        List<PowerType> powers = List.of(
                new AmphibiousPower("otter:amphibious"),
                new AttributeModifierPower("otter:aqua_affinity", Attribute.SUBMERGED_MINING_SPEED, 0.8),
                new WetEyesPower("otter:wet_eyes"),
                new FinsPower("otter:fins"),
                new LikeWaterPower("otter:like_water"),
                new LandStridePower("otter:land_stride", 0),
                new WaterDependencyPower("otter:water_dependency", 600L), // 10 minutes (seconds)
                new AttributeModifierPower("otter:small_body", Attribute.SCALE, -0.2),
                new OtterProgressionPower("otter:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Anfíbio", "Respira perfeitamente debaixo d'água e na terra."),
                new PowerInfo("Afinidade Aquática", "Minera na velocidade normal mesmo submerso."),
                new PowerInfo("Olhos Aquáticos", "Enxerga com clareza e ganha graça do golfinho na água."),
                new PowerInfo("Nadadeiras", "Nada muito mais rápido quando submerso."),
                new PowerInfo("Como a Água", "Maior controle de movimento embaixo d'água."),
                new PowerInfo("Passo Terrestre", "Velocidade I em terra firme, mesmo longe da água."),
                new PowerInfo("Dependência de Água", "Recebe fraqueza e lentidão se ficar 10 minutos sem tocar na água ou chuva."),
                new PowerInfo("Corpo Pequeno", "Seu corpo é 20% menor."));
        register(new Origin("otter", "Lontra", null, Material.KELP, powers, infos));
    }

    private void registerDeer() {
        List<PowerType> powers = List.of(
                new BiomeEffectPower("deer:forest_speed", DEER_HABITAT, true,
                        TickCadence.EVERY_2_SECONDS, effect(PotionEffectType.SPEED, 60, 0)),
                new DamageMultiplierPower("deer:soft_landing", 0.5, DamageCause.FALL),
                new NaturalRunnerPower("deer:natural_runner"),
                new AttributeModifierPower("deer:nimble_legs", Attribute.STEP_HEIGHT, 0.5),
                new AttributeModifierPower("deer:alert_leap", Attribute.JUMP_STRENGTH, 0.1),
                new AttributeModifierPower("deer:fragile", Attribute.MAX_HEALTH, -2.0),
                new DeerProgressionPower("deer:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Agilidade Selvagem", "Mais rápido em florestas, taigas, savanas e pântanos."),
                new PowerInfo("Aterrissagem Suave", "Sofre 50% menos dano de queda."),
                new PowerInfo("Corredor Natural", "Correr em terrenos naturais (terra, grama, pedra) aumenta sua velocidade."),
                new PowerInfo("Pernas Ágeis", "Passa por cima de obstáculos baixos sem precisar pular."),
                new PowerInfo("Salto de Alerta", "Pula mais alto, sempre pronto para fugir do perigo."),
                new PowerInfo("Frágil", "Possui 1 coração a menos."));
        register(new Origin("deer", "Cervo", null, Material.OAK_SAPLING, powers, infos));
    }

    private void registerBat() {
        List<PowerType> powers = List.of(
                new NightVisionPower("bat:dark_vision"),
                new BatGlidePower("bat:glide"),
                new CaveMobilityPower("bat:cave_mobility"),
                new DayDazedPower("bat:sun_averse"),
                new AttributeModifierPower("bat:fragile", Attribute.MAX_HEALTH, -4.0),
                new AttributeModifierPower("bat:tiny_body", Attribute.SCALE, -0.3),
                new BatProgressionPower("bat:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Visão Noturna", "Visão noturna permanente."),
                new PowerInfo("Asas de Morcego", "Cai lentamente (planagem) ao cair no ar."),
                new PowerInfo("Mobilidade nas Cavernas", "Mais rápido e minera velozmente no fundo de cavernas escuras."),
                new PowerInfo("Aversão ao Sol", "Fica exausto e fraco sob a luz solar direta."),
                new PowerInfo("Frágil", "Possui 2 corações a menos."),
                new PowerInfo("Corpo Minúsculo", "Seu corpo é 30% menor."));
        register(new Origin("bat", "Morcego", null, Material.BAT_SPAWN_EGG, powers, infos));
    }

    private void registerRat() {
        List<PowerType> powers = List.of(
                new AttributeModifierPower("rat:small_body", Attribute.SCALE, -0.3),
                new EvasionPower("rat:evasion"),
                new ScurryPower("rat:scurry", 160L, org.bukkit.Sound.ENTITY_RABBIT_JUMP,
                        effect(PotionEffectType.SPEED, 30, 2)),
                new SilentStepsPower("rat:silent_steps"),
                new AttributeModifierPower("rat:swift", Attribute.MOVEMENT_SPEED, 0.03),
                new AttributeModifierPower("rat:fragile", Attribute.MAX_HEALTH, -4.0),
                new AttributeModifierPower("rat:short_reach_block", Attribute.BLOCK_INTERACTION_RANGE, -1.0),
                new AttributeModifierPower("rat:short_reach_entity", Attribute.ENTITY_INTERACTION_RANGE, -1.0),
                new RatProgressionPower("rat:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Corpo Pequeno", "Seu corpo é 30% menor."),
                new PowerInfo("Evasão", "Você tem 30% de chance de desviar completamente de projéteis."),
                new PowerInfo("Disparada", "Agachar + F: corrida explosiva (Velocidade III por 1,5s)."),
                new PowerInfo("Passos Silenciosos", "Passos silenciosos (cosmético)."),
                new PowerInfo("Veloz", "Mais rápido ao andar e correr."),
                new PowerInfo("Frágil", "Possui 2 corações a menos."),
                new PowerInfo("Alcance Curto", "Seus bracinhos não alcançam tão longe."));
        register(new Origin("rat", "Rato", null, Material.BEETROOT, powers, infos));
    }

    private void registerDemon() {
        List<PowerType> powers = List.of(
                new FireImmunityPower("demon:hellborn"),
                new AttributeModifierPower("demon:infernal_power", Attribute.ATTACK_DAMAGE, 2.0),
                new NightVisionPower("demon:dark_vision"),
                new HellPactPower("demon:hell_pact"),
                new DayDazedPower("demon:sun_averse"),
                new HolyVulnerabilityPower("demon:holy_vulnerability"),
                new InfernalVisualsPower("demon:infernal_visual"),
                new DemonProgressionPower("demon:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Filho do Inferno", "Imune a fogo, lava e chão quente."),
                new PowerInfo("Poder Infernal", "Causa +1 coração de dano corpo a corpo."),
                new PowerInfo("Visão Noturna", "Visão noturna permanente."),
                new PowerInfo("Pacto Infernal", "Agachar + F: Ganha Força I por 10s. Depois sofre Fraqueza e Fome por 5s."),
                new PowerInfo("Aversão ao Sol", "Fica exausto e fraco sob a luz solar direta."),
                new PowerInfo("Vulnerabilidade Sagrada", "Sofre o dobro de dano de magia e poções."));
        register(new Origin("demon", "Demônio", null, Material.NETHER_WART, powers, infos));
    }

    private void registerFeline() {
        List<PowerType> powers = List.of(
                new NoFallDamagePower("feline:acrobatics"),
                new AttributeModifierPower("feline:strong_ankles", Attribute.JUMP_STRENGTH, 0.1),
                new SilentStepsPower("feline:velvet_paws"),
                new AttributeModifierPower("feline:nine_lives", Attribute.MAX_HEALTH, -2.0),
                new net.featherflux.origins.power.shared.ScareEntityPower("feline:scare_creepers", EntityType.CREEPER),
                new NightVisionPower("feline:cat_vision"),
                new AttributeModifierPower("feline:feline_grace", Attribute.MOVEMENT_SPEED, 0.02),
                new net.featherflux.origins.power.origins.feline.PredatorInstinctPower("feline:predator_instinct"),
                new AttributeModifierPower("feline:small_body", Attribute.SCALE, -0.1),
                new FelineProgressionPower("feline:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Acrobacia", "Não sofre dano de queda."),
                new PowerInfo("Tornozelos Fortes", "Pula um pouco mais alto."),
                new PowerInfo("Patas de Veludo", "Passos silenciosos (cosmético)."),
                new PowerInfo("Sete Vidas", "Possui 1 coração a menos."),
                new PowerInfo("Assusta Creepers", "Creepers têm medo de você: nunca te atacam e fogem se você se aproximar."),
                new PowerInfo("Visão Felina", "Visão noturna permanente."),
                new PowerInfo("Graça Felina", "Levemente mais rápido."),
                new PowerInfo("Instinto Predador", "Ganha velocidade extra ao perseguir criaturas hostis."),
                new PowerInfo("Corpo Pequeno", "Seu corpo é 10% menor."));
        register(new Origin("feline", "Felino", null, Material.OCELOT_SPAWN_EGG, powers, infos));
    }



    private void registerDragon() {
        List<PowerType> powers = List.of(
                new ElytraFlightPower("dragon:wings", "dragon_wings", "Asas de Dragão"),
                new DragonBreathPower("dragon:breath"),
                new RebornMagicPower("dragon:reborn_magic"),
                new DimensionAttributePower("dragon:nether_frailty", Environment.NETHER, Attribute.MAX_HEALTH, -4.0),
                new AttributeModifierPower("dragon:sharp_claws", Attribute.ATTACK_DAMAGE, 2.0),
                new CarnivoreDietPower("dragon:apex_predator"),
                new ArmorSlotRestrictPower("dragon:scaled_body", EquipmentSlot.CHEST,
                        item -> item.getType().name().endsWith("CHESTPLATE"),
                        "§cSuas escamas não permitem peitorais."),
                new AttributeModifierPower("dragon:large_body", Attribute.SCALE, 0.1),
                new DragonAuraPower("dragon:aura_visual"),
                new DragonProgressionPower("dragon:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Asas de Dragão", "Elytra permanente que volta sozinha."),
                new PowerInfo("Sopro do Dragão", "Agachar + F: sopra um cone de fogo que causa dano e incendeia os alvos à frente."),
                new PowerInfo("Magia Renascida", "Ganha regeneração no The End."),
                new PowerInfo("Fragilidade do Nether", "Perde 2 corações de vida máxima enquanto estiver no Nether."),
                new PowerInfo("Garras Afiadas", "Causa +1 coração de dano corpo a corpo."),
                new PowerInfo("Predador Supremo", "Só consegue comer carne."),
                new PowerInfo("Corpo Escamado", "Não pode usar peitorais (mas usa as asas)."),
                new PowerInfo("Corpo Grande", "Seu corpo é 10% maior."));
        register(new Origin("dragon", "Dragão", null, Material.DRAGON_HEAD, powers, infos));
    }

    private void registerWolf() {
        List<PowerType> powers = List.of(
                new NightVisionPower("wolf:canine_eyes"),
                new DayNightSpeedPower("wolf:runner"),
                new ExhaustionPower("wolf:metabolism", 0.008f, true),
                new PotionImmunityPower("wolf:poison_immunity", PotionEffectType.POISON),
                new CarnivoresBitePower("wolf:carnivore_bite"),
                new NightFangsPower("wolf:night_fangs"),
                new HuntersSensePower("wolf:hunters_sense"),
                new RendingStrikePower("wolf:rending_strike"),
                new AlphaHowlPower("wolf:alpha_howl", 2400L, org.bukkit.Sound.ENTITY_WOLF_GROWL,
                        effect(PotionEffectType.ABSORPTION, 200, 1)));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Olhos Caninos", "Visão noturna permanente."),
                new PowerInfo("Corredor Noturno", "Mais rápido à noite, ainda ágil de dia."),
                new PowerInfo("Metabolismo de Lobo", "Gasta mais energia à noite."),
                new PowerInfo("Imunidade a Veneno", "Imune a veneno."),
                new PowerInfo("Mordida Carnívora", "Comer carne cura meio coração extra."),
                new PowerInfo("Presas Noturnas", "Causa +2 de dano à noite."),
                new PowerInfo("Sentido de Caçador", "Destaca criaturas próximas."),
                new PowerInfo("Uivo do Alfa", "Agachar + F: ganha absorção e uiva."),
                new PowerInfo("Soco Dilacerante", "Nível 5+: acerte um golpe agachado para fazer o alvo sangrar (meio coração por segundo durante 5s, atravessa armadura). Recarga de 12s."));
        register(new Origin("wolf", "Lobo", null, Material.BONE, powers, infos));
    }



    private void registerOwl() {
        List<PowerType> powers = List.of(
                new ElytraFlightPower("owl:wings", "owl_wings", "Asas de Coruja"),
                new SilentFlightPower("owl:silent_flight"),
                new NightVisionPower("owl:night_vision"),
                new NightHunterPower("owl:night_hunter"),
                new EcholocationPower("owl:echolocation"),
                new NoFallDamagePower("owl:soft_landing"),
                new CarnivoreDietPower("owl:carnivore"),
                new DayDazedPower("owl:day_dazed"),
                new ArmorMaterialRestrictPower("owl:no_netherite",
                        item -> item.getType().name().startsWith("NETHERITE_"),
                        "§cSeu corpo leve não suporta armaduras de netherite."),
                new AttributeModifierPower("owl:small_body", Attribute.SCALE, -0.1),
                new OwlProgressionPower("owl:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Asas de Coruja", "Elytra permanente que volta sozinha."),
                new PowerInfo("Voo Silencioso", "Reduz o alcance de detecção dos mobs ao planar."),
                new PowerInfo("Visão Noturna", "Enxerga no escuro a qualquer hora, de dia ou de noite."),
                new PowerInfo("Caçador Noturno", "De noite ganha Velocidade I e bônus de dano."),
                new PowerInfo("Ecolocalização", "Agachar + F: Revela entidades próximas através das paredes."),
                new PowerInfo("Aterrissagem Suave", "Não sofre dano de queda."),
                new PowerInfo("Carnívoro", "Apenas carne."),
                new PowerInfo("Cegueira Diurna", "Fica exausto e fraco sob a luz solar direta."),
                new PowerInfo("Leve", "Pode usar armaduras até diamante, mas não netherite."),
                new PowerInfo("Corpo Pequeno", "Seu corpo é 10% menor."));
        register(new Origin("owl", "Coruja", null, Material.FEATHER, powers, infos));
    }

    private void registerGryphon() {
        List<PowerType> powers = List.of(
                new ElytraFlightPower("gryphon:wings", "gryphon_wings", "Asas de Grifo"),
                new FlightLaunchPower("gryphon:take_flight", 400L, 2.5, 3L),
                new CarnivoreDietPower("gryphon:carnivore"),
                new FreshAirPower("gryphon:fresh_air"),
                new LightArmorOnlyPower("gryphon:need_mobility", 5),
                new AttributeModifierPower("gryphon:large_body", Attribute.SCALE, 0.1),
                new GryphonProgressionPower("gryphon:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Asas de Grifo", "Elytra permanente que volta sozinha."),
                new PowerInfo("Decolar", "Agachar + F: impulso forte para o céu e planagem."),
                new PowerInfo("Carnívoro", "Só consegue comer carne."),
                new PowerInfo("Ar Fresco", "Dorme mal perto do chão (acorda grogue); só descansa bem em grandes altitudes."),
                new PowerInfo("Mobilidade", "Não pode usar armadura pesada."),
                new PowerInfo("Corpo Grande", "Seu corpo é 10% maior."));
        register(new Origin("gryphon", "Grifo", null, Material.GOLDEN_HORSE_ARMOR, powers, infos));
    }

    private void registerGoat() {
        List<PowerType> powers = List.of(
                new LeapPower("goat:leap"),
                new NoFallDamagePower("goat:sure_footed"),
                new PermanentEffectPower("goat:mountain_leap", PotionEffectType.JUMP_BOOST, 1),
                new DamageImmunityPower("goat:insulated", DamageCause.FREEZE),
                new AttributeModifierPower("goat:small", Attribute.MAX_HEALTH, -4.0),
                new GoatGrazePower("goat:graze"),
                new GoatProgressionPower("goat:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Cabeçada", "Agachar + F: arremete em linha reta; explode em área ao atingir um inimigo ou ao parar, arremessando quem estiver perto. O alvo atingido de frente voa mais longe."),
                new PowerInfo("Passo Firme", "Nunca sofre dano de queda."),
                new PowerInfo("Salto Montanhês", "Pulo permanente: salta cerca de 2 blocos de altura."),
                new PowerInfo("Isolado", "Imune ao congelamento da neve em pó."),
                new PowerInfo("Pequeno", "Possui 2 corações a menos."),
                new PowerInfo("Estômago de Cabra", "Come comida normalmente e também quase qualquer item: agache e clique com o direito no ar, olhando para a frente, com o item na mão para mordiscá-lo (+meio ponto de fome). Ferramentas, armas, armaduras e itens de usar (pérolas, poções, baldes...) não são comidos."));
        register(new Origin("goat", "Cabra", null, Material.GOAT_HORN, powers, infos));
    }

    private void registerFox() {
        List<PowerType> powers = List.of(
                new PouncePower("fox:pounce"),
                new HuntPower("fox:hunt"),
                new AttributeModifierPower("fox:agility_speed", Attribute.MOVEMENT_SPEED, 0.03),
                new AttributeModifierPower("fox:agility_jump", Attribute.JUMP_STRENGTH, 0.05),
                new DamageMultiplierPower("fox:agility_fall", 0.6, DamageCause.FALL),
                new AttributeModifierPower("fox:foxiality", Attribute.LUCK, 1.0),
                new DamageImmunityPower("fox:fluffy_cold", DamageCause.FREEZE),
                new DamageMultiplierPower("fox:fluffy_fire", 1.5, DamageCause.FIRE, DamageCause.FIRE_TICK, DamageCause.LAVA),
                new AttributeModifierPower("fox:smol", Attribute.MAX_HEALTH, -4.0),
                new DietPower("fox:unique_taste", true,
                        Set.of(Material.APPLE, Material.GOLDEN_APPLE, Material.ENCHANTED_GOLDEN_APPLE,
                                Material.SWEET_BERRIES, Material.GLOW_BERRIES, Material.MELON_SLICE),
                        "§cVocê não tem gosto por este alimento."),
                new NutritionPower("fox:berry_appetite",
                        m -> m == Material.SWEET_BERRIES, 2.0), // frutinhas vermelhas saciam o dobro
                new TimidityPower("fox:timidity"),
                new NoShieldPower("fox:weak_shield"),
                new AttributeModifierPower("fox:small_body", Attribute.SCALE, -0.1),
                new FoxProgressionPower("fox:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Bote", "Agachar + F: salto que explode em área ao aterrissar, ou causa dano extra se acertar no ar."),
                new PowerInfo("Caçada", "Atacar a mesma presa repetidamente te fortalece."),
                new PowerInfo("Agilidade", "Mais rápido, pula mais e cai mais leve."),
                new PowerInfo("Raposice", "Mais sorte nos drops."),
                new PowerInfo("Fofo", "Imune ao frio, mas frágil ao fogo."),
                new PowerInfo("Pequenininho", "Possui 2 corações a menos."),
                new PowerInfo("Paladar Único", "Come apenas carnes e algumas frutas."),
                new PowerInfo("Gosto por Frutas-silvestres", "Frutas-silvestres (amoras) saciam o dobro de fome."),
                new PowerInfo("Timidez", "Fica fraco com pouca vida."),
                new PowerInfo("Fraco", "Não consegue usar escudo."),
                new PowerInfo("Corpo Pequeno", "Seu corpo é 10% menor."));
        register(new Origin("fox", "Raposa", null, Material.SWEET_BERRIES, powers, infos));
    }

    private void registerBear() {
        List<PowerType> powers = List.of(
                new MightyPawsPower("bear:mighty_paws", FOREST_BIOMES, 300L),
                new AttributeModifierPower("bear:thick_fur_armor", Attribute.ARMOR, 4.0),
                new DamageImmunityPower("bear:thick_fur_cold", DamageCause.FREEZE),
                new PermanentEffectPower("bear:resilient_hide", PotionEffectType.RESISTANCE, 0),
                new NutritionPower("bear:primal_appetite", FoodUtil::isRawMeat, 2.0),
                new HibernationPower("bear:hibernation", 2400L, org.bukkit.Sound.ENTITY_POLAR_BEAR_WARNING,
                        effect(PotionEffectType.STRENGTH, 200, 1), effect(PotionEffectType.RESISTANCE, 200, 0)),
                new BiomeParticlePower("bear:cold_frost_visual", COLD_BIOMES, true,
                        TickCadence.EVERY_2_SECONDS, 6, Particle.SNOWFLAKE),
                new BiomeParticlePower("bear:away_from_forest_visual", FOREST_BIOMES, false,
                        TickCadence.EVERY_3_SECONDS, 4, Particle.ASH, Particle.SMOKE),
                new AttributeModifierPower("bear:towering", Attribute.ENTITY_INTERACTION_RANGE, 1.0),
                new CumbersomeClawsPower("bear:cumbersome_claws"),
                new AttributeModifierPower("bear:heavy_bones_speed", Attribute.MOVEMENT_SPEED, -0.015),
                new AttributeModifierPower("bear:heavy_bones_atk", Attribute.ATTACK_SPEED, -0.5),
                new ArmorSlotRestrictPower("bear:bulky_body", EquipmentSlot.CHEST,
                        item -> item.getType() == Material.NETHERITE_CHESTPLATE || item.getType() == Material.DIAMOND_CHESTPLATE,
                        "§cSeu corpo volumoso não cabe neste peitoral."),
                new ExhaustionPower("bear:large_appetite", 0.005f, false),
                new AttributeModifierPower("bear:large_body", Attribute.SCALE, 0.1),
                new BearProgressionPower("bear:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Patas Poderosas", "Mãos vazias causam +3 de dano e forte empurrão (perto da floresta)."),
                new PowerInfo("Pelo Grosso", "Armadura natural e imunidade ao frio."),
                new PowerInfo("Couro Resistente", "Resistência I permanente."),
                new PowerInfo("Apetite Primal", "Carne crua sacia muito mais."),
                new PowerInfo("Hibernação", "Agachar + F: força e resistência temporárias."),
                new PowerInfo("Estatura Imponente", "Alcance maior."),
                new PowerInfo("Garras Desajeitadas", "Não maneja espadas nem machados."),
                new PowerInfo("Ossos Pesados", "Mais lento e ataca devagar."),
                new PowerInfo("Marcação Territorial", "Longe de florestas por muito tempo, perde o bônus das garras (mas não perde vida)."),
                new PowerInfo("Corpo Volumoso", "Não usa peitorais de diamante ou netherite."),
                new PowerInfo("Grande Apetite", "Fica com fome mais rápido."),
                new PowerInfo("Corpo Grande", "Seu corpo é 10% maior."));
        register(new Origin("bear", "Urso", null, Material.HONEYCOMB, powers, infos));
    }

    private void registerRabbit() {
        List<PowerType> powers = List.of(
                new NightVisionPower("rabbit:high_carotene"),
                new AttributeModifierPower("rabbit:prey_health", Attribute.MAX_HEALTH, -4.0),
                new AttributeModifierPower("rabbit:prey_speed", Attribute.MOVEMENT_SPEED, 0.04),
                new DietPower("rabbit:special_diet", false, Set.of(Material.CARROT, Material.GOLDEN_CARROT),
                        "§cVocê só consegue comer cenouras."),
                new NutritionPower("rabbit:carrot_boost",
                        m -> m == Material.CARROT || m == Material.GOLDEN_CARROT, 1.5),
                new PermanentEffectPower("rabbit:bouncing", PotionEffectType.JUMP_BOOST, 1),
                new FallDamageThresholdPower("rabbit:light_landing", 5.0),
                new RabbitDashPower("rabbit:dash"),
                new PredatorScentPower("rabbit:predator_scent"),
                new AttributeModifierPower("rabbit:small_body", Attribute.SCALE, -0.2),
                new RabbitProgressionPower("rabbit:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Rico em Caroteno", "Visão noturna permanente."),
                new PowerInfo("Presa", "Menos vida, porém mais veloz."),
                new PowerInfo("Dieta Especial", "Só come cenouras, que alimentam 50% a mais."),
                new PowerInfo("Aura Saltitante", "Impulso de pulo permanente."),
                new PowerInfo("Aterrissagem Leve", "Não sofre dano em quedas de até 5 blocos."),
                new PowerInfo("Disparada", "Agachar + F: um salto rápido para frente, só para movimentação (recarga de 7s)."),
                new PowerInfo("Faro de Predador", "Sente lobos, raposas e gatos próximos e os destaca, dando tempo de fugir."),
                new PowerInfo("Corpo Pequeno", "Seu corpo é 20% menor."));
        register(new Origin("rabbit", "Coelho", null, Material.RABBIT_FOOT, powers, infos));
    }

    private void registerRedPanda() {
        int cooldownSeconds = cfgInt("origins.red_panda.fluffy-tail-cooldown-seconds",
                25, 1, 3600);
        int regenSeconds = cfgInt("origins.red_panda.fluffy-tail-regen-seconds",
                5, 1, 30);
        int healthPenalty = cfgInt("origins.red_panda.max-health-penalty-hearts",
                1, 0, 9);
        List<PowerType> powers = new java.util.ArrayList<>(List.of(
                new FluffyTailPower("red_panda:fluffy_tail",
                        cooldownSeconds * 20L, regenSeconds * 20),
                new ForagerPower("red_panda:forager"),
                new NutritionPower("red_panda:berry_forager",
                        m -> m == Material.SWEET_BERRIES || m == Material.GLOW_BERRIES, 2.0),
                new DamageImmunityPower("red_panda:cold_fur", DamageCause.FREEZE),
                new AttributeModifierPower("red_panda:fragile", Attribute.MAX_HEALTH,
                        -2.0 * healthPenalty),
                new TimidityPower("red_panda:timid"),
                new AttributeModifierPower("red_panda:small_body", Attribute.SCALE, -0.15),
                new RedPandaProgressionPower("red_panda:progression")));
        if (cfgBool("origins.red_panda.climber-enabled", true)) {
            powers.add(1, new ClimberPower("red_panda:climber"));
        }
        List<PowerInfo> infos = List.of(
                new PowerInfo("Escalador", "Agachado encostado numa parede, escala como uma aranha até 4 blocos de altura."),
                new PowerInfo("Cauda Fofa", "Agachar + F: Regeneração por " + regenSeconds
                        + "s pra você e jogadores próximos (recarga " + cooldownSeconds + "s)."),
                new PowerInfo("Forrageador", "Agachado, come bambu e ovos com clique direito no ar; frutinhas e frutas-brilhantes saciam o dobro."),
                new PowerInfo("Pelagem Quente", "Imune ao congelamento da neve em pó."),
                new PowerInfo("Frágil", "Possui " + healthPenalty + " coração(ões) a menos."),
                new PowerInfo("Tímido", "Fica fraco com pouca vida."),
                new PowerInfo("Corpo Leve", "Peitorais de diamante/netherite desativam a escalada."),
                new PowerInfo("Corpo Pequeno", "Seu corpo é 15% menor."));
        register(new Origin("red_panda", "Panda-Vermelho", null, Material.BAMBOO, powers, infos));
    }

    private void registerShark() {
        double biteDamage = cfgDouble("origins.shark.predator-bite-extra-damage",
                2.0, 0.0, 20.0);
        double senseRadius = cfgDouble("origins.shark.blood-sense-radius",
                16.0, 1.0, 64.0);
        int senseHealthPercent = cfgInt("origins.shark.blood-sense-health-percent",
                60, 1, 100);
        int rushCooldown = cfgInt("origins.shark.feeding-rush-cooldown-seconds",
                30, 1, 3600);
        double rushDamage = cfgDouble("origins.shark.feeding-rush-damage",
                4.0, 0.0, 40.0);
        int rushBleedSeconds = cfgInt("origins.shark.feeding-rush-bleed-seconds",
                4, 0, 15);
        int dryWarning = cfgInt("origins.shark.dry-skin-warning-seconds",
                180, 0, 86400);
        int configuredDryPenalty = cfgInt("origins.shark.dry-skin-penalty-seconds",
                300, 0, 86400);
        int dryPenalty = Math.max(dryWarning, configuredDryPenalty);
        if (dryPenalty != configuredDryPenalty) {
            warnInvalidConfig("origins.shark.dry-skin-penalty-seconds",
                    configuredDryPenalty, dryPenalty, ">= dry-skin-warning-seconds");
        }
        List<PowerType> powers = List.of(
                new AmphibiousPower("shark:water_breathing"),
                new ApexSwimmerPower("shark:apex_swimmer"),
                new PredatorBitePower("shark:predator_bite", biteDamage),
                new BloodSensePower("shark:blood_sense", senseRadius,
                        senseHealthPercent / 100.0),
                new FeedingRushPower("shark:feeding_rush", rushCooldown * 20L, rushDamage,
                        rushBleedSeconds),
                new DrySkinPower("shark:dry_skin", dryWarning, dryPenalty),
                new LandClumsyPower("shark:land_clumsy", -0.08),
                new CarnivoreDietPower("shark:carnivore"),
                new AttributeModifierPower("shark:large_body", Attribute.SCALE, 0.1),
                new SharkProgressionPower("shark:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Respiração Aquática", "Respira debaixo d'água sem limite."),
                new PowerInfo("Nadador Supremo", "O nado mais veloz dentre todas as origens (equivalente ao Dolphin's Grace)."),
                new PowerInfo("Mordida Predadora", "Causa +" + biteDamage
                        + " de dano corpo a corpo enquanto estiver na água."),
                new PowerInfo("Faro de Sangue", "Molhado, sente criaturas abaixo de "
                        + senseHealthPercent + "% de vida num raio de " + senseRadius
                        + " blocos — elas brilham para você."),
                new PowerInfo("Avanço Voraz", "Agachar + F (na água): investida que morde ("
                        + rushDamage + " de dano) e deixa a presa sangrando por "
                        + rushBleedSeconds + "s (recarga " + rushCooldown + "s)."),
                new PowerInfo("Pele Seca", "Após " + dryWarning + "s seco fica fraco; após "
                        + dryPenalty + "s recebe lentidão. Molhar-se zera o tempo."),
                new PowerInfo("Desajeitado em Terra", "8% mais lento fora da água."),
                new PowerInfo("Carnívoro", "Só pode comer carne."),
                new PowerInfo("Corpo Grande", "Seu corpo é 10% maior."));
        register(new Origin("shark", "Tubarão", null, Material.PRISMARINE_SHARD, powers, infos));
    }

    private void registerRaccoon() {
        int cooldownSeconds = cfgInt("origins.raccoon.scurry-cooldown-seconds",
                20, 1, 3600);
        int speedSeconds = cfgInt("origins.raccoon.scurry-speed-seconds",
                3, 1, 60);
        int invisibilitySeconds = cfgInt("origins.raccoon.scurry-invisibility-seconds",
                1, 0, 20);
        int healthPenalty = cfgInt("origins.raccoon.max-health-penalty-hearts",
                1, 0, 9);
        double scavengerChance = cfgDouble("origins.raccoon.scavenger-luck-chance",
                0.07, 0.0, 0.25);
        double thiefChance = cfgDouble("origins.raccoon.thief-chance",
                0.10, 0.0, 0.5);
        List<PowerType> powers = new java.util.ArrayList<>(List.of(
                new NightScavengerPower("raccoon:night_scavenger"),
                new TrashGourmetPower("raccoon:trash_gourmet", 2.0f),
                new ThiefPower("raccoon:thief", thiefChance),
                new SneakyPawsPower("raccoon:sneaky_paws"),
                new RaccoonScurryPower("raccoon:scurry",
                        cooldownSeconds * 20L, speedSeconds * 20, invisibilitySeconds * 20),
                new AttributeModifierPower("raccoon:fragile", Attribute.MAX_HEALTH,
                        -2.0 * healthPenalty),
                new AttributeModifierPower("raccoon:small_body", Attribute.SCALE, -0.15),
                new RaccoonProgressionPower("raccoon:progression")));
        if (cfgBool("origins.raccoon.scavenger-luck-enabled", true)) {
            powers.add(2, new ScavengersLuckPower("raccoon:scavengers_luck",
                    scavengerChance));
        }
        List<PowerInfo> infos = List.of(
                new PowerInfo("Catador Noturno", "Enxerga no escuro e durante a noite."),
                new PowerInfo("Gourmet do Lixo", "Carne podre, olhos de aranha e batatas venenosas não envenenam e saciam mais fome."),
                new PowerInfo("Ladrãozinho", "Tem " + Math.round(thiefChance * 100)
                        + "% de chance de comprar de graça (roubar) dos villagers."),
                new PowerInfo("Patas Furtivas", "Agachado e sem peitoral pesado, monstros só o percebem bem de perto."),
                new PowerInfo("Esgueirada", "Agachar + F: Velocidade II por " + speedSeconds
                        + "s e invisibilidade por " + invisibilitySeconds
                        + "s; atacar encerra a invisibilidade na hora (recarga " + cooldownSeconds + "s)."),
                new PowerInfo("Frágil", "Possui " + healthPenalty + " coração(ões) a menos."),
                new PowerInfo("Corpo Pequeno", "Seu corpo é 15% menor."),
                new PowerInfo("Sem Armadura Pesada", "Peitorais de diamante/netherite desativam o Patas Furtivas e a invisibilidade."));
        register(new Origin("raccoon", "Guaxinim", null, Material.BUNDLE, powers, infos));
    }

    private void registerEquine() {
        int gallopStageOne = cfgInt("origins.equine.gallop-stage-1-seconds",
                3, 1, 30);
        int configuredStageTwo = cfgInt("origins.equine.gallop-stage-2-seconds",
                6, 2, 60);
        int gallopStageTwo = Math.max(gallopStageOne + 1, configuredStageTwo);
        if (gallopStageTwo != configuredStageTwo) {
            warnInvalidConfig("origins.equine.gallop-stage-2-seconds",
                    configuredStageTwo, gallopStageTwo, "> gallop-stage-1-seconds");
        }
        int kickCooldown = cfgInt("origins.equine.rear-kick-cooldown-seconds",
                25, 1, 3600);
        double kickRadius = cfgDouble("origins.equine.rear-kick-radius",
                3.0, 0.5, 8.0);
        double kickDamage = cfgDouble("origins.equine.rear-kick-damage",
                2.0, 0.0, 20.0);
        List<PowerType> powers = List.of(
                new GallopPower("equine:gallop",
                        gallopStageOne, gallopStageTwo),
                new PermanentEffectPower("equine:strong_legs", PotionEffectType.JUMP_BOOST, 0),
                new TrailRunnerPower("equine:trail_runner"),
                new RearKickPower("equine:rear_kick",
                        kickCooldown * 20L, kickRadius, kickDamage),
                new HerbivoreDietPower("equine:herbivore",
                        "§cSeu estômago herbívoro rejeita carne e peixe."),
                new WaterSpeedPenaltyPower("equine:bad_swimmer", -0.15),
                new IndoorClumsyPower("equine:indoor_clumsy"),
                new EquineProgressionPower("equine:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Galope", "Boost de velocidade ao correr — com " + gallopStageTwo
                        + "s de corrida em campo aberto alcança Velocidade II."),
                new PowerInfo("Pernas Fortes", "Impulso de Salto permanente."),
                new PowerInfo("Corredor de Trilha", "Se move melhor sobre grama, terra, caminhos (paths) e feno."),
                new PowerInfo("Coice", "Agachar + F: dano e forte repulsão em inimigos até " + kickRadius
                        + " blocos atrás de você (recarga " + kickCooldown + "s)."),
                new PowerInfo("Herbívoro", "Não come carne nem peixe."),
                new PowerInfo("Nadador Ruim", "Move-se 15% mais devagar na água."),
                new PowerInfo("Desajeitado em Espaços Apertados", "Fica levemente lento sob tetos muito baixos."),
                new PowerInfo("Peso da Armadura", "Peitorais de diamante/netherite impedem o Galope."));
        register(new Origin("equine", "Cavalo", null, Material.SADDLE, powers, infos));
    }

    private void registerSkunk() {
        int sprayCooldown = cfgInt("origins.skunk.stink-spray-cooldown-seconds",
                35, 1, 3600);
        double sprayRadius = cfgDouble("origins.skunk.stink-spray-radius",
                4.0, 1.0, 12.0);
        int playerSlowness = cfgInt("origins.skunk.stink-spray-player-slowness-seconds",
                4, 0, 30);
        int playerWeakness = cfgInt("origins.skunk.stink-spray-player-weakness-seconds",
                4, 0, 30);
        int playerNausea = cfgInt("origins.skunk.stink-spray-player-nausea-seconds",
                2, 0, 2);
        int mobSlowness = cfgInt("origins.skunk.stink-spray-mob-slowness-seconds",
                6, 0, 60);
        int mobWeakness = cfgInt("origins.skunk.stink-spray-mob-weakness-seconds",
                6, 0, 60);
        int mobNausea = cfgInt("origins.skunk.stink-spray-mob-nausea-seconds",
                5, 0, 60);
        int healthPenalty = cfgInt("origins.skunk.max-health-penalty-hearts",
                1, 0, 9);
        // Deliberately validate and ignore this compatibility key: spray damage must stay zero.
        cfgDouble("origins.skunk.stink-spray-damage", 0.0, 0.0, 0.0);
        List<PowerType> powers = List.of(
                new WarningStripesPower("skunk:warning_stripes"),
                new StinkSprayPower("skunk:stink_spray",
                        sprayCooldown * 20L, sprayRadius,
                        playerSlowness * 20, playerWeakness * 20, playerNausea * 20,
                        mobSlowness * 20, mobWeakness * 20, mobNausea * 20),
                new TrashGourmetPower("skunk:scavenger_diet", 1.0f),
                new NightRoamerPower("skunk:night_roamer"),
                new AttributeModifierPower("skunk:fragile", Attribute.MAX_HEALTH,
                        -2.0 * healthPenalty),
                new WaterSpeedPenaltyPower("skunk:poor_swimmer", -0.12),
                new AttributeModifierPower("skunk:small_body", Attribute.SCALE, -0.10),
                new SkunkProgressionPower("skunk:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Listras de Aviso", "Agachado e sem peitoral pesado, monstros só percebem você de perto."),
                new PowerInfo("Spray Fedorento", "Agachar + F: spray sem dano de "
                        + sprayRadius + " blocos; jogadores sofrem Lentidão por " + playerSlowness
                        + "s, Fraqueza por " + playerWeakness + "s e Náusea por "
                        + playerNausea + "s (recarga " + sprayCooldown + "s)."),
                new PowerInfo("Dieta de Catador", "Comidas duvidosas não envenenam e dão saturação extra."),
                new PowerInfo("Andarilho Noturno", "Move-se 8% mais rápido à noite ou em pouca luz, sem peitoral pesado."),
                new PowerInfo("Frágil", "Possui " + healthPenalty + " coração(ões) a menos."),
                new PowerInfo("Nadador Ruim", "Move-se 12% mais devagar na água."),
                new PowerInfo("Corpo Pequeno", "Seu corpo é 10% menor."),
                new PowerInfo("Sem Armadura Pesada", "Peitoral de diamante/netherite desativa suas listras e o bônus noturno."));
        register(new Origin("skunk", "Gambá", null, Material.BLACK_DYE, powers, infos));
    }

    private void registerMoth() {
        List<PowerType> powers = List.of(
                new FlutterGlidePower("moth:flutter_wings"),
                new PollinatorPower("moth:pollinator"),
                new DrawnToLightPower("moth:drawn_to_light"),
                new FriendOfBeesPower("moth:friend_of_bees"),
                new MothVisualsPower("moth:wing_dust_visual"),
                new NutritionPower("moth:glow_diet",
                        m -> m == Material.GLOW_BERRIES, 2.0), // glow berries sate twice as much
                new AttributeModifierPower("moth:fragile", Attribute.MAX_HEALTH, -4.0),
                new AttributeModifierPower("moth:small_body", Attribute.SCALE, -0.2),
                new ArmorMaterialRestrictPower("moth:delicate_body",
                        item -> item.getType().name().startsWith("DIAMOND_")
                                || item.getType().name().startsWith("NETHERITE_"),
                        "§cSeu corpo delicado não suporta armaduras pesadas."),
                new MothProgressionPower("moth:progression"));
        List<PowerInfo> infos = List.of(
                new PowerInfo("Asas Trêmulas", "Suas asas delicadas reduzem sua velocidade de queda permanentemente."),
                new PowerInfo("Voo Gracioso", "Plana suavemente durante quedas e nunca sofre dano de queda."),
                new PowerInfo("Polinizadora", "Agachada, faz plantações e mudas próximas crescerem como se recebessem Farinha de Osso, e o pólen cega inimigos por perto."),
                new PowerInfo("Atraída pela Luz", "Recebe Regeneração I perto de luz artificial (tochas, lanternas, glowstone...) enquanto estiver ferida e alimentada, e fica lenta na escuridão total."),
                new PowerInfo("Amiga das Abelhas", "Abelhas nunca ficam agressivas com você."),
                new PowerInfo("Apetite Luminoso", "Frutas-brilhantes saciam o dobro de fome e dão saturação extra."),
                new PowerInfo("Frágil", "Possui 2 corações a menos."),
                new PowerInfo("Corpo Pequeno", "Seu corpo é 20% menor."),
                new PowerInfo("Corpo Delicado", "Não pode usar armaduras de Diamante ou Netherite."));
        register(new Origin("moth", "Mariposa", null, Material.PHANTOM_MEMBRANE, powers, infos));
    }
}
