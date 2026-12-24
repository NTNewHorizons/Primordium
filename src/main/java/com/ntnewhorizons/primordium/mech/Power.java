package com.ntnewhorizons.primordium.mech;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Turning force through axles and gears. Sources next to the same shaft add up and the users share it. */
public class Power {

    private static final int REACH = 128;

    public interface ISource {

        int getPower();
    }

    public interface IUser {
    }

    /** Something that passes the turning on, through these sides only */
    public interface IShaft {

        boolean connects(World world, int x, int y, int z, ForgeDirection side);
    }

    /** Power one machine gets, 0 without a turning wheel */
    public static int get(World world, int x, int y, int z) {
        Set<ChunkCoordinates> seen = new HashSet<>();
        ArrayDeque<ChunkCoordinates> queue = new ArrayDeque<>();
        ChunkCoordinates start = new ChunkCoordinates(x, y, z);
        seen.add(start);
        queue.add(start);
        int power = 0;
        int users = 1;
        while (!queue.isEmpty() && seen.size() < REACH) {
            ChunkCoordinates at = queue.poll();
            Block from = world.getBlock(at.posX, at.posY, at.posZ);
            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                if (from instanceof IShaft && !((IShaft) from).connects(world, at.posX, at.posY, at.posZ, dir))
                    continue;
                ChunkCoordinates next = new ChunkCoordinates(
                    at.posX + dir.offsetX,
                    at.posY + dir.offsetY,
                    at.posZ + dir.offsetZ);
                if (seen.contains(next)) continue;
                Block block = world.getBlock(next.posX, next.posY, next.posZ);
                TileEntity tile = world.getTileEntity(next.posX, next.posY, next.posZ);
                if (block instanceof IShaft) {
                    if (!((IShaft) block).connects(world, next.posX, next.posY, next.posZ, dir.getOpposite())) continue;
                    queue.add(next);
                } else if (tile instanceof ISource) {
                    power += ((ISource) tile).getPower();
                } else if (tile instanceof IUser && from instanceof IShaft) {
                    users++;
                }
                seen.add(next);
            }
        }
        return power / users;
    }
}
