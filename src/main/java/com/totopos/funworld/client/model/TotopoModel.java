package com.totopos.funworld.client.model;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * Modelo del totopo. La geometría viene de totopo.bbmodel (ver {@link TotopoMeshes});
 * aquí solo va la animación. Lo usan el totopo y el totopo verde.
 */
public class TotopoModel<T extends LivingEntity> extends EntityModel<T> {
    public final ModelPart head;
    private final ModelPart body;
    private final ModelPart legFrontRight;
    private final ModelPart legFrontLeft;
    private final ModelPart legBackRight;
    private final ModelPart legBackLeft;
    private final ModelPart tail;
    private final ModelPart tailMid;
    private final List<ModelPart> roots;

    public TotopoModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.legFrontRight = root.getChild("leg_front_right");
        this.legFrontLeft = root.getChild("leg_front_left");
        this.legBackRight = root.getChild("leg_back_right");
        this.legBackLeft = root.getChild("leg_back_left");
        this.tail = root.getChild("tail");
        this.tailMid = this.tail.getChild("tail_mid");
        this.roots = List.of(body, head, legFrontRight, legFrontLeft, legBackRight, legBackLeft, tail);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // Cabeza: sigue la mirada (el cabezón no inclina tanto hacia arriba/abajo).
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.5F;

        // Patas: paso de cuadrúpedo, diagonales opuestas.
        float swing = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
        this.legFrontRight.xRot = swing;
        this.legBackLeft.xRot = swing;
        this.legFrontLeft.xRot = -swing;
        this.legBackRight.xRot = -swing;

        // Cola: se mece un poco en reposo y más al caminar.
        float sway = Mth.sin(ageInTicks * 0.08F) * 0.08F + Mth.cos(limbSwing * 0.6662F) * 0.25F * limbSwingAmount;
        this.tail.yRot = sway;
        this.tailMid.yRot = sway * 0.8F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        for (ModelPart part : roots) {
            part.render(poseStack, buffer, packedLight, packedOverlay, color);
        }
    }
}
