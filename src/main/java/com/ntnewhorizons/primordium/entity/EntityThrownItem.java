package com.ntnewhorizons.primordium.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/** A thrown javelin or a stone from a sling. Javelins can be picked up again. */
public class EntityThrownItem extends EntityThrowable {

    private static final int ITEM = 20;
    private float damage;
    private boolean returns;

    public EntityThrownItem(World world) {
        super(world);
    }

    public EntityThrownItem(World world, EntityLivingBase thrower, ItemStack stack, float damage, float speed,
        boolean returns) {
        super(world, thrower);
        this.damage = damage;
        this.returns = returns;
        getDataWatcher().updateObject(ITEM, stack);
        motionX *= speed;
        motionY *= speed;
        motionZ *= speed;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        getDataWatcher().addObjectByDataType(ITEM, 5);
    }

    public ItemStack getStack() {
        return getDataWatcher().getWatchableObjectItemStack(ITEM);
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        ItemStack stack = getStack();
        if (hit.entityHit != null) {
            hit.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), damage);
            if (returns && stack != null && stack.attemptDamageItem(1, rand)) stack = null;
        }
        if (returns && stack != null) entityDropItem(stack, 0.1F);
        setDead();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        if (getStack() != null) nbt.setTag("item", getStack().writeToNBT(new NBTTagCompound()));
        nbt.setFloat("damage", damage);
        nbt.setBoolean("returns", returns);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        getDataWatcher().updateObject(ITEM, ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("item")));
        damage = nbt.getFloat("damage");
        returns = nbt.getBoolean("returns");
    }
}
