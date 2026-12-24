package com.ntnewhorizons.primordium.mech;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.recipe.AnvilRecipe;
import com.ntnewhorizons.primordium.tile.TileAnvil;
import com.ntnewhorizons.primordium.tile.TileBarrel;
import com.ntnewhorizons.primordium.tile.TileBlastFurnace;
import com.ntnewhorizons.primordium.tile.TileFire;
import com.ntnewhorizons.primordium.tile.TileMachine;

/** Machines worked by hand or by an axle: quern, loom, millstone, power loom, crankshaft, pump, trip hammer */
public class TileWorker extends TileMachine implements Power.IUser {

    public enum Kind {

        QUERN(true),
        LOOM(true),
        MILLSTONE(false),
        POWER_LOOM(false),
        CRANKSHAFT(false),
        PUMP(false),
        TRIP_HAMMER(false);

        final boolean byHand;

        Kind(boolean byHand) {
            this.byHand = byHand;
        }

        boolean grinds() {
            return this == QUERN || this == MILLSTONE;
        }

        boolean weaves() {
            return this == LOOM || this == POWER_LOOM;
        }
    }

    public static class Work {

        public final ItemStack input;
        public final ItemStack output;

        Work(ItemStack input, ItemStack output) {
            this.input = input;
            this.output = output;
        }
    }

    public static final List<Work> GRINDING = new ArrayList<>();
    public static final List<Work> WEAVING = new ArrayList<>();
    private static final int NEEDED = 100;

    private Kind kind = Kind.QUERN;
    private int progress;
    private int power;

    public TileWorker() {
        super(3, 2);
    }

    public static Supplier<TileEntity> of(Kind kind) {
        return () -> {
            TileWorker worker = new TileWorker();
            worker.kind = kind;
            return worker;
        };
    }

    private static ItemStack m(String name, int count) {
        return new ItemStack(PItems.material.get(name), count);
    }

    public static void register() {
        GRINDING.add(new Work(new ItemStack(Items.wheat), PItems.food.stack("wheat_flour", 2)));
        for (String grain : new String[] { "barley", "rye", "oat", "rice", "maize" })
            GRINDING.add(new Work(PItems.food.stack(grain + "_grain", 1), PItems.food.stack(grain + "_flour", 1)));
        GRINDING.add(new Work(new ItemStack(Items.bone), new ItemStack(Items.dye, 5, 15)));
        GRINDING.add(new Work(PItems.food.stack("olive", 1), m("olive_paste", 1)));
        GRINDING.add(new Work(m("canola", 1), m("olive_paste", 1)));
        GRINDING.add(new Work(new ItemStack(Items.reeds), new ItemStack(Items.sugar, 2)));
        GRINDING.add(new Work(PItems.food.stack("beet", 1), new ItemStack(Items.sugar, 2)));
        GRINDING.add(new Work(m("madder", 1), new ItemStack(Items.dye, 2, 1)));
        GRINDING.add(new Work(m("weld", 1), new ItemStack(Items.dye, 2, 11)));
        GRINDING.add(new Work(m("woad", 1), new ItemStack(Items.dye, 2, 4)));
        GRINDING.add(new Work(new ItemStack(PItems.rock), m("lime", 1)));
        GRINDING.add(new Work(new ItemStack(PItems.roughGem, 1, 32767), m("gem_dust", 2)));
        WEAVING.add(new Work(m("wool_yarn", 4), m("wool_cloth", 1)));
        WEAVING.add(new Work(new ItemStack(Items.string, 6), m("silk_cloth", 1)));
        WEAVING.add(new Work(m("flax_fiber", 4), m("linen_cloth", 1)));
        WEAVING.add(new Work(m("jute_fiber", 4), m("burlap_cloth", 1)));
        WEAVING.add(new Work(m("cotton", 4), m("cotton_cloth", 1)));
    }

    private Work getWork() {
        if (slots[0] == null || !kind.grinds() && !kind.weaves()) return null;
        for (Work work : kind.grinds() ? GRINDING : WEAVING) {
            if (work.input.getItem() != slots[0].getItem() || slots[0].stackSize < work.input.stackSize) continue;
            if (work.input.getItemDamage() == 32767 || work.input.getItemDamage() == slots[0].getItemDamage())
                return work;
        }
        return null;
    }

    /** One push by a player or the shaft */
    public boolean push(int force) {
        Work work = getWork();
        if (work == null || !fits(1, work.output) || kind == Kind.QUERN && slots[2] == null) return false;
        progress += force;
        if (progress >= NEEDED) {
            progress = 0;
            use(0, work.input.stackSize);
            addTo(1, work.output);
            if (kind == Kind.QUERN && slots[2].attemptDamageItem(1, worldObj.rand)) slots[2] = null;
        }
        markDirty();
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || worldObj.getTotalWorldTime() % 20 != 0) return;
        power = Power.get(worldObj, xCoord, yCoord, zCoord);
        if (power <= 0) return;
        switch (kind) {
            case CRANKSHAFT:
                for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS)
                    blow(worldObj.getTileEntity(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ));
                break;
            case PUMP:
                pump();
                break;
            case TRIP_HAMMER:
                hammer();
                break;
            default:
                push(power * 5);
        }
    }

    private void blow(TileEntity tile) {
        if (tile instanceof TileFire) ((TileFire) tile).blow();
        if (tile instanceof TileBlastFurnace && worldObj.getTotalWorldTime() % 100 == 0)
            ((TileBlastFurnace) tile).blow();
    }

    /** Lifts water from up to 16 blocks below into a barrel next to it */
    private void pump() {
        for (int down = 1; down <= 16; down++) {
            int y = yCoord - down;
            if (worldObj.getBlock(xCoord, y, zCoord)
                .getMaterial() == Material.water) {
                for (int side = 1; side < 6; side++) {
                    ForgeDirection dir = ForgeDirection.getOrientation(side);
                    TileEntity tile = worldObj
                        .getTileEntity(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ);
                    if (tile instanceof TileBarrel && ((TileBarrel) tile).fill(Liquid.WATER, power * 50) > 0) return;
                }
                return;
            }
            if (!worldObj.isAirBlock(xCoord, y, zCoord) && worldObj.getBlock(xCoord, y, zCoord) != Blocks.iron_bars)
                return;
        }
    }

    /** Hits what lies on the anvil below until it is done. Mechanical work is never better than well forged. */
    private void hammer() {
        for (int down = 1; down <= 2; down++) {
            TileEntity tile = worldObj.getTileEntity(xCoord, yCoord - down, zCoord);
            if (!(tile instanceof TileAnvil)) continue;
            AnvilRecipe recipe = ((TileAnvil) tile).getRecipe();
            if (recipe == null || !((TileAnvil) tile).isHotEnough(recipe)) return;
            worldObj.playSoundEffect(xCoord + 0.5, yCoord, zCoord + 0.5, "random.anvil_land", 0.4F, 0.9F);
            progress += power * 5;
            if (progress < NEEDED) return;
            progress = 0;
            ((TileAnvil) tile).finishByMachine();
            return;
        }
    }

    @Override
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        if (kind == Kind.QUERN && side == 1 && !player.isSneaking() && getWork() != null && slots[2] != null) {
            push(25);
            worldObj.playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "dig.gravel", 0.5F, 0.6F);
            return true;
        }
        return false;
    }

    @Override
    public boolean hasGui() {
        return kind.grinds() || kind.weaves();
    }

    @Override
    public int[][] getLayout() {
        return kind == Kind.QUERN ? new int[][] { { 44, 34 }, { 98, 34 }, { 71, 56 } }
            : new int[][] { { 44, 34 }, { 98, 34 } };
    }

    @Override
    public String[] getButtons() {
        return kind.byHand ? new String[] { "work" } : new String[0];
    }

    @Override
    public void press(int button, EntityPlayer player) {
        if (kind.byHand) push(20);
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (slot == 2) return stack.getItem() == PItems.material.get("handstone");
        if (slot == 1) return false;
        for (Work work : kind.grinds() ? GRINDING : WEAVING) if (work.input.getItem() == stack.getItem()
            && (work.input.getItemDamage() == 32767 || work.input.getItemDamage() == stack.getItemDamage()))
            return true;
        return false;
    }

    @Override
    public boolean isOutput(int slot) {
        return slot == 1;
    }

    @Override
    protected void updateFields() {
        fields[0] = progress;
        fields[1] = power;
    }

    @Override
    public void addLines(List<String> lines) {
        lines.add(fields[0] + "%");
        if (!kind.byHand || fields[1] > 0)
            lines.add(StatCollector.translateToLocalFormatted("gui.primordium.power", fields[1]));
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        kind = Kind.values()[nbt.getInteger("kind") % Kind.values().length];
        progress = nbt.getInteger("progress");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("kind", kind.ordinal());
        nbt.setInteger("progress", progress);
    }
}
