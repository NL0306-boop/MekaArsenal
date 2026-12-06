package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class PoloniumCanisterItem extends Item {

    public static final int MAX_DOSES = 8;

    public PoloniumCanisterItem(Properties properties) {
        super(properties);
    }

    public static int getDoses(ItemStack stack) {
        Integer doses = stack.get(MekaArsenalDataComponents.DOSES.get());
        return doses == null ? 0 : doses;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int doses = getDoses(stack);
        if (doses > 0) {
            tooltip.add(Component.translatable("tooltip.mekaarsenal.polonium_canister.doses", doses, MAX_DOSES)
                  .withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.translatable("tooltip.mekaarsenal.polonium_canister.empty")
                  .withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getDoses(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getDoses(stack) / MAX_DOSES);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x66FF44;
    }
}
