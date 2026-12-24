package com.ntnewhorizons.primordium.world;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.item.PItems;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;

/** Rocks and sticks everywhere, small ores above NTNH's rich veins. No ore generation of our own. */
public class GroundStones implements IWorldGenerator {

    private static final int DEEPEST_LOOK = 64;

    private Map<Block, Block> veins;

    private Map<Block, Block> getVeins() {
        if (veins == null) {
            veins = new HashMap<>();
            for (String ore : PItems.ORES) {
                Block rich = GameRegistry.findBlock("hbm", "tile.ore_rich_" + ore);
                if (rich != null && PBlocks.groundOres.containsKey(ore)) veins.put(rich, PBlocks.groundOres.get(ore));
            }
        }
        return veins;
    }

    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkProvider generator,
        IChunkProvider provider) {
        if (world.provider.dimensionId != 0) return;
        int x = chunkX * 16 + 8;
        int z = chunkZ * 16 + 8;
        for (int i = 0; i < Config.looseRocks; i++) {
            place(
                world,
                x + rand.nextInt(16),
                z + rand.nextInt(16),
                rand.nextInt(3) == 0 ? PBlocks.groundStick : PBlocks.groundRock);
        }
        if (Config.veinStones && !getVeins().isEmpty()) markVeins(world, rand, x, z);
    }

    private void markVeins(World world, Random rand, int x, int z) {
        for (int i = 0; i < 256; i++) {
            int px = x + (i & 15);
            int pz = z + (i >> 4);
            for (int y = 1; y < DEEPEST_LOOK; y++) {
                Block stone = veins.get(world.getBlock(px, y, pz));
                if (stone == null) continue;
                // a vein has around 15 columns, so this leaves 4 or 5 stones over it
                if (rand.nextInt(3) == 0) place(world, px + rand.nextInt(5) - 2, pz + rand.nextInt(5) - 2, stone);
                break;
            }
        }
    }

    /** Air, a thin layer of snow or some grass */
    private static boolean isFree(Block block) {
        return block.getMaterial() == Material.air || block == Blocks.snow_layer || block == Blocks.tallgrass;
    }

    private static void place(World world, int x, int z, Block stone) {
        if (!world.blockExists(x, 64, z)) return;
        int y = world.getTopSolidOrLiquidBlock(x, z);
        if (y < 2 || !isFree(world.getBlock(x, y, z))) return;
        Material ground = world.getBlock(x, y - 1, z)
            .getMaterial();
        if (ground.isLiquid() || !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) return;
        world.setBlock(x, y, z, stone, 0, 2);
    }
}
