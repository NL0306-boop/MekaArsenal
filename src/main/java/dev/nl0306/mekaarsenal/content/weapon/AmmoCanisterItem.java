package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class AmmoCanisterItem extends Item {

    public static final int MAX_WEAPON_DOSES = 8;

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

    public static AmmoCanisterItem.Type getLoadedType(ItemStack weapon) {
        AmmoCanisterItem.Type type = weapon.get(MekaArsenalDataComponents.AMMO_TYPE.get());
        return type == null ? null : type;
    }

    public static int getLoadedDoses(ItemStack weapon) {
        return getLoadedType(weapon) == null ? 0 : getDoses(weapon);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack canister = player.getItemInHand(hand);
        int doses = getDoses(canister);
        if (doses <= 0) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("msg.mekaarsenal.canister.empty"), true);
            }
            return InteractionResultHolder.fail(canister);
        }
        ItemStack weapon = findWeapon(player);
        if (weapon.isEmpty()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("msg.mekaarsenal.canister.no_weapon"), true);
            }
            return InteractionResultHolder.fail(canister);
        }
        if (!level.isClientSide) {
            AmmoCanisterItem.Type loaded = getLoadedType(weapon);
            int loadedDoses = getLoadedDoses(weapon);
            if (loaded != null && loaded != type) {
                loadedDoses = 0;
            }
            int space = MAX_WEAPON_DOSES - loadedDoses;
            if (space <= 0) {
                player.displayClientMessage(Component.translatable("msg.mekaarsenal.canister.full"), true);
                return InteractionResultHolder.fail(canister);
            }
            int moved = Math.min(space, doses);
            weapon.set(MekaArsenalDataComponents.AMMO_TYPE.get(), type);
            weapon.set(MekaArsenalDataComponents.DOSES.get(), loadedDoses + moved);
            int left = doses - moved;
            if (left <= 0) {
                canister.remove(MekaArsenalDataComponents.DOSES.get());
            } else {
                canister.set(MekaArsenalDataComponents.DOSES.get(), left);
            }
            player.displayClientMessage(Component.translatable("msg.mekaarsenal.canister.loaded",
                  canister.getHoverName(), moved, loadedDoses + moved), true);
            player.swing(InteractionHand.MAIN_HAND, true);
            level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.PLAYERS, 0.7F, 1.35F);
        }
        return InteractionResultHolder.sidedSuccess(canister, level.isClientSide());
    }

    private static ItemStack findWeapon(Player player) {
        if (player.getOffhandItem().getItem() instanceof ItemEnergyWeapon) {
            return player.getOffhandItem();
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (candidate.getItem() instanceof ItemEnergyWeapon) {
                return candidate;
            }
        }
        return ItemStack.EMPTY;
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
        tooltip.add(Component.translatable("tooltip.mekaarsenal.canister.load_hint").withStyle(ChatFormatting.DARK_GRAY));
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
