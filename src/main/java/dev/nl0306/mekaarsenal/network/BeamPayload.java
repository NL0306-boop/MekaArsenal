package dev.nl0306.mekaarsenal.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public record BeamPayload(double fromX, double fromY, double fromZ, double toX, double toY, double toZ,
      int color) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("mekaarsenal", "beam");
    public static final Type<BeamPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, BeamPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public BeamPayload decode(RegistryFriendlyByteBuf buf) {
            double fromX = ByteBufCodecs.DOUBLE.decode(buf);
            double fromY = ByteBufCodecs.DOUBLE.decode(buf);
            double fromZ = ByteBufCodecs.DOUBLE.decode(buf);
            double toX = ByteBufCodecs.DOUBLE.decode(buf);
            double toY = ByteBufCodecs.DOUBLE.decode(buf);
            double toZ = ByteBufCodecs.DOUBLE.decode(buf);
            int color = ByteBufCodecs.VAR_INT.decode(buf);
            return new BeamPayload(fromX, fromY, fromZ, toX, toY, toZ, color);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, BeamPayload payload) {
            ByteBufCodecs.DOUBLE.encode(buf, payload.fromX());
            ByteBufCodecs.DOUBLE.encode(buf, payload.fromY());
            ByteBufCodecs.DOUBLE.encode(buf, payload.fromZ());
            ByteBufCodecs.DOUBLE.encode(buf, payload.toX());
            ByteBufCodecs.DOUBLE.encode(buf, payload.toY());
            ByteBufCodecs.DOUBLE.encode(buf, payload.toZ());
            ByteBufCodecs.VAR_INT.encode(buf, payload.color());
        }
    };

    public Vec3 from() {
        return new Vec3(fromX, fromY, fromZ);
    }

    public Vec3 to() {
        return new Vec3(toX, toY, toZ);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
