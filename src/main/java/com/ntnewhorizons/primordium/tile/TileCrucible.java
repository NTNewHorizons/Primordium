package com.ntnewhorizons.primordium.tile;

import java.util.ArrayDeque;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.block.PBlocks;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.heat.Meltable;
import com.ntnewhorizons.primordium.heat.Metal;
import com.ntnewhorizons.primordium.item.ItemMold;
import com.ntnewhorizons.primordium.item.ItemVessel;

import api.hbm.tile.IHeatSource;

/** Slots 0-3 melt, 4 is a mold or vessel, 5 comes out filled. Heated from below. */
public class TileCrucible extends TileMachine {

    public static final int MAX = 3000;
    private static final int MOLD = 4;
    private static final int FILLED = 5;
    private static final int TOP_HEAT = 1700;

    public final Map<Metal, Integer> parts = new EnumMap<>(Metal.class);
    public float temp;
    private boolean pouring;

    public TileCrucible() {
        super(6, Metal.values().length + 2);
    }

    @Override
    public int[][] getLayout() {
        return new int[][] { { 12, 18 }, { 30, 18 }, { 12, 36 }, { 30, 36 }, { 12, 62 }, { 48, 62 } };
    }

    @Override
    public int getGuiHeight() {
        return 96;
    }

    @Override
    public String[] getButtons() {
        return new String[] { "channel", "empty" };
    }

    @Override
    public void press(int button, EntityPlayer player) {
        if (button == 0) pouring = !pouring;
        else parts.clear();
        markDirty();
    }

    public int total() {
        int total = 0;
        for (int part : parts.values()) total += part;
        return total;
    }

    public Metal getMetal() {
        return Metal.mix(parts);
    }

    public boolean isLiquid() {
        Metal metal = getMetal();
        return metal != null && temp >= metal.melting;
    }

    private float getHeatBelow() {
        TileEntity below = worldObj.getTileEntity(xCoord, yCoord - 1, zCoord);
        if (below instanceof TileFire) return ((TileFire) below).temp;
        if (below instanceof TileBlastFurnace) return ((TileBlastFurnace) below).temp;
        if (below instanceof IHeatSource && ((IHeatSource) below).getHeatStored() >= 150) {
            ((IHeatSource) below).useUpHeat(150);
            return TOP_HEAT;
        }
        return 0;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        float source = getHeatBelow();
        temp = temp < source ? Math.min(source, temp + 1.5F) : Math.max(source, temp - 1F);
        for (int i = 0; i < 4; i++) {
            if (slots[i] == null) continue;
            Meltable melt = Meltable.of(slots[i]);
            if (melt == null || ItemHeat.heat(slots[i], temp, 4F) < melt.metal.melting) continue;
            while (slots[i] != null && total() + melt.units <= MAX) {
                parts.merge(melt.metal, melt.units, Integer::sum);
                use(i, 1);
            }
            blend();
        }
        if (isLiquid() && !isMelting(source)) {
            fillMold();
            if (pouring && worldObj.getTotalWorldTime() % 10 == 0) pourChannels();
        }
        if (temp > 0) markDirty();
    }

    /** Nothing is poured while a part of the alloy is still solid */
    private boolean isMelting(float source) {
        for (int i = 0; i < 4; i++) {
            Meltable melt = Meltable.of(slots[i]);
            if (melt != null && melt.metal.melting <= source && total() + melt.units <= MAX) return true;
        }
        return false;
    }

    /** A finished alloy stops being its parts, so it can go into the next one */
    private void blend() {
        Metal metal = getMetal();
        if (metal == null || parts.size() == 1) return;
        int total = total();
        parts.clear();
        parts.put(metal, total);
    }

    private int take(int units) {
        Metal metal = getMetal();
        int left = total() - units;
        parts.clear();
        if (left > 0) parts.put(metal, left);
        return units;
    }

    private void fillMold() {
        ItemStack stack = slots[MOLD];
        if (stack == null || slots[FILLED] != null) return;
        Metal metal = getMetal();
        if (stack.getItem() instanceof ItemMold) {
            if (!ItemMold.accepts(stack, metal) || total() < ItemMold.units(stack)) return;
            take(ItemMold.units(stack));
            slots[FILLED] = ItemMold.fill(stack, metal, temp);
            use(MOLD, 1);
        } else if (stack.getItem() instanceof ItemVessel) {
            Metal inside = ItemVessel.getMetal(stack);
            if (inside != null && inside != metal || !ItemVessel.getContents(stack)
                .isEmpty()) return;
            int units = Math.min(total(), ItemVessel.MAX_UNITS - ItemVessel.getUnits(stack));
            if (units <= 0) return;
            take(units);
            ItemVessel.setMetal(stack, metal, ItemVessel.getUnits(stack) + units);
            ItemHeat.set(stack, temp);
            slots[FILLED] = stack;
            slots[MOLD] = null;
        }
    }

    /** Runs through the channels next to it and fills every mold table on the way */
    private void pourChannels() {
        Set<ChunkCoordinates> seen = new HashSet<>();
        ArrayDeque<ChunkCoordinates> queue = new ArrayDeque<>();
        queue.add(new ChunkCoordinates(xCoord, yCoord, zCoord));
        while (!queue.isEmpty() && seen.size() < 64) {
            ChunkCoordinates at = queue.poll();
            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                if (dir == ForgeDirection.UP) continue;
                ChunkCoordinates next = new ChunkCoordinates(
                    at.posX + dir.offsetX,
                    at.posY + dir.offsetY,
                    at.posZ + dir.offsetZ);
                if (!seen.add(next)) continue;
                if (worldObj.getBlock(next.posX, next.posY, next.posZ) == PBlocks.channel) queue.add(next);
                TileEntity tile = worldObj.getTileEntity(next.posX, next.posY, next.posZ);
                Metal metal = getMetal();
                if (metal == null || !(tile instanceof TileMoldTable)) continue;
                TileMoldTable table = (TileMoldTable) tile;
                if (!table.wants(metal) || total() < table.units()) continue;
                table.fill(metal, temp);
                take(table.units());
            }
        }
    }

    @Override
    protected void updateFields() {
        fields[0] = (int) temp;
        fields[1] = pouring ? 1 : 0;
        for (Metal metal : Metal.values()) fields[2 + metal.ordinal()] = parts.getOrDefault(metal, 0);
    }

    @Override
    public void addLines(List<String> lines) {
        lines.add(fields[0] + " C" + (fields[1] == 1 ? " >>" : ""));
        Map<Metal, Integer> now = new EnumMap<>(Metal.class);
        int total = 0;
        for (Metal metal : Metal.values()) if (fields[2 + metal.ordinal()] > 0) {
            now.put(metal, fields[2 + metal.ordinal()]);
            total += fields[2 + metal.ordinal()];
        }
        for (Map.Entry<Metal, Integer> entry : now.entrySet()) lines.add(
            entry.getKey()
                .getName() + " "
                + entry.getValue()
                + (now.size() > 1 ? " (" + entry.getValue() * 100 / total + "%)" : ""));
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (slot == MOLD) return stack.getItem() instanceof ItemVessel
            || stack.getItem() instanceof ItemMold && ItemMold.getMetal(stack) == null;
        return slot < MOLD && Meltable.of(stack) != null;
    }

    @Override
    public boolean isOutput(int slot) {
        return slot == FILLED;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        parts.clear();
        for (Metal metal : Metal.values())
            if (nbt.hasKey("m_" + metal.dict)) parts.put(metal, nbt.getInteger("m_" + metal.dict));
        temp = nbt.getFloat("temp");
        pouring = nbt.getBoolean("pouring");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        for (Map.Entry<Metal, Integer> entry : parts.entrySet())
            nbt.setInteger("m_" + entry.getKey().dict, entry.getValue());
        nbt.setFloat("temp", temp);
        nbt.setBoolean("pouring", pouring);
    }
}
