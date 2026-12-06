package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.content.weapon.WeaponAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = MekaArsenal.MODID, value = Dist.CLIENT)
public final class LaserSightRenderer {

    private LaserSightRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.BLOCK) {
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof ItemEnergyWeapon)) {
            return;
        }
        if (!WeaponAttachments.has(player.getMainHandItem(), WeaponAttachments.Slot.LASER)) {
            return;
        }
        if (!MekaArsenalClient.AIM_KEY.isDown()) {
            return;
        }
        Vec3 eye = player.getEyePosition(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        Vec3 dir = player.getViewVector(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        Vec3 muzzle = eye.add(dir.scale(0.85)).subtract(0, 0.12, 0);
        Vec3 end = ((BlockHitResult) mc.hitResult).getLocation();
        if (end.distanceToSqr(muzzle) < 1.0) {
            return;
        }
        PoseStack poseStack = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        VertexConsumer lines = buffer.getBuffer(RenderType.lines());
        line(lines, poseStack, muzzle, end, 1.0F, 0.15F, 0.15F, 0.7F);
        buffer.endBatch(RenderType.lines());
        poseStack.popPose();
    }

    private static void line(VertexConsumer buffer, PoseStack pose, Vec3 from, Vec3 to,
          float r, float g, float b, float a) {
        var normal = new net.minecraft.world.phys.Vec3(0, 1, 0);
        var entry = pose.last();
        buffer.addVertex(entry.pose(), (float) from.x, (float) from.y, (float) from.z)
              .setColor(r, g, b, a)
              .setNormal(entry, (float) normal.x, (float) normal.y, (float) normal.z);
        buffer.addVertex(entry.pose(), (float) to.x, (float) to.y, (float) to.z)
              .setColor(r, g, b, a)
              .setNormal(entry, (float) normal.x, (float) normal.y, (float) normal.z);
    }
}
