package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import net.minecraft.client.model.PlayerModel;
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

public class EnergyShieldLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private static final ResourceLocation TEXTURE =
          ResourceLocation.fromNamespaceAndPath(MekaArsenal.MODID, "textures/misc/energy_shield.png");
    private static final long VISIBLE_TICKS = 12;
    private static final Map<UUID, Long> LAST_HURT = new HashMap<>();

    public EnergyShieldLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
          float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!MekaArsenalConfig.SHOW_BARRIER_VISUAL.get()) {
            return;
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        IModule<?> barrier = IModuleHelper.INSTANCE.getIfEnabled(chest, MekaArsenalModules.BARRIER_UNIT);
        if (barrier == null) {
            LAST_HURT.remove(player.getUUID());
            return;
        }
        long now = player.level().getGameTime();
        if (player.hurtTime > 0) {
            LAST_HURT.put(player.getUUID(), now);
        }
        Long lastHurt = LAST_HURT.get(player.getUUID());
        if (lastHurt == null) {
            return;
        }
        long age = now - lastHurt;
        if (age > VISIBLE_TICKS) {
            LAST_HURT.remove(player.getUUID());
            return;
        }
        float fade = 1.0F - age / (float) VISIBLE_TICKS;
        float pulse = 0.75F + 0.25F * (float) Math.sin((ageInTicks + age) * 0.6);
        int alpha = (int) (0.55F * fade * pulse * 255.0F);
        int rgba = 0x66E8FF | (alpha << 24);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE, false));
        float halfWidth = 0.55F;
        float height = 2.2F;
        renderCube(vc, poseStack, -halfWidth, halfWidth, 0.0F, height, -halfWidth, halfWidth, rgba);
    }

    private static void renderCube(VertexConsumer vc, PoseStack poseStack,
          float x0, float x1, float y0, float y1, float z0, float z1, int rgba) {
        PoseStack.Pose pose = poseStack.last();
        face(vc, pose, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, rgba);
        face(vc, pose, x1, y0, z1, x0, y0, z1, x0, y1, z1, x1, y1, z1, rgba);
        face(vc, pose, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, rgba);
        face(vc, pose, x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1, rgba);
        face(vc, pose, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, rgba);
        face(vc, pose, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, rgba);
    }

    private static void face(VertexConsumer vc, PoseStack.Pose pose,
          float ax, float ay, float az, float bx, float by, float bz,
          float cx, float cy, float cz, float dx, float dy, float dz, int rgba) {
        vc.addVertex(pose.pose(), ax, ay, az).setColor(rgba).setUv(0.0F, 0.0F)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose.pose(), bx, by, bz).setColor(rgba).setUv(1.0F, 0.0F)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose.pose(), cx, cy, cz).setColor(rgba).setUv(1.0F, 1.0F)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose.pose(), dx, dy, dz).setColor(rgba).setUv(0.0F, 1.0F)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
