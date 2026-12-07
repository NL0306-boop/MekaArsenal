package dev.nl0306.mekaarsenal.content.weapon;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class BinocularsItem extends Item {

    public static final float[] ZOOM_STEPS = {3.0F, 6.0F, 12.0F};
    private static int zoomIndex;

    public BinocularsItem(Properties properties) {
        super(properties);
    }

    public static float zoomFactor() {
        return 1.0F / ZOOM_STEPS[zoomIndex];
    }

    public static int zoomIndex() {
        return zoomIndex;
    }

    public static void cycleZoom(int direction) {
        zoomIndex = Math.floorMod(zoomIndex + direction, ZOOM_STEPS.length);
    }

    public static boolean isUsing(Player player) {
        return player != null && player.isUsingItem()
              && player.getUseItem().getItem() instanceof BinocularsItem;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }
}
