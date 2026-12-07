package dev.nl0306.mekaarsenal.content.grenade;

import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SmokeGrenadeItem extends Item {

    private final boolean large;

    public SmokeGrenadeItem(boolean large, Properties properties) {
        super(properties);
        this.large = large;
    }

    public boolean isLarge() {
        return large;
    }

    public static boolean isChemical(ItemStack stack) {
        return stack.getOrDefault(MekaArsenalDataComponents.CHEMICAL_CHARGE.get(), false);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player,
          @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW,
              SoundSource.PLAYERS, 0.6F, 0.7F);
        if (!level.isClientSide) {
            GrenadeEntity grenade = new GrenadeEntity(level, player, stack);
            grenade.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.1F, 0.6F);
            level.addFreshEntity(grenade);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
          @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable(isChemical(stack)
              ? "tooltip.mekaarsenal.grenade.chemical" : "tooltip.mekaarsenal.grenade." + (large ? "large" : "small"))
              .withStyle(isChemical(stack) ? ChatFormatting.GREEN : ChatFormatting.GRAY));
    }
}
