package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nl0306.mekaarsenal.network.BeamPayload;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

public final class BeamRenderer {

    private static final int TTL_TICKS = 10;
    private static final int SIDES = 8;
    private static final float GLOW_RADIUS = 0.085F;
    private static final float CORE_RADIUS = 0.028F;

    private record ActiveBeam(Vec3 from, Vec3 to, int color, long createdAt) {
    }

    private static final List<ActiveBeam> BEAMS = new ArrayList<>();

    private BeamRenderer() {
    }

    public static void addBeam(BeamPayload payload) {
        BEAMS.add(new ActiveBeam(payload.from(), payload.to(), payload.color(), currentGameTime()));
    }

    public static void render(RenderLevelStageEvent event) {
        if (BEAMS.isEmpty()) {
            return;
        }
        pruneExpired();
        if (BEAMS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) {
            BEAMS.clear();
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        VertexConsumer buffer = mc.renderBuffers().bufferSource().getBuffer(RenderType.lightning());
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (ActiveBeam beam : BEAMS) {
            float age = (level.getGameTime() - beam.createdAt()) + partialTick;
            float life = Mth.clamp(1.0F - age / TTL_TICKS, 0.0F, 1.0F);
            drawBeam(poseStack, buffer, beam.from(), beam.to(), beam.color(), life, age);
        }
        poseStack.popPose();
        mc.renderBuffers().bufferSource().endBatch(RenderType.lightning());
    }

    private static void pruneExpired() {
        Iterator<ActiveBeam> it = BEAMS.iterator();
        long now = currentGameTime();
        while (it.hasNext()) {
            if (now - it.next().createdAt() > TTL_TICKS) {
                it.remove();
            }
        }
    }

    private static long currentGameTime() {
        Level level = Minecraft.getInstance().level;
        return level == null ? 0L : level.getGameTime();
    }

    private static void drawBeam(PoseStack poseStack, VertexConsumer buffer, Vec3 from, Vec3 to, int color,
          float life, float age) {
        Vec3 delta = to.subtract(from);
        double length = delta.length();
        if (length < 0.05 || life <= 0.0F) {
            return;
        }
        Vec3 dir = delta.scale(1.0 / length);
        Vec3 helper = Math.abs(dir.y) > 0.9 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 u = dir.cross(helper).normalize();
        Vec3 v = dir.cross(u).normalize();

        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        float pulse = 1.0F + 0.16F * Mth.sin(age * 2.6F);
        float glowAlpha = 0.42F * life;
        float coreAlpha = 0.95F * life * (0.86F + 0.14F * Mth.sin(age * 8.0F));
        float coreR = Math.min(1.0F, r * 0.35F + 0.65F);
        float coreG = Math.min(1.0F, g * 0.35F + 0.65F);
        float coreB = Math.min(1.0F, b * 0.35F + 0.65F);

        drawPrism(poseStack, buffer, from, dir, u, v, length, GLOW_RADIUS * pulse, r, g, b, glowAlpha);
        drawPrism(poseStack, buffer, from, dir, u, v, length, CORE_RADIUS, coreR, coreG, coreB, coreAlpha);
        drawFlare(poseStack, buffer, from, dir, u, v, color, life, age);
        drawFlare(poseStack, buffer, to, dir.scale(-1.0), u, v, color, life, age);
    }

    private static void drawFlare(PoseStack poseStack, VertexConsumer buffer, Vec3 pos, Vec3 dir, Vec3 u, Vec3 v,
          int color, float life, float age) {
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        float size = (0.16F + 0.3F * (1.0F - life)) * (0.85F + 0.15F * Mth.sin(age * 6.0F));
        float hotAlpha = 0.75F * life;
        float tintAlpha = 0.4F * life;
        drawBillboardCross(poseStack, buffer, pos, u, v, size * 0.55F, 1.0F, 1.0F, 1.0F, hotAlpha);
        drawBillboardCross(poseStack, buffer, pos, u, v, size, r, g, b, tintAlpha);
        drawBillboardCross(poseStack, buffer, pos, u, dir, size * 0.7F, r, g, b, tintAlpha * 0.8F);
    }

    private static void drawBillboardCross(PoseStack poseStack, VertexConsumer buffer, Vec3 pos, Vec3 u, Vec3 v,
          float size, float r, float g, float b, float alpha) {
        if (alpha <= 0.0F) {
            return;
        }
        Vec3 eu = u.scale(size);
        Vec3 ev = v.scale(size);
        quad(poseStack, buffer, pos, eu, ev, r, g, b, alpha);
        quad(poseStack, buffer, pos, eu.scale(-1.0), ev, r, g, b, alpha);
    }

    private static void quad(PoseStack poseStack, VertexConsumer buffer, Vec3 center, Vec3 eu, Vec3 ev,
          float r, float g, float b, float alpha) {
        PoseStack.Pose pose = poseStack.last();
        vertex(buffer, pose, center.subtract(eu).subtract(ev), r, g, b, alpha);
        vertex(buffer, pose, center.add(eu).subtract(ev), r, g, b, alpha);
        vertex(buffer, pose, center.add(eu).add(ev), r, g, b, alpha);
        vertex(buffer, pose, center.subtract(eu).add(ev), r, g, b, alpha);
    }

    private static void drawPrism(PoseStack poseStack, VertexConsumer buffer, Vec3 from, Vec3 dir, Vec3 u, Vec3 v,
          double length, float radius, float r, float g, float b, float alpha) {
        PoseStack.Pose pose = poseStack.last();
        Vec3[] prevRing = ring(from, dir, u, v, radius, SIDES);
        for (int segment = 1; segment <= SIDES; segment++) {
            double t = length * segment / SIDES;
            Vec3[] ring = ring(from.add(dir.scale(t)), dir, u, v, radius, SIDES);
            for (int i = 0; i < SIDES; i++) {
                Vec3 a = prevRing[i];
                Vec3 c = ring[i];
                Vec3 d = ring[(i + 1) % SIDES];
                Vec3 e = prevRing[(i + 1) % SIDES];
                vertex(buffer, pose, a, r, g, b, alpha);
                vertex(buffer, pose, c, r, g, b, alpha);
                vertex(buffer, pose, d, r, g, b, alpha);
                vertex(buffer, pose, e, r, g, b, alpha);
            }
            prevRing = ring;
        }
    }

    private static Vec3[] ring(Vec3 center, Vec3 dir, Vec3 u, Vec3 v, float radius, int sides) {
        Vec3[] points = new Vec3[sides];
        for (int i = 0; i < sides; i++) {
            double angle = Math.PI * 2.0 * i / sides;
            points[i] = center.add(u.scale(Math.cos(angle) * radius)).add(v.scale(Math.sin(angle) * radius));
        }
        return points;
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, Vec3 pos, float r, float g, float b, float a) {
        buffer.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z).setColor(r, g, b, a);
    }
}
