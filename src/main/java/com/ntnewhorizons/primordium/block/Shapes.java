package com.ntnewhorizons.primordium.block;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import com.ntnewhorizons.primordium.heat.Metal;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Block models made of boxes, the measures are those of TerraFirmaCraft's own renderers */
public class Shapes {

    public static int renderId;
    public static int flatId;

    public static class Box {

        public final float[] size;
        /** Name of an extra icon, a block to borrow from, or null for the block's own */
        final Object icon;

        Box(Object icon, double... size) {
            this.icon = icon;
            this.size = new float[6];
            for (int i = 0; i < 6; i++) this.size[i] = (float) size[i];
        }

        /** Shapes are drawn facing north, this turns them to another side */
        Box turn(int side) {
            float[] s = size;
            if (side == 3) return new Box(icon, 1 - s[3], s[1], 1 - s[5], 1 - s[0], s[4], 1 - s[2]);
            if (side == 4) return new Box(icon, s[2], s[1], 1 - s[3], s[5], s[4], 1 - s[0]);
            if (side == 5) return new Box(icon, 1 - s[5], s[1], s[0], 1 - s[2], s[4], s[3]);
            return this;
        }
    }

    public interface IShaped {

        /** The world is null for the item in a slot */
        List<Box> getBoxes(IBlockAccess world, int x, int y, int z, int meta);
    }

    private static final Map<String, List<Box>> SHAPES = new HashMap<>();

    private static void add(String name, Box... boxes) {
        SHAPES.put(name, java.util.Arrays.asList(boxes));
    }

    private static Box box(Object icon, double... size) {
        return new Box(icon, size);
    }

    static {
        add(
            "crucible",
            box(null, .0625, 0, .0625, .9375, .0625, .9375),
            box(null, .0625, .0625, .1875, .1875, .9375, .8125),
            box(null, .8125, .0625, .1875, .9375, .9375, .8125),
            box(null, .0625, .0625, .0625, .9375, .9375, .1875),
            box(null, .0625, .0625, .8125, .9375, .9375, .9375));
        Box[] barrel = { box("planks", .15, .1, .15, .85, .95, .85), box("planks", .1, 0, .15, .15, 1, .85),
            box("planks", .85, 0, .15, .9, 1, .85), box("planks", .1, 0, .1, .9, 1, .15),
            box("planks", .1, 0, .85, .9, 1, .9), box(null, .099, 0, .099, .901, 1, .901) };
        add("barrel", barrel);
        add("powder_keg", barrel);
        add(
            "nest_box",
            box("thatch", .15, 0, .15, .85, .1, .85),
            box("planks", .1, 0, .15, .15, .4, .85),
            box("planks", .85, 0, .15, .9, .4, .85),
            box("planks", .1, 0, .1, .9, .4, .15),
            box("planks", .1, 0, .85, .9, .4, .9));
        Box[] vessel = { box(null, .175, .55, .175, .825, .65, .825), box(null, .4375, .65, .4375, .5625, .7, .5625),
            box(null, .25, 0, .25, .75, .05, .75), box(null, .2, 0, .25, .25, .6, .75),
            box(null, .75, 0, .25, .8, .6, .75), box(null, .2, 0, .2, .8, .6, .25), box(null, .2, 0, .75, .8, .6, .8) };
        add("large_vessel", vessel);
        add(
            "pot",
            box(null, .25, 0, .25, .75, .05, .75),
            box(null, .2, 0, .25, .25, .45, .75),
            box(null, .75, 0, .25, .8, .45, .75),
            box(null, .2, 0, .2, .8, .45, .25),
            box(null, .2, 0, .75, .8, .45, .8));
        add(
            "composter",
            box(null, .25, .15, .25, .75, .25, .75),
            box(null, .2, .15, .25, .25, .75, .75),
            box(null, .75, .15, .25, .8, .75, .75),
            box(null, .2, .15, .2, .8, .75, .25),
            box(null, .2, .15, .75, .8, .75, .8),
            box(null, .25, 0, .25, .75, .15, .75));
        add(
            "hive",
            box(null, .05, 0, .05, .95, .7, .95),
            box(null, .1, .7, .1, .9, .9, .9),
            box(null, .2, .9, .2, .8, 1, .8));
        add(
            "lamp",
            box(null, .275, 0, .275, .725, .0625, .725),
            box(null, .25, .0625, .25, .75, .375, .75),
            box(null, .3125, .375, .3125, .6875, .4375, .6875),
            box(null, .375, .4375, .375, .625, .5, .625),
            box(net.minecraft.init.Blocks.snow, .46875, .5, .46875, .53125, .5625, .53125));
        List<Box> grill = new ArrayList<>();
        grill.add(box(null, 0, 0, 0, .05, .05, 1));
        grill.add(box(null, .95, 0, 0, 1, .05, 1));
        for (float z : new float[] { 0, .1F, .2F, .3F, .4F, .525F, .65F, .75F, .85F, .95F })
            grill.add(box(null, .05, 0, z, .95, .05, z + .05));
        SHAPES.put("grill", grill);
        Box[] loom = { box(null, .1, 0, .75, .2, 1, .85), box(null, .8, 0, .75, .9, 1, .85),
            box(null, .1, .35, .6, .2, .4, .75), box(null, .1, .15, .6, .2, .2, .75),
            box(null, .8, .35, .6, .9, .4, .75), box(null, .8, .15, .6, .9, .2, .75),
            box(null, .2, .8, .75, .8, .9, .85), box(null, .2, 0, .75, .8, .1, .85),
            box(null, .0625, .103, .625, .9375, .166, .6875), box(null, .0625, .303, .625, .9375, .366, .6875) };
        add("loom", loom);
        List<Box> powered = new ArrayList<>(java.util.Arrays.asList(loom));
        powered.add(box("bronze", .35, .35, .85, .65, .65, 1));
        powered.add(box("bronze", 0, .4, .7, .1, .6, .9));
        powered.add(box("bronze", .9, .4, .7, 1, .6, .9));
        SHAPES.put("power_loom", powered);
        add(
            "quern",
            box(null, 0, 0, 0, 1, .625, 1),
            box(null, .1, .625, .1, .9, .825, .9),
            box("planks", .8, .825, .45, .875, 1, .55));
        add(
            "millstone",
            box(null, 0, 0, 0, 1, .625, 1),
            box(null, .05, .625, .05, .95, .85, .95),
            box("planks", .35, .85, .35, .65, 1, .65));
        List<Box> rack = new ArrayList<>();
        for (float y : new float[] { .45F, .95F }) {
            rack.add(box(null, 0, y, .95, 1, y + .05, 1));
            for (float x : new float[] { .2F, .3F, .68F, .78F }) rack.add(box(null, x, y, .9, x + .02, y + .05, .95));
        }
        SHAPES.put("tool_rack", rack);
        add(
            "shelf",
            box(null, 0, .5, .65, 1, .55, 1),
            box(null, 0, 0, .65, 1, .05, 1),
            box(null, 0, 0, .65, .05, 1, 1),
            box(null, .95, 0, .65, 1, 1, 1));
        add(
            "drying_rack",
            box(null, 0, .9, .2, 1, .94, .24),
            box(null, 0, .9, .76, 1, .94, .8),
            box(null, 0, .86, 0, .05, .9, 1),
            box(null, .95, .86, 0, 1, .9, 1));
        add(
            "bellows",
            box("bellows_front", 0, 0, 0, 1, 1, .1),
            box(null, .1, .1, .1, .9, .9, .9),
            box("bellows_back", 0, 0, .9, 1, 1, 1));
        add(
            "anvil",
            box(null, .3, .4, .1, .7, .6, .9),
            box(null, .35, .2, .15, .65, .4, .85),
            box(null, .25, .1, .1, .75, .2, .9),
            box(null, .2, 0, 0, .8, .1, 1));
        add(
            "mold_table",
            box(null, 0, .4, 0, 1, .5, 1),
            box(null, 0, 0, 0, .15, .4, .15),
            box(null, .85, 0, 0, 1, .4, .15),
            box(null, 0, 0, .85, .15, .4, 1),
            box(null, .85, 0, .85, 1, .4, 1));
        add(
            "sluice",
            box(null, 0, 0, 0, 1, .1, 1),
            box(null, 0, .1, 0, .1, .5, 1),
            box(null, .9, .1, 0, 1, .5, 1),
            box(null, .1, .1, .2, .9, .2, .25),
            box(null, .1, .1, .5, .9, .2, .55),
            box(null, .1, .1, .8, .9, .2, .85));
        add(
            "lobster_trap",
            box(null, .1, 0, .1, .9, .05, .9),
            box(null, .1, .05, .1, .15, .45, .9),
            box(null, .85, .05, .1, .9, .45, .9),
            box(null, .15, .05, .1, .85, .45, .15),
            box(null, .15, .05, .85, .85, .45, .9),
            box(null, .1, .45, .1, .9, .5, .9));
        add(
            "trip_hammer",
            box(null, 0, 0, 0, .2, 1, .2),
            box(null, .8, 0, 0, 1, 1, .2),
            box(null, 0, 0, .8, .2, 1, 1),
            box(null, .8, 0, .8, 1, 1, 1),
            box(null, 0, .8, 0, 1, 1, 1),
            box("iron", .3, 0, .3, .7, .4, .7),
            box(null, .42, .4, .42, .58, .8, .58));
        add(
            "still",
            box(null, .1, 0, .1, .9, .55, .9),
            box(null, .25, .55, .25, .75, .75, .75),
            box(null, .4, .75, .4, .6, 1, .6));
        add("water_wheel", box(null, .35, .35, 0, .65, .65, 1));
        add("windmill", box(null, .35, .35, 0, .65, .65, 1));
        add(
            "teepee",
            box(null, 0, 0, 0, 1, .25, 1),
            box(null, .1, .25, .1, .9, .5, .9),
            box(null, .2, .5, .2, .8, .75, .8),
            box(null, .32, .75, .32, .68, 1, .68),
            box("planks", .46, 1, .46, .54, 1.25, .54));
        add("straw_bed", box("thatch", 0, 0, 0, 1, .1875, 1), box(null, 0, .1875, 0, 1, .25, 1));
        add("climbing_rope", box(null, .4375, 0, .4375, .5625, 1, .5625));
    }

    public static boolean has(String name) {
        return SHAPES.containsKey(name);
    }

    public static List<Box> get(String name, int side) {
        List<Box> boxes = SHAPES.get(name);
        if (side < 3 || side > 5) return boxes;
        List<Box> turned = new ArrayList<>();
        for (Box box : boxes) turned.add(box.turn(side));
        return turned;
    }

    @SideOnly(Side.CLIENT)
    private static Map<String, IIcon> icons;

    @SideOnly(Side.CLIENT)
    public static void registerIcons(IIconRegister register) {
        icons = new HashMap<>();
        String[][] names = { { "planks", "planks" }, { "thatch", "thatch" }, { "bronze", "metal_bronze" },
            { "iron", "metal_iron" }, { "bellows_front", "bellows_front" }, { "bellows_back", "bellows_top" },
            { "aqueduct_wet", "aqueduct_wet" } };
        for (String[] name : names) icons.put(name[0], register.registerIcon("primordium:" + name[1]));
        for (Metal metal : Metal.values())
            icons.put(metal.id(), register.registerIcon("primordium:metal_" + metal.id()));
    }

    /** 64 ingots in TerraFirmaCraft's criss-cross */
    static List<Box> ingots(int count, Metal metal) {
        List<Box> boxes = new ArrayList<>();
        String icon = metal == null ? "iron" : metal.id();
        for (int n = 0; n < count; n++) {
            double y = n / 8 * .125;
            double along = n % 8 >= 4 ? .5 : 0;
            double across = n % 4 * .25;
            if (n / 8 % 2 == 0)
                boxes.add(box(icon, across + .0156, y, along + .0156, across + .2344, y + .125, along + .4844));
            else boxes.add(box(icon, along + .0156, y, across + .0156, along + .4844, y + .125, across + .2344));
        }
        return boxes;
    }

    /** Straw, then logs in two rows */
    static List<Box> kiln(int meta) {
        List<Box> boxes = new ArrayList<>();
        int stage = meta == BlockPitKiln.BURNING ? 8 : meta;
        if (stage == 0) return boxes;
        boxes.add(box("thatch", 0, 0, 0, 1, .125 * Math.min(4, stage), 1));
        int logs = Math.max(0, stage - 4) * 2;
        for (int i = 0; i < logs; i++) boxes.add(
            box(
                net.minecraft.init.Blocks.log,
                i % 4 * .25,
                .5 + i / 4 * .25,
                0,
                i % 4 * .25 + .25,
                .75 + i / 4 * .25,
                1));
        return boxes;
    }

    /** An upright post that reaches out to the beams next to it */
    public static List<Box> beam(IBlockAccess world, int x, int y, int z, Block self) {
        List<Box> boxes = new ArrayList<>();
        boolean west = world != null && world.getBlock(x - 1, y, z) == self;
        boolean east = world != null && world.getBlock(x + 1, y, z) == self;
        boolean north = world != null && world.getBlock(x, y, z - 1) == self;
        boolean south = world != null && world.getBlock(x, y, z + 1) == self;
        Block below = world == null ? null : world.getBlock(x, y - 1, z);
        if (below == null || below == self || below.isOpaqueCube()) boxes.add(box(null, .25, 0, .25, .75, 1, .75));
        else boxes.add(box(null, .25, .5, .25, .75, 1, .75));
        if (west) boxes.add(box(null, 0, .5, .25, .25, 1, .75));
        if (east) boxes.add(box(null, .75, .5, .25, 1, 1, .75));
        if (north) boxes.add(box(null, .25, .5, 0, .75, 1, .25));
        if (south) boxes.add(box(null, .25, .5, .75, .75, 1, 1));
        return boxes;
    }

    /** A trough, open towards the next piece and towards water */
    public static List<Box> aqueduct(IBlockAccess world, int x, int y, int z, Block self, boolean wet) {
        List<Box> boxes = new ArrayList<>();
        boxes.add(box(null, 0, 0, 0, 1, .625, 1));
        // from x and z, to x and z, the neighbour
        double[][] walls = { { 0, 0, 1, .1875, 0, -1 }, { 0, .8125, 1, 1, 0, 1 }, { 0, 0, .1875, 1, -1, 0 },
            { .8125, 0, 1, 1, 1, 0 } };
        for (double[] w : walls) {
            boolean open = w[4] != 0;
            if (world != null) {
                Block next = world.getBlock(x + (int) w[4], y, z + (int) w[5]);
                open = next == self || next.getMaterial() == net.minecraft.block.material.Material.water;
            }
            if (!open) boxes.add(box(null, w[0], .625, w[1], w[2], 1, w[3]));
        }
        for (double cx : new double[] { 0, .8125 })
            for (double cz : new double[] { 0, .8125 }) boxes.add(box(null, cx, .625, cz, cx + .1875, 1, cz + .1875));
        if (wet) boxes.add(box("aqueduct_wet", .001, .625, .001, .999, .875, .999));
        return boxes;
    }

    @SideOnly(Side.CLIENT)
    public static class Renderer implements ISimpleBlockRenderingHandler {

        private static IIcon icon(Box box, Block block, int side, int meta) {
            if (box.icon instanceof Block) return ((Block) box.icon).getIcon(side, 0);
            return box.icon == null ? block.getIcon(side, meta) : icons.get(box.icon);
        }

        @Override
        public void renderInventoryBlock(Block block, int meta, int model, RenderBlocks renderer) {
            Tessellator t = Tessellator.instance;
            int color = block.getRenderColor(meta);
            GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
            GL11.glRotatef(90, 0, 1, 0);
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            for (Box box : ((IShaped) block).getBoxes(null, 0, 0, 0, meta)) {
                float[] s = box.size;
                renderer.setRenderBounds(s[0], s[1], s[2], s[3], s[4], s[5]);
                t.startDrawingQuads();
                t.setNormal(0, -1, 0);
                renderer.renderFaceYNeg(block, 0, 0, 0, icon(box, block, 0, meta));
                t.setNormal(0, 1, 0);
                renderer.renderFaceYPos(block, 0, 0, 0, icon(box, block, 1, meta));
                t.setNormal(0, 0, -1);
                renderer.renderFaceZNeg(block, 0, 0, 0, icon(box, block, 2, meta));
                t.setNormal(0, 0, 1);
                renderer.renderFaceZPos(block, 0, 0, 0, icon(box, block, 3, meta));
                t.setNormal(-1, 0, 0);
                renderer.renderFaceXNeg(block, 0, 0, 0, icon(box, block, 4, meta));
                t.setNormal(1, 0, 0);
                renderer.renderFaceXPos(block, 0, 0, 0, icon(box, block, 5, meta));
                t.draw();
            }
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }

        @Override
        public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int model,
            RenderBlocks renderer) {
            boolean breaking = renderer.hasOverrideBlockTexture();
            boolean all = renderer.renderAllFaces;
            renderer.renderAllFaces = true;
            for (Box box : ((IShaped) block).getBoxes(world, x, y, z, world.getBlockMetadata(x, y, z))) {
                float[] s = box.size;
                renderer.setRenderBounds(s[0], s[1], s[2], s[3], s[4], s[5]);
                if (box.icon != null && !breaking) renderer.setOverrideBlockTexture(icon(box, block, 2, 0));
                renderer.renderStandardBlock(block, x, y, z);
                if (box.icon != null && !breaking) renderer.clearOverrideBlockTexture();
            }
            renderer.renderAllFaces = all;
            return true;
        }

        @Override
        public boolean shouldRender3DInInventory(int model) {
            return true;
        }

        @Override
        public int getRenderId() {
            return renderId;
        }
    }
}
