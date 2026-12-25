package com.ntnewhorizons.primordium.player;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;

import com.ntnewhorizons.primordium.Config;
import com.ntnewhorizons.primordium.compat.Harvest;
import com.ntnewhorizons.primordium.entity.EntityThrownItem;
import com.ntnewhorizons.primordium.item.IPrimTool;
import com.ntnewhorizons.primordium.item.ItemDrinkware;
import com.ntnewhorizons.primordium.item.ItemShield;
import com.ntnewhorizons.primordium.item.PItems;
import com.ntnewhorizons.primordium.item.ToolType;
import com.ntnewhorizons.primordium.net.Net;
import com.ntnewhorizons.primordium.net.PacketDrink;
import com.ntnewhorizons.primordium.net.PacketStatus;
import com.ntnewhorizons.primordium.world.CaveIn;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Water, fighting and digging */
public class PrimEvents {

    @SubscribeEvent
    public void onConstruct(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer)
            event.entity.registerExtendedProperties(PrimPlayer.ID, new PrimPlayer());
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        if (event.wasDeath) return;
        PrimPlayer.get(event.entityPlayer).water = PrimPlayer.get(event.original).water;
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || player.worldObj.isRemote) return;
        PrimPlayer data = PrimPlayer.get(player);
        if (data == null) return;
        if (player.ticksExisted % 20 == 0) data.tick(player);
        if (player.ticksExisted % 5 == 0 && player instanceof EntityPlayerMP) {
            PacketStatus packet = new PacketStatus();
            packet.water = data.water;
            Net.WRAPPER.sendTo(packet, (EntityPlayerMP) player);
        }
        if (player.ticksExisted % 40 == 0) Progress.check(player);
    }

    /** Drinks from the water the player looks at */
    public static boolean drinkFromWorld(EntityPlayer player) {
        if (!Config.thirst || player.getHeldItem() != null) return false;
        Vec3 eye = Vec3.createVectorHelper(
            player.posX,
            player.posY + (player.worldObj.isRemote ? 0 : player.getEyeHeight()),
            player.posZ);
        Vec3 look = player.getLookVec();
        MovingObjectPosition hit = player.worldObj
            .rayTraceBlocks(eye, eye.addVector(look.xCoord * 4, look.yCoord * 4, look.zCoord * 4), true);
        if (hit == null || player.worldObj.getBlock(hit.blockX, hit.blockY, hit.blockZ)
            .getMaterial() != Material.water) return false;
        PrimPlayer data = PrimPlayer.get(player);
        if (player.worldObj.isRemote || data.water >= PrimPlayer.MAX - 0.5F) return true;
        boolean sea = ItemDrinkware.isSea(player.worldObj, hit.blockX, hit.blockZ);
        data.drink(sea ? -0.5F : 2);
        player.worldObj.playSoundAtEntity(player, "random.drink", 0.4F, 1F);
        return true;
    }

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        World world = event.world;
        ItemStack held = player.getHeldItem();
        if (event.action == PlayerInteractEvent.Action.LEFT_CLICK_BLOCK) return;
        if (held == null) {
            // the server never hears about a click into the air with an empty hand
            if (world.isRemote && event.action == PlayerInteractEvent.Action.RIGHT_CLICK_AIR) {
                if (drinkFromWorld(player)) Net.WRAPPER.sendToServer(new PacketDrink());
            } else if (!world.isRemote && event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
                drinkFromWorld(player);
            }
        }
    }

    @SubscribeEvent
    public void onFinish(PlayerUseItemEvent.Finish event) {
        if (event.entityPlayer.worldObj.isRemote || event.item == null || event.item.getItem() instanceof ItemDrinkware)
            return;
        PrimPlayer.get(event.entityPlayer)
            .drink(Harvest.waterIn(event.item));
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
