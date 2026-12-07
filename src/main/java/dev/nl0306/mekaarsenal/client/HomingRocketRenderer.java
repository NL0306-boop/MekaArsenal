package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.nl0306.mekaarsenal.content.grenade.HomingRocketEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class HomingRocketRenderer extends EntityRenderer<HomingRocketEntity> {

    private static final float BASE_SCALE = 1.5F;

    private final ItemRenderer itemRenderer;
    private final boolean fullBright;

    public HomingRocketRenderer(EntityRendererProvider.Context context, boolean fullBright) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.fullBright = fullBright;
    }

    @Override
    public void render(HomingRocketEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
          MultiBufferSource buffer, int packedLight) {
        ItemStack stack = entity.getItem();
        if (stack.isEmpty()) {
            return;
        }
        int ticks = entity.tickCount;
        boolean deploying = entity.isDeploying();
        poseStack.pushPose();
        Vector3f direction;
        if (deploying) {
            direction = new Vector3f(0.0F, 1.0F, 0.0F);
            float deployProgress = Math.min(1.0F, (ticks + partialTick) / (float) HomingRocketEntity.DEPLOY_TICKS);
            float scale = BASE_SCALE * (0.55F + 0.45F * deployProgress);
            poseStack.mulPose(Axis.YP.rotationDegrees((ticks + partialTick) * 60.0F));
            poseStack.scale(scale, scale, scale);
        } else {
            var motion = entity.getDeltaMovement();
            direction = motion.lengthSqr() < 1.0E-6 ? new Vector3f(0.0F, 1.0F, 0.0F) : motion.normalize().toVector3f();
            poseStack.scale(BASE_SCALE, BASE_SCALE, BASE_SCALE);
        }
        Quaternionf alignment = new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), direction);
        poseStack.mulPose(alignment);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        BakedModel model = itemRenderer.getModel(stack, entity.level(), null, 0);
        int light = fullBright ? LightTexture.FULL_BRIGHT : packedLight;
        itemRenderer.render(stack, ItemDisplayContext.GROUND, false, poseStack, buffer, light,
              OverlayTexture.NO_OVERLAY, model);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public net.minecraft.resources.ResourceLocation getTextureLocation(HomingRocketEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
