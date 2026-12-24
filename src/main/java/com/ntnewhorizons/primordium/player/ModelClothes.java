package com.ntnewhorizons.primordium.player;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Clothes hang differently from armor, the boxes fit TerraFirmaCraft+'s clothing pictures */
@SideOnly(Side.CLIENT)
public class ModelClothes extends ModelBiped {

    private static final Map<String, ModelClothes> ALL = new HashMap<>();

    public static ModelClothes get(String cloth, int piece, EntityLivingBase wearer) {
        ModelClothes model = ALL.computeIfAbsent(cloth + piece, key -> new ModelClothes(cloth, piece));
        model.isSneak = wearer.isSneaking();
        ItemStack held = wearer.getHeldItem();
        model.heldItemRight = held == null ? 0 : 1;
        model.aimedBow = false;
        if (held != null && wearer instanceof EntityPlayer && ((EntityPlayer) wearer).getItemInUseCount() > 0) {
            if (held.getItemUseAction() == EnumAction.block) model.heldItemRight = 3;
            else if (held.getItemUseAction() == EnumAction.bow) model.aimedBow = true;
        }
        return model;
    }

    private ModelClothes(String cloth, int piece) {
        super(0);
        boolean straw = cloth.equals("straw");
        boolean fur = cloth.equals("fur");
        bipedHead = part(0, 0, 0);
        bipedHeadwear = part(0, 0, 0);
        bipedBody = part(0, 0, 0);
        bipedRightArm = part(-5, 2, 0);
        bipedLeftArm = part(5, 2, 0);
        bipedRightLeg = part(-1.9F, 12, 0);
        bipedLeftLeg = part(1.9F, 12, 0);
        switch (piece) {
            case 0:
                bipedHead.setTextureOffset(0, 0)
                    .addBox(-4, -9, -5, 8, 4, 10, 0.2F);
                if (straw) bipedHead.setTextureOffset(19, 0)
                    .addBox(-7, -5.5F, -8.5F, 14, 0, 17);
                else bipedHead.setTextureOffset(0, 14)
                    .addBox(-4.5F, -7.2F, -5.5F, 9, 3, 11, 0.1F);
                break;
            case 1:
                bipedBody.setTextureOffset(16, 0)
                    .addBox(-4, 0, -2, 8, 12, 4, 0.35F);
                addLimbs(bipedRightArm, bipedLeftArm, -3, -1, -2, 0.3F);
                break;
            case 2:
                if (straw) {
                    bipedBody.setTextureOffset(40, 11)
                        .addBox(-4, 9, -2, 8, 10, 4, 0.4F);
                    break;
                }
                bipedBody.setTextureOffset(16, 0)
                    .addBox(-4, 8, -2, 8, 4, 4, 0.3F);
                addLimbs(bipedRightLeg, bipedLeftLeg, -2, -2, 0, 0.25F);
                break;
            default:
                if (fur) {
                    bipedRightLeg.setTextureOffset(0, 16)
                        .addBox(-2, 0, -2, 4, 12, 4, 0.45F);
                    bipedLeftLeg.mirror = true;
                    bipedLeftLeg.setTextureOffset(0, 16)
                        .addBox(-2, 0, -2, 4, 12, 4, 0.45F);
                    break;
                }
                addLimbs(bipedRightLeg, bipedLeftLeg, -2, -2, 0, 0.4F);
                for (ModelRenderer leg : new ModelRenderer[] { bipedRightLeg, bipedLeftLeg }) {
                    if (straw) leg.setTextureOffset(6, 0)
                        .addBox(-2, 11.4F, -3, 4, 1, 5, 0.1F);
                    else leg.setTextureOffset(6, 29)
                        .addBox(-2, 10, -3, 4, 2, 1, 0.3F);
                }
        }
    }

    private ModelRenderer part(float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(this);
        part.setRotationPoint(x, y, z);
        return part;
    }

    /** Both sleeves or both legs, their pictures overlap by half */
    private static void addLimbs(ModelRenderer right, ModelRenderer left, float rightX, float leftX, float y,
        float bigger) {
        right.setTextureOffset(16, 16)
            .addBox(rightX, y, -2, 4, 12, 4, bigger);
        left.mirror = true;
        left.setTextureOffset(24, 16)
            .addBox(leftX, y, -2, 4, 12, 4, bigger);
    }
}
