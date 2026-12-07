package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;

public class MinigunRenderer extends BlockEntityWithoutLevelRenderer {

    public static final MinigunRenderer INSTANCE = new MinigunRenderer();

    private MinigunRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
          int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        BakedModel barrels = resolvePartModel(stack, 2);
        if (barrels == null || context == ItemDisplayContext.GUI || context == ItemDisplayContext.GROUND
              || context == ItemDisplayContext.FIXED) {
            BakedModel full = resolvePartModel(stack, 0);
            if (full != null) {
                itemRenderer.render(stack, context, isLeftHand(context), pose, buffers, light, overlay, full);
            }
            return;
        }
        BakedModel body = resolvePartModel(stack, 1);
        boolean leftHand = isLeftHand(context);
        if (body != null) {
            pose.pushPose();
            body.applyTransform(context, pose, leftHand);
            pose.translate(-0.5F, -0.5F, -0.5F);
            renderModel(itemRenderer, body, stack, light, overlay, pose, buffers);
            pose.popPose();
        }
        if (barrels != null) {
            pose.pushPose();
            barrels.applyTransform(context, pose, leftHand);
            pose.translate(-0.5F, -0.5F, -0.5F);
            pose.mulPose(Axis.XP.rotationDegrees(WeaponAnim.minigunBarrelAngle()));
            renderModel(itemRenderer, barrels, stack, light, overlay, pose, buffers);
            pose.popPose();
        }
    }

    private void renderModel(ItemRenderer itemRenderer, BakedModel model, ItemStack stack, int light, int overlay,
          PoseStack pose, MultiBufferSource buffers) {
        VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(buffers, Sheets.cutoutBlockSheet(), true, stack.hasFoil());
        itemRenderer.renderModelLists(model, stack, light, overlay, pose, consumer);
    }

    private static boolean isLeftHand(ItemDisplayContext context) {
        return context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
              || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    }

    private static BakedModel resolvePartModel(ItemStack stack, int part) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        ItemStack probe = stack.copy();
        probe.set(MekaArsenalDataComponents.PART_MODEL.get(), part);
        return mc.getItemRenderer().getModel(probe, mc.level, null, 0);
    }
}
