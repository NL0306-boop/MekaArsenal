package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class AmmoCanisterItem extends Item {

    public enum Type {
        POLONIUM(ChatFormatting.GREEN),
        YELLOWCAKE(ChatFormatting.YELLOW),
        INCENDIARY(ChatFormatting.GOLD),
        CRYO(ChatFormatting.AQUA),
        EXPLOSIVE(ChatFormatting.RED),
        POISON(ChatFormatting.DARK_GREEN),
        ACID(ChatFormatting.LIGHT_PURPLE);

        public final ChatFormatting color;

        Type(ChatFormatting color) {
            this.color = color;
        }
    }

    public static final int MAX_DOSES = 8;

    private final Type type;

    public AmmoCanisterItem(Type type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    public static int getDoses(ItemStack stack) {
        Integer doses = stack.get(MekaArsenalDataComponents.DOSES.get());
        return doses == null ? 0 : doses;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int doses = getDoses(stack);
        if (doses > 0) {
            tooltip.add(Component.translatable("tooltip.mekaarsenal.canister.doses", doses, MAX_DOSES)
                  .withStyle(type.color));
        } else {
            tooltip.add(Component.translatable("tooltip.mekaarsenal.canister.empty")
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
        return switch (type) {
            case POLONIUM -> 0x66FF44;
            case YELLOWCAKE -> 0xE8D44D;
            case INCENDIARY -> 0xFF8820;
            case CRYO -> 0x66D9FF;
            case EXPLOSIVE -> 0xFF4040;
            case POISON -> 0x44AA44;
            case ACID -> 0xC070E0;
        };
    }
}
