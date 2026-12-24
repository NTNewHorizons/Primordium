package com.ntnewhorizons.primordium.tile;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.block.BlockTint;
import com.ntnewhorizons.primordium.recipe.Firing;

/** A closed room of bricks with a charcoal forge under it fires all pottery that lies in there */
public class BrickKiln {

    private static final int MAX_ROOM = 64;
    private static final int NEEDED_HEAT = 900;
    private static final int TIME = 3000;
    public static final int STEP = 100;

    private static boolean isWall(Block block) {
        return block.isOpaqueCube() && block.getUnlocalizedName()
            .contains("brick");
    }

    /** Metal bars hold the pottery over the fire and let the heat through */
    private static boolean isGrate(Block block) {
        return block instanceof BlockPane || block instanceof BlockTint.Trapdoor;
    }

    /** Everything open above the forge, or null when the room isn't closed */
    private static Set<ChunkCoordinates> findRoom(World world, int x, int y, int z) {
        Set<ChunkCoordinates> room = new HashSet<>();
        ArrayDeque<ChunkCoordinates> queue = new ArrayDeque<>();
        ChunkCoordinates forge = new ChunkCoordinates(x, y - 1, z);
        queue.add(new ChunkCoordinates(x, y, z));
        room.add(queue.peek());
        while (!queue.isEmpty()) {
            ChunkCoordinates at = queue.poll();
            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                ChunkCoordinates next = new ChunkCoordinates(
                    at.posX + dir.offsetX,
                    at.posY + dir.offsetY,
                    at.posZ + dir.offsetZ);
                if (next.equals(forge) || room.contains(next)) continue;
                Block block = world.getBlock(next.posX, next.posY, next.posZ);
                if (isWall(block)) continue;
                boolean open = block.isAir(world, next.posX, next.posY, next.posZ) || isGrate(block)
                    || world.getTileEntity(next.posX, next.posY, next.posZ) instanceof TilePlaced;
                if (!open || room.size() >= MAX_ROOM) return null;
                room.add(next);
                queue.add(next);
            }
        }
        return room;
    }

    static void heat(TileForge forge) {
        World world = forge.getWorldObj();
        if (forge.temp < NEEDED_HEAT || world.getTotalWorldTime() % STEP != 0) return;
        Block above = world.getBlock(forge.xCoord, forge.yCoord + 1, forge.zCoord);
        if (!above.isAir(world, forge.xCoord, forge.yCoord + 1, forge.zCoord) && !isGrate(above)) return;
        Set<ChunkCoordinates> room = findRoom(world, forge.xCoord, forge.yCoord + 1, forge.zCoord);
        if (room == null) return;
        for (ChunkCoordinates at : room) {
            TileEntity tile = world.getTileEntity(at.posX, at.posY, at.posZ);
            if (tile instanceof TilePlaced) bake((TilePlaced) tile);
        }
    }

    private static void bake(TilePlaced tile) {
        boolean raw = false;
        for (ItemStack stack : tile.slots) raw |= Firing.accepts(stack);
        if (!raw) return;
        tile.baked += STEP;
        tile.markDirty();
        if (tile.baked < TIME) return;
        tile.baked = 0;
        for (int i = 0; i < tile.slots.length; i++) {
            ItemStack stack = tile.slots[i];
            if (!Firing.accepts(stack)) continue;
            int count = stack.stackSize;
            tile.slots[i] = Firing.fire(stack);
            tile.slots[i].stackSize = Math.min(count, tile.slots[i].getMaxStackSize());
        }
        tile.sync();
    }
}
