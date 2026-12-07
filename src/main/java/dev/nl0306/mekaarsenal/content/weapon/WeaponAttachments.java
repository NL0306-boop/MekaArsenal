package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class WeaponAttachments {

    public enum Slot {
        OPTIC("optic"),
        COLLIMATOR("collimator"),
        LASER("laser"),
        ACCELERATOR("accelerator"),
        LONG_SCOPE("long_scope");

        public final String id;

        Slot(String id) {
            this.id = id;
        }

        public Component displayName() {
            return Component.translatable("attachment.mekaarsenal." + id);
        }
    }

    private WeaponAttachments() {
    }

    public static boolean has(ItemStack weapon, Slot slot) {
        List<String> list = weapon.get(MekaArsenalDataComponents.ATTACHMENTS.get());
        return list != null && list.contains(slot.id);
    }

    public static void toggle(ItemStack weapon, Slot slot) {
        List<String> list = new ArrayList<>(weapon.getOrDefault(MekaArsenalDataComponents.ATTACHMENTS.get(), List.of()));
        if (list.contains(slot.id)) {
            list.remove(slot.id);
        } else {
            list.add(slot.id);
        }
        if (list.isEmpty()) {
            weapon.remove(MekaArsenalDataComponents.ATTACHMENTS.get());
        } else {
            weapon.set(MekaArsenalDataComponents.ATTACHMENTS.get(), List.copyOf(list));
        }
    }

    public static ItemStack icon(Slot slot) {
        return new ItemStack(itemOf(slot));
    }

    public static Item itemOf(Slot slot) {
        return switch (slot) {
            case OPTIC -> MekaArsenalItems.ATTACHMENT_OPTIC.get();
            case COLLIMATOR -> MekaArsenalItems.ATTACHMENT_COLLIMATOR.get();
            case LASER -> MekaArsenalItems.ATTACHMENT_LASER.get();
            case ACCELERATOR -> MekaArsenalItems.ATTACHMENT_ACCELERATOR.get();
            case LONG_SCOPE -> MekaArsenalItems.ATTACHMENT_LONG_SCOPE.get();
        };
    }

    public static float damageBonus(ItemStack weapon) {
        return has(weapon, Slot.ACCELERATOR) ? 1.25F : 1.0F;
    }

    public static void appendTooltips(ItemStack stack, List<Component> tooltip) {
        List<String> list = stack.getOrDefault(MekaArsenalDataComponents.ATTACHMENTS.get(), List.of());
        if (list.isEmpty()) {
            return;
        }
        tooltip.add(Component.translatable("tooltip.mekaarsenal.attachments.header").withStyle(ChatFormatting.DARK_GRAY));
        for (String id : list) {
            Slot slot = byId(id);
            if (slot != null) {
                tooltip.add(Component.literal("+ ").withStyle(ChatFormatting.GOLD)
                      .append(slot.displayName()).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    public static Slot byId(String id) {
        for (Slot slot : Slot.values()) {
            if (slot.id.equals(id)) {
                return slot;
            }
        }
        return null;
    }
}
