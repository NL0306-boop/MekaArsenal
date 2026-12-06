package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.weapon.GaussShotgunItem;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.content.weapon.PlasmaRifleItem;
import dev.nl0306.mekaarsenal.content.weapon.RailgunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = MekaArsenal.MODID, value = Dist.CLIENT)
public final class WeaponAnim {

    private static long shotTime = Long.MIN_VALUE;
    private static long equipTime = Long.MIN_VALUE;
    private static float ads;
    private static boolean wasOnCooldown;
    private static boolean hadWeapon;
    private static float swayYaw;
    private static float swayPitch;
    private static float lastYaw;
    private static float lastPitch;

    private WeaponAnim() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.isPaused()) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        boolean hasWeapon = held.getItem() instanceof ItemEnergyWeapon;
        if (hasWeapon) {
            boolean onCooldown = player.getCooldowns().isOnCooldown(held.getItem());
            if (onCooldown && !wasOnCooldown && player.getCooldowns().getCooldownPercent(held.getItem(), 0.0F) > 0.9F) {
                shotTime = mc.level.getGameTime();
            }
            wasOnCooldown = onCooldown;
        }
        if (hasWeapon != hadWeapon) {
            equipTime = mc.level.getGameTime();
            hadWeapon = hasWeapon;
        }
        float lookYaw = Mth.wrapDegrees(player.getYRot() - lastYaw);
        float lookPitch = player.getXRot() - lastPitch;
        lastYaw = player.getYRot();
        lastPitch = player.getXRot();
        swayYaw = Mth.clamp(swayYaw + lookYaw * 0.004F, -0.045F, 0.045F);
        swayPitch = Mth.clamp(swayPitch + lookPitch * 0.004F, -0.035F, 0.035F);
        swayYaw *= 0.82F;
        swayPitch *= 0.82F;
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND
              || !(event.getItemStack().getItem() instanceof ItemEnergyWeapon weapon)) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isUsingItem()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float partialTick = event.getPartialTick();
        long now = mc.level.getGameTime() + (long) Math.floor(partialTick);

        boolean aiming = MekaArsenalClient.AIM_KEY.isDown() && !player.isSprinting();
        ads = Mth.lerp(0.24F, ads, aiming ? 1.0F : 0.0F);

        float tShot = shotTime == Long.MIN_VALUE ? 999.0F : now - shotTime;
        float recoilStrength = recoilStrength(weapon);
        float kick = tShot < 16.0F ? recoilStrength * (float) Math.exp(-tShot * 0.38F) : 0.0F;
        float kickMul = 1.0F - 0.5F * ads;

        float tEquip = equipTime == Long.MIN_VALUE ? 999.0F : now - equipTime;
        float draw = 1.0F - Mth.clamp(tEquip / 7.0F, 0.0F, 1.0F);
        draw *= draw;

        float age = now + partialTick;
        float speed = (float) player.getDeltaMovement().horizontalDistance();
        float walkAmp = Math.min(1.0F, speed * 5.0F) * (1.0F - 0.8F * ads);
        float bobX = (Mth.sin(age * 0.55F) * 0.008F + Mth.cos(age * 0.34F) * 0.005F) * walkAmp;
        float bobY = (Mth.cos(age * 0.47F) * 0.008F) * walkAmp;
        float breathe = Mth.sin(age * 0.045F) * 0.0025F * (1.0F - ads);

        float idleSway = 1.0F - 0.85F * ads;
        PoseStack pose = event.getPoseStack();
        pose.translate(
              (swayYaw * 1.6F + bobX) * idleSway,
              (swayPitch * 1.6F + bobY + breathe - kick * 0.015F * kickMul - draw * 0.45F),
              kick * 0.17F * kickMul - draw * 0.2F);
        pose.mulPose(Axis.XP.rotationDegrees(kick * 13.0F * kickMul - swayPitch * 24.0F * idleSway + draw * 30.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(swayYaw * 26.0F * idleSway + kick * 3.0F * kickMul));
        pose.mulPose(Axis.YP.rotationDegrees(-swayYaw * 14.0F * idleSway));
        pose.translate(-0.26F * ads, 0.06F * ads, -0.20F * ads);
        pose.scale(1.0F + 0.12F * ads, 1.0F + 0.12F * ads, 1.0F + 0.12F * ads);

        renderMuzzleFlash(event, pose, weapon, tShot);
    }

    private static float recoilStrength(ItemEnergyWeapon weapon) {
        if (weapon instanceof RailgunItem) {
            return 1.15F;
        }
        if (weapon instanceof GaussShotgunItem) {
            return 0.95F;
        }
        if (weapon instanceof PlasmaRifleItem) {
            return 0.55F;
        }
        return 0.7F;
    }

    private static void renderMuzzleFlash(RenderHandEvent event, PoseStack pose, ItemEnergyWeapon weapon, float tShot) {
        float life = 1.0F - Mth.clamp(tShot / 2.4F, 0.0F, 1.0F);
        if (life <= 0.0F) {
            return;
        }
        int color = weapon.getMuzzleColor();
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        VertexConsumer buffer = event.getMultiBufferSource().getBuffer(RenderType.lightning());
        float size = 0.22F * (0.4F + 0.6F * life);
        float len = 0.42F * (0.5F + 0.5F * life);

        pose.pushPose();
        pose.translate(0.44F, 0.08F, -0.52F);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        PoseStack.Pose entry = pose.last();
        quad(buffer, entry,
              new Vec3(-size, -size, 0.0F), new Vec3(size, -size, 0.0F),
              new Vec3(size, size, 0.0F), new Vec3(-size, size, 0.0F),
              1.0F, 1.0F, 1.0F, 0.85F * life);
        quad(buffer, entry,
              new Vec3(0.0F, -size, -size), new Vec3(0.0F, -size, size),
              new Vec3(0.0F, size, size), new Vec3(0.0F, size, -size),
              r, g, b, 0.6F * life);
        quad(buffer, entry,
              new Vec3(-size, 0.0F, -size), new Vec3(size, 0.0F, -size),
              new Vec3(size, 0.0F, size), new Vec3(-size, 0.0F, size),
              r, g, b, 0.6F * life);
        quad(buffer, entry,
              new Vec3(-size * 0.45F, -size * 0.45F, 0.0F), new Vec3(size * 0.45F, -size * 0.45F, -len),
              new Vec3(size * 0.45F, size * 0.45F, -len), new Vec3(-size * 0.45F, size * 0.45F, 0.0F),
              1.0F, 1.0F, 1.0F, 0.9F * life);
        pose.popPose();
    }

    private static void quad(VertexConsumer buffer, PoseStack.Pose pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d,
          float r, float g, float b2, float alpha) {
        vertex(buffer, pose, a, r, g, b2, alpha);
        vertex(buffer, pose, b, r, g, b2, alpha);
        vertex(buffer, pose, c, r, g, b2, alpha);
        vertex(buffer, pose, d, r, g, b2, alpha);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, Vec3 pos,
          float r, float g, float b, float a) {
        buffer.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z).setColor(r, g, b, a);
    }
}
