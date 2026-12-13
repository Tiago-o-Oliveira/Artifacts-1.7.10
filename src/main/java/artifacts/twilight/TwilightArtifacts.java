package artifacts.twilight;

import java.util.HashMap;
import java.util.Map;

import artifacts.ModConfig;
import artifacts.common.ModItems;
import artifacts.common.SlotGroup;
import artifacts.item.ItemBaubleArtifact;
import cpw.mods.fml.common.Loader;

/**
 * Artifacts themed on the Twilight Forest bosses, each dropped by its boss. Original designs for this port; they are
 * registered only when Twilight Forest is installed, and Twilight Forest is never needed at compile time (bosses are
 * recognised by class name).
 */
public final class TwilightArtifacts {

    public static final String TF_MODID = "TwilightForest";

    public static ItemBaubleArtifact nagaScaleGirdle, lichPhylactery, minoshroomHorn, hydraHeart, phantomGauntlet,
        urGhastTear, yetiFurBoots, auroraDiadem;

    /** Boss class name -> the artifact it drops. */
    public static final Map<String, ItemBaubleArtifact> BOSS_DROPS = new HashMap<>();

    private static boolean active;

    private TwilightArtifacts() {}

    public static boolean active() {
        return active;
    }

    /** Pre-init, after the Baubles slot types are registered. */
    public static void register() {
        if (!ModConfig.twilightEnabled || !Loader.isModLoaded(TF_MODID)) return;
        active = true;
        String metal = "step.stone";
        nagaScaleGirdle = ModItems.bauble("naga_scale_girdle", SlotGroup.BELT, "mob.silverfish.step", 0.6F);
        lichPhylactery = ModItems.bauble("lich_phylactery", SlotGroup.NECKLACE, "random.orb", 0.5F);
        minoshroomHorn = ModItems.bauble("minoshroom_horn", SlotGroup.CURIO, "mob.cow.say", 0.6F);
        hydraHeart = ModItems.bauble("hydra_heart", SlotGroup.CURIO, "mob.enderdragon.growl", 1.8F);
        phantomGauntlet = ModItems.bauble("phantom_gauntlet", SlotGroup.HANDS, metal, 0.8F);
        urGhastTear = ModItems.bauble("ur_ghast_tear", SlotGroup.CURIO, "mob.ghast.moan", 1.5F);
        yetiFurBoots = ModItems.bauble("yeti_fur_boots", SlotGroup.FEET, "step.snow", 1);
        auroraDiadem = ModItems.bauble("aurora_diadem", SlotGroup.HEAD, "dig.glass", 1.5F);

        String boss = "twilightforest.entity.boss.";
        // (registered with BossDrops below, from this map)
        BOSS_DROPS.put(boss + "EntityTFNaga", nagaScaleGirdle);
        BOSS_DROPS.put(boss + "EntityTFLich", lichPhylactery);
        BOSS_DROPS.put(boss + "EntityTFMinoshroom", minoshroomHorn);
        BOSS_DROPS.put(boss + "EntityTFHydra", hydraHeart);
        BOSS_DROPS.put(boss + "EntityTFKnightPhantom", phantomGauntlet);
        BOSS_DROPS.put(boss + "EntityTFUrGhast", urGhastTear);
        BOSS_DROPS.put(boss + "EntityTFYetiAlpha", yetiFurBoots);
        BOSS_DROPS.put(boss + "EntityTFSnowQueen", auroraDiadem);
        for (Map.Entry<String, ItemBaubleArtifact> e : BOSS_DROPS.entrySet()) {
            artifacts.boss.BossDrops.register(e.getKey(), e.getValue(), () -> ModConfig.twilightDropChance,
                () -> ModConfig.twilightFakePlayerDrops);
        }
    }

    public static boolean isTwilight(ItemBaubleArtifact item) {
        return active && item != null && BOSS_DROPS.containsValue(item);
    }
}
