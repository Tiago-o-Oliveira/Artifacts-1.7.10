package artifacts;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.common.config.Configuration;

/**
 * All settings of the mod. Mirrors the 1.16 common/server/client configs of Artifacts, with a few
 * 1.7.10-specific additions (Baubles Expanded slot counts, ChestGenHooks loot injection).
 */
public final class ModConfig {

    private ModConfig() {}

    public static Configuration config;

    // ---- general / common
    public static double artifactRarity = 1;
    public static Set<String> cosmetics = new HashSet<>();
    public static final Map<String, Integer> durability = new HashMap<>();

    // ---- slots (Baubles Expanded)
    public static int slotsHead = 1, slotsNecklace = 1, slotsBelt = 1, slotsHands = 2, slotsFeet = 1, slotsCharm = 1;
    public static String typeHead = "head", typeNecklace = "amulet", typeBelt = "belt", typeHands = "gauntlet",
        typeFeet = "feet", typeCurio = "charm";

    // ---- campsite
    public static boolean campsiteEnabled = true;
    public static int campsiteRarity = 12, campsiteMinY = 1, campsiteMaxY = 45;
    public static double campsiteMimicChance = 0.3, campsiteOreChance = 0.25;
    public static boolean campsiteUseEtFuturum = true, campsiteLootrChests = true;
    public static Set<Integer> campsiteDimensions = new HashSet<>();
    public static Set<String> campsiteBiomeBlacklist = new HashSet<>();

    // ---- loot
    public static String[] lootInjections;
    public static double everlastingBeefCowChance = 0.002;
    public static boolean injectVanillaNetherFortress = true;

    // ---- client
    public static boolean showTooltips = true, modifyHurtSounds = true, showFirstPersonGloves = true,
        renderWornArtifacts = true, useLootrMimicTexture = false;

    // ---- items
    public static double drinkingDurationMultiplier = 0.25;
    public static boolean enableFastEating = false;
    public static int superstitiousLootingBonus = 1;
    public static double villagerHatDiscount = 0.5;
    public static int luckyScarfFortuneBonus = 1;
    public static int crossNecklaceInvincibilityBonus = 20;
    public static int panicSpeedDuration = 160, panicSpeedLevel = 1;
    public static double shockStrikeChance = 0.25, flameStrikeChance = 0.4, thornStrikeChance = 0.5;
    public static int flameFireDuration = 10;
    public static int thornMinDamage = 2, thornMaxDamage = 6;
    public static String[] antidoteNegativeEffects;
    public static int antidoteMaxEffectDuration = 120;
    public static double cloudSprintJumpHeightMultiplier = 1.5, cloudSprintJumpDistanceMultiplier = 0.5;
    public static int crystalHeartHealthBonus = 10;
    public static int flamingoMaxFlightTime = 150, flamingoRechargeTime = 300;
    public static int obsidianSkullCooldown = 1200, obsidianSkullFireResistanceDuration = 600;
    public static int attractorRange = 5, attractorCooldown = 300;
    public static double attractorMotionMultiplier = 0.6;
    public static int diggingClawsHarvestLevel = 2;
    public static double diggingClawsMiningSpeedBonus = 3.2;
    public static String[] diggingClawsToolTypes;
    public static int feralClawsInvulnerabilityReduction = 3;
    public static int fireGauntletFireDuration = 8;
    public static double goldenHookMinMultiplier = 0, goldenHookMaxMultiplier = 5, goldenHookMaxKillRatio = 0.5;
    public static int goldenHookMaxExperience = 50, goldenHookTrackedEntities = 25;
    public static double pocketPistonKnockbackBonus = 1.5;
    public static int powerGloveAttackDamageBonus = 4;
    public static int vampiricMaxHealthAbsorbed = 6;
    public static double vampiricAbsorptionRatio = 0.2;
    public static boolean bunnyCancelFallDamage = true;
    public static int bunnyJumpBoostLevel = 2;
    public static double flippersSwimSpeedBonus = 1;
    public static double runningShoesSpeedMultiplier = 0.4;
    public static double whoopeeFlatulence = 0.125;
    public static boolean umbrellaIsShield = true;
    public static int everlastingCooldown = 300, everlastingUseDuration = 24;

    public static final String[] ITEMS = { "plastic_drinking_hat", "novelty_drinking_hat", "snorkel",
        "night_vision_goggles", "villager_hat", "superstitious_hat", "lucky_scarf", "scarf_of_invisibility",
        "cross_necklace", "panic_necklace", "shock_pendant", "flame_pendant", "thorn_pendant", "charm_of_sinking",
        "cloud_in_a_bottle", "obsidian_skull", "antidote_vessel", "universal_attractor", "crystal_heart",
        "helium_flamingo", "digging_claws", "feral_claws", "power_glove", "fire_gauntlet", "pocket_piston",
        "vampiric_glove", "golden_hook", "aqua_dashers", "bunny_hoppers", "kitty_slippers", "running_shoes",
        "steadfast_spikes", "flippers", "whoopee_cushion", "umbrella", "everlasting_beef", "eternal_steak" };

    /** Twilight Forest boss artifacts; only registered when Twilight Forest is installed. */
    public static final String[] TWILIGHT_ITEMS = { "naga_scale_girdle", "lich_phylactery", "minoshroom_horn",
        "hydra_heart", "phantom_gauntlet", "ur_ghast_tear", "yeti_fur_boots", "aurora_diadem" };

    /** Thaumcraft and Witchery boss artifacts; each set only registered when its mod is installed. */
    public static final String[] THAUMCRAFT_ITEMS = { "warden_eye", "eldritch_core", "praetor_crest", "taint_tendril" };
    public static final String[] WITCHERY_ITEMS = { "lilith_pact", "reaper_cowl", "huntsman_horn", "yaga_knot" };

    public static boolean thaumcraftAspects = true;
    public static boolean thaumcraftBossEnabled = true, witcheryBossEnabled = true, bossFakePlayerDrops = false;
    public static double bossDropChance = 1.0, eldritchCoreReduction = 0.15, reaperUndeadBonus = 0.3,
        huntsmanProjectileBonus = 0.4;
    public static int praetorSeconds = 5, lilithCooldownSeconds = 600, lilithHealth = 8, yagaCooldownSeconds = 60,
        yagaRange = 16;

    public static boolean twilightEnabled = true, twilightFakePlayerDrops = false;
    public static double twilightDropChance = 1.0;
    public static int lichShieldHearts = 4, lichShieldSeconds = 30, lichCombatSeconds = 5, auroraShellSeconds = 20,
        phantomMaxBonus = 4;
    public static double nagaRamDamage = 3, minoshroomChargeMultiplier = 1.5, hydraHealthFraction = 0.3,
        yetiIceSpeed = 0.3;

    /** Default per-container loot injections, converted from Artifacts 1.16's inject loot tables. */
    public static final String[] DEFAULT_INJECTIONS = {
        // abandoned_mineshaft (0.30)
        "mineshaftCorridor;0.30;night_vision_goggles:2,panic_necklace:2,obsidian_skull:2,superstitious_hat:2,digging_claws:2,cloud_in_a_bottle:2,vampiric_glove:2,aqua_dashers:2,@drinking_hat:2",
        // desert_pyramid (0.2)
        "pyramidDesertyChest;0.20;flame_pendant:2,thorn_pendant:2,whoopee_cushion:2,charm_of_sinking:2,shock_pendant:1,umbrella:1,scarf_of_invisibility:1,universal_attractor:1,vampiric_glove:1",
        // jungle_temple (0.3)
        "pyramidJungleChest;0.30;kitty_slippers:2,bunny_hoppers:1",
        // stronghold_corridor (0.3)
        "strongholdCorridor;0.30;@artifact:3,power_glove:1,antidote_vessel:1,superstitious_hat:1,lucky_scarf:1,aqua_dashers:1,helium_flamingo:1",
        // village armorer + toolsmith + weaponsmith all live in the 1.7.10 blacksmith chest
        "villageBlacksmith;0.12;steadfast_spikes:1,superstitious_hat:1,running_shoes:1,vampiric_glove:1,digging_claws:1,pocket_piston:1,feral_claws:1",
        // spawn_bonus_chest (always)
        "bonusChest;1.0;whoopee_cushion:1",
        // nether_bridge (0.15) - vanilla 1.7.10 fortresses and YUNG's Better Nether Fortresses backport
        "netherFortress;0.15;cross_necklace:3,night_vision_goggles:3,pocket_piston:3,running_shoes:3,@drinking_hat:3",
        "betterfortresses:*;0.15;cross_necklace:3,night_vision_goggles:3,pocket_piston:3,running_shoes:3,@drinking_hat:3",
        // YUNG's Better Strongholds backport: use the stronghold corridor table for its common chests
        "betterstrongholds:common;0.30;@artifact:3,power_glove:1,antidote_vessel:1,superstitious_hat:1,lucky_scarf:1,aqua_dashers:1,helium_flamingo:1",
        // YUNG's Better Mineshafts backport uses the vanilla mineshaftCorridor category (covered above)
    };

    public static void load(File file) {
        config = new Configuration(file);
        config.load();
        sync();
    }

    public static void sync() {
        Configuration c = config;
        String g = "general";
        artifactRarity = c.getFloat("artifactRarity", g, 1, 0, 10000,
            "Affects how common artifacts are in chests (does not affect mimics or campsites). Higher is rarer, 10000 disables artifacts in injected loot.");
        cosmetics.clear();
        for (String s : c.getStringList("cosmetics", g, new String[0],
            "Artifacts listed here (e.g. \"night_vision_goggles\") keep their looks but lose their effects.")) {
            cosmetics.add(s.replace("artifacts:", "").trim());
        }

        String d = "durability";
        c.addCustomCategoryComment(d, "Durability of each artifact. 0 makes the artifact unbreakable.");
        durability.clear();
        for (String item : ITEMS) {
            if (item.equals("umbrella") || item.equals("everlasting_beef") || item.equals("eternal_steak")) continue;
            durability.put(item, c.getInt(item, d, 0, 0, Short.MAX_VALUE, ""));
        }
        for (String item : TWILIGHT_ITEMS) durability.put(item, c.getInt(item, d, 0, 0, Short.MAX_VALUE, ""));
        for (String item : THAUMCRAFT_ITEMS) durability.put(item, c.getInt(item, d, 0, 0, Short.MAX_VALUE, ""));
        for (String item : WITCHERY_ITEMS) durability.put(item, c.getInt(item, d, 0, 0, Short.MAX_VALUE, ""));

        String bs = "bosses";
        c.addCustomCategoryComment(bs, "Artifacts dropped by Thaumcraft and Witchery bosses. Each set only exists when its mod is installed.");
        thaumcraftAspects = c.getBoolean("aspects", "thaumcraft", true, "Give every artifact Thaumcraft aspects, so they can be scanned and smelted in the Alchemical Furnace");
        thaumcraftBossEnabled = c.getBoolean("thaumcraft", bs, true, "Add the Thaumcraft boss artifacts (needs a restart; removing them from a world deletes them)");
        witcheryBossEnabled = c.getBoolean("witchery", bs, true, "Add the Witchery boss artifacts (needs a restart; removing them from a world deletes them)");
        bossDropChance = c.getFloat("dropChance", bs, 1.0F, 0, 1, "Chance a boss drops its artifact when a player kills it");
        bossFakePlayerDrops = c.getBoolean("fakePlayerDrops", bs, false, "Also drop when a fake player (machine) gets the kill");
        eldritchCoreReduction = c.getFloat("eldritchCoreReduction", bs, 0.15F, 0, 0.9F, "Eldritch Golem Core: fraction of incoming damage removed");
        praetorSeconds = c.getInt("praetorSeconds", bs, 5, 1, 600, "Crimson Praetor's Crest: seconds of Strength I and Regeneration I per kill");
        lilithCooldownSeconds = c.getInt("lilithCooldownSeconds", bs, 600, 10, 86400, "Lilith's Pact: seconds before it can save you again");
        lilithHealth = c.getInt("lilithHealth", bs, 8, 1, 40, "Lilith's Pact: health (half-hearts) you are left with when it saves you");
        reaperUndeadBonus = c.getFloat("reaperUndeadBonus", bs, 0.3F, 0, 10, "Reaper's Cowl: extra damage dealt to undead (0.3 = +30%)");
        huntsmanProjectileBonus = c.getFloat("huntsmanProjectileBonus", bs, 0.4F, 0, 10, "Huntsman's Horn: extra projectile damage (0.4 = +40%)");
        yagaCooldownSeconds = c.getInt("yagaCooldownSeconds", bs, 60, 1, 3600, "Baba Yaga's Knot: seconds between escapes");
        yagaRange = c.getInt("yagaRange", bs, 16, 4, 64, "Baba Yaga's Knot: how far (blocks) the escape can take you");

        String tf = "twilight";
        c.addCustomCategoryComment(tf, "Artifacts dropped by Twilight Forest bosses. Only used when Twilight Forest is installed.");
        twilightEnabled = c.getBoolean("enabled", tf, true, "Add the Twilight Forest boss artifacts (needs a restart; removing them from a world deletes them)");
        twilightDropChance = c.getFloat("dropChance", tf, 1.0F, 0, 1, "Chance a boss drops its artifact when a player kills it");
        twilightFakePlayerDrops = c.getBoolean("fakePlayerDrops", tf, false, "Also drop when a fake player (machine) gets the kill");
        nagaRamDamage = c.getFloat("nagaRamDamage", tf, 3, 0, 100, "Naga Scale Girdle: damage dealt by running into a mob");
        lichShieldHearts = c.getInt("lichShieldHearts", tf, 4, 1, 20, "Lich Phylactery: most shield hearts it builds up");
        lichShieldSeconds = c.getInt("lichShieldSeconds", tf, 30, 1, 3600, "Lich Phylactery: seconds per shield heart");
        lichCombatSeconds = c.getInt("lichCombatSeconds", tf, 5, 0, 600, "Lich Phylactery: seconds without taking damage before shields regrow");
        minoshroomChargeMultiplier = c.getFloat("minoshroomChargeMultiplier", tf, 1.5F, 1, 10, "Minoshroom Horn: damage multiplier for sprinting hits");
        hydraHealthFraction = c.getFloat("hydraHealthFraction", tf, 0.3F, 0, 1, "Hydra Heart: health fraction below which Regeneration II applies");
        phantomMaxBonus = c.getInt("phantomMaxBonus", tf, 4, 0, 100, "Phantom Gauntlet: most bonus damage from nearby hostile mobs (+1 each)");
        yetiIceSpeed = c.getFloat("yetiIceSpeed", tf, 0.3F, 0, 5, "Yeti Fur Boots: extra speed on snow and ice (0.3 = +30%)");
        auroraShellSeconds = c.getInt("auroraShellSeconds", tf, 20, 1, 3600, "Aurora Diadem: seconds for the frost shell to re-form");

        String s = "slots";
        c.addCustomCategoryComment(s,
            "Baubles Expanded integration. Each artifact group uses a slot type; the mod makes sure at least the given number of slots of that type exists.");
        typeHead = c.getString("typeHead", s, "head", "Slot type of hats and goggles");
        typeNecklace = c.getString("typeNecklace", s, "amulet", "Slot type of necklaces, pendants and scarves");
        typeBelt = c.getString("typeBelt", s, "belt", "Slot type of belt artifacts");
        typeHands = c.getString("typeHands", s, "gauntlet", "Slot type of gloves and claws");
        typeFeet = c.getString("typeFeet", s, "feet", "Slot type of shoes. 'feet' is a new type registered by this mod.");
        typeCurio = c.getString("typeCurio", s, "charm", "Slot type of the whoopee cushion");
        slotsHead = c.getInt("slotsHead", s, 1, 0, 20, "Minimum number of head slots");
        slotsNecklace = c.getInt("slotsNecklace", s, 1, 0, 20, "Minimum number of necklace slots");
        slotsBelt = c.getInt("slotsBelt", s, 1, 0, 20, "Minimum number of belt slots");
        slotsHands = c.getInt("slotsHands", s, 2, 0, 20, "Minimum number of hand slots (two lets you wear a glove on each hand)");
        slotsFeet = c.getInt("slotsFeet", s, 1, 0, 20, "Minimum number of feet slots");
        slotsCharm = c.getInt("slotsCharm", s, 1, 0, 20, "Minimum number of whoopee cushion (charm) slots");

        String w = "campsite";
        campsiteEnabled = c.getBoolean("enabled", w, true, "Generate underground campsites");
        campsiteRarity = c.getInt("rarity", w, 12, 1, 10000, "One campsite attempt per this many chunks. 10000 disables campsites.");
        campsiteMinY = c.getInt("minY", w, 1, 1, 255, "Lowest y-level a campsite can generate at");
        campsiteMaxY = c.getInt("maxY", w, 45, 1, 255, "Highest y-level a campsite can generate at");
        campsiteMimicChance = c.getFloat("mimicChance", w, 0.3F, 0, 1, "Chance a campsite container is a mimic");
        campsiteOreChance = c.getFloat("oreChance", w, 0.25F, 0, 1, "Chance of an ore vein under the campsite");
        campsiteUseEtFuturum = c.getBoolean("useEtFuturum", w, true,
            "Use Et Futurum Requiem blocks (lanterns, barrels, smokers...) in campsites when it is installed");
        campsiteLootrChests = c.getBoolean("lootrChests", w, true,
            "With Lootr installed, campsites use only chests (no barrels), so every container becomes a per-player Lootr chest");
        campsiteDimensions.clear();
        for (int i : c.get(w, "dimensions", new int[] { 0 }, "Dimension ids campsites generate in").getIntList()) {
            campsiteDimensions.add(i);
        }
        campsiteBiomeBlacklist.clear();
        for (String b : c.getStringList("biomeBlacklist", w, new String[0],
            "Biome names (as shown in F3) in which campsites don't generate")) {
            campsiteBiomeBlacklist.add(b.trim());
        }

        String l = "loot";
        lootInjections = c.getStringList("injections", l, DEFAULT_INJECTIONS,
            "Artifacts added to generated containers. Format: <ChestGenHooks category>;<chance>;<entry>:<weight>,...\n"
                + "A category ending in * matches every category starting with that text (multi-pool categories like 'x#1' only roll on pool #0).\n"
                + "'netherFortress' is the vanilla 1.7.10 nether fortress chest. Entries are artifact names, '@artifact' (any artifact) or '@drinking_hat'.\n"
                + "The chance is the 1.16 base chance and is adjusted by artifactRarity.");
        everlastingBeefCowChance = c.getFloat("everlastingBeefCowChance", l, 0.002F, 0, 1,
            "Chance a cow killed by a player drops an Everlasting Beef (adjusted by artifactRarity)");

        String cl = "client";
        showTooltips = c.getBoolean("showTooltips", cl, true, "Show artifact effect tooltips");
        modifyHurtSounds = c.getBoolean("modifyHurtSounds", cl, true, "Bunny Hoppers and Kitty Slippers change the wearer's hurt sound");
        showFirstPersonGloves = c.getBoolean("showFirstPersonGloves", cl, true, "Render gloves on the first person arm");
        renderWornArtifacts = c.getBoolean("renderWornArtifacts", cl, true, "Render worn artifacts on players");

        String it = "items";
        drinkingDurationMultiplier = c.getFloat("drinkingDurationMultiplier", it, 0.25F, 0, 100, "Drinking hats: drinking time multiplier");
        enableFastEating = c.getBoolean("enableFastEating", it, false, "Drinking hats also speed up eating");
        superstitiousLootingBonus = c.getInt("superstitiousHatLootingBonus", it, 1, 0, 100, "Looting levels granted by the superstitious hat");
        villagerHatDiscount = c.getFloat("villagerHatDiscount", it, 0.5F, 0, 1,
            "Fraction of the emerald cost villagers drop for a player wearing the villager hat (minimum price is always 1)");
        luckyScarfFortuneBonus = c.getInt("luckyScarfFortuneBonus", it, 1, 0, 100, "Fortune levels granted by the lucky scarf");
        crossNecklaceInvincibilityBonus = c.getInt("crossNecklaceInvincibilityBonus", it, 20, 0, 1000, "Extra invulnerability ticks after being hurt");
        panicSpeedDuration = c.getInt("panicNecklaceSpeedDuration", it, 160, 0, 100000, "Speed duration (ticks) after taking damage");
        panicSpeedLevel = c.getInt("panicNecklaceSpeedLevel", it, 1, 0, 128, "Speed level (0 disables)");
        shockStrikeChance = c.getFloat("shockPendantStrikeChance", it, 0.25F, 0, 1, "Chance to strike an attacker with lightning");
        flameStrikeChance = c.getFloat("flamePendantStrikeChance", it, 0.4F, 0, 1, "Chance to set an attacker on fire");
        thornStrikeChance = c.getFloat("thornPendantStrikeChance", it, 0.5F, 0, 1, "Chance to damage an attacker");
        flameFireDuration = c.getInt("flamePendantFireDuration", it, 10, 0, 10000, "Seconds an attacker burns");
        thornMinDamage = c.getInt("thornPendantMinDamage", it, 2, 0, 10000, "Minimum thorn damage");
        thornMaxDamage = Math.max(thornMinDamage, c.getInt("thornPendantMaxDamage", it, 6, 0, 10000, "Maximum thorn damage"));
        antidoteNegativeEffects = c.getStringList("antidoteVesselNegativeEffects", it,
            new String[] { "potion.moveSlowdown", "potion.digSlowDown", "potion.confusion", "potion.blindness",
                "potion.hunger", "potion.weakness", "potion.poison", "potion.wither" },
            "Potion names (or numeric ids) the antidote vessel shortens");
        antidoteMaxEffectDuration = c.getInt("antidoteVesselMaxEffectDuration", it, 120, 0, 100000, "Maximum duration of negative effects (ticks)");
        cloudSprintJumpHeightMultiplier = c.getFloat("cloudInABottleSprintJumpHeightMultiplier", it, 1.5F, 0, 100, "");
        cloudSprintJumpDistanceMultiplier = c.getFloat("cloudInABottleSprintJumpDistanceMultiplier", it, 0.5F, 0, 100, "");
        crystalHeartHealthBonus = c.getInt("crystalHeartHealthBonus", it, 10, 0, 10000, "Extra max health (half hearts)");
        flamingoMaxFlightTime = c.getInt("heliumFlamingoMaxFlightTime", it, 150, 0, 100000, "Flight time in ticks (0 = unlimited)");
        flamingoRechargeTime = c.getInt("heliumFlamingoRechargeTime", it, 300, 0, 100000, "Recharge time in ticks");
        obsidianSkullCooldown = c.getInt("obsidianSkullCooldown", it, 1200, 0, 1000000, "Cooldown (ticks)");
        obsidianSkullFireResistanceDuration = c.getInt("obsidianSkullFireResistanceDuration", it, 600, 0, 1000000, "Fire resistance duration (ticks)");
        attractorRange = c.getInt("universalAttractorRange", it, 5, 0, 64, "Item pull range");
        attractorCooldown = c.getInt("universalAttractorCooldown", it, 300, 0, 100000, "Pause after tossing an item (ticks)");
        attractorMotionMultiplier = c.getFloat("universalAttractorMotionMultiplier", it, 0.6F, 0, 10, "");
        diggingClawsHarvestLevel = c.getInt("diggingClawsHarvestLevel", it, 2, 0, 100, "Harvest level the claws give + 1 (2 = stone tools)");
        diggingClawsMiningSpeedBonus = c.getFloat("diggingClawsMiningSpeedBonus", it, 3.2F, 0, 1000, "");
        diggingClawsToolTypes = c.getStringList("diggingClawsToolTypes", it, new String[] { "*" }, "Tool types the claws work as ('*' = all)");
        feralClawsInvulnerabilityReduction = c.getInt("feralClawsInvulnerabilityReduction", it, 3, 0, 10,
            "1.7.10 has no attack speed: Feral Claws instead shorten a target's invulnerability after your melee hits by this many ticks");
        fireGauntletFireDuration = c.getInt("fireGauntletFireDuration", it, 8, 0, 10000, "Seconds a target burns");
        goldenHookMinMultiplier = c.getFloat("goldenHookMinExperienceMultiplier", it, 0, 0, 100, "");
        goldenHookMaxMultiplier = c.getFloat("goldenHookMaxExperienceMultiplier", it, 5, 0, 100, "");
        goldenHookMaxKillRatio = c.getFloat("goldenHookMaximumKillRatio", it, 0.5F, 0.0001F, 1, "");
        goldenHookMaxExperience = c.getInt("goldenHookMaxExperience", it, 50, 0, 100000, "");
        goldenHookTrackedEntities = c.getInt("goldenHookTrackedEntities", it, 25, 1, 10000, "");
        pocketPistonKnockbackBonus = c.getFloat("pocketPistonKnockbackBonus", it, 1.5F, 0, 100, "");
        powerGloveAttackDamageBonus = c.getInt("powerGloveAttackDamageBonus", it, 4, 0, 10000, "");
        vampiricMaxHealthAbsorbed = c.getInt("vampiricGloveMaxHealthAbsorbed", it, 6, 0, 10000, "");
        vampiricAbsorptionRatio = c.getFloat("vampiricGloveAbsorptionRatio", it, 0.2F, 0, 100, "");
        bunnyCancelFallDamage = c.getBoolean("bunnyHoppersCancelFallDamage", it, true, "");
        bunnyJumpBoostLevel = c.getInt("bunnyHoppersJumpBoostLevel", it, 2, 0, 128, "");
        flippersSwimSpeedBonus = c.getFloat("flippersSwimSpeedBonus", it, 1, 0, 100, "");
        runningShoesSpeedMultiplier = c.getFloat("runningShoesSpeedMultiplier", it, 0.4F, 0, 100, "");
        whoopeeFlatulence = c.getFloat("whoopeeCushionFlatulence", it, 0.125F, 0, 1, "");
        umbrellaIsShield = c.getBoolean("umbrellaIsShield", it, true, "The umbrella can block like a sword");
        everlastingCooldown = c.getInt("everlastingFoodCooldown", it, 300, 0, 100000, "");
        everlastingUseDuration = c.getInt("everlastingFoodUseDuration", it, 24, 1, 100000, "");

        if (c.hasChanged()) c.save();
    }

    public static boolean isCosmetic(String name) {
        return cosmetics.contains(name);
    }
}
