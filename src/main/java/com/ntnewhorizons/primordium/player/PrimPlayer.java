package com.ntnewhorizons.primordium.player;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

import com.ntnewhorizons.primordium.Config;

/** Water in a player */
public class PrimPlayer implements IExtendedEntityProperties {

    public static final String ID = "primordium";
    public static final float MAX = 20;
    public static final DamageSource THIRST = new DamageSource("primordium.thirst").setDamageBypassesArmor();

    public float water = MAX;

    public static PrimPlayer get(EntityPlayer player) {
        return (PrimPlayer) player.getExtendedProperties(ID);
    }

    public void drink(float amount) {
        water = MathHelper.clamp_float(water + amount, 0, MAX);
    }

    /** Runs once a second */
    public void tick(EntityPlayer player) {
        if (Config.thirst && !player.capabilities.isCreativeMode) {
            float use = MAX / (Config.waterMinutes * 60F);
            if (player.isSprinting()) use *= 2.5F;
            if (player.worldObj.provider.isHellWorld) use *= 2;
            water = Math.max(0, water - use);
            if (water <= 0) {
                player.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 0, true));
                if (player.ticksExisted % 80 < 20) player.attackEntityFrom(THIRST, 1);
            }
        }
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setFloat("water", water);
        nbt.setTag(ID, tag);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        if (!nbt.hasKey(ID)) return;
        water = nbt.getCompoundTag(ID)
            .getFloat("water");
    }

    @Override
    public void init(Entity entity, World world) {}
}
