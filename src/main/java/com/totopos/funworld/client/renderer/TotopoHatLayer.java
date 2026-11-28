package com.totopos.funworld.client.renderer;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.totopos.funworld.client.model.ModModelLayers;
import com.totopos.funworld.client.model.TotopoHatModel;
import com.totopos.funworld.client.model.TotopoModel;
import com.totopos.funworld.entity.Totopo;
import com.totopos.funworld.item.HatItem;
import com.totopos.funworld.item.TotopoHat;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

/** Dibuja el sombrero que el totopo lleva en su ranura de cabeza. */
public class TotopoHatLayer extends RenderLayer<Totopo, TotopoModel<Totopo>> {
    private final Map<TotopoHat, TotopoHatModel<Totopo>> models = new EnumMap<>(TotopoHat.class);

    public TotopoHatLayer(RenderLayerParent<Totopo, TotopoModel<Totopo>> parent, EntityModelSet modelSet) {
        super(parent);
        for (TotopoHat hat : TotopoHat.values()) {
            models.put(hat, new TotopoHatModel<>(modelSet.bakeLayer(ModModelLayers.HATS.get(hat))));
        }
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Totopo totopo,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (totopo.isInvisible() || !(totopo.getHat().getItem() instanceof HatItem hatItem)) {
            return;
        }
        TotopoHat hat = hatItem.hat();
        TotopoHatModel<Totopo> model = models.get(hat);
        model.head.copyFrom(this.getParentModel().head);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(hat.texture()));
        model.renderToBuffer(poseStack, consumer, packedLight, LivingEntityRenderer.getOverlayCoords(totopo, 0.0F));
    }
}
