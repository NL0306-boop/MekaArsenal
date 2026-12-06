package dev.nl0306.mekaarsenal.client;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.drone.TurretDroneEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class TurretDroneModel extends EntityModel<TurretDroneEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
          ResourceLocation.fromNamespaceAndPath(MekaArsenal.MODID, "turret_drone"), "main");

    private final ModelPart root;
    private final ModelPart gun;
    private final ModelPart rotorFL;
    private final ModelPart rotorFR;
    private final ModelPart rotorBL;
    private final ModelPart rotorBR;

    public TurretDroneModel(ModelPart root) {
        this.root = root.getChild("body_root");
        this.gun = this.root.getChild("gun");
        this.rotorFL = this.root.getChild("arm_fl").getChild("rotor_fl");
        this.rotorFR = this.root.getChild("arm_fr").getChild("rotor_fr");
        this.rotorBL = this.root.getChild("arm_bl").getChild("rotor_bl");
        this.rotorBR = this.root.getChild("arm_br").getChild("rotor_br");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        PartDefinition bodyRoot = part.addOrReplaceChild("body_root",
              CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));

        bodyRoot.addOrReplaceChild("hull", CubeListBuilder.create()
              .texOffs(0, 0)
              .addBox(-3.0F, -2.0F, -4.5F, 6.0F, 4.0F, 9.0F), PartPose.ZERO);
        bodyRoot.addOrReplaceChild("hull_top", CubeListBuilder.create()
              .texOffs(0, 13)
              .addBox(-2.0F, 2.0F, -3.5F, 4.0F, 2.0F, 7.0F), PartPose.ZERO);
        bodyRoot.addOrReplaceChild("hull_bottom", CubeListBuilder.create()
              .texOffs(30, 13)
              .addBox(-1.5F, -3.0F, -2.5F, 3.0F, 1.0F, 5.0F), PartPose.ZERO);
        bodyRoot.addOrReplaceChild("tail_l", CubeListBuilder.create()
              .texOffs(0, 18)
              .addBox(-3.0F, -0.5F, 3.5F, 1.0F, 3.0F, 2.5F), PartPose.ZERO);
        bodyRoot.addOrReplaceChild("tail_r", CubeListBuilder.create()
              .texOffs(8, 18)
              .addBox(2.0F, -0.5F, 3.5F, 1.0F, 3.0F, 2.5F), PartPose.ZERO);
        bodyRoot.addOrReplaceChild("sensor_eye", CubeListBuilder.create()
              .texOffs(22, 18)
              .addBox(-1.5F, -1.0F, -5.6F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        PartDefinition gun = bodyRoot.addOrReplaceChild("gun", CubeListBuilder.create(), PartPose.offset(0.0F, 3.0F, -1.0F));
        gun.addOrReplaceChild("gun_mount", CubeListBuilder.create()
              .texOffs(40, 0)
              .addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.5F), PartPose.ZERO);
        gun.addOrReplaceChild("gun_barrel", CubeListBuilder.create()
              .texOffs(54, 0)
              .addBox(-0.75F, -0.75F, -4.0F, 1.5F, 1.5F, 3.0F), PartPose.ZERO);
        gun.addOrReplaceChild("gun_muzzle", CubeListBuilder.create()
              .texOffs(54, 5)
              .addBox(-0.5F, -0.5F, -4.6F, 1.0F, 1.0F, 0.6F), PartPose.ZERO);

        PartDefinition armFL = bodyRoot.addOrReplaceChild("arm_fl", CubeListBuilder.create()
              .texOffs(30, 0)
              .addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(-3.5F, 1.0F, -4.0F, 0.0F, 0.7854F, 0.0F));
        PartDefinition rotorFL = armFL.addOrReplaceChild("rotor_fl", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -2.2F));
        addRotorBlades(rotorFL, 0);

        PartDefinition armFR = bodyRoot.addOrReplaceChild("arm_fr", CubeListBuilder.create()
              .texOffs(30, 6)
              .addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(3.5F, 1.0F, -4.0F, 0.0F, -0.7854F, 0.0F));
        PartDefinition rotorFR = armFR.addOrReplaceChild("rotor_fr", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -2.2F));
        addRotorBlades(rotorFR, 1);

        PartDefinition armBL = bodyRoot.addOrReplaceChild("arm_bl", CubeListBuilder.create()
              .texOffs(30, 0)
              .addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(-3.5F, 1.0F, 4.0F, 0.0F, 2.3562F, 0.0F));
        PartDefinition rotorBL = armBL.addOrReplaceChild("rotor_bl", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -2.2F));
        addRotorBlades(rotorBL, 1);

        PartDefinition armBR = bodyRoot.addOrReplaceChild("arm_br", CubeListBuilder.create()
              .texOffs(30, 6)
              .addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(3.5F, 1.0F, 4.0F, 0.0F, -2.3562F, 0.0F));
        PartDefinition rotorBR = armBR.addOrReplaceChild("rotor_br", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -2.2F));
        addRotorBlades(rotorBR, 0);

        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void addRotorBlades(PartDefinition rotor, int variant) {
        int texY = variant == 0 ? 22 : 26;
        rotor.addOrReplaceChild("blade_x", CubeListBuilder.create()
              .texOffs(0, texY)
              .addBox(-4.5F, -0.5F, -0.5F, 9.0F, 0.5F, 1.0F), PartPose.ZERO);
        rotor.addOrReplaceChild("blade_z", CubeListBuilder.create()
              .texOffs(0, texY)
              .addBox(-0.5F, -0.5F, -4.5F, 1.0F, 0.5F, 9.0F), PartPose.ZERO);
        rotor.addOrReplaceChild("hub", CubeListBuilder.create()
              .texOffs(20, texY)
              .addBox(-0.75F, -1.0F, -0.75F, 1.5F, 1.0F, 1.5F), PartPose.ZERO);
    }

    @Override
    public void setupAnim(TurretDroneEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
          float netHeadYaw, float headPitch) {
        root.y = 12.0F + Mth.cos(ageInTicks * 0.1F) * 0.4F;
        root.zRot = Mth.cos(ageInTicks * 0.07F) * 0.04F;
        root.xRot = Mth.sin(ageInTicks * 0.09F) * 0.04F;
        float spin = ageInTicks * 0.9F;
        rotorFL.yRot = spin;
        rotorFR.yRot = -spin;
        rotorBL.yRot = -spin;
        rotorBR.yRot = spin;
        float sinceShot = entity.level().getGameTime() - entity.getShotGameTime()
              + (ageInTicks - Mth.floor(ageInTicks));
        float kick = sinceShot < 10.0F ? (float) Math.exp(-sinceShot * 0.55F) : 0.0F;
        gun.z = -1.0F - kick * 1.0F;
        gun.xRot = -kick * 0.14F;
        gun.y = 3.0F + kick * 0.2F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer buffer,
          int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
