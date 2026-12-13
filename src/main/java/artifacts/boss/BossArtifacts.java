package artifacts.boss;

import artifacts.ModConfig;
import artifacts.common.ModItems;
import artifacts.common.SlotGroup;
import artifacts.item.ItemBaubleArtifact;
import cpw.mods.fml.common.Loader;

/**
 * Thaumcraft and Witchery boss artifacts. Original designs for this port; each set is registered only when its mod
 * is installed, and the bosses are recognised by class name (neither mod is needed at compile time).
 */
public final class BossArtifacts {

    // Thaumcraft
    public static ItemBaubleArtifact wardenEye, eldritchCore, praetorCrest, taintTendril;
    // Witchery
    public static ItemBaubleArtifact lilithPact, reaperCowl, huntsmanHorn, yagaKnot;

    private static boolean thaumcraft, witchery;

    private BossArtifacts() {}

    public static boolean thaumcraft() {
        return thaumcraft;
    }

    public static boolean witchery() {
        return witchery;
    }

    /** Pre-init, after the Baubles slot types are registered. */
    public static void register() {
        if (ModConfig.thaumcraftBossEnabled && Loader.isModLoaded("Thaumcraft")) {
            thaumcraft = true;
            wardenEye = ModItems.bauble("warden_eye", SlotGroup.NECKLACE, "mob.wither.idle", 1.6F);
            eldritchCore = ModItems.bauble("eldritch_core", SlotGroup.BELT, "mob.irongolem.hit", 0.7F);
            praetorCrest = ModItems.bauble("praetor_crest", SlotGroup.HEAD, "step.stone", 0.8F);
            taintTendril = ModItems.bauble("taint_tendril", SlotGroup.HANDS, "mob.slime.small", 0.6F);
            String tc = "thaumcraft.common.entities.monster.boss.";
            drop(tc + "EntityEldritchWarden", wardenEye);
            drop(tc + "EntityEldritchGolem", eldritchCore);
            drop(tc + "EntityCultistLeader", praetorCrest);
            drop(tc + "EntityTaintacleGiant", taintTendril);
        }
        if (ModConfig.witcheryBossEnabled && Loader.isModLoaded("witchery")) {
            witchery = true;
            lilithPact = ModItems.bauble("lilith_pact", SlotGroup.CURIO, "mob.blaze.breathe", 0.6F);
            reaperCowl = ModItems.bauble("reaper_cowl", SlotGroup.HEAD, "mob.skeleton.say", 0.6F);
            huntsmanHorn = ModItems.bauble("huntsman_horn", SlotGroup.CURIO, "random.bow", 0.6F);
            yagaKnot = ModItems.bauble("yaga_knot", SlotGroup.BELT, "mob.endermen.portal", 1.4F);
            String w = "com.emoniph.witchery.entity.";
            drop(w + "EntityLilith", lilithPact);
            drop(w + "EntityDeath", reaperCowl);
            drop(w + "EntityHornedHuntsman", huntsmanHorn);
            drop(w + "EntityBabaYaga", yagaKnot);
        }
    }

    private static void drop(String boss, ItemBaubleArtifact item) {
        BossDrops.register(boss, item, () -> ModConfig.bossDropChance, () -> ModConfig.bossFakePlayerDrops);
    }

    public static boolean isBossArtifact(ItemBaubleArtifact item) {
        return item != null && (thaumcraft || witchery)
            && (item == wardenEye || item == eldritchCore || item == praetorCrest || item == taintTendril
                || item == lilithPact || item == reaperCowl || item == huntsmanHorn || item == yagaKnot);
    }
}
