package dev.nl0306.mekaarsenal.network;

import dev.nl0306.mekaarsenal.MekaArsenal;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = MekaArsenal.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class MekaArsenalNetwork {

    private MekaArsenalNetwork() {
    }

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(BeamPayload.TYPE, BeamPayload.STREAM_CODEC, (payload, context) ->
              context.enqueueWork(() -> dev.nl0306.mekaarsenal.client.BeamRenderer.addBeam(payload)));
        registrar.playToClient(StunPayload.TYPE, StunPayload.STREAM_CODEC, (payload, context) ->
              context.enqueueWork(() -> {
                  if (context.player() instanceof net.minecraft.client.player.LocalPlayer player) {
                      StunPayload.handle(payload, player);
                  }
              }));
        registrar.playToServer(AmmoSelectPayload.TYPE, AmmoSelectPayload.STREAM_CODEC,
              (payload, context) -> context.enqueueWork(() -> {
                  if (context.player() instanceof ServerPlayer serverPlayer) {
                      AmmoSelectPayload.handle(payload, serverPlayer);
                  }
              }));
        registrar.playToServer(AttachmentSelectPayload.TYPE, AttachmentSelectPayload.STREAM_CODEC,
              (payload, context) -> context.enqueueWork(() -> {
                  if (context.player() instanceof ServerPlayer serverPlayer) {
                      AttachmentSelectPayload.handle(payload, serverPlayer);
                  }
              }));
        registrar.playToServer(SuitBladesPayload.TYPE, SuitBladesPayload.STREAM_CODEC,
              (payload, context) -> context.enqueueWork(() -> {
                  if (context.player() instanceof ServerPlayer serverPlayer) {
                      SuitBladesPayload.handle(payload, serverPlayer);
                  }
              }));
        registrar.playToServer(SuitRocketsPayload.TYPE, SuitRocketsPayload.STREAM_CODEC,
              (payload, context) -> context.enqueueWork(() -> {
                  if (context.player() instanceof ServerPlayer serverPlayer) {
                      SuitRocketsPayload.handle(payload, serverPlayer);
                  }
              }));
        registrar.playToServer(PronePayload.TYPE, PronePayload.STREAM_CODEC,
              (payload, context) -> context.enqueueWork(() -> {
                  if (context.player() instanceof ServerPlayer serverPlayer) {
                      PronePayload.handle(payload, serverPlayer);
                  }
              }));
    }

    public static void sendToServer(CustomPacketPayload payload) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(payload);
    }

    public static void sendBeam(ServerLevel level, Vec3 from, Vec3 to, int color) {
        BeamPayload payload = new BeamPayload(from.x, from.y, from.z, to.x, to.y, to.z, color);
        net.minecraft.core.BlockPos mid = net.minecraft.core.BlockPos.containing(from.add(to).scale(0.5));
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingChunk(level,
              new net.minecraft.world.level.ChunkPos(mid), payload);
    }

    public static void sendBeamTo(ServerPlayer player, ServerLevel level, Vec3 from, Vec3 to, int color) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
              new BeamPayload(from.x, from.y, from.z, to.x, to.y, to.z, color));
    }
}
