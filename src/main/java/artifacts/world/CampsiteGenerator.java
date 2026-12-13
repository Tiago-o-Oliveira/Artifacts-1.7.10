package artifacts.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

import artifacts.ModConfig;
import artifacts.entity.EntityMimic;
import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Underground campsites: a light, one or two containers (or mimics) and crafting stations in a cave, sometimes over
 * an ore vein. Port of the 1.16 CampsiteFeature; newer blocks come from Et Futurum Requiem when it is installed.
 */
public class CampsiteGenerator implements IWorldGenerator {

    /** A block + metadata choice with a weight. */
    private static final class State {

        final Block block;
        final int meta;
        final int weight;

        State(Block block, int meta, int weight) {
            this.block = block;
            this.meta = meta;
            this.weight = weight;
        }
    }

    private List<State> craftingStations, decorations, lanterns, ores;
    private Block barrel;
    private static final boolean LOOTR = cpw.mods.fml.common.Loader.isModLoaded("lootr");
    private boolean initialized;

    private static Block efr(String name) {
        if (!ModConfig.campsiteUseEtFuturum || !Loader.isModLoaded("etfuturum")) return null;
        Block b = GameRegistry.findBlock("etfuturum", name);
        return b == Blocks.air ? null : b;
    }

    private static void add(List<State> list, Block block, int meta, int weight, Block fallback, int fallbackMeta) {
        if (block != null) {
            list.add(new State(block, meta, weight));
        } else if (fallback != null) {
            list.add(new State(fallback, fallbackMeta, weight));
        }
    }

    private void init() {
        if (initialized) return;
        initialized = true;
        craftingStations = new ArrayList<>();
        add(craftingStations, Blocks.crafting_table, 0, 5, null, 0);
        add(craftingStations, Blocks.furnace, -1, 5, null, 0);
        add(craftingStations, efr("blast_furnace"), -1, 5, Blocks.furnace, -1);
        add(craftingStations, efr("smoker"), -1, 5, Blocks.furnace, -1);
        add(craftingStations, efr("smithing_table"), 0, 5, Blocks.crafting_table, 0);
        add(craftingStations, efr("fletching_table"), 0, 5, Blocks.crafting_table, 0);
        add(craftingStations, efr("cartography_table"), 0, 5, Blocks.crafting_table, 0);
        add(craftingStations, Blocks.anvil, -2, 2, null, 0);
        add(craftingStations, Blocks.anvil, -3, 2, null, 0);
        add(craftingStations, Blocks.anvil, -4, 1, null, 0);

        decorations = new ArrayList<>();
        add(decorations, efr("lantern"), 0, 5, Blocks.torch, 5);
        add(decorations, Blocks.torch, 5, 3, null, 0);
        add(decorations, Blocks.redstone_torch, 5, 3, null, 0);
        add(decorations, Blocks.cake, 0, 1, null, 0);
        add(decorations, Blocks.brewing_stand, 0, 4, null, 0);

        lanterns = new ArrayList<>();
        add(lanterns, efr("lantern"), 1, 6, Blocks.glowstone, 0);
        add(lanterns, efr("soul_lantern"), 1, 2, Blocks.glowstone, 0);
        add(lanterns, efr("end_rod"), 0, 1, Blocks.glowstone, 0);
        add(lanterns, efr("shroomlight"), 0, 1, Blocks.glowstone, 0);
        add(lanterns, Blocks.glowstone, 0, 1, null, 0);

        ores = new ArrayList<>();
        add(ores, Blocks.iron_ore, 0, 6, null, 0);
        add(ores, Blocks.redstone_ore, 0, 6, null, 0);
        add(ores, Blocks.lapis_ore, 0, 6, null, 0);
        add(ores, Blocks.gold_ore, 0, 4, null, 0);
        add(ores, Blocks.diamond_ore, 0, 2, null, 0);
        add(ores, Blocks.emerald_ore, 0, 1, null, 0);

        barrel = efr("barrel");
    }

    private static State pick(List<State> list, Random rand) {
        int total = 0;
        for (State s : list) total += s.weight;
        int r = rand.nextInt(total);
        for (State s : list) {
            r -= s.weight;
            if (r < 0) return s;
        }
        return list.get(0);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator,
        IChunkProvider chunkProvider) {
        if (!ModConfig.campsiteEnabled || ModConfig.campsiteRarity >= 10000
            || !ModConfig.campsiteDimensions.contains(world.provider.dimensionId)) {
            return;
        }
        if (random.nextFloat() >= 1F / ModConfig.campsiteRarity) return;
        init();
        // stay inside the 2x2 chunk area that is guaranteed to exist while populating
        int x = chunkX * 16 + 8 + random.nextInt(16);
        int z = chunkZ * 16 + 8 + random.nextInt(16);
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (biome != null && ModConfig.campsiteBiomeBlacklist.contains(biome.biomeName)) return;
        for (int y = ModConfig.campsiteMinY; y <= ModConfig.campsiteMaxY; y++) {
            if (world.isAirBlock(x, y, z) && solid(world, x, y - 1, z)) {
                place(world, random, x, y, z, chunkX * 16, chunkZ * 16);
                return;
            }
        }
    }

    private static boolean solid(World world, int x, int y, int z) {
        return world.getBlock(x, y, z).getMaterial().blocksMovement();
    }

    private boolean place(World world, Random random, int x, int y, int z, int minX, int minZ) {
        List<int[]> positions = new ArrayList<>();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (world.isAirBlock(x + dx, y, z + dz) && solid(world, x + dx, y - 1, z + dz)) {
                    positions.add(new int[] { x + dx, y, z + dz });
                }
            }
        }
        if (positions.size() < 12) return false;
        Collections.shuffle(positions, random);

        if (random.nextFloat() < ModConfig.campsiteOreChance) {
            generateOreVein(world, x, y - 1, z, random, minX, minZ);
        }
        generateLightSource(world, x, y, z, random);
        generateContainer(world, positions.remove(0), random);
        if (random.nextBoolean()) generateContainer(world, positions.remove(0), random);
        generateCraftingStation(world, positions.remove(0), random);
        if (random.nextBoolean()) generateCraftingStation(world, positions.remove(0), random);
        return true;
    }

    private void set(World world, int x, int y, int z, State s, Random random) {
        int meta = s.meta;
        if (meta == -1) meta = 2 + random.nextInt(4); // horizontal facing (furnace-like)
        else if (meta <= -2) meta = random.nextInt(4) | (-meta - 2) << 2; // anvil: facing + damage
        world.setBlock(x, y, z, s.block, meta, 2);
    }

    private void generateLightSource(World world, int x, int y, int z, Random random) {
        if (random.nextInt(4) != 0) {
            int cy = y;
            while (cy - y < 8 && world.isAirBlock(x, cy + 1, z)) cy++;
            if (cy - y > 2 && !world.isAirBlock(x, cy + 1, z)) {
                set(world, x, cy, z, pick(lanterns, random), random);
                return;
            }
        }
        // 1.7.10 has no campfire: a torch marks the fireplace
        world.setBlock(x, y, z, Blocks.torch, 5, 2);
    }

    private void generateContainer(World world, int[] p, Random random) {
        int x = p[0], y = p[1], z = p[2];
        if (random.nextFloat() < ModConfig.campsiteMimicChance) {
            EntityMimic mimic = new EntityMimic(world);
            mimic.setDormant(true);
            mimic.setLocationAndAngles(x + 0.5, y, z + 0.5, 0, 0);
            mimic.setFacing(random.nextInt(4));
            world.spawnEntityInWorld(mimic);
            return;
        }
        // Lootr only converts chests, so with Lootr installed every campsite container is a chest
        boolean useBarrel = barrel != null && !(ModConfig.campsiteLootrChests && LOOTR) && !random.nextBoolean();
        if (!useBarrel) {
            Block chest = Blocks.chest;
            boolean trapped = random.nextInt(5) == 0;
            if (trapped) chest = Blocks.trapped_chest;
            // avoid merging into a double chest with a neighbour of the same kind
            if (hasNeighbour(world, x, y, z, chest)) {
                Block other = chest == Blocks.chest ? Blocks.trapped_chest : Blocks.chest;
                if (hasNeighbour(world, x, y, z, other)) {
                    if (barrel == null) return;
                    placeBarrel(world, x, y, z, random);
                    return;
                }
                chest = other;
                trapped = chest == Blocks.trapped_chest;
            }
            world.setBlock(x, y, z, chest, 2 + random.nextInt(4), 2);
            if (trapped) world.setBlock(x, y - 1, z, Blocks.tnt, 0, 2);
            fill(world, x, y, z, random);
        } else {
            placeBarrel(world, x, y, z, random);
        }
    }

    private void placeBarrel(World world, int x, int y, int z, Random random) {
        world.setBlock(x, y, z, barrel, random.nextInt(6), 2);
        fill(world, x, y, z, random);
    }

    private static boolean hasNeighbour(World world, int x, int y, int z, Block block) {
        return world.getBlock(x + 1, y, z) == block || world.getBlock(x - 1, y, z) == block
            || world.getBlock(x, y, z + 1) == block || world.getBlock(x, y, z - 1) == block;
    }

    private static void fill(World world, int x, int y, int z, Random random) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof IInventory) CampsiteLoot.fillTagged((IInventory) te, random);
    }

    private void generateCraftingStation(World world, int[] p, Random random) {
        set(world, p[0], p[1], p[2], pick(craftingStations, random), random);
        if (random.nextBoolean() && world.isAirBlock(p[0], p[1] + 1, p[2])) {
            generateDecoration(world, p[0], p[1] + 1, p[2], random);
        }
    }

    private void generateDecoration(World world, int x, int y, int z, Random random) {
        if (random.nextInt(3) == 0) {
            set(world, x, y, z, pick(decorations, random), random);
        } else {
            world.setBlock(x, y, z, Blocks.flower_pot, 0, 2);
            TileEntity te = world.getTileEntity(x, y, z);
            if (te instanceof TileEntityFlowerPot) {
                Object[] plant = randomPlant(random);
                ((TileEntityFlowerPot) te).func_145964_a((Item) plant[0], (Integer) plant[1]);
                te.markDirty();
                world.markBlockForUpdate(x, y, z);
            }
        }
    }

    private static Object[] randomPlant(Random random) {
        List<Object[]> plants = new ArrayList<>();
        for (int i = 0; i < 6; i++) plants.add(new Object[] { Item.getItemFromBlock(Blocks.sapling), i });
        plants.add(new Object[] { Item.getItemFromBlock(Blocks.tallgrass), 2 });
        plants.add(new Object[] { Item.getItemFromBlock(Blocks.yellow_flower), 0 });
        for (int i = 0; i < 9; i++) plants.add(new Object[] { Item.getItemFromBlock(Blocks.red_flower), i });
        Block cornflower = efr("cornflower");
        if (cornflower != null) plants.add(new Object[] { Item.getItemFromBlock(cornflower), 0 });
        Block lily = efr("lily_of_the_valley");
        if (lily != null) plants.add(new Object[] { Item.getItemFromBlock(lily), 0 });
        plants.add(new Object[] { Item.getItemFromBlock(Blocks.red_mushroom), 0 });
        plants.add(new Object[] { Item.getItemFromBlock(Blocks.brown_mushroom), 0 });
        plants.add(new Object[] { Item.getItemFromBlock(Blocks.deadbush), 0 });
        plants.add(new Object[] { Item.getItemFromBlock(Blocks.cactus), 0 });
        plants.removeIf(o -> o[0] == null);
        return plants.get(random.nextInt(plants.size()));
    }

    private void generateOreVein(World world, int x, int y, int z, Random random, int minX, int minZ) {
        State ore = pick(ores, random);
        List<int[]> positions = new ArrayList<>();
        positions.add(new int[] { x, y, z });
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
        for (int i = 4 + random.nextInt(12); i > 0; i--) {
            int[] p = positions.remove(0);
            world.setBlock(p[0], p[1], p[2], ore.block, ore.meta, 2);
            for (int[] d : dirs) {
                int nx = p[0] + d[0], nz = p[2] + d[1];
                if (nx < minX || nx >= minX + 32 || nz < minZ || nz >= minZ + 32) continue;
                if (solid(world, nx, p[1], nz) && !solid(world, nx, p[1] + 1, nz)) {
                    positions.add(new int[] { nx, p[1], nz });
                }
            }
            if (positions.isEmpty()) return;
        }
    }

    static Item efrItem(String name) {
        if (!Loader.isModLoaded("etfuturum")) return null;
        Item item = GameRegistry.findItem("etfuturum", name);
        return item;
    }
}
