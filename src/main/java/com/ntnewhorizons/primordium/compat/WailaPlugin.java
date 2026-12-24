package com.ntnewhorizons.primordium.compat;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.ntnewhorizons.primordium.animal.Animals;
import com.ntnewhorizons.primordium.building.TileCarved;
import com.ntnewhorizons.primordium.farm.BlockCrop;
import com.ntnewhorizons.primordium.farm.BlockFruit;
import com.ntnewhorizons.primordium.heat.ItemHeat;
import com.ntnewhorizons.primordium.tile.IStatus;
import com.ntnewhorizons.primordium.tile.TileFire;
import com.ntnewhorizons.primordium.tile.TileMachine;

import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaEntityAccessor;
import mcp.mobius.waila.api.IWailaEntityProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

/** Only loaded by Waila itself, see the IMC message in CommonProxy */
public class WailaPlugin {

    private static final String LINES = "primLines";
    private static final String FIELDS = "primFields";
    private static final String TEMP = "primTemp";

    public static void register(IWailaRegistrar registrar) {
        Blocks blocks = new Blocks();
        for (Class<?> type : new Class<?>[] { IStatus.class, TileFire.class, TileMachine.class }) {
            registrar.registerNBTProvider(blocks, type);
            registrar.registerBodyProvider(blocks, type);
        }
        registrar.registerBodyProvider(blocks, BlockCrop.class);
        registrar.registerBodyProvider(blocks, BlockFruit.class);
        registrar.registerStackProvider(blocks, TileCarved.class);
        Farm farm = new Farm();
        registrar.registerNBTProvider(farm, EntityAnimal.class);
        registrar.registerBodyProvider(farm, EntityAnimal.class);
    }

    private static void write(NBTTagCompound tag, List<IChatComponent> lines) {
        NBTTagList list = new NBTTagList();
        for (IChatComponent line : lines)
            list.appendTag(new NBTTagString(IChatComponent.Serializer.func_150696_a(line)));
        tag.setTag(LINES, list);
    }

    private static void read(NBTTagCompound tag, List<String> tip) {
        NBTTagList list = tag.getTagList(LINES, 8);
        for (int i = 0; i < list.tagCount(); i++) add(
            tip,
            IChatComponent.Serializer.func_150699_a(list.getStringTagAt(i))
                .getUnformattedText());
    }

    /** A tile can match more than one of the registered types */
    private static void add(List<String> tip, String line) {
        if (!tip.contains(line)) tip.add(line);
    }

    public static class Blocks implements IWailaDataProvider {

        @Override
        public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
            TileEntity tile = accessor.getTileEntity();
            return tile instanceof TileCarved ? new ItemStack(((TileCarved) tile).block, 1, ((TileCarved) tile).meta)
                : null;
        }

        @Override
        public List<String> getWailaHead(ItemStack stack, List<String> tip, IWailaDataAccessor accessor,
            IWailaConfigHandler config) {
            return tip;
        }

        @Override
        public List<String> getWailaBody(ItemStack stack, List<String> tip, IWailaDataAccessor accessor,
            IWailaConfigHandler config) {
            Block block = accessor.getBlock();
            int meta = accessor.getMetadata();
            if (block instanceof BlockCrop) {
                add(tip, StatCollector.translateToLocalFormatted("gui.primordium.growth", meta * 100 / BlockCrop.RIPE));
                return tip;
            }
            if (block instanceof BlockFruit) {
                add(tip, StatCollector.translateToLocal("status.primordium.fruit." + meta % 4));
                return tip;
            }
            NBTTagCompound tag = accessor.getNBTData();
            if (tag == null) return tip;
            if (tag.hasKey(TEMP)) add(tip, ItemHeat.describe(tag.getInteger(TEMP)));
            read(tag, tip);
            if (tag.hasKey(FIELDS) && accessor.getTileEntity() instanceof TileMachine) {
                TileMachine machine = (TileMachine) accessor.getTileEntity();
                int[] fields = tag.getIntArray(FIELDS);
                if (fields.length != machine.fields.length) return tip;
                System.arraycopy(fields, 0, machine.fields, 0, fields.length);
                List<String> lines = new ArrayList<>();
                machine.addLines(lines);
                for (String line : lines) add(tip, line);
            }
            return tip;
        }

        @Override
        public List<String> getWailaTail(ItemStack stack, List<String> tip, IWailaDataAccessor accessor,
            IWailaConfigHandler config) {
            return tip;
        }

        @Override
        public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x,
            int y, int z) {
            if (tile instanceof TileFire && ((TileFire) tile).temp > 0)
                tag.setInteger(TEMP, (int) ((TileFire) tile).temp);
            if (tile instanceof IStatus) {
                List<IChatComponent> lines = new ArrayList<>();
                ((IStatus) tile).addStatus(lines);
                write(tag, lines);
            }
            if (tile instanceof TileMachine && ((TileMachine) tile).fields.length > 0) {
                ((TileMachine) tile).refreshFields();
                tag.setIntArray(FIELDS, ((TileMachine) tile).fields.clone());
            }
            return tag;
        }
    }

    public static class Farm implements IWailaEntityProvider {

        @Override
        public Entity getWailaOverride(IWailaEntityAccessor accessor, IWailaConfigHandler config) {
            return null;
        }

        @Override
        public List<String> getWailaHead(Entity entity, List<String> tip, IWailaEntityAccessor accessor,
            IWailaConfigHandler config) {
            return tip;
        }

        @Override
        public List<String> getWailaBody(Entity entity, List<String> tip, IWailaEntityAccessor accessor,
            IWailaConfigHandler config) {
            if (accessor.getNBTData() != null) read(accessor.getNBTData(), tip);
            return tip;
        }

        @Override
        public List<String> getWailaTail(Entity entity, List<String> tip, IWailaEntityAccessor accessor,
            IWailaConfigHandler config) {
            return tip;
        }

        @Override
        public NBTTagCompound getNBTData(EntityPlayerMP player, Entity entity, NBTTagCompound tag, World world) {
            if (!Animals.isFarm(entity)) return tag;
            List<IChatComponent> lines = new ArrayList<>();
            lines.add(Animals.describe((EntityAnimal) entity));
            write(tag, lines);
            return tag;
        }
    }
}
