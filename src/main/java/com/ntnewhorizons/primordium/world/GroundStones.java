package com.ntnewhorizons.primordium.world;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.event.terraingen.OreGenEvent;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.item.ItemPropick;
import com.ntnewhorizons.primordium.item.PItems;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Rocks and sticks everywhere, small ores above NTNH's rich veins. No ore generation of our own. */
public class GroundStones implements IWorldGenerator {

    private static final int DEEPEST_LOOK = 64;

    private Map<Block, Block> veins;
    /** The scattered ore of the same metal */
    private Map<Block, Block> plainOres;

    private Map<Block, Block> getVeins() {
        if (veins == null) {
            veins = new HashMap<>();
            plainOres = new HashMap<>();
            for (String ore : PItems.ORES) {
                Block stone = PBlocks.groundOres.get(ore);
                if (stone == null) continue;
                Block rich = GameRegistry.findBlock("hbm", "tile.ore_rich_" + ore);
                if (rich != null) veins.put(rich, stone);
                Block plain = GameRegistry.findBlock("hbm", "tile.ore_" + ore);
                if (plain != null) plainOres.put(plain, stone);
                plain = GameRegistry.findBlock("minecraft", ore + "_ore");
                if (plain != null) plainOres.put(plain, stone);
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
        if (!Loader.isModLoaded("CustomOreGen")) markVeins(world, rand, x, z);
    }

    /** CustomOreGen fills a chunk later than every other generator and posts its own event when the chunk is done */
    @SubscribeEvent
    public void onOresPlaced(OreGenEvent event) {
        if (event.world.provider.dimensionId == 0 && event.getClass()
            .getSimpleName()
            .equals("CogOreGenEvent")) markVeins(event.world, event.rand, event.worldX, event.worldZ);
    }

    private void markVeins(World world, Random rand, int x, int z) {
        if (!Config.veinStones || getVeins().isEmpty()) return;
        for (int i = 0; i < 256; i++) {
            int px = x + (i & 15);
            int pz = z + (i >> 4);
            for (int y = 1; y < DEEPEST_LOOK; y++) {
                Block stone = veins.get(world.getBlock(px, y, pz));
                if (stone == null) continue;
                // right over the ore, so digging straight down hits it. A vein has around 18 columns, that is 6 stones
                if (rand.nextInt(3) == 0 && firstOreMatches(world, px, pz, stone)) place(world, px, pz, stone);
                break;
            }
        }
    }

    /** Whoever digs down from the stone must not hit another ore first */
    private boolean firstOreMatches(World world, int x, int z, Block stone) {
        for (int y = world.getTopSolidOrLiquidBlock(x, z) - 1; y > 0; y--) {
            Block block = world.getBlock(x, y, z);
            if (block == Blocks.stone || block == Blocks.air || block == Blocks.dirt) continue;
            Block marks = veins.containsKey(block) ? veins.get(block) : plainOres.get(block);
            if (marks != null) return marks == stone;
            Item item = Item.getItemFromBlock(block);
            if (item != null && ItemPropick.isOre(new ItemStack(item, 1, world.getBlockMetadata(x, y, z))))
                return false;
        }
        return false;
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
