package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class TurretHeadModel {

    private final ModelPart yaw;

    public TurretHeadModel() {
        this.yaw = createLayer().bakeRoot();
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        PartDefinition yawPart = part.addOrReplaceChild("yaw", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition metal = yawPart.addOrReplaceChild("metal", CubeListBuilder.create(), PartPose.ZERO);
        metal.addOrReplaceChild("shell", CubeListBuilder.create()
              .texOffs(0, 0)
              .addBox(-3.0F, -3.0F, -3.0F, 6.0F, 4.0F, 6.0F), PartPose.ZERO);
        metal.addOrReplaceChild("top", CubeListBuilder.create()
              .texOffs(0, 10)
              .addBox(-2.0F, -4.0F, -2.0F, 4.0F, 1.0F, 4.0F), PartPose.ZERO);
        metal.addOrReplaceChild("barrel_left", CubeListBuilder.create()
              .texOffs(16, 10)
              .addBox(-1.6F, -2.1F, -7.6F, 1.1F, 1.1F, 4.6F), PartPose.ZERO);
        metal.addOrReplaceChild("barrel_right", CubeListBuilder.create()
              .texOffs(16, 16)
              .addBox(0.5F, -2.1F, -7.6F, 1.1F, 1.1F, 4.6F), PartPose.ZERO);
        yawPart.addOrReplaceChild("eye", CubeListBuilder.create()
              .texOffs(0, 16)
              .addBox(-1.5F, -1.2F, -3.6F, 3.0F, 1.5F, 0.8F), PartPose.ZERO);
        yawPart.addOrReplaceChild("accent", CubeListBuilder.create()
              .texOffs(0, 22)
              .addBox(-3.5F, -0.9F, -1.5F, 0.6F, 2.2F, 3.0F)
              .texOffs(0, 22)
              .addBox(2.9F, -0.9F, -1.5F, 0.6F, 2.2F, 3.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    public void setupAnim(float ageInTicks) {
        yaw.yRot = Mth.sin(ageInTicks * 0.03F) * 1.35F;
        yaw.xRot = Mth.sin(ageInTicks * 0.017F) * 0.10F;
    }

    public void render(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int accentColor) {
        yaw.getChild("metal").render(poseStack, buffer, packedLight, packedOverlay, 0xFFFFFFFF);
        yaw.getChild("eye").render(poseStack, buffer, packedLight, packedOverlay, 0xFFFFFFFF);
        yaw.getChild("accent").render(poseStack, buffer, packedLight, packedOverlay, accentColor);
    }
}
