package dev.nl0306.mekaarsenal.client;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.registries.MekaArsenalEntities;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = MekaArsenal.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class MekaArsenalClient {

    public static final KeyMapping AIM_KEY = new KeyMapping("key.mekaarsenal.aim", KeyConflictContext.IN_GAME,
          InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "keycategory.mekaarsenal");

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(AIM_KEY);
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TurretDroneModel.LAYER, TurretDroneModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MekaArsenalEntities.TURRET_DRONE.get(), TurretDroneRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 1 ? WeaponCartridgeColor.getStripColor(stack) : 0xFFFFFFFF,
              MekaArsenalItems.RAILGUN.get(), MekaArsenalItems.PLASMA_RIFLE.get(), MekaArsenalItems.GAUSS_SHOTGUN.get());
    }
}
