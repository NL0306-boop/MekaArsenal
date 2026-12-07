package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import java.util.List;
import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class ChemicalCartridgeItem extends Item {

    public ChemicalCartridgeItem(Properties properties) {
        super(properties);
    }

    public static long getCapacity() {
        return MekaArsenalConfig.CARTRIDGE_CAPACITY.get();
    }

    public static ChemicalStack getContent(ItemStack stack) {
        ChemicalStack content = stack.get(MekaArsenalDataComponents.CHEMICAL_CONTENT.get());
        return content == null ? ChemicalStack.EMPTY : content;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        IChemicalHandler handler = level.getCapability(Capabilities.CHEMICAL.block(), context.getClickedPos(), context.getClickedFace());
        if (handler == null) {
            return InteractionResult.PASS;
        }
        return tryFillFromHandler(context.getItemInHand(), level, context.getClickedPos(), player, handler);
    }

    public static InteractionResult tryFillFromHandler(ItemStack stack, Level level, BlockPos pos, Player player, IChemicalHandler handler) {
        boolean simulate = level.isClientSide;
        ChemicalStack current = getContent(stack);
        long space = getCapacity() - current.getAmount();
        if (space <= 0) {
            if (!simulate) {
                player.displayClientMessage(Component.translatable("tooltip.mekaarsenal.cartridge.full"), true);
            }
            return InteractionResult.FAIL;
        }
        for (int tank = 0; tank < handler.getChemicalTanks(); tank++) {
            ChemicalStack inTank = handler.getChemicalInTank(tank);
            if (inTank.isEmpty() || inTank.getAmount() <= 0) {
                continue;
            }
            if (!current.isEmpty() && !ChemicalStack.isSameChemical(current, inTank)) {
                if (!simulate) {
                    player.displayClientMessage(Component.translatable("tooltip.mekaarsenal.cartridge.mixed"), true);
                }
                return InteractionResult.FAIL;
            }
            ChemicalStack extracted = handler.extractChemical(tank, space, simulate ? Action.SIMULATE : Action.EXECUTE);
            if (extracted.isEmpty() || extracted.getAmount() <= 0) {
                continue;
            }
            if (!simulate) {
                stack.set(MekaArsenalDataComponents.CHEMICAL_CONTENT.get(),
                      current.isEmpty() ? extracted : current.copyWithAmount(current.getAmount() + extracted.getAmount()));
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.6F, 1.3F);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    public static AmmoCanisterItem.Type effectOf(ChemicalStack content) {
        return ChemicalAmmoMapping.effectOf(content);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ChemicalStack content = getContent(stack);
        if (content.isEmpty() || content.getAmount() <= 0) {
            tooltip.add(Component.translatable("tooltip.mekaarsenal.cartridge.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        AmmoCanisterItem.Type effect = effectOf(content);
        tooltip.add(Component.translatable("tooltip.mekaarsenal.cartridge.filled", content.getTextComponent(),
              content.getAmount(), getCapacity()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.mekaarsenal.cartridge.effect",
              Component.translatable("ammo.mekaarsenal." + effect.name().toLowerCase())).withStyle(effect.color));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getContent(stack).getAmount() > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getContent(stack).getAmount() / (float) getCapacity());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x35C35C;
    }
}
