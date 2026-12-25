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
    private static final int MAX_BLOCKS = 60;

    private static boolean isRock(Block block) {
        return block == Blocks.stone || block.getUnlocalizedName()
            .contains("ore_")
            || block.getUnlocalizedName()
                .startsWith("tile.stone_");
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
        for (int up = 1; up <= 4; up++)
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius || fallen >= MAX_BLOCKS
                    || rand.nextFloat() > 0.55F + 0.45F / up) continue;
                int bx = x + dx;
                int by = y + up;
                int bz = z + dz;
                if (!isRock(world.getBlock(bx, by, bz)) || up > 1 && isRock(world.getBlock(bx, by - 1, bz))) continue;
                world.setBlock(bx, by, bz, Blocks.cobblestone, 0, 2);
                if (drop(world, bx, by, bz)) fallen++;
            }
        if (fallen > 0) world.playSoundEffect(x + 0.5, y + 1, z + 0.5, "random.explode", 1.5F, 0.6F);
        return fallen;
    }

    private static boolean drop(World world, int x, int y, int z) {
        if (!BlockFalling.func_149831_e(world, x, y - 1, z)) return false;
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
