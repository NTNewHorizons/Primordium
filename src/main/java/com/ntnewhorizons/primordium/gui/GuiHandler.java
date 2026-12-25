package com.ntnewhorizons.primordium.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.recipe.Knapping;
import com.ntnewhorizons.primordium.tile.TileAnvil;
import com.ntnewhorizons.primordium.tile.TileCampfire;
import com.ntnewhorizons.primordium.tile.TileForge;

import cpw.mods.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {

    public static final int KNAPPING = 0;
    public static final int VESSEL = 1;
    public static final int POUR = 2;
    public static final int CAMPFIRE = 3;
    public static final int FORGE = 4;
    public static final int ANVIL = 5;
    public static final int MACHINE = 6;
    public static final int ANVIL_PLAN = 7;

    @Override
    public Container getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        switch (id) {
            case KNAPPING:
                return new ContainerKnapping(player, Knapping.Material.values()[x]);
            case VESSEL:
                return new ContainerVessel(player);
            case POUR:
                return new ContainerPour(player);
            case CAMPFIRE:
                return tile instanceof TileCampfire ? new ContainerFire(player, (TileCampfire) tile) : null;
            case FORGE:
                return tile instanceof TileForge ? new ContainerFire(player, (TileForge) tile) : null;
            case ANVIL:
                return tile instanceof TileAnvil ? new ContainerAnvil(player, (TileAnvil) tile) : null;
            case MACHINE:
                return tile instanceof com.ntnewhorizons.primordium.tile.TileMachine
                    ? new ContainerMachine(player, (com.ntnewhorizons.primordium.tile.TileMachine) tile)
                    : null;
            case ANVIL_PLAN:
                return tile instanceof TileAnvil ? new ContainerAnvilPlan(player, (TileAnvil) tile) : null;
            default:
                return null;
        }
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        Container container = getServerGuiElement(id, player, world, x, y, z);
        if (container == null) return null;
        switch (id) {
            case KNAPPING:
                return new GuiKnapping((ContainerKnapping) container);
            case POUR:
                return new GuiPour((ContainerPour) container);
            case VESSEL:
                return new GuiVessel((ContainerVessel) container);
            case MACHINE:
                return GuiMachine.of((ContainerMachine) container);
            case ANVIL_PLAN:
                return new GuiAnvilPlan((ContainerAnvilPlan) container);
            case ANVIL:
                return new GuiAnvil((ContainerAnvil) container);
            default:
                return new GuiFire((ContainerFire) container);
        }
    }
}
