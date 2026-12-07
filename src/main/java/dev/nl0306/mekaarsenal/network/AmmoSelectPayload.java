package dev.nl0306.mekaarsenal.network;

import dev.nl0306.mekaarsenal.content.weapon.AmmoCanisterItem;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.registries.MekaArsenalSounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

public record AmmoSelectPayload(String command) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<AmmoSelectPayload> TYPE =
          new CustomPacketPayload.Type<>(dev.nl0306.mekaarsenal.MekaArsenal.id("ammo_select"));

    public static final StreamCodec<ByteBuf, AmmoSelectPayload> STREAM_CODEC =
          StreamCodec.composite(ByteBufCodecs.STRING_UTF8, AmmoSelectPayload::command, AmmoSelectPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AmmoSelectPayload payload, ServerPlayer player) {
        ItemStack weapon = player.getMainHandItem();
        if (!(weapon.getItem() instanceof ItemEnergyWeapon)) {
            return;
        }
        String cmd = payload.command();
        boolean changed = false;
        if (cmd.equals("unload")) {
            changed = ItemEnergyWeapon.unloadChemical(player, weapon);
            if (changed) {
                player.displayClientMessage(Component.translatable("msg.mekaarsenal.weapon.unloaded"), true);
            }
        } else if (cmd.startsWith("canister:")) {
            try {
                AmmoCanisterItem.Type type = AmmoCanisterItem.Type.values()[Integer.parseInt(cmd.substring(9))];
                changed = ItemEnergyWeapon.loadCanister(player, weapon, type);
                if (changed) {
                    player.displayClientMessage(Component.translatable("msg.mekaarsenal.weapon.canister_loaded",
                          Component.translatable("ammo.mekaarsenal." + type.name().toLowerCase())).withStyle(type.color), true);
                }
            } catch (IllegalArgumentException ignored) {
            }
        } else if (cmd.equals("slug")) {
            if (dev.nl0306.mekaarsenal.content.weapon.RailgunItem.getSlugCount(weapon) > 0) {
                changed = dev.nl0306.mekaarsenal.content.weapon.RailgunItem.unloadSlug(player, weapon);
                if (changed) {
                    player.displayClientMessage(Component.translatable("msg.mekaarsenal.slug.unloaded"), true);
                }
            } else {
                changed = dev.nl0306.mekaarsenal.content.weapon.RailgunItem.loadSlug(player, weapon);
                if (changed) {
                    player.displayClientMessage(
                          Component.translatable("msg.mekaarsenal.slug.loaded").withStyle(ChatFormatting.LIGHT_PURPLE), true);
                } else {
                    player.displayClientMessage(Component.translatable("msg.mekaarsenal.slug.none"), true);
                }
            }
        } else if (cmd.startsWith("chem:")) {
            var key = net.minecraft.resources.ResourceLocation.tryParse(cmd.substring(5));
            if (key != null) {
                var chemical = mekanism.api.MekanismAPI.CHEMICAL_REGISTRY.get(key);
                if (chemical != null && !chemical.isEmptyType()) {
                    changed = ItemEnergyWeapon.loadChemical(player, weapon,
                          new mekanism.api.chemical.ChemicalStack(chemical, 1000));
                }
            }
        }
        if (changed) {
            player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            player.level().playSound(null, player.blockPosition(),
                  MekaArsenalSounds.WEAPON_INSERT.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
        }
    }
}
