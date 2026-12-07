package dev.nl0306.mekaarsenal.content.weapon;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class AttachmentItem extends Item {

    private final WeaponAttachments.Slot slot;

    public AttachmentItem(WeaponAttachments.Slot slot, Properties properties) {
        super(properties);
        this.slot = slot;
    }

    public WeaponAttachments.Slot getSlot() {
        return slot;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.mekaarsenal.attachment." + slot.id + ".desc")
              .withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("tooltip.mekaarsenal.attachment.hint")
              .withStyle(ChatFormatting.DARK_GRAY));
    }
}
