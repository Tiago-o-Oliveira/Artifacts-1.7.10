package artifacts.loot;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;

import artifacts.Artifacts;
import artifacts.ModConfig;
import artifacts.common.ModItems;

/**
 * Artifact loot: the 1.16 "artifact" and "drinking_hat" tables, the configurable random chance, and injection into
 * containers filled through ChestGenHooks.
 */
public final class ArtifactLoot {

    private ArtifactLoot() {}

    private static final class Entry {

        final String name; // item name or @table
        final int weight;

        Entry(String name, int weight) {
            this.name = name;
            this.weight = weight;
        }
    }

    private static final class Injection {

        final String category;
        final boolean prefix;
        final double chance;
        final List<Entry> entries;
        final int totalWeight;

        Injection(String category, double chance, List<Entry> entries) {
            this.prefix = category.endsWith("*");
            this.category = prefix ? category.substring(0, category.length() - 1) : category;
            this.chance = chance;
            this.entries = entries;
            int t = 0;
            for (Entry e : entries) t += e.weight;
            this.totalWeight = t;
        }

        boolean matches(String cat) {
            return prefix ? cat.startsWith(category) : cat.equals(category);
        }
    }

    /** The 1.16 "artifacts:artifact" loot table. */
    private static final Object[][] ARTIFACT_TABLE = { { "snorkel", 8 }, { "night_vision_goggles", 8 },
        { "panic_necklace", 8 }, { "shock_pendant", 8 }, { "flame_pendant", 8 }, { "thorn_pendant", 8 },
        { "flippers", 8 }, { "obsidian_skull", 8 }, { "fire_gauntlet", 8 }, { "feral_claws", 8 }, { "pocket_piston", 8 },
        { "power_glove", 8 }, { "cross_necklace", 8 }, { "antidote_vessel", 8 }, { "lucky_scarf", 8 },
        { "superstitious_hat", 8 }, { "scarf_of_invisibility", 8 }, { "digging_claws", 8 }, { "steadfast_spikes", 8 },
        { "universal_attractor", 8 }, { "kitty_slippers", 8 }, { "running_shoes", 8 }, { "bunny_hoppers", 8 },
        { "crystal_heart", 8 }, { "villager_hat", 8 }, { "cloud_in_a_bottle", 8 }, { "vampiric_glove", 8 },
        { "golden_hook", 8 }, { "charm_of_sinking", 8 }, { "aqua_dashers", 8 }, { "@drinking_hat", 8 },
        { "umbrella", 5 }, { "whoopee_cushion", 5 }, { "helium_flamingo", 4 }, { "everlasting_beef", 2 } };

    private static final List<Injection> injections = new ArrayList<>();

    public static void loadInjections() {
        injections.clear();
        for (String line : ModConfig.lootInjections) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] parts = line.split(";");
            if (parts.length != 3) {
                Artifacts.LOG.warn("Ignoring loot injection '{}': expected category;chance;entries", line);
                continue;
            }
            try {
                List<Entry> entries = new ArrayList<>();
                for (String e : parts[2].split(",")) {
                    String[] kv = e.trim().split(":");
                    String name = kv[0].trim();
                    int weight = kv.length > 1 ? Integer.parseInt(kv[1].trim()) : 1;
                    if (!name.startsWith("@") && !ModItems.BY_NAME.containsKey(name)) {
                        Artifacts.LOG.warn("Unknown artifact '{}' in loot injection '{}'", name, line);
                        continue;
                    }
                    if (weight > 0) entries.add(new Entry(name, weight));
                }
                if (!entries.isEmpty()) {
                    injections.add(new Injection(parts[0].trim(), Double.parseDouble(parts[1].trim()), entries));
                }
            } catch (NumberFormatException ex) {
                Artifacts.LOG.warn("Ignoring loot injection '{}': {}", line, ex.getMessage());
            }
        }
    }

    /** 1.16's ConfigurableRandomChance: p / (p + c - c*p) with c = artifactRarity. */
    public static boolean roll(Random rand, double p) {
        double c = ModConfig.artifactRarity;
        if (c >= 9999) return false;
        if (p >= 1) return true;
        double denominator = p + c - c * p;
        return denominator <= 0 || rand.nextFloat() < p / denominator;
    }

    public static ItemStack randomArtifact(Random rand) {
        int total = 0;
        for (Object[] e : ARTIFACT_TABLE) total += (Integer) e[1];
        int r = rand.nextInt(total);
        for (Object[] e : ARTIFACT_TABLE) {
            r -= (Integer) e[1];
            if (r < 0) return create((String) e[0], rand);
        }
        return null;
    }

    private static ItemStack create(String name, Random rand) {
        if (name.equals("@artifact")) return randomArtifact(rand);
        if (name.equals("@drinking_hat")) {
            return new ItemStack(rand.nextInt(4) == 0 ? ModItems.drinkingHatNovelty : ModItems.drinkingHatPlastic);
        }
        Item item = ModItems.BY_NAME.get(name);
        return item == null ? null : new ItemStack(item);
    }

    /** Called after a container was filled from a ChestGenHooks category. */
    public static void inject(String category, IInventory inventory, Random rand) {
        if (category == null || inventory == null || injections.isEmpty()) return;
        String cat = category;
        int hash = cat.lastIndexOf('#');
        if (hash >= 0) {
            // multi-pool categories (YUNG backports): only roll once per container, on the first pool
            if (!cat.substring(hash + 1).equals("0")) return;
            cat = cat.substring(0, hash);
        }
        for (Injection inj : injections) {
            if (!inj.matches(cat) && !inj.matches(category)) continue;
            if (!roll(rand, inj.chance)) return;
            int r = rand.nextInt(inj.totalWeight);
            for (Entry e : inj.entries) {
                r -= e.weight;
                if (r < 0) {
                    ItemStack stack = create(e.name, rand);
                    if (stack != null) place(inventory, stack, rand);
                    return;
                }
            }
            return;
        }
    }

    private static void place(IInventory inventory, ItemStack stack, Random rand) {
        List<Integer> empty = new ArrayList<>();
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            if (inventory.getStackInSlot(i) == null) empty.add(i);
        }
        if (empty.isEmpty()) return;
        inventory.setInventorySlotContents(empty.get(rand.nextInt(empty.size())), stack);
    }

    // ------------------------------------------------------------------ hooks used by the mixins

    private static WeightedRandomChestContent[] lastItems;
    private static String lastCategory;
    private static WeightedRandomChestContent[] netherFortressItems;

    public static void recordItems(WeightedRandomChestContent[] items, String category) {
        lastItems = items;
        lastCategory = category;
    }

    public static void setNetherFortressItems(WeightedRandomChestContent[] items) {
        netherFortressItems = items;
    }

    public static void afterGenerate(WeightedRandomChestContent[] items, IInventory inventory, Random rand) {
        String category = null;
        if (items != null && items == lastItems) {
            category = lastCategory;
        } else if (items != null && items == netherFortressItems) {
            category = "netherFortress";
        }
        lastItems = null;
        lastCategory = null;
        if (category != null) {
            try {
                inject(category, inventory, rand);
            } catch (RuntimeException ex) {
                Artifacts.LOG.error("Failed to add artifacts to a '{}' container", category, ex);
            }
        }
    }
}
