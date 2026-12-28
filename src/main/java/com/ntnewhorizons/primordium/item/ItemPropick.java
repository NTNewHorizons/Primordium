package com.ntnewhorizons.primordium.item;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

/** Right click rock to hear what is within 12 blocks. A better pick is wrong less often. */
public class ItemPropick extends PrimHandTool {

    private static final int RANGE = 12;
    /** Whole layers of NTM rock, they would drown out the real ores */
    private static final List<String> ROCKS = Arrays
        .asList("oreHematite", "oreMalachite", "oreLimestone", "oreBauxite");

    public ItemPropick(PMaterial material) {
        super(ToolType.PROPICK, material, 1F);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hx,
        float hy, float hz) {
        if (world.isRemote) return true;
        world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "dig.stone", 1F, 1.4F);
        stack.damageItem(1, player);
        if (world.rand.nextInt(100) < Math.max(2, 20 - getMaterial().ordinal() * 3)) {
            player.addChatMessage(new ChatComponentTranslation("chat.primordium.propick.nothing"));
            return true;
        }
        Map<String, Integer> found = new HashMap<>();
        Map<String, ItemStack> names = new HashMap<>();
        for (int dx = -RANGE; dx <= RANGE; dx++)
            for (int dy = -RANGE; dy <= RANGE; dy++) for (int dz = -RANGE; dz <= RANGE; dz++) {
                if (y + dy < 1 || y + dy > 255 || !world.blockExists(x + dx, y + dy, z + dz)) continue;
                Block block = world.getBlock(x + dx, y + dy, z + dz);
                if (block == net.minecraft.init.Blocks.stone || block == net.minecraft.init.Blocks.air
                    || block == net.minecraft.init.Blocks.dirt) continue;
                Item item = Item.getItemFromBlock(block);
                if (item == null) continue;
                ItemStack ore = new ItemStack(
                    item,
                    1,
                    block.damageDropped(world.getBlockMetadata(x + dx, y + dy, z + dz)));
                if (!isOre(ore)) continue;
                String key = ore.getUnlocalizedName();
                found.merge(key, 1, Integer::sum);
                names.put(key, ore);
            }
        if (found.isEmpty()) {
            player.addChatMessage(new ChatComponentTranslation("chat.primordium.propick.nothing"));
            return true;
        }
        List<String> keys = new java.util.ArrayList<>(found.keySet());
        java.util.Collections.sort(keys);
        String key = keys.get(new java.util.Random(x * 31L + z * 17L + y).nextInt(keys.size()));
        int count = found.get(key);
        String size = count < 10 ? "traces"
            : count < 20 ? "small" : count < 40 ? "medium" : count < 80 ? "large" : "huge";
        player.addChatMessage(
            new ChatComponentTranslation(
                "chat.primordium.propick." + size,
                names.get(key)
                    .func_151000_E()));
        return true;
    }

    public static boolean isOre(ItemStack stack) {
        boolean ore = false;
        for (int id : OreDictionary.getOreIDs(stack)) {
            String name = OreDictionary.getOreName(id);
            if (ROCKS.contains(name)) return false;
            ore |= name.startsWith("ore");
        }
        return ore;
    }
}
