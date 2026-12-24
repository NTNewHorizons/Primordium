package com.ntnewhorizons.primordium.entity;

import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.item.PItems;

/** A small round boat of hide. It is slow, but it never falls apart. */
public class EntityCoracle extends EntityBoat {

    private static final double MAX_SPEED = 0.22;

    public EntityCoracle(World world) {
        super(world);
        setSize(1.2F, 0.6F);
    }

    public EntityCoracle(World world, double x, double y, double z) {
        super(world, x, y, z);
        setSize(1.2F, 0.6F);
    }

    @Override
    public void onUpdate() {
        double speed = Math.sqrt(motionX * motionX + motionZ * motionZ);
        if (speed > MAX_SPEED) {
            motionX *= MAX_SPEED / speed;
            motionZ *= MAX_SPEED / speed;
        }
        super.onUpdate();
    }

    /** The boat breaks into planks and sticks, this one stays whole */
    @Override
    public EntityItem func_145778_a(Item item, int count, float height) {
        if (item == Items.stick) return null;
        if (item == Item.getItemFromBlock(Blocks.planks)) return null;
        return super.func_145778_a(item == Items.boat ? PItems.coracle : item, count, height);
    }
}
