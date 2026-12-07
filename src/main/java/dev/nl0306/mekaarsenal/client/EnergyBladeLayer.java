package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.suit.ModuleWristBlades;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class EnergyBladeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private static final ResourceLocation TEXTURE =
          ResourceLocation.fromNamespaceAndPath(MekaArsenal.MODID, "textures/entity/energy_blade.png");

    public EnergyBladeLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
          float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!ModuleWristBlades.isActive(chest)) {
            return;
        }
        int color = ModuleWristBlades.getBladeColor(chest);
        int rgba = (color & 0x00FFFFFF) | 0xB4000000;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE, false));
        renderBlade(vc, poseStack, getParentModel().rightArm, 2.6F, rgba);
        renderBlade(vc, poseStack, getParentModel().leftArm, -2.6F, rgba);
    }

    private static void renderBlade(VertexConsumer vc, PoseStack poseStack, ModelPart arm, float outwardX, int rgba) {
        poseStack.pushPose();
        arm.translateAndRotate(poseStack);
        PoseStack.Pose pose = poseStack.last();
        float base = 10.5F;
        float tip = 27.0F;
        float halfWidth = 1.15F;
        float u0 = 0.0F;
        float u1 = 1.0F;
        float v0 = 0.0F;
        float v1 = 1.0F;
        plane(vc, pose, outwardX - halfWidth, outwardX + halfWidth, base, tip, 0.0F, 0.0F, u0, v0, u1, v1, rgba);
        plane(vc, pose, outwardX - halfWidth, outwardX + halfWidth, base, tip, 0.0F, 0.0F, u0, v1, u1, v0, rgba);
        planeZ(vc, pose, outwardX, base, tip, -halfWidth, halfWidth, u0, v0, u1, v1, rgba);
        planeZ(vc, pose, outwardX, base, tip, -halfWidth, halfWidth, u0, v1, u1, v0, rgba);
        poseStack.popPose();
    }

    private static void plane(VertexConsumer vc, PoseStack.Pose pose, float x1, float x2, float yBase, float yTip,
          float z1, float z2, float u0, float v0, float u1, float v1, int rgba) {
        vc.addVertex(pose.pose(), x1, yBase, z1).setColor(rgba).setUv(u0, v0)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose.pose(), x2, yBase, z1).setColor(rgba).setUv(u1, v0)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose.pose(), x2, yTip, z2).setColor(rgba).setUv(u1, v1)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose.pose(), x1, yTip, z2).setColor(rgba).setUv(u0, v1)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static void planeZ(VertexConsumer vc, PoseStack.Pose pose, float x, float yBase, float yTip,
          float z1, float z2, float u0, float v0, float u1, float v1, int rgba) {
        vc.addVertex(pose.pose(), x, yBase, z1).setColor(rgba).setUv(u0, v0)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 1.0F, 0.0F, 0.0F);
        vc.addVertex(pose.pose(), x, yBase, z2).setColor(rgba).setUv(u1, v0)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 1.0F, 0.0F, 0.0F);
        vc.addVertex(pose.pose(), x, yTip, z2).setColor(rgba).setUv(u1, v1)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 1.0F, 0.0F, 0.0F);
        vc.addVertex(pose.pose(), x, yTip, z1).setColor(rgba).setUv(u0, v1)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 1.0F, 0.0F, 0.0F);
    }
}
