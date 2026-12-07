package dev.nl0306.mekaarsenal.network;

import dev.nl0306.mekaarsenal.content.suit.ModuleShoulderRockets;
import dev.nl0306.mekaarsenal.content.suit.SuitSetHelper;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import io.netty.buffer.ByteBuf;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record SuitRocketsPayload() implements CustomPacketPayload {

    public static final SuitRocketsPayload INSTANCE = new SuitRocketsPayload();

    public static final CustomPacketPayload.Type<SuitRocketsPayload> TYPE =
          new CustomPacketPayload.Type<>(dev.nl0306.mekaarsenal.MekaArsenal.id("suit_rockets"));

    public static final StreamCodec<ByteBuf, SuitRocketsPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SuitRocketsPayload payload, ServerPlayer player) {
        if (!SuitSetHelper.hasFullMekaSuit(player)) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("msg.mekaarsenal.suit.need_full_set"), true);
            return;
        }
        ItemStack armor = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        IModule<ModuleShoulderRockets> module = IModuleHelper.INSTANCE.getIfEnabled(armor, MekaArsenalModules.SHOULDER_ROCKETS);
        if (module != null) {
            ModuleShoulderRockets.tryFireSalvo(player, armor, module);
        }
    }
}
