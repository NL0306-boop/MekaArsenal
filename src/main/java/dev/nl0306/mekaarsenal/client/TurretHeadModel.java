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
    private final ModelPart metal;
    private final ModelPart barrels;

    public TurretHeadModel() {
        this.yaw = createLayer().bakeRoot().getChild("yaw");
        this.metal = this.yaw.getChild("metal");
        this.barrels = this.metal.getChild("barrels");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        PartDefinition yawPart = part.addOrReplaceChild("yaw", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition metal = yawPart.addOrReplaceChild("metal", CubeListBuilder.create(), PartPose.ZERO);
        metal.addOrReplaceChild("shell", CubeListBuilder.create()
              .texOffs(0, 0)
              .addBox(-4.0F, -2.0F, -4.0F, 8.0F, 4.0F, 8.0F), PartPose.ZERO);
        metal.addOrReplaceChild("top", CubeListBuilder.create()
              .texOffs(0, 12)
              .addBox(-2.5F, 2.0F, -2.5F, 5.0F, 1.0F, 5.0F), PartPose.ZERO);
        PartDefinition barrels = metal.addOrReplaceChild("barrels", CubeListBuilder.create(), PartPose.ZERO);
        barrels.addOrReplaceChild("barrel_left", CubeListBuilder.create()
              .texOffs(0, 18)
              .addBox(0.5F, -1.0F, -9.0F, 1.4F, 1.4F, 5.2F), PartPose.ZERO);
        barrels.addOrReplaceChild("barrel_right", CubeListBuilder.create()
              .texOffs(14, 18)
              .addBox(-1.9F, -1.0F, -9.0F, 1.4F, 1.4F, 5.2F), PartPose.ZERO);
        metal.addOrReplaceChild("drum", CubeListBuilder.create()
              .texOffs(20, 25)
              .addBox(4.0F, -1.5F, -1.5F, 1.5F, 2.5F, 3.0F), PartPose.ZERO);
        yawPart.addOrReplaceChild("eye", CubeListBuilder.create()
              .texOffs(0, 26)
              .addBox(-1.75F, -1.2F, -4.8F, 3.5F, 2.0F, 0.8F), PartPose.ZERO);
        yawPart.addOrReplaceChild("accent", CubeListBuilder.create()
              .texOffs(10, 26)
              .addBox(-4.6F, -1.2F, -1.8F, 0.6F, 2.4F, 3.6F)
              .texOffs(10, 26)
              .addBox(4.0F, -1.2F, -1.8F, 0.6F, 2.4F, 3.6F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    public void setupAnim(float headYaw, float headPitch) {
        yaw.yRot = headYaw;
        yaw.xRot = headPitch;
    }

    public void setupIdleScan(float ageInTicks) {
        yaw.yRot = Mth.sin(ageInTicks * 0.025F) * 0.9F;
        yaw.xRot = Mth.sin(ageInTicks * 0.013F) * 0.12F - 0.05F;
        metal.z = 0.0F;
        barrels.z = 0.0F;
    }

    public void setupRecoil(float kick) {
        metal.z = -kick * 0.45F;
        barrels.z = -kick * 1.0F;
    }

    public void render(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int accentColor) {
        metal.render(poseStack, buffer, packedLight, packedOverlay, 0xFFFFFFFF);
        yaw.getChild("eye").render(poseStack, buffer, 0xF000F0, packedOverlay, 0xFFFFFFFF);
        yaw.getChild("accent").render(poseStack, buffer, packedLight, packedOverlay, accentColor);
    }
}
