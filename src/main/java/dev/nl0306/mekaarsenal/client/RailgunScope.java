package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.weapon.RailgunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.nl0306.mekaarsenal.network.MekaArsenalNetwork;
import dev.nl0306.mekaarsenal.network.PronePayload;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.lwjgl.opengl.GL11;

@EventBusSubscriber(modid = MekaArsenal.MODID, value = Dist.CLIENT)
public final class RailgunScope {

    public static final float[] ZOOM_STEPS = {2.0F, 4.0F, 8.0F};
    public static final double THERMAL_RANGE = 64.0;
    private static final int LOCK_HOLD_TICKS = 25;

    private static int zoomIndex;
    private static LivingEntity lockTarget;
    private static long lockTime = Long.MIN_VALUE;
    private static boolean proneActive;

    private static final RenderType THERMAL_MARK = RenderType.create("mekaarsenal_thermal_mark",
          DefaultVertexFormat.POSITION_COLOR_NORMAL,
          com.mojang.blaze3d.vertex.VertexFormat.Mode.LINES, 256, false, false,
          RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_LINES_SHADER)
                .setLineState(new RenderStateShard.LineStateShard(java.util.OptionalDouble.of(2.5)))
                .setDepthTestState(Shards.ALWAYS_DEPTH)
                .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                .createCompositeState(false));

    private static final class Shards extends RenderStateShard {
        private Shards() {
            super("mekaarsenal_shards", () -> {
            }, () -> {
            });
        }

        static final DepthTestStateShard ALWAYS_DEPTH =
              new DepthTestStateShard("mekaarsenal_always", GL11.GL_ALWAYS);
    }

    private RailgunScope() {
    }

    public static boolean isAiming(LocalPlayer player) {
        return player != null && MekaArsenalClient.AIM_KEY.isDown() && !player.isSprinting()
              && player.getMainHandItem().getItem() instanceof RailgunItem;
    }

    public static float zoomFactor() {
        return 1.0F / ZOOM_STEPS[zoomIndex];
    }

    public static LivingEntity lockedTarget() {
        return lockTarget;
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null || !isAiming(player) || event.getScrollDeltaY() == 0) {
            return;
        }
        int dir = event.getScrollDeltaY() > 0 ? 1 : -1;
        zoomIndex = Math.floorMod(zoomIndex + dir, ZOOM_STEPS.length);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        boolean aiming = isAiming(player);

        if (aiming) {
            Entity picked = mc.crosshairPickEntity;
            if (picked instanceof LivingEntity living && living.isAlive() && living != player
                  && !living.isSpectator()) {
                lockTarget = living;
                lockTime = mc.level.getGameTime();
            }
        }
        if (lockTarget != null) {
            long age = mc.level.getGameTime() - lockTime;
            if (age > LOCK_HOLD_TICKS || !lockTarget.isAlive() || lockTarget.isRemoved()
                  || lockTarget.distanceToSqr(player) > THERMAL_RANGE * THERMAL_RANGE) {
                lockTarget = null;
                lockTime = Long.MIN_VALUE;
            }
        }

        boolean wantProne = aiming && player.isShiftKeyDown() && player.onGround()
              && !player.getAbilities().flying;
        if (wantProne != proneActive) {
            proneActive = wantProne;
            player.setForcedPose(wantProne ? Pose.SWIMMING : null);
            MekaArsenalNetwork.sendToServer(new PronePayload(wantProne));
        }
    }

    public static Vec3 leadPosition(LocalPlayer viewer) {
        if (lockTarget == null) {
            return null;
        }
        double dist = lockTarget.distanceTo(viewer);
        double flightSeconds = Math.min(2.5, dist / 60.0);
        Vec3 velocity = lockTarget.getDeltaMovement();
        Vec3 base = lockTarget.getEyePosition();
        if (velocity.horizontalDistanceSqr() < 1.0E-4) {
            return base;
        }
        return base.add(velocity.scale(flightSeconds * 20.0));
    }

    @SubscribeEvent
    public static void onRenderThermal(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !isAiming(player)) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        VertexConsumer buffer = mc.renderBuffers().bufferSource().getBuffer(THERMAL_MARK);
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == player || !(entity instanceof LivingEntity living) || !living.isAlive()
                  || living.isSpectator() || living.isInvisible()) {
                continue;
            }
            double dist = living.distanceTo(player);
            if (dist > THERMAL_RANGE) {
                continue;
            }
            float heat = Mth.clamp(1.15F - (float) (dist / THERMAL_RANGE), 0.15F, 1.0F);
            AABB box = living.getBoundingBox().inflate(0.06);
            float r = 0.55F + 0.45F * heat;
            float g = 0.10F + 0.35F * heat * heat;
            float b = 0.05F * heat;
            renderLineBox(poseStack, buffer, box, r, g, b, 0.9F);
        }
        Vec3 lead = leadPosition(player);
        if (lead != null) {
            AABB marker = new AABB(lead, lead).inflate(0.22);
            renderLineBox(poseStack, buffer, marker, 1.0F, 0.65F, 0.1F, 0.95F);
        }
        poseStack.popPose();
        mc.renderBuffers().bufferSource().endBatch(THERMAL_MARK);
    }

    @SubscribeEvent
    public static void onHud(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || mc.screen != null) {
            return;
        }
        if (!isAiming(player)) {
            return;
        }
        GuiGraphics gfx = event.getGuiGraphics();
        int w = gfx.guiWidth();
        int h = gfx.guiHeight();
        int cx = w / 2;
        int cy = h / 2;

        gfx.fillGradient(0, 0, w, cy - 110, 0xA0000608, 0x00000608);
        gfx.fillGradient(0, cy + 110, w, h, 0x00000608, 0xA0000608);

        int frame = 0xFF3FA9F5;
        int len = 26;
        int off = 118;
        gfx.fill(cx - off - len, cy, cx - off, cy + 1, frame);
        gfx.fill(cx + off, cy, cx + off + len, cy + 1, frame);
        gfx.fill(cx, cy - off - len, cx + 1, cy - off, frame);
        gfx.fill(cx, cy + off, cx + 1, cy + off + len, frame);

        gfx.fill(cx - 16, cy, cx + 16, cy + 1, 0xFF67E8F9);
        gfx.fill(cx, cy - 16, cx + 1, cy + 16, 0xFF67E8F9);
        gfx.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFF4040);

        gfx.drawCenteredString(mc.font, "\u00d7" + (int) ZOOM_STEPS[zoomIndex], cx + off + 12, cy - 5, 0xFF67E8F9);
        gfx.drawCenteredString(mc.font, "THERMAL", cx, cy + off + 10, 0xFFFF7A4D);

        if (player.isUsingItem()) {
            float charge = Mth.clamp(
                  1.0F - player.getUseItemRemainingTicks() / (float) dev.nl0306.mekaarsenal.MekaArsenalConfig.RAILGUN_CHARGE_TICKS.get(),
                  0.0F, 1.0F);
            int barW = 70;
            int bx = cx - barW / 2;
            int by = cy + off + 24;
            gfx.fill(bx, by, bx + barW, by + 4, 0xFF12222B);
            gfx.fill(bx, by, bx + (int) (barW * charge), by + 4, charge >= 1.0F ? 0xFFFF4040 : 0xFF67E8F9);
            if (charge >= 1.0F) {
                gfx.drawCenteredString(mc.font, "\u25b2 CHARGED", cx, by + 7, 0xFFFF4040);
            }
        }

        if (lockTarget != null && lockTarget.isAlive()) {
            String name = lockTarget.getName().getString();
            int dist = (int) Math.round(lockTarget.distanceTo(player));
            int heat = (int) Math.round(Mth.clamp(36.0 - dist * 0.3, 4.0, 36.0));
            int ty = cy - off - 30;
            gfx.drawCenteredString(mc.font, "\u25c6 " + name, cx, ty, 0xFFFF7A4D);
            gfx.drawCenteredString(mc.font, dist + "m  +\u00b0" + heat + "C", cx, ty + 11, 0xFFFFB08A);
        }
    }

    private static void renderLineBox(PoseStack pose, VertexConsumer buffer, AABB box,
          float r, float g, float b, float a) {
        float x0 = (float) box.minX;
        float y0 = (float) box.minY;
        float z0 = (float) box.minZ;
        float x1 = (float) box.maxX;
        float y1 = (float) box.maxY;
        float z1 = (float) box.maxZ;
        line(pose, buffer, x0, y0, z0, x1, y0, z0, r, g, b, a);
        line(pose, buffer, x1, y0, z0, x1, y0, z1, r, g, b, a);
        line(pose, buffer, x1, y0, z1, x0, y0, z1, r, g, b, a);
        line(pose, buffer, x0, y0, z1, x0, y0, z0, r, g, b, a);
        line(pose, buffer, x0, y1, z0, x1, y1, z0, r, g, b, a);
        line(pose, buffer, x1, y1, z0, x1, y1, z1, r, g, b, a);
        line(pose, buffer, x1, y1, z1, x0, y1, z1, r, g, b, a);
        line(pose, buffer, x0, y1, z1, x0, y1, z0, r, g, b, a);
        line(pose, buffer, x0, y0, z0, x0, y1, z0, r, g, b, a);
        line(pose, buffer, x1, y0, z0, x1, y1, z0, r, g, b, a);
        line(pose, buffer, x1, y0, z1, x1, y1, z1, r, g, b, a);
        line(pose, buffer, x0, y0, z1, x0, y1, z1, r, g, b, a);
    }

    private static void line(PoseStack pose, VertexConsumer buffer,
          float x0, float y0, float z0, float x1, float y1, float z1,
          float r, float g, float b, float a) {
        var poseEntry = pose.last();
        float dx = x1 - x0;
        float dy = y1 - y0;
        float dz = z1 - z0;
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= len;
        dy /= len;
        dz /= len;
        buffer.addVertex(poseEntry, x0, y0, z0).setColor(r, g, b, a).setNormal(poseEntry, dx, dy, dz);
        buffer.addVertex(poseEntry, x1, y1, z1).setColor(r, g, b, a).setNormal(poseEntry, dx, dy, dz);
    }
}
