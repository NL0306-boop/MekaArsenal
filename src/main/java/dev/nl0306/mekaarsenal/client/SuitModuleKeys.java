package dev.nl0306.mekaarsenal.client;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.suit.SuitSetHelper;
import dev.nl0306.mekaarsenal.network.MekaArsenalNetwork;
import dev.nl0306.mekaarsenal.network.SuitBladesPayload;
import dev.nl0306.mekaarsenal.network.SuitRocketsPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = MekaArsenal.MODID, value = Dist.CLIENT)
public final class SuitModuleKeys {

    public static final KeyMapping BLADES_KEY = new KeyMapping("key.mekaarsenal.blades", KeyConflictContext.IN_GAME,
          InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "keycategory.mekaarsenal");

    public static final KeyMapping ROCKETS_KEY = new KeyMapping("key.mekaarsenal.rockets", KeyConflictContext.IN_GAME,
          InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "keycategory.mekaarsenal");

    private SuitModuleKeys() {
    }

    @EventBusSubscriber(modid = MekaArsenal.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Registration {

        private Registration() {
        }

        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            event.register(BLADES_KEY);
            event.register(ROCKETS_KEY);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            return;
        }
        boolean hasChestModule = isMekaSuitChest(minecraft.player);
        while (BLADES_KEY.consumeClick()) {
            if (hasChestModule) {
                MekaArsenalNetwork.sendToServer(SuitBladesPayload.INSTANCE);
            } else {
                minecraft.player.displayClientMessage(Component.translatable("msg.mekaarsenal.suit.need_module"), true);
            }
        }
        while (ROCKETS_KEY.consumeClick()) {
            if (!hasChestModule) {
                minecraft.player.displayClientMessage(Component.translatable("msg.mekaarsenal.suit.need_module"), true);
            } else if (!SuitSetHelper.hasFullMekaSuit(minecraft.player)) {
                minecraft.player.displayClientMessage(Component.translatable("msg.mekaarsenal.suit.need_full_set"), true);
            } else {
                MekaArsenalNetwork.sendToServer(SuitRocketsPayload.INSTANCE);
            }
        }
    }

    private static boolean isMekaSuitChest(net.minecraft.world.entity.LivingEntity player) {
        return mekanism.api.gear.IModuleHelper.INSTANCE.getModuleContainer(player.getItemBySlot(EquipmentSlot.CHEST)) != null;
    }
}
