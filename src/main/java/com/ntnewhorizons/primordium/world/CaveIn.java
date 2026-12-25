package com.ntnewhorizons.primordium.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.block.PBlocks;

/** Unsupported rock comes down when a player mines under it. Loose ground falls when nothing holds it. */
public class CaveIn {

    private static final int BEAM_RANGE = 4;
    private static final int MAX_BLOCKS = 100;

    private static boolean isStone(Block block) {
        return block == Blocks.stone || block.getUnlocalizedName()
            .startsWith("tile.stone_");
    }

    private static boolean isRock(Block block) {
        return isStone(block) || block.getUnlocalizedName()
            .contains("ore_");
    }

    /** Ore and depth rock stay up */
    private static boolean canCollapse(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return isStone(block) && block.getBlockHardness(world, x, y, z) >= 0 && !isSupported(world, x, y, z);
    }

    private static boolean isLoose(Block block) {
        return block == Blocks.dirt || block == Blocks.cobblestone
            || block == Blocks.mossy_cobblestone
            || block == Blocks.gravel
            || block == Blocks.sand
            || block == Blocks.clay;
    }

    public static boolean isSupported(World world, int x, int y, int z) {
        for (int dx = -BEAM_RANGE; dx <= BEAM_RANGE; dx++)
            for (int dy = -3; dy <= 2; dy++) for (int dz = -BEAM_RANGE; dz <= BEAM_RANGE; dz++) {
                if (world.getBlock(x + dx, y + dy, z + dz) == PBlocks.supportBeam) return true;
            }
        return false;
    }

    /** Steel and better cut clean, so cave-ins stay in the early game */
    private static boolean isStrong(ItemStack tool) {
        if (tool == null) return false;
        for (String kind : tool.getItem()
            .getToolClasses(tool))
            if (tool.getItem()
                .getHarvestLevel(tool, kind) >= 3) return true;
        return false;
    }

    public static void onMined(World world, int x, int y, int z, Block mined, EntityPlayer player) {
        if (world.isRemote || player == null || player instanceof FakePlayer || player.capabilities.isCreativeMode)
            return;
        if (isStrong(player.getHeldItem())) return;
        if (Config.landslides) for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS)
            slide(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, 0);
        if (isRock(mined) && y < 60 && world.rand.nextFloat() < Config.caveInChance)
            collapse(world, x, y, z, world.rand);
    }

    /** A dome of rock above the spot */
    public static int collapse(World world, int x, int y, int z, Random rand) {
        if (isSupported(world, x, y, z)) return 0;
        int radius = 2 + rand.nextInt(3);
        int fallen = 0;
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            if (dx * dx + dz * dz > radius * radius) continue;
            int bx = x + dx;
            int bz = z + dz;
            boolean falling = false;
            for (int up = 1; up <= 4 && fallen < MAX_BLOCKS; up++) {
                int by = y + up;
                if (!falling && !BlockFalling.func_149831_e(world, bx, by - 1, bz)) continue;
                if (!canCollapse(world, bx, by, bz) || rand.nextFloat() > 0.55F + 0.45F / up) {
                    if (falling) break;
                    continue;
                }
                world.setBlock(bx, by, bz, Blocks.cobblestone, 0, 2);
                fall(world, bx, by, bz);
                falling = true;
                fallen++;
            }
        }
        if (fallen > 0) world.playSoundEffect(x + 0.5, y + 1, z + 0.5, "random.explode", 1.5F, 0.6F);
        return fallen;
    }

    private static boolean drop(World world, int x, int y, int z) {
        return BlockFalling.func_149831_e(world, x, y - 1, z) && fall(world, x, y, z);
    }

    private static boolean fall(World world, int x, int y, int z) {
        EntityFallingBlock falling = new EntityFallingBlock(
            world,
            x + 0.5,
            y + 0.5,
            z + 0.5,
            world.getBlock(x, y, z),
            world.getBlockMetadata(x, y, z));
        falling.func_145806_a(true);
        return world.spawnEntityInWorld(falling);
    }

    /** Loose blocks with air under them fall, and pull what lies on them along */
    public static void slide(World world, int x, int y, int z, int depth) {
        if (depth > 12 || !isLoose(world.getBlock(x, y, z))
            || !BlockFalling.func_149831_e(world, x, y - 1, z)
            || isSupported(world, x, y, z)) return;
        if (drop(world, x, y, z)) slideAbove(world, x, y + 1, z, depth + 1);
    }

    private static void slideAbove(World world, int x, int y, int z, int depth) {
        if (depth > 12 || !isLoose(world.getBlock(x, y, z)) || isSupported(world, x, y, z)) return;
        EntityFallingBlock falling = new EntityFallingBlock(
            world,
            x + 0.5,
            y + 0.5,
            z + 0.5,
            world.getBlock(x, y, z),
            world.getBlockMetadata(x, y, z));
        if (world.spawnEntityInWorld(falling)) slideAbove(world, x, y + 1, z, depth + 1);
    }
}
