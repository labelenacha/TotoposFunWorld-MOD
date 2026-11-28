package com.totopos.funworld.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.totopos.funworld.client.model.TotopoModel;
import com.totopos.funworld.entity.Totopo;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Dibuja el jetpack de Create Jetpack (su modelo de objeto) acostado sobre el lomo del totopo:
 * la placa de las correas apoyada en la espalda, la válvula hacia la cabeza y las toberas hacia la cola.
 */
public class TotopoJetpackLayer extends RenderLayer<Totopo, TotopoModel<Totopo>> {
    // Posición en píxeles del modelo (y hacia abajo, z hacia la cola). La cresta del lomo está en y = 2
    // y el centro del cuerpo en z = 3 (ver TotopoMeshes). La placa queda 5 px por debajo del centro.
    private static final float CENTER_Y = 2.0F - 5.0F;
    private static final float CENTER_Z = 3.0F;
    private static final float SCALE = 0.9F;

    private final ItemRenderer itemRenderer;

    public TotopoJetpackLayer(RenderLayerParent<Totopo, TotopoModel<Totopo>> parent, ItemRenderer itemRenderer) {
        super(parent);
        this.itemRenderer = itemRenderer;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Totopo totopo,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ItemStack jetpack = totopo.getJetpack();
        if (totopo.isInvisible() || !Totopo.isJetpack(jetpack)) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, CENTER_Y / 16.0F, CENTER_Z / 16.0F);
        // Del espacio del objeto (y arriba) al del modelo: la parte de arriba hacia la cabeza
        // y la placa de las correas (lado -z del objeto) hacia abajo, contra el lomo.
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.scale(SCALE, SCALE, SCALE);
        this.itemRenderer.renderStatic(totopo, jetpack, ItemDisplayContext.NONE, false, poseStack, buffer,
                totopo.level(), packedLight, LivingEntityRenderer.getOverlayCoords(totopo, 0.0F), totopo.getId());
        poseStack.popPose();
    }
}
