package dev.nl0306.mekaarsenal.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;

public record PronePayload(boolean prone) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PronePayload> TYPE =
          new CustomPacketPayload.Type<>(dev.nl0306.mekaarsenal.MekaArsenal.id("prone"));

    public static final StreamCodec<ByteBuf, PronePayload> STREAM_CODEC =
          StreamCodec.composite(ByteBufCodecs.BOOL, PronePayload::prone, PronePayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PronePayload payload, ServerPlayer player) {
        if (payload.prone()) {
            player.setForcedPose(Pose.SWIMMING);
        } else {
            player.setForcedPose(null);
        }
    }
}
