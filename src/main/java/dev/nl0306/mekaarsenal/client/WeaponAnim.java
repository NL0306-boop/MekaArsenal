package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.weapon.AmmoCanisterItem;
import dev.nl0306.mekaarsenal.content.weapon.GaussShotgunItem;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.content.weapon.MinigunItem;
import dev.nl0306.mekaarsenal.content.weapon.PlasmaRifleItem;
import dev.nl0306.mekaarsenal.content.weapon.RailgunItem;
import dev.nl0306.mekaarsenal.content.weapon.WeaponAttachments;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.registries.MekaArsenalSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.entity.ItemRenderer;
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
    private static final float INSERT_TICKS = 14.0F;
    private static final float REMOVE_TICKS = 12.0F;
    private static final float MAG_INSERT_TICKS = 18.0F;
    private static final float MAG_REMOVE_TICKS = 16.0F;
    private static final float REACH_TICKS = 26.0F;
    private static final float HAND_TAIL = 10.0F;
    private static final Vec3 POCKET = new Vec3(0.44, -0.60, 0.16);
    private static final Vec3 ELBOW = new Vec3(0.58, -0.26, 0.46);

    private static final int MODE_NONE = 0;
    private static final int MODE_INSERT = 1;
    private static final int MODE_REMOVE = 2;
    private static final int MODE_RECHARGE = 3;
    private static final int MODE_ATTACH = 4;
    private static final int MODE_DETACH = 5;

    private static long shotTime = Long.MIN_VALUE;
    private static long equipTime = Long.MIN_VALUE;
    private static long reloadTime = Long.MIN_VALUE;
    private static long animTime = Long.MIN_VALUE;
    private static int animMode = MODE_NONE;
    private static ItemStack animStack = ItemStack.EMPTY;
    private static boolean animMag;
    private static java.util.List<String> lastAttachments = null;
    private static float ads;
    private static boolean wasOnCooldown;
    private static boolean hadWeapon;
    private static int lastDoses = -1;
    private static long lastChemAmount = -1L;
    private static boolean lastHadAmmo;
    private static int lastAmmoKind = 0;
    private static float swayYaw;
    private static float swayPitch;
    private static float lastYaw;
    private static float lastPitch;
    private static float spinSpeed;
    private static float spinAngle;
    private static boolean wasUsingMinigun;

    private WeaponAnim() {
    }

    public static float minigunBarrelAngle() {
        Minecraft mc = Minecraft.getInstance();
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        return spinAngle + spinSpeed * partial;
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
            detectAttachments(held, mc.level.getGameTime());
        } else {
            lastAttachments = null;
        }
        if (hasWeapon != hadWeapon) {
            equipTime = mc.level.getGameTime();
            hadWeapon = hasWeapon;
        }
        boolean usingMinigun = player.isUsingItem() && player.getUseItem().getItem() instanceof MinigunItem;
        if (usingMinigun) {
            spinSpeed = Math.min(spinSpeed + 2.2F, 26.0F);
        } else {
            spinSpeed = Math.max(spinSpeed - 1.6F, 0.0F);
        }
        if (spinSpeed > 0.0F || wasUsingMinigun) {
            spinAngle += spinSpeed;
            if (spinAngle > 360.0F * 4096.0F) {
                spinAngle %= 360.0F;
            }
        }
        wasUsingMinigun = usingMinigun;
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
        int kind = chemAmount > 0 ? 2 : (doses > 0 ? 1 : 0);
        boolean grew = (lastDoses >= 0 && doses > lastDoses)
              || (lastChemAmount >= 0 && chemAmount > lastChemAmount)
              || (hasAmmo && !lastHadAmmo);
        boolean shrank = lastHadAmmo && !hasAmmo;
        if (grew) {
            animMode = lastHadAmmo ? MODE_RECHARGE : MODE_INSERT;
            animTime = gameTime;
            animStack = animStackFor(kind, held);
            animMag = kind == 2;
            playUiSound(MekaArsenalSounds.WEAPON_INSERT.get(), 1.0F);
            reloadTime = gameTime;
        } else if (shrank) {
            animMode = MODE_REMOVE;
            animTime = gameTime;
            animStack = animStackFor(lastAmmoKind, held);
            animMag = lastAmmoKind == 2;
            playUiSound(MekaArsenalSounds.WEAPON_REMOVE.get(), 1.0F);
        }
        lastDoses = doses;
        lastChemAmount = chemAmount;
        lastHadAmmo = hasAmmo;
        lastAmmoKind = kind;
    }

    private static void detectAttachments(ItemStack held, long gameTime) {
        java.util.List<String> cur = held.getOrDefault(MekaArsenalDataComponents.ATTACHMENTS.get(), java.util.List.of());
        if (lastAttachments != null && !cur.equals(lastAttachments)) {
            boolean added = cur.size() > lastAttachments.size();
            WeaponAttachments.Slot changed = null;
            for (String id : added ? cur : lastAttachments) {
                if (added ? !lastAttachments.contains(id) : !cur.contains(id)) {
                    changed = WeaponAttachments.byId(id);
                    break;
                }
            }
            if (changed != null) {
                animMode = added ? MODE_ATTACH : MODE_DETACH;
                animTime = gameTime;
                animStack = new ItemStack(WeaponAttachments.itemOf(changed));
                animMag = false;
                playUiSound(added ? MekaArsenalSounds.WEAPON_INSERT.get() : MekaArsenalSounds.WEAPON_REMOVE.get(), 1.35F);
            }
        }
        lastAttachments = cur;
    }

    private static ItemStack animStackFor(int kind, ItemStack weapon) {
        if (kind == 2) {
            return new ItemStack(MekaArsenalItems.CHEMICAL_CARTRIDGE.get());
        }
        if (kind == 1) {
            AmmoCanisterItem.Type type = AmmoCanisterItem.getLoadedType(weapon);
            Item item = type == null ? null : ItemEnergyWeapon.canisterItemOf(type);
            return item == null ? ItemStack.EMPTY : new ItemStack(item);
        }
        return ItemStack.EMPTY;
    }

    private static void playUiSound(SoundEvent sound, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch));
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND
              || !(event.getItemStack().getItem() instanceof ItemEnergyWeapon weapon)) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        boolean usingRailgunCharge = player != null && player.isUsingItem()
              && player.getUseItem().getItem() instanceof RailgunItem;
        boolean usingMinigun = player != null && player.isUsingItem()
              && player.getUseItem().getItem() instanceof MinigunItem;
        if (player == null || (player.isUsingItem() && !usingMinigun && !usingRailgunCharge)) {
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

        float tAnim = animTime == Long.MIN_VALUE ? 999.0F : now - animTime;
        boolean inserting = animMode == MODE_INSERT
              && tAnim < (animMag ? MAG_INSERT_TICKS + HAND_TAIL : INSERT_TICKS + HAND_TAIL);
        boolean removing = animMode == MODE_REMOVE
              && tAnim < (animMag ? MAG_REMOVE_TICKS + HAND_TAIL : REMOVE_TICKS + HAND_TAIL);
        boolean ejecting = animMode == MODE_RECHARGE && tRel >= 0.0F && tRel < 10.0F && !animStack.isEmpty();
        boolean mounting = animMode == MODE_ATTACH && tAnim < REACH_TICKS;
        boolean detaching = animMode == MODE_DETACH && tAnim < REACH_TICKS;

        boolean aiming = MekaArsenalClient.AIM_KEY.isDown() && !player.isSprinting() && !reloading && !inserting
              && !removing && !mounting && !detaching && !usingMinigun;
        ads = Mth.lerp(0.24F, ads, aiming ? 1.0F : 0.0F);

        float tShot = shotTime == Long.MIN_VALUE ? 999.0F : now - shotTime;
        float kick = recoil(tShot) * recoilStrength(weapon);
        float kickMul = 1.0F - 0.5F * ads;

        float tEquip = equipTime == Long.MIN_VALUE ? 999.0F : now - equipTime;
        float draw = 1.0F - Mth.clamp(tEquip / 7.0F, 0.0F, 1.0F);
        draw *= draw;

        boolean sprinting = player.isSprinting() && !aiming && !reloading && !usingMinigun;
        float sprint = sprinting ? 1.0F : 0.0F;

        float charge = 0.0F;
        if (usingRailgunCharge) {
            int elapsed = player.getUseItem().getUseDuration(player) - player.getUseItemRemainingTicks();
            charge = Mth.clamp(elapsed / (float) MekaArsenalConfig.RAILGUN_CHARGE_TICKS.get(), 0.0F, 1.0F);
        }

        float insertPose = 0.0F;
        if (inserting) {
            float main = animMag ? MAG_INSERT_TICKS : INSERT_TICKS;
            float x = Mth.clamp(tAnim / main, 0.0F, 1.0F);
            insertPose = Mth.sin(x * (float) Math.PI) * (1.0F - 0.4F * x);
        } else if (removing) {
            float main = animMag ? MAG_REMOVE_TICKS : REMOVE_TICKS;
            float x = Mth.clamp(tAnim / main, 0.0F, 1.0F);
            insertPose = Mth.sin(x * (float) Math.PI);
        } else if (mounting || detaching) {
            float x = Mth.clamp(tAnim / REACH_TICKS, 0.0F, 1.0F);
            insertPose = Mth.sin(x * (float) Math.PI) * 0.35F;
        }

        float spinPose = usingMinigun ? 0.55F + spinSpeed * 0.012F : 0.0F;

        float age = now + partialTick;
        float tremble = charge > 0.65F ? (charge - 0.65F) / 0.35F * Mth.sin(age * 2.3F) * 1.4F : 0.0F;
        float speed = (float) player.getDeltaMovement().horizontalDistance();
        float walkAmp = Math.min(1.0F, speed * 5.0F) * (1.0F - 0.8F * ads) * (1.0F - rel);
        float bobX = (Mth.sin(age * 0.55F) * 0.008F + Mth.cos(age * 0.34F) * 0.005F) * walkAmp;
        float bobY = (Mth.cos(age * 0.47F) * 0.008F) * walkAmp;
        float breathe = Mth.sin(age * 0.045F) * 0.0025F * (1.0F - ads);

        float idleSway = (1.0F - 0.85F * ads) * (1.0F - rel) * (1.0F - 0.6F * insertPose)
              * (1.0F - 0.75F * charge);
        PoseStack pose = event.getPoseStack();
        pose.translate(
              (swayYaw * 1.6F + bobX) * idleSway + rel * 0.06F + sprint * 0.05F + insertPose * 0.10F
                    - 0.055F * charge,
              (swayPitch * 1.6F + bobY + breathe) * idleSway - kick * 0.004F * kickMul
                    - draw * 0.45F - rel * 0.18F - sprint * 0.10F - insertPose * 0.06F - spinPose * 0.05F
                    + 0.02F * charge,
              kick * 0.09F * kickMul - draw * 0.2F + rel * 0.10F + sprint * 0.06F - insertPose * 0.05F
                    + 0.11F * charge);
        pose.mulPose(Axis.XP.rotationDegrees(
              kick * 8.0F * kickMul - swayPitch * 24.0F * idleSway + draw * 30.0F
                    - rel * 46.0F + sprint * 22.0F - insertPose * 18.0F + spinPose * 12.0F
                    + charge * 7.0F + tremble));
        pose.mulPose(Axis.ZP.rotationDegrees(
              swayYaw * 26.0F * idleSway + kick * 2.0F * kickMul - rel * 24.0F + sprint * 14.0F
                    - insertPose * 26.0F + tremble * 0.6F));
        pose.mulPose(Axis.YP.rotationDegrees(
              -swayYaw * 14.0F * idleSway - rel * 30.0F + sprint * 18.0F - insertPose * 24.0F
                    - tremble * 0.8F));
        pose.translate(-0.26F * ads, 0.06F * ads, -0.20F * ads);
        pose.scale(1.0F + 0.12F * ads, 1.0F + 0.12F * ads, 1.0F + 0.12F * ads);

        renderHandAnim(event, pose, player, tAnim, inserting, removing, ejecting, tRel, mounting, detaching);

        if (!reloading && !inserting && !removing && !mounting && !detaching) {
            renderAttachments(event, pose, player, weapon);
            renderMuzzleFlash(event, pose, weapon, tShot);
        }
    }

    private static void renderHandAnim(RenderHandEvent event, PoseStack pose, LocalPlayer player,
          float tAnim, boolean inserting, boolean removing, boolean ejecting, float tRel,
          boolean mounting, boolean detaching) {
        ItemStack stack = animStack;
        if (stack.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ItemRenderer itemRenderer = mc.getItemRenderer();

        Vec3 handPos = null;
        Vec3 itemPos = null;
        float itemScale = 0.45F;
        float itemYaw = 180.0F;
        float itemTilt = 0.0F;

        if (mounting || detaching) {
            Vec3 mount = mountPointOf(stack);
            float scale = mountScaleOf(stack);
            float x = Mth.clamp(tAnim / REACH_TICKS, 0.0F, 1.0F);
            if (mounting) {
                if (x < 0.22F) {
                    handPos = lerpV(POCKET, POCKET.add(0.02, -0.04, 0.05), smooth(x / 0.22F));
                } else if (x < 0.70F) {
                    float e = smooth((x - 0.22F) / 0.48F);
                    float lift = Mth.sin(e * (float) Math.PI) * 0.10F;
                    Vec3 p = lerpV(POCKET, mount.add(0.0, 0.015, 0.0), e).add(0.0, lift, 0.0);
                    handPos = p;
                    itemPos = p.add(0.0, -0.03, -0.085);
                    itemScale = scale;
                    itemYaw = 180.0F + Mth.sin(e * (float) Math.PI) * 25.0F;
                    itemTilt = -16.0F + 16.0F * e;
                } else {
                    float e = smooth((x - 0.70F) / 0.30F);
                    handPos = lerpV(mount.add(0.0, 0.015, 0.0), POCKET, e);
                    itemPos = mount;
                    itemScale = scale;
                }
            } else {
                if (x < 0.28F) {
                    handPos = lerpV(POCKET, mount, smooth(x / 0.28F));
                    itemPos = mount;
                    itemScale = scale;
                } else if (x < 0.34F) {
                    float e = smooth((x - 0.28F) / 0.06F);
                    Vec3 p = mount.add(0.0, 0.035 * e, 0.05 * e);
                    handPos = p;
                    itemPos = p.add(0.0, -0.03, -0.085);
                    itemScale = scale;
                    itemYaw = 180.0F - 20.0F * e;
                    itemTilt = 14.0F * e;
                } else {
                    float e = smooth((x - 0.34F) / 0.66F);
                    handPos = lerpV(mount.add(0.0, 0.035, 0.05), POCKET, e);
                    float hide = Mth.clamp((e - 0.82F) / 0.18F, 0.0F, 1.0F);
                    if (hide < 0.98F) {
                        itemPos = handPos.add(0.0, -0.03 + 0.05 * hide, -0.085 + 0.07 * hide);
                        itemScale = scale * (1.0F - 0.55F * hide);
                        itemYaw = 180.0F + 55.0F * e;
                        itemTilt = 14.0F - 34.0F * e;
                    }
                }
            }
        } else if (inserting) {
            float main = animMag ? MAG_INSERT_TICKS : INSERT_TICKS;
            float x = Mth.clamp(tAnim / main, 0.0F, 1.0F);
            float ease = x * x * (3.0F - 2.0F * x);
            if (animMag) {
                float shown = x < 0.8F ? ease / 0.8F : 1.0F + Mth.sin((x - 0.8F) / 0.2F * (float) Math.PI) * 0.06F;
                itemPos = new Vec3(0.34, -0.52, 0.10).lerp(new Vec3(0.115, -0.015, -0.17), shown);
                itemYaw = 150.0F * (1.0F - shown);
                itemTilt = -55.0F * (1.0F - shown);
                itemScale = 0.55F;
            } else {
                float shown = x < 0.72F ? ease / 0.72F : 1.0F;
                itemPos = new Vec3(0.40, -0.46, 0.06).lerp(new Vec3(0.16, -0.05, -0.20), shown);
                itemYaw = 180.0F + 140.0F * (1.0F - shown);
                itemTilt = 60.0F * (1.0F - shown) + Mth.sin(shown * 3.14F) * 20.0F;
                itemScale = 0.5F;
            }
            if (tAnim <= main) {
                handPos = itemPos.add(0.07, -0.085, 0.105);
            } else {
                float tail = smooth((tAnim - main) / HAND_TAIL);
                handPos = lerpV(itemPos.add(0.07, -0.085, 0.105), POCKET, tail);
            }
        } else if (removing) {
            float total = (animMag ? MAG_REMOVE_TICKS : REMOVE_TICKS) + HAND_TAIL;
            float x = Mth.clamp(tAnim / total, 0.0F, 1.0F);
            Vec3 from = animMag ? new Vec3(0.115, -0.015, -0.17) : new Vec3(0.16, -0.05, -0.20);
            itemScale = animMag ? 0.55F : 0.5F;
            if (x < 0.30F) {
                handPos = lerpV(POCKET, from.add(0.06, -0.09, 0.10), smooth(x / 0.30F));
                itemPos = from;
                itemYaw = animMag ? 0.0F : 40.0F;
                itemTilt = animMag ? 0.0F : -50.0F;
            } else {
                float e = smooth((x - 0.30F) / 0.70F);
                handPos = lerpV(from.add(0.06, -0.09, 0.10), POCKET, e);
                float hide = Mth.clamp((e - 0.80F) / 0.20F, 0.0F, 1.0F);
                if (hide < 0.98F) {
                    itemPos = handPos.add(0.0, -0.02 + 0.06 * hide, -0.07 + 0.08 * hide);
                    itemScale *= 1.0F - 0.55F * hide;
                    itemYaw = animMag ? 90.0F * e : 40.0F + 160.0F * e;
                    itemTilt = animMag ? -45.0F * e : -50.0F * e;
                }
            }
        } else if (ejecting) {
            float x = Mth.clamp(tRel / 10.0F, 0.0F, 1.0F);
            itemPos = new Vec3(0.24 + 0.20 * x, -0.10 - 0.42 * x * x, -0.16 + 0.10 * x);
            itemYaw = 90.0F * x;
            itemTilt = 160.0F * x;
            itemScale = 0.45F;
        }

        if (handPos != null) {
            renderForearm(event, player, handPos);
        }
        if (itemPos != null) {
            pose.pushPose();
            pose.translate(itemPos.x, itemPos.y, itemPos.z);
            pose.mulPose(Axis.YP.rotationDegrees(itemYaw));
            pose.mulPose(Axis.ZP.rotationDegrees(itemTilt));
            pose.scale(itemScale, itemScale, itemScale);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, event.getPackedLight(),
                  OverlayTexture.NO_OVERLAY, pose, event.getMultiBufferSource(), player.level(), 0);
            pose.popPose();
        }
    }

    private static Vec3 mountPointOf(ItemStack stack) {
        Item item = stack.getItem();
        if (item == MekaArsenalItems.ATTACHMENT_OPTIC.get()) {
            return new Vec3(0.005, 0.13, -0.22);
        }
        if (item == MekaArsenalItems.ATTACHMENT_LASER.get()) {
            return new Vec3(0.02, -0.055, -0.24);
        }
        if (item == MekaArsenalItems.ATTACHMENT_ACCELERATOR.get()) {
            return new Vec3(0.03, -0.035, -0.12);
        }
        return new Vec3(0.045, 0.09, -0.155);
    }

    private static float mountScaleOf(ItemStack stack) {
        Item item = stack.getItem();
        if (item == MekaArsenalItems.ATTACHMENT_OPTIC.get()) {
            return 0.55F;
        }
        if (item == MekaArsenalItems.ATTACHMENT_LASER.get()) {
            return 0.4F;
        }
        if (item == MekaArsenalItems.ATTACHMENT_ACCELERATOR.get()) {
            return 0.45F;
        }
        return 0.38F;
    }

    private static void renderForearm(RenderHandEvent event, LocalPlayer player, Vec3 handPos) {
        Minecraft mc = Minecraft.getInstance();
        ResourceLocation tex = mc.getSkinManager().getInsecureSkin(player.getGameProfile()).texture();
        Vec3 back = ELBOW.subtract(handPos);
        double dist = back.length();
        if (dist < 1.0E-4) {
            return;
        }
        back = back.scale(1.0 / dist);
        Vec3 u = back.cross(new Vec3(0.0, 1.0, 0.0));
        if (u.lengthSqr() < 1.0E-4) {
            u = new Vec3(1.0, 0.0, 0.0);
        }
        u = u.normalize();
        Vec3 v = back.cross(u).normalize();
        float h = 0.125F;
        float len = (float) Math.min(dist * 1.15F, 0.78F);
        Vec3 wrist = handPos;
        Vec3 elbow = handPos.add(back.scale(len));

        VertexConsumer buf = event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(tex));
        PoseStack.Pose entry = event.getPoseStack().last();
        int light = event.getPackedLight();
        Vec3 negBack = back.scale(-1.0);

        face(buf, entry,
              wrist.add(u.scale(-h)).add(v.scale(-h)),
              wrist.add(u.scale(h)).add(v.scale(-h)),
              wrist.add(u.scale(h)).add(v.scale(h)),
              wrist.add(u.scale(-h)).add(v.scale(h)),
              negBack, 48, 20, 52, 24, light);
        face(buf, entry,
              elbow.add(u.scale(-h)).add(v.scale(-h)),
              elbow.add(u.scale(h)).add(v.scale(-h)),
              elbow.add(u.scale(h)).add(v.scale(h)),
              elbow.add(u.scale(-h)).add(v.scale(h)),
              back, 44, 16, 48, 20, light);
        sideFace(buf, entry, elbow, wrist, u, v, h, 1, 0, 52, 20, 56, 32, light);
        sideFace(buf, entry, elbow, wrist, u, v, h, -1, 0, 40, 20, 44, 32, light);
        sideFace(buf, entry, elbow, wrist, u, v, h, 0, 1, 48, 20, 52, 32, light);
        sideFace(buf, entry, elbow, wrist, u, v, h, 0, -1, 44, 20, 48, 32, light);
    }

    private static void sideFace(VertexConsumer buf, PoseStack.Pose entry,
          Vec3 elbow, Vec3 wrist, Vec3 u, Vec3 v, float h,
          int sU, int sV, float tu0, float tv0, float tu1, float tv1, int light) {
        Vec3 offset = u.scale(h * sU).add(v.scale(h * sV));
        Vec3 normal = sU != 0 ? u.scale(sU) : v.scale(sV);
        Vec3 tangent = sU != 0 ? v : u;
        Vec3 e0 = elbow.add(offset).add(tangent.scale(-h));
        Vec3 e1 = elbow.add(offset).add(tangent.scale(h));
        Vec3 w1 = wrist.add(offset).add(tangent.scale(h));
        Vec3 w0 = wrist.add(offset).add(tangent.scale(-h));
        face(buf, entry, e0, e1, w1, w0, normal, tu0, tv0, tu1, tv1, light);
    }

    private static void face(VertexConsumer buf, PoseStack.Pose entry,
          Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 normal,
          float u0, float v0, float u1, float v1, int light) {
        vertex(buf, entry, a, u0, v0, normal, light);
        vertex(buf, entry, b, u1, v0, normal, light);
        vertex(buf, entry, c, u1, v1, normal, light);
        vertex(buf, entry, d, u0, v1, normal, light);
    }

    private static void vertex(VertexConsumer buf, PoseStack.Pose entry, Vec3 p,
          float u, float v, Vec3 n, int light) {
        buf.addVertex(entry, (float) p.x, (float) p.y, (float) p.z)
              .setColor(255, 255, 255, 255)
              .setUv(u / 64.0F, v / 64.0F)
              .setOverlay(OverlayTexture.NO_OVERLAY)
              .setLight(light)
              .setNormal(entry, (float) n.x, (float) n.y, (float) n.z);
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    private static Vec3 lerpV(Vec3 a, Vec3 b, float t) {
        return new Vec3(Mth.lerp(t, a.x, b.x), Mth.lerp(t, a.y, b.y), Mth.lerp(t, a.z, b.z));
    }

    private static void renderAttachments(RenderHandEvent event, PoseStack pose, LocalPlayer player,
          ItemEnergyWeapon weapon) {
        if (weapon instanceof RailgunItem) {
            if (WeaponAttachments.has(event.getItemStack(), WeaponAttachments.Slot.LONG_SCOPE)) {
                Minecraft mcLong = Minecraft.getInstance();
                pose.pushPose();
                pose.translate(0.005F, 0.13F, -0.22F);
                pose.mulPose(Axis.YP.rotationDegrees(180.0F));
                pose.scale(0.55F, 0.55F, 0.55F);
                mcLong.getItemRenderer().renderStatic(WeaponAttachments.icon(WeaponAttachments.Slot.LONG_SCOPE),
                      ItemDisplayContext.FIXED, event.getPackedLight(), OverlayTexture.NO_OVERLAY, pose,
                      event.getMultiBufferSource(), player.level(), 0);
                pose.popPose();
            }
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        if (WeaponAttachments.has(event.getItemStack(), WeaponAttachments.Slot.COLLIMATOR)) {
            pose.pushPose();
            pose.translate(0.045F, 0.09F, -0.155F);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            pose.scale(0.38F, 0.38F, 0.38F);
            itemRenderer.renderStatic(WeaponAttachments.icon(WeaponAttachments.Slot.COLLIMATOR),
                  ItemDisplayContext.FIXED, event.getPackedLight(), OverlayTexture.NO_OVERLAY, pose,
                  event.getMultiBufferSource(), player.level(), 0);
            pose.popPose();
        }
        if (WeaponAttachments.has(event.getItemStack(), WeaponAttachments.Slot.OPTIC)) {
            pose.pushPose();
            pose.translate(0.005F, 0.13F, -0.22F);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            pose.scale(0.55F, 0.55F, 0.55F);
            itemRenderer.renderStatic(WeaponAttachments.icon(WeaponAttachments.Slot.OPTIC),
                  ItemDisplayContext.FIXED, event.getPackedLight(), OverlayTexture.NO_OVERLAY, pose,
                  event.getMultiBufferSource(), player.level(), 0);
            pose.popPose();
        }
        if (WeaponAttachments.has(event.getItemStack(), WeaponAttachments.Slot.LASER)) {
            pose.pushPose();
            pose.translate(0.02F, -0.055F, -0.24F);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            pose.scale(0.4F, 0.4F, 0.4F);
            itemRenderer.renderStatic(WeaponAttachments.icon(WeaponAttachments.Slot.LASER),
                  ItemDisplayContext.FIXED, event.getPackedLight(), OverlayTexture.NO_OVERLAY, pose,
                  event.getMultiBufferSource(), player.level(), 0);
            pose.popPose();
        }
        if (WeaponAttachments.has(event.getItemStack(), WeaponAttachments.Slot.ACCELERATOR)) {
            pose.pushPose();
            pose.translate(0.03F, -0.035F, -0.12F);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            pose.scale(0.45F, 0.45F, 0.45F);
            itemRenderer.renderStatic(WeaponAttachments.icon(WeaponAttachments.Slot.ACCELERATOR),
                  ItemDisplayContext.FIXED, event.getPackedLight(), OverlayTexture.NO_OVERLAY, pose,
                  event.getMultiBufferSource(), player.level(), 0);
            pose.popPose();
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
        if (weapon instanceof MinigunItem) {
            return 0.35F;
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
