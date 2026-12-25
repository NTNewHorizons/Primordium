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

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Block models made of boxes, the measures are those of TerraFirmaCraft's own renderers */
public class Shapes {

    public static int renderId;
    public static int flatId;
    public static int campfireId;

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
        add(
            "quern",
            box(null, 0, 0, 0, 1, .625, 1),
            box(null, .1, .625, .1, .9, .825, .9),
            box("planks", .8, .825, .45, .875, 1, .55));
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
        String[][] names = { { "planks", "planks" }, { "thatch", "thatch" }, { "bellows_front", "bellows_front" },
            { "bellows_back", "bellows_top" } };
        for (String[] name : names) icons.put(name[0], register.registerIcon("primordium:" + name[1]));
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
