package dev.nl0306.mekaarsenal.network;

import dev.nl0306.mekaarsenal.content.suit.ModuleWristBlades;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import io.netty.buffer.ByteBuf;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record SuitBladesPayload() implements CustomPacketPayload {

    public static final SuitBladesPayload INSTANCE = new SuitBladesPayload();

    public static final CustomPacketPayload.Type<SuitBladesPayload> TYPE =
          new CustomPacketPayload.Type<>(dev.nl0306.mekaarsenal.MekaArsenal.id("suit_blades"));

    public static final StreamCodec<ByteBuf, SuitBladesPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SuitBladesPayload payload, ServerPlayer player) {
        ItemStack armor = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        IModule<ModuleWristBlades> module = IModuleHelper.INSTANCE.getIfEnabled(armor, MekaArsenalModules.WRIST_BLADES);
        if (module != null) {
            ModuleWristBlades.toggle(player, armor, module);
        }
    }
}
