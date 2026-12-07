package dev.nl0306.mekaarsenal.client;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlockEntities;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalEntities;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.registries.MekaArsenalMenus;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = MekaArsenal.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class MekaArsenalClient {

    public static final KeyMapping AIM_KEY = new KeyMapping("key.mekaarsenal.aim", KeyConflictContext.IN_GAME,
          InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "keycategory.mekaarsenal");

    public static final KeyMapping AMMO_KEY = new KeyMapping("key.mekaarsenal.ammo_wheel", KeyConflictContext.IN_GAME,
          InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "keycategory.mekaarsenal");

    private static final ResourceLocation LOADED_PROPERTY = ResourceLocation.fromNamespaceAndPath(MekaArsenal.MODID, "loaded");

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(AIM_KEY);
        event.register(AMMO_KEY);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return MinigunRenderer.INSTANCE;
            }
        }, MekaArsenalItems.MINIGUN.get());
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(MekaArsenalMenus.TURRET.get(), TurretScreen::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            registerLoadedProperty(MekaArsenalItems.RAILGUN.get());
            registerLoadedProperty(MekaArsenalItems.PLASMA_RIFLE.get());
            registerLoadedProperty(MekaArsenalItems.GAUSS_SHOTGUN.get());
            registerLoadedProperty(MekaArsenalItems.MINIGUN.get());
            registerLoadedProperty(MekaArsenalItems.GRENADE_LAUNCHER.get());
            ItemProperties.register(MekaArsenalItems.MINIGUN.get(),
                  ResourceLocation.fromNamespaceAndPath(MekaArsenal.MODID, "part"),
                  (stack, level, entity, seed) -> stack.getOrDefault(MekaArsenalDataComponents.PART_MODEL.get(), 0));
        });
    }

    private static void registerLoadedProperty(Item item) {
        ItemProperties.register(item, LOADED_PROPERTY, (stack, level, entity, seed) -> isLoaded(stack) ? 1.0F : 0.0F);
    }

    private static boolean isLoaded(ItemStack stack) {
        ChemicalStack loaded = ItemEnergyWeapon.getLoadedChemical(stack);
        return !loaded.isEmpty() && loaded.getAmount() > 0;
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TurretDroneModel.LAYER, TurretDroneModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (net.minecraft.client.resources.PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new EnergyBladeLayer(playerRenderer));
                playerRenderer.addLayer(new EnergyShieldLayer(playerRenderer));
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MekaArsenalEntities.TURRET_DRONE.get(), TurretDroneRenderer::new);
        event.registerEntityRenderer(MekaArsenalEntities.GRENADE.get(),
              context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context, 1.5F, true));
        event.registerEntityRenderer(MekaArsenalEntities.HOMING_ROCKET.get(),
              context -> new HomingRocketRenderer(context, true));
        event.registerBlockEntityRenderer(MekaArsenalBlockEntities.LASER_TURRET.get(), TurretHeadRenderer::new);
        event.registerBlockEntityRenderer(MekaArsenalBlockEntities.CHEMICAL_TURRET.get(), TurretHeadRenderer::new);
        event.registerBlockEntityRenderer(MekaArsenalBlockEntities.RESONANCE_TURRET.get(), TurretHeadRenderer::new);
        event.registerBlockEntityRenderer(MekaArsenalBlockEntities.FLAK_TURRET.get(), TurretHeadRenderer::new);
        event.registerBlockEntityRenderer(MekaArsenalBlockEntities.AA_CANNON_TURRET.get(), TurretHeadRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex == 1) {
                return WeaponCartridgeColor.getStripColor(stack);
            }
            if (tintIndex == 2) {
                return WeaponCartridgeColor.getGasColor(stack);
            }
            return 0xFFFFFFFF;
        }, MekaArsenalItems.RAILGUN.get(), MekaArsenalItems.PLASMA_RIFLE.get(), MekaArsenalItems.GAUSS_SHOTGUN.get());
    }
}
