package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.weapon.GaussShotgunItem;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.content.weapon.PlasmaRifleItem;
import dev.nl0306.mekaarsenal.content.weapon.RailgunItem;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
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

    private static final float RELOAD_TICKS = 50.0F;

    private static long shotTime = Long.MIN_VALUE;
    private static long equipTime = Long.MIN_VALUE;
    private static long reloadTime = Long.MIN_VALUE;
    private static float ads;
    private static boolean wasOnCooldown;
    private static boolean hadWeapon;
    private static int lastDoses = -1;
    private static long lastChemAmount = -1L;
    private static boolean lastHadAmmo;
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
            detectReload(held, mc.level.getGameTime());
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

    private static void detectReload(ItemStack held, long gameTime) {
        int doses = held.getOrDefault(MekaArsenalDataComponents.DOSES.get(), 0);
        long chemAmount = ItemEnergyWeapon.getLoadedChemical(held).getAmount();
        boolean hasAmmo = doses > 0 || chemAmount > 0;
        boolean grew = (lastDoses >= 0 && doses > lastDoses)
              || (lastChemAmount >= 0 && chemAmount > lastChemAmount)
              || (hasAmmo && !lastHadAmmo);
        if (grew) {
            reloadTime = gameTime;
        }
        lastDoses = doses;
        lastChemAmount = chemAmount;
        lastHadAmmo = hasAmmo;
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

        float tRel = reloadTime == Long.MIN_VALUE ? 999.0F : now - reloadTime;
        float rel = 0.0F;
        if (tRel < RELOAD_TICKS) {
            float x = tRel / RELOAD_TICKS;
            float rise = Mth.clamp(x / 0.30F, 0.0F, 1.0F);
            float fall = 1.0F - Mth.clamp((x - 0.76F) / 0.24F, 0.0F, 1.0F);
            rel = Math.min(rise, fall);
            rel = rel * rel * (3.0F - 2.0F * rel);
        }
        boolean reloading = rel > 0.01F;

        boolean aiming = MekaArsenalClient.AIM_KEY.isDown() && !player.isSprinting() && !reloading;
        ads = Mth.lerp(0.24F, ads, aiming ? 1.0F : 0.0F);

        float tShot = shotTime == Long.MIN_VALUE ? 999.0F : now - shotTime;
        float kick = recoil(tShot) * recoilStrength(weapon);
        float kickMul = 1.0F - 0.5F * ads;

        float tEquip = equipTime == Long.MIN_VALUE ? 999.0F : now - equipTime;
        float draw = 1.0F - Mth.clamp(tEquip / 7.0F, 0.0F, 1.0F);
        draw *= draw;

        boolean sprinting = player.isSprinting() && !aiming && !reloading;
        float sprint = sprinting ? 1.0F : 0.0F;

        float age = now + partialTick;
        float speed = (float) player.getDeltaMovement().horizontalDistance();
        float walkAmp = Math.min(1.0F, speed * 5.0F) * (1.0F - 0.8F * ads) * (1.0F - rel);
        float bobX = (Mth.sin(age * 0.55F) * 0.008F + Mth.cos(age * 0.34F) * 0.005F) * walkAmp;
        float bobY = (Mth.cos(age * 0.47F) * 0.008F) * walkAmp;
        float breathe = Mth.sin(age * 0.045F) * 0.0025F * (1.0F - ads);

        float idleSway = (1.0F - 0.85F * ads) * (1.0F - rel);
        PoseStack pose = event.getPoseStack();
        pose.translate(
              (swayYaw * 1.6F + bobX) * idleSway + rel * 0.06F + sprint * 0.05F,
              (swayPitch * 1.6F + bobY + breathe) * idleSway - kick * 0.004F * kickMul
                    - draw * 0.45F - rel * 0.18F - sprint * 0.10F,
              kick * 0.09F * kickMul - draw * 0.2F + rel * 0.10F + sprint * 0.06F);
        pose.mulPose(Axis.XP.rotationDegrees(
              kick * 8.0F * kickMul - swayPitch * 24.0F * idleSway + draw * 30.0F
                    - rel * 46.0F + sprint * 22.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(
              swayYaw * 26.0F * idleSway + kick * 2.0F * kickMul - rel * 24.0F + sprint * 14.0F));
        pose.mulPose(Axis.YP.rotationDegrees(
              -swayYaw * 14.0F * idleSway - rel * 30.0F + sprint * 18.0F));
        pose.translate(-0.26F * ads, 0.06F * ads, -0.20F * ads);
        pose.scale(1.0F + 0.12F * ads, 1.0F + 0.12F * ads, 1.0F + 0.12F * ads);

        if (!reloading) {
            renderMuzzleFlash(event, pose, weapon, tShot);
        }
    }

    private static float recoil(float tShot) {
        float peak = 1.6F;
        float duration = 5.5F;
        if (tShot < 0.0F || tShot > duration) {
            return 0.0F;
        }
        if (tShot < peak) {
            float x = tShot / peak;
            return x * x;
        }
        float x = (tShot - peak) / (duration - peak);
        return 1.0F - x * (2.0F - x);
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
