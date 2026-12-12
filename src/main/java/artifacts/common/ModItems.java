package artifacts.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import artifacts.item.ItemBaubleArtifact;
import artifacts.item.ItemEverlastingFood;
import artifacts.item.ItemMimicEgg;
import artifacts.item.ItemUmbrella;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public final class ModItems {

    private ModItems() {}

    public static final CreativeTabs TAB = new CreativeTabs("artifacts") {

        @Override
        @SideOnly(Side.CLIENT)
        public Item getTabIconItem() {
            return bunnyHoppers;
        }
    };

    public static final Map<String, Item> BY_NAME = new LinkedHashMap<>();
    public static final List<ItemBaubleArtifact> BAUBLES = new ArrayList<>();

    public static ItemMimicEgg mimicEgg;
    public static ItemUmbrella umbrella;
    public static ItemEverlastingFood everlastingBeef, eternalSteak;

    // head
    public static ItemBaubleArtifact drinkingHatPlastic, drinkingHatNovelty, snorkel, nightVisionGoggles, villagerHat,
        superstitiousHat;
    // necklace
    public static ItemBaubleArtifact luckyScarf, scarfOfInvisibility, crossNecklace, panicNecklace, shockPendant,
        flamePendant, thornPendant, charmOfSinking;
    // belt
    public static ItemBaubleArtifact cloudInABottle, obsidianSkull, antidoteVessel, universalAttractor, crystalHeart,
        heliumFlamingo;
    // hands
    public static ItemBaubleArtifact diggingClaws, feralClaws, powerGlove, fireGauntlet, pocketPiston, vampiricGlove,
        goldenHook;
    // feet
    public static ItemBaubleArtifact aquaDashers, bunnyHoppers, kittySlippers, runningShoes, steadfastSpikes, flippers;
    // curio
    public static ItemBaubleArtifact whoopeeCushion;

    private static final String METAL = "step.stone";
    private static final String GLASS = "dig.glass";

    public static void register() {
        mimicEgg = reg("mimic_spawn_egg", new ItemMimicEgg());
        umbrella = reg("umbrella", new ItemUmbrella());
        everlastingBeef = reg("everlasting_beef", new ItemEverlastingFood("everlasting_beef", 3, 0.3F));
        eternalSteak = reg("eternal_steak", new ItemEverlastingFood("eternal_steak", 8, 0.8F));

        drinkingHatPlastic = bauble("plastic_drinking_hat", SlotGroup.HEAD, GLASS, 1.5F);
        drinkingHatNovelty = bauble("novelty_drinking_hat", SlotGroup.HEAD, GLASS, 1.5F);
        snorkel = bauble("snorkel", SlotGroup.HEAD, null, 1);
        nightVisionGoggles = bauble("night_vision_goggles", SlotGroup.HEAD, null, 1);
        villagerHat = bauble("villager_hat", SlotGroup.HEAD, null, 1);
        superstitiousHat = bauble("superstitious_hat", SlotGroup.HEAD, null, 1);

        luckyScarf = bauble("lucky_scarf", SlotGroup.NECKLACE, null, 1);
        scarfOfInvisibility = bauble("scarf_of_invisibility", SlotGroup.NECKLACE, null, 1);
        crossNecklace = bauble("cross_necklace", SlotGroup.NECKLACE, METAL, 1.5F);
        panicNecklace = bauble("panic_necklace", SlotGroup.NECKLACE, METAL, 1.5F);
        shockPendant = bauble("shock_pendant", SlotGroup.NECKLACE, METAL, 1.5F);
        flamePendant = bauble("flame_pendant", SlotGroup.NECKLACE, METAL, 1.5F);
        thornPendant = bauble("thorn_pendant", SlotGroup.NECKLACE, METAL, 1.5F);
        charmOfSinking = bauble("charm_of_sinking", SlotGroup.NECKLACE, null, 1);

        cloudInABottle = bauble("cloud_in_a_bottle", SlotGroup.BELT, GLASS, 1.2F);
        obsidianSkull = bauble("obsidian_skull", SlotGroup.BELT, METAL, 1.2F);
        antidoteVessel = bauble("antidote_vessel", SlotGroup.BELT, GLASS, 1.5F);
        universalAttractor = bauble("universal_attractor", SlotGroup.BELT, null, 1);
        crystalHeart = bauble("crystal_heart", SlotGroup.BELT, METAL, 1.5F);
        heliumFlamingo = bauble("helium_flamingo", SlotGroup.BELT, "artifacts:generic.pop", 0.7F);

        diggingClaws = bauble("digging_claws", SlotGroup.HANDS, METAL, 1.2F);
        feralClaws = bauble("feral_claws", SlotGroup.HANDS, METAL, 1.2F);
        powerGlove = bauble("power_glove", SlotGroup.HANDS, null, 1);
        fireGauntlet = bauble("fire_gauntlet", SlotGroup.HANDS, METAL, 1.2F);
        pocketPiston = bauble("pocket_piston", SlotGroup.HANDS, "tile.piston.out", 1);
        vampiricGlove = bauble("vampiric_glove", SlotGroup.HANDS, null, 1);
        goldenHook = bauble("golden_hook", SlotGroup.HANDS, null, 1);

        aquaDashers = bauble("aqua_dashers", SlotGroup.FEET, null, 1);
        bunnyHoppers = bauble("bunny_hoppers", SlotGroup.FEET, null, 1);
        kittySlippers = bauble("kitty_slippers", SlotGroup.FEET, "mob.cat.meow", 1);
        runningShoes = bauble("running_shoes", SlotGroup.FEET, null, 1);
        steadfastSpikes = bauble("steadfast_spikes", SlotGroup.FEET, null, 1);
        flippers = bauble("flippers", SlotGroup.FEET, null, 1);

        whoopeeCushion = bauble("whoopee_cushion", SlotGroup.CURIO, "artifacts:item.whoopee_cushion.fart", 1);
    }

    private static ItemBaubleArtifact bauble(String name, SlotGroup group, String sound, float pitch) {
        ItemBaubleArtifact item = reg(name, new ItemBaubleArtifact(name, group, sound, pitch));
        BAUBLES.add(item);
        return item;
    }

    private static <T extends Item> T reg(String name, T item) {
        GameRegistry.registerItem(item, name);
        BY_NAME.put(name, item);
        return item;
    }
}
