package dev.nl0306.mekaarsenal.client;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.registries.MekaArsenalEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MekaArsenal.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class MekaArsenalClient {

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TurretDroneModel.LAYER, TurretDroneModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MekaArsenalEntities.TURRET_DRONE.get(), TurretDroneRenderer::new);
    }
}
