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

    public TurretDroneModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        part.addOrReplaceChild("body", CubeListBuilder.create()
              .texOffs(0, 0)
              .addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 12.0F, 0.0F));
        part.addOrReplaceChild("eye", CubeListBuilder.create()
              .texOffs(0, 12)
              .addBox(-2.0F, -1.0F, -0.5F, 4.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 12.0F, -3.0F));
        part.addOrReplaceChild("fin_front", CubeListBuilder.create()
              .texOffs(24, 0)
              .addBox(-0.5F, -1.0F, -2.0F, 1.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 15.5F, 0.0F));
        part.addOrReplaceChild("fin_back", CubeListBuilder.create()
              .texOffs(24, 6)
              .addBox(-0.5F, -1.0F, -2.0F, 1.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 8.5F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(TurretDroneEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
          float netHeadYaw, float headPitch) {
        root.y = 12.0F + Mth.cos(ageInTicks * 0.12F) * 0.5F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer buffer,
          int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
