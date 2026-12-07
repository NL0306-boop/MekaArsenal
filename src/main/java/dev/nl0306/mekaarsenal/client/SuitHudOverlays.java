package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.suit.ModuleShoulderRockets;
import dev.nl0306.mekaarsenal.content.suit.ModuleWristBlades;
import dev.nl0306.mekaarsenal.content.suit.SuitSetHelper;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = MekaArsenal.MODID, value = Dist.CLIENT)
public final class SuitHudOverlays {

    private static final ResourceLocation BLADE_TEXTURE =
          ResourceLocation.fromNamespaceAndPath(MekaArsenal.MODID, "textures/entity/energy_blade.png");

    private SuitHudOverlays() {
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !event.getItemStack().isEmpty()) {
            return;
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!ModuleWristBlades.isActive(chest)) {
            return;
        }
        int color = ModuleWristBlades.getBladeColor(chest);
        int rgba = (color & 0x00FFFFFF) | 0x8C000000;
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        float side = event.getHand() == net.minecraft.world.InteractionHand.OFF_HAND ? -0.14F : 0.14F;
        poseStack.translate(side, -0.42F, -0.12F);
        poseStack.scale(0.09F, 0.95F, 0.09F);
        MultiBufferSource buffer = event.getMultiBufferSource();
        var vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(BLADE_TEXTURE, false));
        var pose = poseStack.last();
        float u0 = 0.0F;
        float u1 = 1.0F;
        vc.addVertex(pose.pose(), -1.0F, 0.0F, 0.0F).setColor(rgba).setUv(u0, 0.0F)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose.pose(), 1.0F, 0.0F, 0.0F).setColor(rgba).setUv(u1, 0.0F)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose.pose(), 1.0F, 1.0F, 0.0F).setColor(rgba).setUv(u1, 1.0F)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose.pose(), -1.0F, 1.0F, 0.0F).setColor(rgba).setUv(u0, 1.0F)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        poseStack.popPose();
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        IModule<ModuleShoulderRockets> module =
              IModuleHelper.INSTANCE.getIfEnabled(chest, MekaArsenalModules.SHOULDER_ROCKETS);
        if (module == null || !SuitSetHelper.hasFullMekaSuit(player)) {
            return;
        }
        boolean lock = minecraft.crosshairPickEntity instanceof LivingEntity living
              && living.isAlive() && living != player;
        GuiGraphics gui = event.getGuiGraphics();
        int cx = gui.guiWidth() / 2;
        int cy = gui.guiHeight() / 2;
        int color = lock ? 0xFF67E8F9 : 0x90FFFFFF;
        int offset = 10;
        int len = 6;
        int t = 1;
        gui.fill(cx - offset, cy - offset, cx - offset + t, cy - offset + len, color);
        gui.fill(cx - offset, cy - offset, cx - offset + len, cy - offset + t, color);
        gui.fill(cx + offset - t, cy - offset, cx + offset, cy - offset + len, color);
        gui.fill(cx + offset - len, cy - offset, cx + offset, cy - offset + t, color);
        gui.fill(cx - offset, cy + offset - len, cx - offset + t, cy + offset, color);
        gui.fill(cx - offset, cy + offset - t, cx - offset + len, cy + offset, color);
        gui.fill(cx + offset - t, cy + offset - len, cx + offset, cy + offset, color);
        gui.fill(cx + offset - len, cy + offset - t, cx + offset, cy + offset, color);
        if (lock) {
            gui.fill(cx - 1, cy - 1, cx + 1, cy + 1, color);
        }
    }
}
