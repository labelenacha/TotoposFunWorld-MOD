package com.totopos.funworld.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * GENERADO por tools/bbmodel_to_java.py a partir de src/main/resources/totopos/modelos/*.bbmodel.
 * No editar a mano: modifica el modelo en Blockbench y vuelve a ejecutar el script.
 */
@SuppressWarnings("unused")
public final class TotopoMeshes {
    private TotopoMeshes() {}

    public static LayerDefinition createTotopoLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -4.0F, -12.0F, 12.0F, 9.0F, 24.0F, new CubeDeformation(0.0F)).texOffs(66, 62).addBox(-5.0F, -3.0F, -14.0F, 10.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(90, 62).addBox(-5.0F, -3.0F, 12.0F, 10.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(180, 0).addBox(-5.0F, 5.0F, -10.0F, 10.0F, 1.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(72, 0).addBox(-5.5F, -7.0F, -10.0F, 11.0F, 3.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(32, 33).addBox(-4.5F, -9.0F, -7.0F, 9.0F, 2.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(38, 62).addBox(-3.0F, -10.0F, -4.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 3.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(134, 0).addBox(-6.0F, -9.0F, -10.0F, 12.0F, 11.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(0, 62).addBox(-5.0F, -10.0F, -9.0F, 10.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(198, 33).addBox(-4.5F, 2.0F, -14.0F, 9.0F, 1.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(166, 33).addBox(6.0F, -4.0F, -8.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(182, 33).addBox(-7.0F, -4.0F, -8.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(32, 50).addBox(-4.0F, -3.5F, -16.0F, 8.0F, 5.5F, 6.0F, new CubeDeformation(0.0F)).texOffs(160, 62).addBox(-3.0F, -4.5F, -15.0F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(192, 62).addBox(-1.0F, -6.5F, -14.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(12, 72).addBox(-0.5F, -7.5F, -14.0F, 1.0F, 1.0F, 0.5F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 7.0F, -9.0F));
        PartDefinition beak = head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(216, 62).addBox(-2.5F, -1.0F, -1.0F, 5.5F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.5F, 0.0F, -16.0F, 0.0F, 0.0F, -0.384F));
        PartDefinition frill = head.addOrReplaceChild("frill", CubeListBuilder.create().texOffs(0, 33).addBox(-7.0F, -12.0F, -1.0F, 14.0F, 15.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(78, 33).addBox(-9.0F, -10.5F, -1.0F, 18.0F, 12.5F, 2.0F, new CubeDeformation(0.0F)).texOffs(144, 50).addBox(-10.0F, -8.0F, -1.0F, 20.0F, 8.5F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 50).addBox(-7.5F, -10.0F, 1.0F, 15.0F, 11.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(134, 62).addBox(9.0F, -7.0F, 1.0F, 1.0F, 6.5F, 2.0F, new CubeDeformation(0.0F)).texOffs(140, 62).addBox(-10.0F, -7.0F, 1.0F, 1.0F, 6.5F, 2.0F, new CubeDeformation(0.0F)).texOffs(245, 62).addBox(2.5F, -13.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 72).addBox(-1.0F, -13.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(6, 72).addBox(-4.5F, -13.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(229, 62).addBox(10.0F, -4.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(233, 62).addBox(-11.0F, -4.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 1.0F, 0.2618F, 0.0F, 0.0F));
        PartDefinition horn_right = head.addOrReplaceChild("horn_right", CubeListBuilder.create().texOffs(200, 62).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(237, 62).addBox(-0.5F, -3.5F, -0.5F, 1.0F, 1.5F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, -9.0F, -5.0F, 0.2618F, 0.0F, 0.2094F));
        PartDefinition horn_left = head.addOrReplaceChild("horn_left", CubeListBuilder.create().texOffs(208, 62).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(241, 62).addBox(-0.5F, -3.5F, -0.5F, 1.0F, 1.5F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, -9.0F, -5.0F, 0.2618F, 0.0F, -0.2094F));
        PartDefinition leg_front_right = root.addOrReplaceChild("leg_front_right", CubeListBuilder.create().texOffs(60, 50).addBox(-2.5F, -2.0F, -3.0F, 5.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(188, 50).addBox(-2.5F, 4.0F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(4.5F, 14.0F, -5.5F));
        PartDefinition leg_front_left = root.addOrReplaceChild("leg_front_left", CubeListBuilder.create().texOffs(82, 50).addBox(-2.5F, -2.0F, -3.0F, 5.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(208, 50).addBox(-2.5F, 4.0F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.5F, 14.0F, -5.5F));
        PartDefinition leg_back_right = root.addOrReplaceChild("leg_back_right", CubeListBuilder.create().texOffs(118, 33).addBox(-2.5F, -3.0F, -3.5F, 5.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(104, 50).addBox(-2.5F, 5.0F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(4.5F, 12.0F, 10.5F));
        PartDefinition leg_back_left = root.addOrReplaceChild("leg_back_left", CubeListBuilder.create().texOffs(142, 33).addBox(-2.5F, -3.0F, -3.5F, 5.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(124, 50).addBox(-2.5F, 5.0F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.5F, 12.0F, 10.5F));
        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(114, 62).addBox(-2.5F, -1.5F, 0.0F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 11.5F, 16.0F, -0.3491F, 0.0F, 0.0F));
        PartDefinition tail_mid = tail.addOrReplaceChild("tail_mid", CubeListBuilder.create().texOffs(146, 62).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 5.0F, -0.2094F, 0.0F, 0.0F));
        PartDefinition tail_tip = tail_mid.addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(182, 62).addBox(-1.0F, -1.5F, 0.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 4.0F, -0.2094F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }

    public static LayerDefinition createHatVaqueroLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 7.0F, -9.0F));
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -1.0F, -7.5F, 16.0F, 1.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(0, 16).addBox(8.0F, -2.5F, -6.5F, 1.0F, 1.5F, 13.0F, new CubeDeformation(0.0F)).texOffs(28, 16).addBox(-9.0F, -2.5F, -6.5F, 1.0F, 1.5F, 13.0F, new CubeDeformation(0.0F)).texOffs(0, 31).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 44).addBox(-3.0F, -7.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(32, 31).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, -10.0F, -4.5F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createHatMexicanoLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 7.0F, -9.0F));
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 0).addBox(-11.0F, -1.0F, -11.0F, 22.0F, 1.0F, 22.0F, new CubeDeformation(0.0F)).texOffs(0, 86).addBox(-11.0F, -2.0F, -11.0F, 22.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 88).addBox(-11.0F, -2.0F, 10.0F, 22.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 23).addBox(10.0F, -2.0F, -10.0F, 1.0F, 1.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(0, 44).addBox(-11.0F, -2.0F, -10.0F, 1.0F, 1.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(0, 65).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 78).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(32, 65).addBox(-4.0F, -2.5F, -4.0F, 8.0F, 1.5F, 8.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, -10.0F, -4.5F));
        return LayerDefinition.create(mesh, 64, 128);
    }

    public static LayerDefinition createHatCapitanLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 7.0F, -9.0F));
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 13).addBox(-4.5F, -2.0F, -4.5F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(0, 34).addBox(-4.5F, -2.0F, -4.75F, 9.0F, 0.5F, 0.25F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-5.5F, -4.0F, -5.5F, 11.0F, 2.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(0, 24).addBox(-4.5F, -4.5F, -4.5F, 9.0F, 0.5F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, -4.5F));
        PartDefinition visor = hat.addOrReplaceChild("visor", CubeListBuilder.create().texOffs(36, 24).addBox(-4.0F, -0.5F, -3.5F, 8.0F, 1.0F, 3.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.5F, -4.5F, -0.3491F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createHatPalomitasLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 7.0F, -9.0F));
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -6.0F, -3.5F, 7.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(28, 0).addBox(-4.0F, -6.5F, -4.0F, 8.0F, 1.5F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 13).addBox(-3.5F, -7.5F, -3.5F, 7.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(28, 13).addBox(0.0F, -9.5F, -3.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(51, 13).addBox(-3.0F, -9.0F, -1.5F, 2.5F, 1.5F, 2.5F, new CubeDeformation(0.0F)).texOffs(40, 13).addBox(-1.0F, -9.0F, 0.5F, 3.0F, 1.5F, 2.5F, new CubeDeformation(0.0F)).texOffs(0, 21).addBox(-1.5F, -11.0F, -1.5F, 2.5F, 1.5F, 2.5F, new CubeDeformation(0.0F)).texOffs(17, 21).addBox(-3.5F, -8.5F, 1.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(10, 21).addBox(2.5F, -8.0F, -0.5F, 1.5F, 1.5F, 2.0F, new CubeDeformation(0.0F)).texOffs(25, 21).addBox(-4.0F, -8.0F, -4.0F, 1.5F, 1.5F, 1.5F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, -4.5F));
        return LayerDefinition.create(mesh, 64, 32);
    }

}
