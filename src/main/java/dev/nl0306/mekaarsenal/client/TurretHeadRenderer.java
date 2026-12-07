package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.turret.AbstractTurretBlockEntity;
import dev.nl0306.mekaarsenal.content.turret.ChemicalTurretBlockEntity;
import dev.nl0306.mekaarsenal.content.turret.FlakTurretBlockEntity;
import dev.nl0306.mekaarsenal.content.turret.LaserTurretBlockEntity;
import dev.nl0306.mekaarsenal.content.turret.ResonanceTurretBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class TurretHeadRenderer implements BlockEntityRenderer<AbstractTurretBlockEntity> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MekaArsenal.MODID, "textures/entity/turret_head.png");

    private final TurretHeadModel model = new TurretHeadModel();

    public TurretHeadRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(AbstractTurretBlockEntity blockEntity, float partialTick, PoseStack poseStack,
          MultiBufferSource buffer, int packedLight, int packedOverlay) {
        float age = (blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() : 0L) + partialTick;
        if (blockEntity.hasTarget()) {
            model.setupAnim(blockEntity.getHeadYaw(partialTick), blockEntity.getHeadPitch(partialTick));
        } else {
            model.setupIdleScan(age);
        }
        long now = blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() : 0L;
        float sinceShot = now - blockEntity.getLastFireGameTime() + partialTick;
        float recoil = sinceShot < 10.0F ? (float) Math.exp(-sinceShot * 0.5F) : 0.0F;
        model.setupRecoil(recoil);
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.75D, 0.5D);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        model.render(poseStack, vertexConsumer, packedLight, packedOverlay, accentColor(blockEntity));
        poseStack.popPose();
    }

    private int accentColor(AbstractTurretBlockEntity blockEntity) {
        if (blockEntity instanceof LaserTurretBlockEntity) {
            return 0xFFFF5C7A;
        }
        if (blockEntity instanceof ChemicalTurretBlockEntity) {
            return 0xFF4CE27E;
        }
        if (blockEntity instanceof ResonanceTurretBlockEntity) {
            return 0xFFC868FF;
        }
        if (blockEntity instanceof FlakTurretBlockEntity) {
            return 0xFFFFB300;
        }
        return 0xFFFFFFFF;
    }
}
