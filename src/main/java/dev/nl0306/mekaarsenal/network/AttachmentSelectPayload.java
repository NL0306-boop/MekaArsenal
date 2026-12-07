package dev.nl0306.mekaarsenal.network;

import dev.nl0306.mekaarsenal.content.weapon.AttachmentItem;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.content.weapon.WeaponAttachments;
import dev.nl0306.mekaarsenal.registries.MekaArsenalSounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public record AttachmentSelectPayload(int slot) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<AttachmentSelectPayload> TYPE =
          new CustomPacketPayload.Type<>(dev.nl0306.mekaarsenal.MekaArsenal.id("attachment_select"));

    public static final StreamCodec<ByteBuf, AttachmentSelectPayload> STREAM_CODEC =
          StreamCodec.composite(ByteBufCodecs.VAR_INT, AttachmentSelectPayload::slot, AttachmentSelectPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AttachmentSelectPayload payload, ServerPlayer player) {
        ItemStack weapon = player.getMainHandItem();
        if (!(weapon.getItem() instanceof ItemEnergyWeapon)
              || payload.slot() < 0 || payload.slot() >= WeaponAttachments.Slot.values().length) {
            return;
        }
        WeaponAttachments.Slot slot = WeaponAttachments.Slot.values()[payload.slot()];
        if (weapon.getItem() instanceof dev.nl0306.mekaarsenal.content.weapon.RailgunItem && slot != WeaponAttachments.Slot.LONG_SCOPE) {
            return;
        }
        if (WeaponAttachments.has(weapon, slot)) {
            WeaponAttachments.toggle(weapon, slot);
            player.getInventory().placeItemBackInInventory(WeaponAttachments.icon(slot));
            player.level().playSound(null, player.blockPosition(),
                  MekaArsenalSounds.WEAPON_REMOVE.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
            player.displayClientMessage(Component.translatable("msg.mekaarsenal.attachment.removed", slot.displayName()), true);
        } else {
            Inventory inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack candidate = inventory.getItem(i);
                if (candidate.getItem() instanceof AttachmentItem attachment && attachment.getSlot() == slot) {
                    WeaponAttachments.toggle(weapon, slot);
                    candidate.shrink(1);
                    player.level().playSound(null, player.blockPosition(),
                          MekaArsenalSounds.WEAPON_INSERT.get(), SoundSource.PLAYERS, 0.9F, 1.15F);
                    player.displayClientMessage(Component.translatable("msg.mekaarsenal.attachment.installed",
                          slot.displayName()), true);
                    return;
                }
            }
            player.displayClientMessage(Component.translatable("msg.mekaarsenal.attachment.missing",
                  slot.displayName()), true);
        }
    }
}
