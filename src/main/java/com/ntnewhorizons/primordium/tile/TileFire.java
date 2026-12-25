package com.ntnewhorizons.primordium.tile;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import api.hbm.tile.IHeatSource;

/** Something that burns fuel from its first slots and gets hot. NTM machines on top can use the heat. */
public abstract class TileFire extends TileInv implements IHeatSource, IStatus {

    private static final int MAX_TU = 100_000;
    /** TU per tick taken from an NTM heater */
    private static final int HEAT_NEEDED = 100;

    protected final int fuelSlots;
    public float temp;
    public int burnLeft;
    public int burnTotal;
    public int fuelTemp;
    private int air;
    private int heat;

    public TileFire(int size, int fuelSlots) {
        super(size);
        this.fuelSlots = fuelSlots;
    }

    /** How hot this fuel gets, 0 if it doesn't burn here */
    public abstract int getFuelTemp(ItemStack stack);

    protected abstract int getBurnTime(ItemStack stack);

    protected abstract int getHeatPerTick();

    protected abstract void work();

    public boolean isLit() {
        return worldObj.getBlockMetadata(xCoord, yCoord, zCoord) == 1;
    }

    protected void setLit(boolean lit) {
        worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, lit ? 1 : 0, 3);
    }

    /** How fast fuel burns away */
    protected int getBurnSpeed() {
        return air > 0 ? 2 : 1;
    }

    protected boolean canBurn() {
        return true;
    }

    public boolean light() {
        if (isLit()) return true;
        if (burnLeft <= 0 && !hasFuel() && !hasHeatBelow() || !canBurn()) return false;
        setLit(true);
        temp = Math.max(temp, 100);
        return true;
    }

    private boolean hasFuel() {
        for (int i = 0; i < fuelSlots; i++) if (slots[i] != null && getFuelTemp(slots[i]) > 0) return true;
        return false;
    }

    public void blow() {
        if (isLit()) air = Math.min(air + 60, 200);
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        boolean lit = isLit();
        if (lit) {
            if (burnLeft <= 0 && !burnNext() && !useHeatBelow() || !canBurn()) {
                setLit(false);
                lit = false;
            } else if (burnLeft > 0) {
                burnLeft -= getBurnSpeed();
            }
        }
        float goal = lit ? fuelTemp + (air > 0 ? 400 : 0) : 0;
        if (air > 0) air--;
        temp = temp < goal ? Math.min(goal, temp + (air > 0 ? 3F : 1F)) : Math.max(goal, temp - 1F);
        if (lit) heat = Math.min(MAX_TU, heat + (int) (getHeatPerTick() * (air > 0 ? 1.5F : 1F)));
        else heat -= Math.min(heat, heat / 1000 + 1);
        if (temp > 0) {
            work();
            markDirty();
        }
    }

    private boolean burnNext() {
        for (int i = 0; i < fuelSlots; i++) {
            if (slots[i] == null || getFuelTemp(slots[i]) <= 0) continue;
            fuelTemp = getFuelTemp(slots[i]);
            burnTotal = burnLeft = getBurnTime(slots[i]);
            if (--slots[i].stackSize <= 0) slots[i] = null;
            onFuelUsed();
            return true;
        }
        return false;
    }

    protected void onFuelUsed() {}

    /** An NTM firebox or heater under it keeps the fire going without fuel */
    protected IHeatSource getSourceBelow() {
        TileEntity below = worldObj.getTileEntity(xCoord, yCoord - 1, zCoord);
        return below instanceof IHeatSource && !(below instanceof TileFire) ? (IHeatSource) below : null;
    }

    private boolean hasHeatBelow() {
        IHeatSource source = getSourceBelow();
        return source != null && source.getHeatStored() >= HEAT_NEEDED;
    }

    private boolean useHeatBelow() {
        if (!hasHeatBelow()) return false;
        getSourceBelow().useUpHeat(HEAT_NEEDED);
        fuelTemp = getHeatedTemp();
        return true;
    }

    /** How hot it gets over an NTM heater */
    protected abstract int getHeatedTemp();

    @Override
    public void addStatus(java.util.List<net.minecraft.util.IChatComponent> lines) {
        if (isLit() && burnLeft > 0)
            lines.add(new net.minecraft.util.ChatComponentTranslation("status.primordium.fuel", burnLeft / 20));
    }

    @Override
    public int getHeatStored() {
        return heat;
    }

    @Override
    public void useUpHeat(int amount) {
        heat = Math.max(0, heat - amount);
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot >= fuelSlots || getFuelTemp(stack) > 0;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        temp = nbt.getFloat("temp");
        burnLeft = nbt.getInteger("burnLeft");
        burnTotal = nbt.getInteger("burnTotal");
        fuelTemp = nbt.getInteger("fuelTemp");
        air = nbt.getInteger("air");
        heat = nbt.getInteger("heat");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setFloat("temp", temp);
        nbt.setInteger("burnLeft", burnLeft);
        nbt.setInteger("burnTotal", burnTotal);
        nbt.setInteger("fuelTemp", fuelTemp);
        nbt.setInteger("air", air);
        nbt.setInteger("heat", heat);
    }
}
