package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.block.BlockMachine;
import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.recipe.Recipes;

/** Base of a firebrick chimney, stands on a crucible. Slots: ore, charcoal, flux, tuyere. */
public class TileBlastFurnace extends TileMachine implements BlockMachine.ILit {

    private static final int WORK = 400;

    public float temp;
    private int air;
    private int progress;
    private boolean lit;

    public TileBlastFurnace() {
        super(4, 6);
    }

    @Override
    public int[][] getLayout() {
        return new int[][] { { 36, 24 }, { 36, 46 }, { 36, 68 }, { 152, 17 } };
    }

    @Override
    public int getGuiHeight() {
        return 104;
    }

    /** Levels of the chimney above it, up to 5 */
    public int getLevels() {
        int levels = 0;
        while (levels < 5) {
            int y = yCoord + 1 + levels;
            if (!worldObj.isAirBlock(xCoord, y, zCoord)) break;
            boolean closed = true;
            for (int side = 2; side < 6; side++) {
                ForgeDirection dir = ForgeDirection.getOrientation(side);
                closed &= isFireBrick(worldObj.getBlock(xCoord + dir.offsetX, y, zCoord + dir.offsetZ));
            }
            if (!closed) break;
            levels++;
        }
        return levels;
    }

    public static boolean isFireBrick(Block block) {
        return block == PBlocks.fireBricks || block.getUnlocalizedName()
            .equals("tile.brick_fire");
    }

    public void blow() {
        if (slots[3] == null) return;
        air = Math.min(air + 100, 400);
        if (slots[3].attemptDamageItem(1, worldObj.rand)) slots[3] = null;
        markDirty();
    }

    private boolean ready() {
        return slots[0] != null && slots[0].stackSize >= 1
            && slots[1] != null
            && slots[2] != null
            && worldObj.getTileEntity(xCoord, yCoord - 1, zCoord) instanceof TileCrucible;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        int levels = lit ? getLevels() : 0;
        if (lit && (levels == 0 || slots[1] == null && progress == 0)) setLit(false);
        float goal = lit ? 1350 + (air > 0 ? 300 : 0) : 0;
        temp = temp < goal ? Math.min(goal, temp + 2) : Math.max(goal, temp - 1);
        if (air > 0) air--;
        if (lit && temp >= Metal.IRON.melting && ready()) {
            progress += levels;
            if (progress >= WORK) {
                TileCrucible crucible = (TileCrucible) worldObj.getTileEntity(xCoord, yCoord - 1, zCoord);
                int units = TileBloomery.ironUnits(slots[0]);
                if (crucible.total() + units <= TileCrucible.MAX
                    && (crucible.total() == 0 || crucible.getMetal() == Metal.PIG_IRON)) {
                    crucible.parts.merge(Metal.PIG_IRON, units, Integer::sum);
                    use(0, 1);
                    use(1, 1);
                    use(2, 1);
                    progress = 0;
                } else {
                    progress = WORK;
                }
            }
        }
        if (temp > 0) markDirty();
    }

    private void setLit(boolean now) {
        lit = now;
        worldObj.func_147451_t(xCoord, yCoord, zCoord);
        sync();
    }

    @Override
    public boolean isBurning() {
        return lit;
    }

    @Override
    public boolean ignite() {
        if (lit || slots[1] == null || getLevels() == 0) return lit;
        setLit(true);
        return true;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        switch (slot) {
            case 0:
                return TileBloomery.ironUnits(stack) > 0;
            case 1:
                return stack.getItem() == Items.coal && stack.getItemDamage() == 1;
            case 2:
                return Recipes.isFlux(stack);
            default:
                return stack.getItem() == PItems.tuyere;
        }
    }

    @Override
    protected void updateFields() {
        fields[0] = (int) temp;
        fields[1] = getLevels();
        fields[2] = progress * 100 / WORK;
        fields[3] = air;
        TileEntity below = worldObj.getTileEntity(xCoord, yCoord - 1, zCoord);
        fields[4] = below instanceof TileCrucible ? ((TileCrucible) below).total() : -1;
        fields[5] = lit ? 1 : 0;
    }

    @Override
    public void addLines(List<String> lines) {
        lines.add(fields[0] + " C");
        lines.add(StatCollector.translateToLocalFormatted("gui.primordium.chimney", fields[1]));
        lines.add(fields[2] + "%");
        if (fields[4] < 0) lines.add(StatCollector.translateToLocal("gui.primordium.no_crucible"));
        if (fields[3] == 0) lines.add(StatCollector.translateToLocal("gui.primordium.no_air"));
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        temp = nbt.getFloat("temp");
        air = nbt.getInteger("air");
        progress = nbt.getInteger("progress");
        lit = nbt.getBoolean("lit");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setFloat("temp", temp);
        nbt.setInteger("air", air);
        nbt.setInteger("progress", progress);
        nbt.setBoolean("lit", lit);
    }
}
