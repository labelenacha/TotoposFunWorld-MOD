package com.totopos.funworld.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.totopos.funworld.entity.Totopo;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Modelo de un sombrero. Su hueso raíz {@code head} tiene el mismo pivote que la cabeza del
 * totopo, así que basta copiar la pose de la cabeza para que el sombrero la siga (como un casco).
 */
public class TotopoHatModel<T extends Totopo> extends EntityModel<T> {
    public final ModelPart head;

    public TotopoHatModel(ModelPart root) {
        this.head = root.getChild("head");
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // La pose la copia TotopoHatLayer desde la cabeza del totopo.
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.head.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
