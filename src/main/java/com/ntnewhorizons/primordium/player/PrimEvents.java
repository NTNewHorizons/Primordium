package com.ntnewhorizons.primordium.player;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.BlockEvent;

import com.ntnewhorizons.primordium.entity.EntityThrownItem;
import com.ntnewhorizons.primordium.item.IPrimTool;
import com.ntnewhorizons.primordium.item.ItemShield;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.ToolType;
import com.ntnewhorizons.primordium.world.CaveIn;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Achievements, fighting and digging */
public class PrimEvents {

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || player.worldObj.isRemote) return;
        if (player.ticksExisted % 40 == 0) Progress.check(player);
    }

    /** The block is already gone here, so what was above it can come down */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHarvest(BlockEvent.HarvestDropsEvent event) {
        if (event.world.isRemote || event.harvester == null) return;
        Block block = event.block;
        if (block.isWood(event.world, event.x, event.y, event.z) && event.world.rand.nextInt(8) == 0)
            event.drops.add(new ItemStack(PItems.material.get("resin")));
        CaveIn.onMined(event.world, event.x, event.y, event.z, block, event.harvester);
    }

    /** Crushing breaks bones, points slip between them, blades are for flesh */
    private static float getDamageFactor(EntityLivingBase target, LivingHurtEvent event) {
        ToolType type = null;
        ItemStack held = null;
        if (event.source.getSourceOfDamage() instanceof EntityThrownItem)
            held = ((EntityThrownItem) event.source.getSourceOfDamage()).getStack();
        else if (event.source.getSourceOfDamage() instanceof EntityPlayer)
            held = ((EntityPlayer) event.source.getSourceOfDamage()).getHeldItem();
        if (held == null) return 1;
        if (held.getItem() instanceof IPrimTool) type = ((IPrimTool) held.getItem()).getType();
        if (type == null) return 1;
        boolean crush = type == ToolType.MACE || type == ToolType.HAMMER;
        boolean pierce = type == ToolType.JAVELIN || type == ToolType.KNIFE || type == ToolType.PICKAXE;
        if (target instanceof EntitySkeleton) return crush ? 1.5F : pierce ? 0.5F : 0.85F;
        if (target instanceof EntityZombie) return crush ? 0.9F : pierce ? 0.9F : 1.25F;
        if (target instanceof EntitySpider) return crush ? 1.25F : pierce ? 1.25F : 0.9F;
        return 1;
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        event.ammount *= getDamageFactor(event.entityLiving, event);
        if (!(event.entityLiving instanceof EntityPlayer) || event.source.isUnblockable()) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        ItemStack held = player.getHeldItem();
        if (!player.isBlocking() || held == null || !(held.getItem() instanceof ItemShield)) return;
        held.damageItem((int) Math.ceil(event.ammount / 2), player);
        event.ammount *= 0.3F;
        player.worldObj.playSoundAtEntity(player, "random.anvil_land", 0.4F, 1.6F);
    }
}
