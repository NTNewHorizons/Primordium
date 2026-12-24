package com.ntnewhorizons.primordium.tile;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.ntnewhorizons.primordium.food.FoodRot;
import com.ntnewhorizons.primordium.food.Liquid;
import com.ntnewhorizons.primordium.item.ItemDrinkware;
import com.ntnewhorizons.primordium.item.PItems;

/** Slots 0-4 food, 5 bowls or jars, 6 the meal. Hangs over a fire. */
public class TilePot extends TileMachine {

    private static final int TIME = 400;
    private static final int MAX = 4000;
    private Liquid liquid;
    private int amount;
    private int progress;

    public TilePot() {
        super(7, 3);
    }

    @Override
    public int[][] getLayout() {
        return new int[][] { { 12, 22 }, { 30, 22 }, { 48, 22 }, { 12, 40 }, { 30, 40 }, { 48, 40 }, { 30, 62 } };
    }

    @Override
    public boolean click(EntityPlayer player, ItemStack held, int side, float hx, float hy, float hz) {
        if (held == null) return false;
        if (held.getItem() == Items.water_bucket && amount <= MAX - 1000
            && (liquid == null || liquid == Liquid.WATER)) {
            liquid = Liquid.WATER;
            amount += 1000;
            held.stackSize--;
            give(player, new ItemStack(Items.bucket));
            return true;
        }
        Liquid inside = held.getItem() instanceof ItemDrinkware ? ItemDrinkware.getLiquid(held) : null;
        if (inside != Liquid.WATER && inside != Liquid.SALT_WATER || liquid != null && liquid != inside) return false;
        int moved = Math.min(ItemDrinkware.getSips(held), (MAX - amount) / ItemDrinkware.SIP);
        ItemDrinkware.set(held, inside, ItemDrinkware.getSips(held) - moved);
        liquid = moved > 0 ? inside : liquid;
        amount += moved * ItemDrinkware.SIP;
        markDirty();
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        ItemStack meal = getMeal();
        if (meal == null || !fits(6, meal) || !TileStill.isHot(worldObj.getTileEntity(xCoord, yCoord - 1, zCoord))) {
            progress = 0;
            return;
        }
        if (++progress < TIME) return;
        progress = 0;
        boolean salt = meal.getItem() == PItems.material.get("salt");
        boolean single = isSingle();
        for (int i = 0; i < 5; i++) if (slots[i] != null && !salt) {
            use(i, 1);
            if (single) break;
        }
        if (needsDish(meal)) use(5, 1);
        amount -= salt ? 1000 : 250;
        if (amount <= 0) {
            amount = 0;
            liquid = null;
        }
        addTo(6, meal);
        markDirty();
    }

    private boolean isSingle() {
        int filled = 0;
        for (int i = 0; i < 5; i++) if (slots[i] != null) filled++;
        return filled == 1;
    }

    private static boolean needsDish(ItemStack meal) {
        if (meal.getItem() != PItems.food) return false;
        String name = PItems.food.name(meal);
        return name.equals("jam") || name.equals("vegetable_soup") || name.equals("meat_stew");
    }

    /** What the things in it cook into right now */
    public ItemStack getMeal() {
        if (amount < 250) return null;
        int meat = 0;
        int plants = 0;
        int fruit = 0;
        int sugar = 0;
        ItemStack only = null;
        for (int i = 0; i < 5; i++) {
            if (slots[i] == null) continue;
            only = slots[i];
            if (only.getItem() == Items.sugar) sugar++;
            else if (isMeat(only.getItem())) meat++;
            else if (isFruit(only)) fruit++;
            else plants++;
        }
        if (only == null)
            return liquid == Liquid.SALT_WATER && amount >= 1000 ? new ItemStack(PItems.material.get("salt"), 2) : null;
        if (liquid != Liquid.WATER) return null;
        if (sugar == 1 && fruit >= 2 && meat + plants == 0)
            return slots[5] != null && slots[5].getItem() == PItems.jar ? PItems.food.stack("jam", 1) : null;
        if (isSingle()) {
            if (only.getItem() == Items.egg) return PItems.food.stack("boiled_egg", 1);
            if (only.getItem() == Items.potato) return PItems.food.stack("boiled_potato", 1);
            if (only.getItem() == PItems.material.get("blubber")) return new ItemStack(PItems.material.get("tallow"));
            if (only.getItem() == PItems.material.get("honeycomb"))
                return new ItemStack(PItems.material.get("beeswax"));
            if (only.isItemEqual(PItems.food.stack("rice_grain", 1))) return PItems.food.stack("cooked_rice", 1);
            return meat + fruit + sugar == 0 ? PItems.food.stack("boiled_vegetables", 1) : null;
        }
        if (sugar + fruit > 0 || slots[5] == null || slots[5].getItem() != Items.bowl) return null;
        return PItems.food.stack(meat > 0 ? "meat_stew" : "vegetable_soup", 1);
    }

    private static boolean isMeat(Item item) {
        return item instanceof ItemFood && ((ItemFood) item).isWolfsFavoriteMeat() || item == Items.fish;
    }

    private static boolean isFruit(ItemStack stack) {
        if (stack.getItem() == Items.apple || stack.getItem() == Items.melon) return true;
        for (com.ntnewhorizons.primordium.farm.Fruit fruit : com.ntnewhorizons.primordium.farm.Fruit.values())
            if (stack.isItemEqual(fruit.getFruit(1))) return true;
        return false;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (slot == 5) return stack.getItem() == Items.bowl || stack.getItem() == PItems.jar;
        return slot < 5
            && (stack.getItem() instanceof ItemFood && !FoodRot.isRotten(stack) || stack.getItem() == Items.sugar
                || stack.getItem() == Items.egg
                || stack.getItem() == PItems.material.get("blubber")
                || stack.getItem() == PItems.material.get("honeycomb"));
    }

    @Override
    public boolean isOutput(int slot) {
        return slot == 6;
    }

    @Override
    protected void updateFields() {
        fields[0] = liquid == null ? -1 : liquid.ordinal();
        fields[1] = amount;
        fields[2] = progress * 100 / TIME;
    }

    @Override
    public void addLines(List<String> lines) {
        Liquid type = Liquid.of(fields[0]);
        if (type != null) lines.add(type.getName() + " " + fields[1] + " mB");
        lines.add(fields[2] + "%");
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        liquid = Liquid.of(nbt.getInteger("liquid") - 1);
        amount = nbt.getInteger("amount");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("liquid", liquid == null ? 0 : liquid.ordinal() + 1);
        nbt.setInteger("amount", amount);
    }
}
