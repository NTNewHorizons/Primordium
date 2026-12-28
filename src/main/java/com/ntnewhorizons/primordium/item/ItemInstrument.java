package com.ntnewhorizons.primordium.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Looking up plays higher notes */
public class ItemInstrument extends ItemPrim {

    private final String sound;
    private final float lowest;
    private final int notes;

    /** The game plays pitches from 0.5 to 2, a semitone is a twelfth of a doubling */
    public ItemInstrument(String name, String sound, float lowest, int notes) {
        super(name);
        this.sound = sound;
        this.lowest = lowest;
        this.notes = notes;
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        int note = MathHelper.clamp_int(Math.round((90 - player.rotationPitch) / 180F * notes), 0, notes);
        if (!world.isRemote) world.playSoundAtEntity(player, sound, 3F, lowest * (float) Math.pow(2, note / 12D));
        world.spawnParticle("note", player.posX, player.posY + 0.7, player.posZ, note / 24D, 0, 0);
        return stack;
    }
}
