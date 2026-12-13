package artifacts.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

import artifacts.loot.ArtifactLoot;

/** The 1.16 campsite chest loot (artifacts:chests/campsite_chest and its sub tables) for 1.7.10 items. */
public final class CampsiteLoot {

    private CampsiteLoot() {}

    private static final class E {

        final Item item;
        final int meta, weight, min, max;
        final boolean enchant;

        E(Item item, int meta, int weight, int min, int max, boolean enchant) {
            this.item = item;
            this.meta = meta;
            this.weight = weight;
            this.min = min;
            this.max = max;
            this.enchant = enchant;
        }
    }

    private static E e(Item item, int weight, int min, int max) {
        return new E(item, 0, weight, min, max, false);
    }

    private static E e(Item item, int meta, int weight, int min, int max) {
        return new E(item, meta, weight, min, max, false);
    }

    private static E ench(Item item) {
        return new E(item, 0, 10, 1, 1, true);
    }

    private static Item b(net.minecraft.block.Block block) {
        return Item.getItemFromBlock(block);
    }

    private static Item or(Item preferred, Item fallback) {
        return preferred != null ? preferred : fallback;
    }

    public static void fill(IInventory inv, Random rand) {
        // which sub table: stronghold_library 15, simple_dungeon 25, tnt 7, fish 7, gold 2, diamonds 1, junk 15
        int r = rand.nextInt(72);
        if ((r -= 15) < 0) {
            vanilla(inv, rand, ChestGenHooks.STRONGHOLD_LIBRARY);
        } else if ((r -= 25) < 0) {
            vanilla(inv, rand, ChestGenHooks.DUNGEON_CHEST);
        } else if ((r -= 7) < 0) {
            roll(inv, rand, 8, e(Items.gunpowder, 12, 2, 8), e(b(Blocks.tnt), 3, 1, 5), e(b(Blocks.sand), 0, 3, 1, 8),
                e(b(Blocks.sand), 1, 3, 1, 8));
        } else if ((r -= 7) < 0) {
            roll(inv, rand, 6, e(Items.fish, 0, 12, 2, 6), e(Items.fish, 1, 12, 2, 6), e(Items.fish, 3, 3, 1, 3),
                e(Items.fish, 2, 3, 1, 3));
        } else if ((r -= 2) < 0) {
            roll(inv, rand, 1 + rand.nextInt(6), ench(Items.golden_pickaxe), ench(Items.golden_axe),
                ench(Items.golden_sword), ench(Items.golden_shovel), ench(Items.golden_hoe), ench(Items.golden_helmet),
                ench(Items.golden_chestplate), ench(Items.golden_leggings), ench(Items.golden_boots),
                e(Items.golden_horse_armor, 10, 1, 1));
            roll(inv, rand, 4, e(Items.golden_apple, 0, 12, 1, 1), e(Items.golden_carrot, 8, 1, 1),
                e(Items.speckled_melon, 8, 1, 1), e(Items.golden_apple, 1, 1, 1, 1));
            net.minecraft.block.Block gildedBlock = efrBlock("gilded_blackstone");
            Item gilded = gildedBlock == null ? null : Item.getItemFromBlock(gildedBlock);
            roll(inv, rand, 4, e(Items.gold_ingot, 12, 1, 5), e(b(Blocks.gold_ore), 12, 1, 5),
                e(Items.gold_nugget, 8, 4, 10), e(b(Blocks.gold_block), 8, 1, 2),
                gilded != null ? e(gilded, 8, 1, 5) : e(Items.gold_nugget, 8, 4, 10),
                e(b(Blocks.light_weighted_pressure_plate), 3, 1, 3));
        } else if ((r -= 1) < 0) {
            roll(inv, rand, 1 + rand.nextInt(6), ench(Items.diamond_pickaxe), ench(Items.diamond_axe),
                ench(Items.diamond_sword), ench(Items.diamond_shovel), ench(Items.diamond_hoe),
                ench(Items.diamond_helmet), ench(Items.diamond_chestplate), ench(Items.diamond_leggings),
                ench(Items.diamond_boots), e(Items.diamond_horse_armor, 10, 1, 1));
            roll(inv, rand, 4, e(or(CampsiteGenerator.efrItem("netherite_ingot"), Items.diamond), 8, 1, 1),
                e(Items.golden_apple, 0, 12, 1, 1), e(Items.golden_carrot, 8, 1, 1), e(Items.speckled_melon, 8, 1, 1),
                e(Items.golden_apple, 1, 1, 1, 1));
            roll(inv, rand, 4, e(Items.diamond, 12, 1, 5), e(b(Blocks.diamond_ore), 12, 1, 5),
                e(b(Blocks.diamond_block), 8, 1, 2), e(Items.emerald, 6, 1, 5), e(b(Blocks.emerald_ore), 6, 1, 5),
                e(b(Blocks.emerald_block), 4, 1, 2));
            put(inv, rand, ArtifactLoot.randomArtifact(rand));
        } else {
            Item nugget = CampsiteGenerator.efrItem("nugget_iron");
            List<E> junk = new ArrayList<>();
            junk.add(e(Items.stick, 12, 1, 5));
            junk.add(e(Items.glass_bottle, 8, 1, 5));
            junk.add(e(Items.rotten_flesh, 12, 1, 5));
            junk.add(e(Items.bone, 12, 1, 5));
            junk.add(e(Items.leather, 8, 1, 3));
            junk.add(e(Items.coal, 12, 1, 5));
            if (nugget != null) junk.add(e(nugget, 12, 1, 5));
            junk.add(e(Items.flint, 20, 1, 5));
            junk.add(e(Items.feather, 8, 1, 5));
            junk.add(e(Items.spider_eye, 12, 1, 5));
            junk.add(e(Items.paper, 8, 1, 5));
            roll(inv, rand, 6, junk.toArray(new E[0]));
        }
    }

    private static net.minecraft.block.Block efrBlock(String name) {
        if (!cpw.mods.fml.common.Loader.isModLoaded("etfuturum")) return null;
        net.minecraft.block.Block b = cpw.mods.fml.common.registry.GameRegistry.findBlock("etfuturum", name);
        return b == Blocks.air ? null : b;
    }

    /**
     * Vanilla tables go through ChestGenHooks so other mods (and the artifact injection) see them. They are rolled
     * into a scratch inventory and copied over, so Lootr does not mistake the campsite chest for a stronghold or
     * dungeon chest (it tags a chest by the last category that filled it).
     */
    private static void vanilla(IInventory inv, Random rand, String category) {
        InventoryBasic scratch = new InventoryBasic("artifacts", false, inv.getSizeInventory());
        WeightedRandomChestContent.generateChestContents(rand, ChestGenHooks.getItems(category, rand), scratch,
            ChestGenHooks.getCount(category, rand));
        for (int i = 0; i < scratch.getSizeInventory(); i++) {
            ItemStack s = scratch.getStackInSlot(i);
            if (s == null) continue;
            if (inv.getStackInSlot(i) == null) inv.setInventorySlotContents(i, s);
            else put(inv, rand, s);
        }
    }

    // ---- the campsite as a ChestGenHooks category, so Lootr can re-roll it for every player

    public static final String CATEGORY = "artifacts:campsite";

    /** Registers the category: one entry that, when rolled, fills the whole chest the campsite way. */
    public static void registerCategory() {
        ChestGenHooks info = ChestGenHooks.getInfo(CATEGORY);
        info.addItem(new WholeCampsite());
        info.setMin(1);
        info.setMax(1);
    }

    /** Fills a world-gen campsite container through ChestGenHooks (so Lootr sees the category). */
    public static void fillTagged(IInventory inv, Random rand) {
        WeightedRandomChestContent.generateChestContents(rand, ChestGenHooks.getItems(CATEGORY, rand), inv,
            ChestGenHooks.getCount(CATEGORY, rand));
    }

    /** A "loot entry" that writes the full campsite roll straight into the inventory being filled. */
    static final class WholeCampsite extends WeightedRandomChestContent {

        WholeCampsite() {
            super(new ItemStack(Blocks.chest), 0, 0, 1);
        }

        @Override
        protected ItemStack[] generateChestContent(Random random, IInventory inventory) {
            fill(inventory, random);
            return new ItemStack[0];
        }
    }

    private static void roll(IInventory inv, Random rand, int rolls, E... entries) {
        int total = 0;
        for (E en : entries) if (en.item != null) total += en.weight;
        if (total <= 0) return;
        for (int i = 0; i < rolls; i++) {
            int r = rand.nextInt(total);
            for (E en : entries) {
                if (en.item == null) continue;
                r -= en.weight;
                if (r < 0) {
                    ItemStack stack = new ItemStack(en.item, en.min + rand.nextInt(en.max - en.min + 1), en.meta);
                    if (en.enchant && rand.nextFloat() < 0.75F) EnchantmentHelper.addRandomEnchantment(rand, stack, 30);
                    put(inv, rand, stack);
                    break;
                }
            }
        }
    }

    private static void put(IInventory inv, Random rand, ItemStack stack) {
        if (stack == null) return;
        List<Integer> empty = new ArrayList<>();
        for (int i = 0; i < inv.getSizeInventory(); i++) if (inv.getStackInSlot(i) == null) empty.add(i);
        if (empty.isEmpty()) return;
        inv.setInventorySlotContents(empty.get(rand.nextInt(empty.size())), stack);
    }
}
