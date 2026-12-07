package dev.nl0306.mekaarsenal.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;

public record StunPayload(boolean stunned) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StunPayload> TYPE =
          new CustomPacketPayload.Type<>(dev.nl0306.mekaarsenal.MekaArsenal.id("stun"));

    public static final StreamCodec<ByteBuf, StunPayload> STREAM_CODEC =
          StreamCodec.composite(ByteBufCodecs.BOOL, StunPayload::stunned, StunPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void sendTo(ServerPlayer player, boolean stunned) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new StunPayload(stunned));
    }

    public static void handle(StunPayload payload, net.minecraft.client.player.LocalPlayer player) {
        player.setForcedPose(payload.stunned() ? Pose.SWIMMING : null);
    }
}
