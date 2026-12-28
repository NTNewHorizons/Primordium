package com.ntnewhorizons.primordium.block;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ntnewhorizons.primordium.Primordium;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** TerraFirmaCraft's own model files: loose stones, ores and sticks, the parts of the campfire and the straw bed */
@SideOnly(Side.CLIENT)
public class GroundModel {

    private static final Map<String, GroundModel> LOADED = new HashMap<>();
    private static final String[] SIDES = { "down", "up", "north", "south", "west", "east" };
    private static final float[] SHADES = { 0.5F, 1F, 0.8F, 0.8F, 0.6F, 0.6F };

    /** x, y, z, u, v of four corners and the side they are on */
    private static class Quad {

        final float[][] corners = new float[4][];
        int side;
        String texture;
    }

    private final List<Quad> quads = new ArrayList<>();
    private JsonObject textures;

    public static GroundModel get(String name) {
        return LOADED.computeIfAbsent(name, GroundModel::new);
    }

    private GroundModel(String name) {
        ResourceLocation file = new ResourceLocation(Primordium.MODID, "models/" + name + ".json");
        try (Reader in = new InputStreamReader(
            Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(file)
                .getInputStream(),
            StandardCharsets.UTF_8)) {
            JsonObject root = new JsonParser().parse(in)
                .getAsJsonObject();
            textures = root.getAsJsonObject("textures");
            for (JsonElement element : root.getAsJsonArray("elements")) add(element.getAsJsonObject());
        } catch (Exception e) {
            Primordium.LOG.error("Can't read " + file, e);
        }
    }

    private String getTexture(String name) {
        if (name.startsWith("#")) name = name.substring(1);
        return textures != null && textures.has(name) ? textures.get(name)
            .getAsString() : name;
    }

    private static float[] floats(JsonArray array) {
        float[] out = new float[array.size()];
        for (int i = 0; i < out.length; i++) out[i] = array.get(i)
            .getAsFloat();
        return out;
    }

    private void add(JsonObject element) {
        float[] a = floats(element.getAsJsonArray("from"));
        float[] b = floats(element.getAsJsonArray("to"));
        JsonObject turn = element.getAsJsonObject("rotation");
        for (int side = 0; side < 6; side++) {
            JsonObject face = element.getAsJsonObject("faces")
                .getAsJsonObject(SIDES[side]);
            if (face == null) continue;
            float[][] at = corners(side, a, b);
            float[] uv = floats(face.getAsJsonArray("uv"));
            float[][] uvs = { { uv[0], uv[1] }, { uv[0], uv[3] }, { uv[2], uv[3] }, { uv[2], uv[1] } };
            int shift = face.has("rotation") ? face.get("rotation")
                .getAsInt() / 90 : 0;
            Quad quad = new Quad();
            quad.side = side;
            quad.texture = getTexture(
                face.get("texture")
                    .getAsString());
            for (int i = 0; i < 4; i++) {
                float[] p = turn == null ? at[i] : rotate(at[i], turn);
                float[] t = uvs[(i + shift) % 4];
                quad.corners[i] = new float[] { p[0] / 16, p[1] / 16, p[2] / 16, t[0], t[1] };
            }
            quads.add(quad);
        }
    }

    /** Counterclockwise from the corner that gets the start of the texture */
    private static float[][] corners(int side, float[] a, float[] b) {
        switch (side) {
            case 0:
                return new float[][] { { a[0], a[1], b[2] }, { a[0], a[1], a[2] }, { b[0], a[1], a[2] },
                    { b[0], a[1], b[2] } };
            case 1:
                return new float[][] { { a[0], b[1], a[2] }, { a[0], b[1], b[2] }, { b[0], b[1], b[2] },
                    { b[0], b[1], a[2] } };
            case 2:
                return new float[][] { { b[0], b[1], a[2] }, { b[0], a[1], a[2] }, { a[0], a[1], a[2] },
                    { a[0], b[1], a[2] } };
            case 3:
                return new float[][] { { a[0], b[1], b[2] }, { a[0], a[1], b[2] }, { b[0], a[1], b[2] },
                    { b[0], b[1], b[2] } };
            case 4:
                return new float[][] { { a[0], b[1], a[2] }, { a[0], a[1], a[2] }, { a[0], a[1], b[2] },
                    { a[0], b[1], b[2] } };
            default:
                return new float[][] { { b[0], b[1], b[2] }, { b[0], a[1], b[2] }, { b[0], a[1], a[2] },
                    { b[0], b[1], a[2] } };
        }
    }

    private static float[] rotate(float[] p, JsonObject turn) {
        double angle = Math.toRadians(
            turn.get("angle")
                .getAsDouble());
        float[] origin = floats(turn.getAsJsonArray("origin"));
        String axis = turn.get("axis")
            .getAsString();
        int n = "xyz".indexOf(axis);
        int i = (n + 1) % 3;
        int j = (n + 2) % 3;
        double di = p[i] - origin[i];
        double dj = p[j] - origin[j];
        float[] out = p.clone();
        out[i] = (float) (origin[i] + di * Math.cos(angle) - dj * Math.sin(angle));
        out[j] = (float) (origin[j] + di * Math.sin(angle) + dj * Math.cos(angle));
        return out;
    }

    /** Quarter turns around the middle of the block, gives x and z */
    private static float[] turn(float[] corner, int turns) {
        float x = corner[0];
        float z = corner[2];
        for (int i = 0; i < turns; i++) {
            float old = x;
            x = 1 - z;
            z = old;
        }
        return new float[] { x, z };
    }

    /**
     * @param window left, top and size of the solid part of the picture, or null when all of it is solid
     */
    private void draw(double x, double y, double z, int turns, IIcon icon, int[] window) {
        Tessellator t = Tessellator.instance;
        for (Quad quad : quads) {
            float shade = SHADES[quad.side];
            t.setColorOpaque_F(shade, shade, shade);
            float shiftU = 0;
            float shiftV = 0;
            if (window != null) {
                shiftU = shift(quad, 3, window[0], window[2]);
                shiftV = shift(quad, 4, window[1], window[2]);
            }
            for (float[] c : quad.corners) {
                float[] at = turn(c, turns);
                float u = c[3] + shiftU;
                float v = c[4] + shiftV;
                if (window != null) {
                    u = Math.min(u, window[0] + window[2]);
                    v = Math.min(v, window[1] + window[2]);
                }
                t.addVertexWithUV(x + at[0], y + c[1], z + at[1], icon.getInterpolatedU(u), icon.getInterpolatedV(v));
            }
        }
    }

    /** Every side in its own picture. What glows is drawn at full brightness. */
    void draw(double x, double y, double z, int turns, int light, Map<String, IIcon> icons, String log) {
        Tessellator t = Tessellator.instance;
        for (Quad quad : quads) {
            String name = quad.texture.equals("coals") && log != null ? log : quad.texture;
            IIcon icon = icons.get(name);
            if (icon == null) continue;
            boolean glows = name.equals("campfire_fire") || name.equals("hot_coals")
                || name.equals("log_red")
                || name.equals("log_white");
            float shade = glows ? 1 : SHADES[turns % 2 == 1 && quad.side > 1 ? 7 - quad.side : quad.side];
            t.setBrightness(glows ? 0xF000F0 : light);
            t.setColorOpaque_F(shade, shade, shade);
            for (float[] c : quad.corners) {
                float[] at = turn(c, turns);
                t.addVertexWithUV(
                    x + at[0],
                    y + c[1],
                    z + at[1],
                    icon.getInterpolatedU(c[3]),
                    icon.getInterpolatedV(c[4]));
            }
        }
    }

    /** Moves the part of the picture a side shows into the window */
    private static float shift(Quad quad, int axis, int start, int size) {
        float low = Float.MAX_VALUE;
        float high = 0;
        for (float[] c : quad.corners) {
            low = Math.min(low, c[axis]);
            high = Math.max(high, c[axis]);
        }
        if (low < start) return start - low;
        return high > start + size ? Math.max(start - low, start + size - high) : 0;
    }

    public static class Renderer implements ISimpleBlockRenderingHandler {

        @Override
        public void renderInventoryBlock(Block block, int meta, int model, RenderBlocks renderer) {}

        @Override
        public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int model,
            RenderBlocks renderer) {
            BlockGroundStone stone = (BlockGroundStone) block;
            IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : stone.getSurface();
            int roll = Math.abs(x * 31 + z * 17 + x * z);
            GroundModel shape = stone.getShape(roll / 4);
            Tessellator.instance.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
            shape.draw(x, y, z, roll % 4, icon, stone.window);
            return true;
        }

        @Override
        public boolean shouldRender3DInInventory(int model) {
            return false;
        }

        @Override
        public int getRenderId() {
            return Shapes.flatId;
        }
    }
}
