package artifacts.compat;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import artifacts.Artifacts;
import artifacts.common.ModItems;
import artifacts.item.ItemBaubleArtifact;

/**
 * Thaumcraft aspects for every artifact, so they can be scanned and smelted in the Alchemical Furnace. Thaumcraft is
 * reached through reflection, so it stays an optional dependency.
 */
public final class ThaumcraftAspects {

    /** Item name → aspects as "tag amount, tag amount". Baubles also get praecantatio 2. */
    private static final Map<String, String> ASPECTS = new LinkedHashMap<>();

    static {
        // misc
        a("mimic_spawn_egg", "bestia 4, vinculum 4, lucrum 2");
        a("umbrella", "tempestas 4, pannus 4, tutamen 2");
        a("everlasting_beef", "fames 8, bestia 2, ordo 4");
        a("eternal_steak", "fames 12, ignis 2, ordo 4");
        // head
        a("plastic_drinking_hat", "fames 4, aqua 4, instrumentum 2");
        a("novelty_drinking_hat", "fames 4, aqua 4, instrumentum 2");
        a("snorkel", "aer 6, aqua 4");
        a("night_vision_goggles", "sensus 6, lux 4, vitreus 2");
        a("villager_hat", "humanus 6, permutatio 4, pannus 2");
        a("superstitious_hat", "lucrum 6, praecantatio 2, pannus 2");
        // necklace
        a("lucky_scarf", "lucrum 6, pannus 4");
        a("scarf_of_invisibility", "tenebrae 6, sensus 4, pannus 2");
        a("cross_necklace", "tutamen 6, spiritus 4, metallum 2");
        a("panic_necklace", "motus 6, iter 4, metallum 2");
        a("shock_pendant", "potentia 6, tempestas 4, metallum 2");
        a("flame_pendant", "ignis 6, telum 4, metallum 2");
        a("thorn_pendant", "telum 6, herba 4, metallum 2");
        a("charm_of_sinking", "aqua 6, terra 4");
        // belt
        a("cloud_in_a_bottle", "aer 8, volatus 4, vitreus 2");
        a("obsidian_skull", "ignis 6, tutamen 4, terra 2, mortuus 2");
        a("antidote_vessel", "sano 6, venenum 4, vitreus 2");
        a("universal_attractor", "permutatio 6, metallum 4, potentia 2");
        a("crystal_heart", "vitreus 4, victus 8, sano 4");
        a("helium_flamingo", "aer 6, volatus 6, bestia 2");
        // hands
        a("digging_claws", "perfodio 8, instrumentum 4, bestia 2");
        a("feral_claws", "telum 6, bestia 4, motus 2");
        a("power_glove", "telum 8, potentia 4");
        a("fire_gauntlet", "ignis 8, telum 4, metallum 2");
        a("pocket_piston", "machina 6, motus 4, telum 2");
        a("vampiric_glove", "victus 6, fames 4, mortuus 2");
        a("golden_hook", "lucrum 8, metallum 4, mortuus 2");
        // feet
        a("aqua_dashers", "aqua 6, motus 6, iter 2");
        a("bunny_hoppers", "motus 6, bestia 4, volatus 2");
        a("kitty_slippers", "bestia 6, tutamen 4, pannus 2");
        a("running_shoes", "motus 8, pannus 4");
        a("steadfast_spikes", "terra 6, ordo 4, metallum 2");
        a("flippers", "aqua 8, motus 4");
        // curio
        a("whoopee_cushion", "aer 6, sensus 4, perditio 2");
        // Twilight Forest bosses
        a("naga_scale_girdle", "bestia 8, tutamen 6, motus 4");
        a("lich_phylactery", "exanimis 8, spiritus 6, tutamen 4");
        a("minoshroom_horn", "bestia 8, telum 6, herba 2");
        a("hydra_heart", "victus 12, ignis 6, bestia 4");
        a("phantom_gauntlet", "spiritus 8, telum 6, metallum 4");
        a("ur_ghast_tear", "spiritus 6, ignis 8, tutamen 4");
        a("yeti_fur_boots", "gelum 8, bestia 6, pannus 4");
        a("aurora_diadem", "gelum 8, lux 6, tutamen 4");
        // Thaumcraft bosses
        a("warden_eye", "alienis 8, sensus 6, tutamen 4");
        a("eldritch_core", "alienis 8, machina 6, tutamen 6");
        a("praetor_crest", "humanus 6, telum 6, alienis 4");
        a("taint_tendril", "vitium 10, venenum 6, limus 4");
        // Witchery bosses
        a("lilith_pact", "mortuus 6, victus 8, ignis 4, spiritus 4");
        a("reaper_cowl", "mortuus 10, exanimis 6, spiritus 4");
        a("huntsman_horn", "bestia 8, telum 6, sensus 4");
        a("yaga_knot", "iter 8, vinculum 4, cognitio 4");
    }

    private static void a(String name, String aspects) {
        ASPECTS.put(name, aspects);
    }

    private ThaumcraftAspects() {}

    public static void register() {
        try {
            Class<?> api = Class.forName("thaumcraft.api.ThaumcraftApi");
            Class<?> aspectCls = Class.forName("thaumcraft.api.aspects.Aspect");
            Class<?> listCls = Class.forName("thaumcraft.api.aspects.AspectList");
            Method getAspect = aspectCls.getMethod("getAspect", String.class);
            Method add = listCls.getMethod("add", aspectCls, int.class);
            Method registerTag = api.getMethod("registerObjectTag", ItemStack.class, listCls);
            int count = 0;
            for (Map.Entry<String, Item> e : ModItems.BY_NAME.entrySet()) {
                String spec = ASPECTS.get(e.getKey());
                if (spec == null) continue;
                Object list = listCls.newInstance();
                for (String part : spec.split(",")) {
                    String[] kv = part.trim().split(" ");
                    Object aspect = getAspect.invoke(null, kv[0]);
                    if (aspect == null) {
                        Artifacts.LOG.warn("Unknown Thaumcraft aspect '{}' for {}", kv[0], e.getKey());
                        continue;
                    }
                    add.invoke(list, aspect, Integer.parseInt(kv[1]));
                }
                if (e.getValue() instanceof ItemBaubleArtifact) {
                    add.invoke(list, getAspect.invoke(null, "praecantatio"), 2);
                }
                registerTag.invoke(null, new ItemStack(e.getValue(), 1, OreDictionary.WILDCARD_VALUE), list);
                count++;
            }
            Artifacts.LOG.info("Registered Thaumcraft aspects for {} artifacts", count);
        } catch (Throwable t) {
            Artifacts.LOG.warn("Could not register Thaumcraft aspects", t);
        }
    }

    /** For a test: names in the table that no longer match an item. */
    static Iterable<String> names() {
        return ASPECTS.keySet();
    }
}
