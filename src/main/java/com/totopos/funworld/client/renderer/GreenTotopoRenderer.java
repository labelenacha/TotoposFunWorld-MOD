package com.totopos.funworld.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.totopos.funworld.TotoposMod;
import com.totopos.funworld.client.model.ModModelLayers;
import com.totopos.funworld.client.model.TotopoModel;
import com.totopos.funworld.entity.GreenTotopo;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Renderer del totopo verde: mismo modelo que el totopo, con textura verde y el efecto del
 * creeper antes de explotar (se infla y parpadea en blanco). Mismas fórmulas que CreeperRenderer.
 */
public class GreenTotopoRenderer extends MobRenderer<GreenTotopo, TotopoModel<GreenTotopo>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(TotoposMod.MODID, "textures/entity/totopo/verde.png");

    public GreenTotopoRenderer(EntityRendererProvider.Context context) {
        super(context, new TotopoModel<>(context.bakeLayer(ModModelLayers.TOTOPO)), 0.7F);
    }

    @Override
    public ResourceLocation getTextureLocation(GreenTotopo totopo) {
        return TEXTURE;
    }

    @Override
    protected void scale(GreenTotopo totopo, PoseStack poseStack, float partialTick) {
        float swelling = totopo.getSwelling(partialTick);
        float wobble = 1.0F + Mth.sin(swelling * 100.0F) * swelling * 0.01F;
        swelling = Mth.clamp(swelling, 0.0F, 1.0F);
        swelling *= swelling;
        swelling *= swelling;
        float horizontal = (1.0F + swelling * 0.4F) * wobble;
        float vertical = (1.0F + swelling * 0.1F) / wobble;
        poseStack.scale(horizontal, vertical, horizontal);
    }

    @Override
    protected float getWhiteOverlayProgress(GreenTotopo totopo, float partialTick) {
        float swelling = totopo.getSwelling(partialTick);
        return (int) (swelling * 10.0F) % 2 == 0 ? 0.0F : Mth.clamp(swelling, 0.5F, 1.0F);
    }
}
