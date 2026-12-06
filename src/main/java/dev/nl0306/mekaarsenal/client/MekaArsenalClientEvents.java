package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.ModulePhotonCloak;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.content.weapon.PlasmaRifleItem;
import dev.nl0306.mekaarsenal.content.weapon.RailgunItem;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import java.util.List;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;

@EventBusSubscriber(modid = MekaArsenal.MODID, value = Dist.CLIENT)
public class MekaArsenalClientEvents {

    private static final double THERMAL_RANGE = 32.0;

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Pre event) {
        if (event.getEntity() instanceof Player player && player != Minecraft.getInstance().player
              && ModulePhotonCloak.isCloaked(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        if (!(findWeapon(player).getItem() instanceof ItemEnergyWeapon weapon)) {
            return;
        }
        if (MekaArsenalClient.AIM_KEY.isDown() && !player.isUsingItem()) {
            float zoom;
            if (weapon instanceof RailgunItem) {
                zoom = 0.35F;
            } else if (weapon instanceof PlasmaRifleItem) {
                zoom = 0.5F;
            } else {
                zoom = 0.7F;
            }
            event.setNewFovModifier(event.getNewFovModifier() * zoom);
        }
    }

    @SubscribeEvent
    public static void onScopeOverlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.screen != null || player.isUsingItem()) {
            return;
        }
        Item held = player.getMainHandItem().getItem();
        int frame;
        int divisor;
        if (held instanceof RailgunItem) {
            frame = 0xFFE8506A;
            divisor = 5;
        } else if (held instanceof PlasmaRifleItem) {
            frame = 0xFF00E5FF;
            divisor = 6;
        } else {
            return;
        }
        if (!MekaArsenalClient.AIM_KEY.isDown()) {
            return;
        }
        GuiGraphics gfx = event.getGuiGraphics();
        int w = gfx.guiWidth();
        int h = gfx.guiHeight();
        int cx = w / 2;
        int cy = h / 2;
        int r = Math.min(w, h) / divisor;
        gfx.fill(0, 0, w, cy - r, 0xE6000000);
        gfx.fill(0, cy + r, w, h, 0xE6000000);
        gfx.fill(0, cy - r, cx - r, cy + r, 0xE6000000);
        gfx.fill(cx + r, cy - r, w, cy + r, 0xE6000000);
        gfx.fill(cx - r, cy - r, cx + r, cy - r + 1, frame);
        gfx.fill(cx - r, cy + r - 1, cx + r, cy + r, frame);
        gfx.fill(cx - r, cy - r, cx - r + 1, cy + r, frame);
        gfx.fill(cx + r - 1, cy - r, cx + r, cy + r, frame);
        int grid = frame & 0x80FFFFFF;
        gfx.fill(cx - r, cy, cx + r, cy + 1, grid);
        gfx.fill(cx, cy - r, cx + 1, cy + r, grid);
        Component label = Component.translatable("hud.mekaarsenal.weapon.scope");
        gfx.drawString(mc.font, label, cx - mc.font.width(label) / 2, cy + r + 4, frame);
    }

    @SubscribeEvent
    public static void onRenderName(RenderNameTagEvent event) {
        if (event.getEntity() instanceof Player player && player != Minecraft.getInstance().player
              && ModulePhotonCloak.isCloaked(player)) {
            event.setCanRender(TriState.FALSE);
        }
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player viewer = mc.player;
        if (viewer == null || !hasThermalSight(viewer)) {
            return;
        }
        List<? extends Player> players = mc.level.players();
        if (players.isEmpty()) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        for (Player target : players) {
            if (target == viewer || !target.isAlive() || !ModulePhotonCloak.isCloaked(target)) {
                continue;
            }
            if (target.distanceToSqr(viewer) > THERMAL_RANGE * THERMAL_RANGE) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(-camera.x, -camera.y, -camera.z);
            AABB box = target.getBoundingBox();
            LevelRenderer.renderLineBox(poseStack, buffer.getBuffer(RenderType.lines()), box, 1.0F, 0.2F, 0.1F, 0.85F);
            poseStack.popPose();
        }
        buffer.endBatch(RenderType.lines());
    }

    @SubscribeEvent
    public static void onHudRender(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) {
            return;
        }
        if (!isWearingMekaSuitHelmet(player)) {
            return;
        }
        ItemStack weapon = findWeapon(player);
        if (weapon.isEmpty()) {
            return;
        }
        GuiGraphics gfx = event.getGuiGraphics();
        int x = 6;
        int y = gfx.guiHeight() - 58;
        gfx.fill(x - 4, y - 4, x + 140, y + 26, 0x58000000);
        IEnergyStorage energy = weapon.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy != null && energy.getMaxEnergyStored() > 0) {
            Component header = weapon.getHoverName().copy().append(" ")
                  .append(Component.literal(String.format("%,d / %,d FE", energy.getEnergyStored(), energy.getMaxEnergyStored()))
                        .withStyle(ChatFormatting.AQUA));
            gfx.drawString(mc.font, header, x, y, 0xFFFFFF);
            int barWidth = Math.round(80.0F * energy.getEnergyStored() / energy.getMaxEnergyStored());
            gfx.fill(x, y + 10, x + 80, y + 11, 0xFF20303A);
            if (barWidth > 0) {
                gfx.fill(x, y + 10, x + barWidth, y + 11, 0xFF00E5FF);
            }
        } else {
            gfx.drawString(mc.font, weapon.getHoverName(), x, y, 0xFFFFFF);
        }
        ChemicalStack loaded = ItemEnergyWeapon.getLoadedChemical(weapon);
        if (!loaded.isEmpty() && loaded.getAmount() > 0) {
            int tint = loaded.getChemical().getTint();
            gfx.fill(x, y + 14, x + 6, y + 20, 0xFF000000 | tint);
            gfx.drawString(mc.font, loaded.getTextComponent().copy()
                  .append(String.format(" %,d mB", loaded.getAmount())), x + 9, y + 14, 0xFFFFFF);
        } else {
            gfx.drawString(mc.font, Component.translatable("hud.mekaarsenal.weapon.no_cartridge"), x, y + 14, 0xFF8A8F98);
        }
    }

    private static boolean isWearingMekaSuitHelmet(Player player) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(player.getItemBySlot(EquipmentSlot.HEAD).getItem());
        return "mekanism".equals(key.getNamespace()) && "meka_suit_helmet".equals(key.getPath());
    }

    private static ItemStack findWeapon(Player player) {
        if (player.getMainHandItem().getItem() instanceof ItemEnergyWeapon) {
            return player.getMainHandItem();
        }
        if (player.getOffhandItem().getItem() instanceof ItemEnergyWeapon) {
            return player.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }

    private static boolean hasThermalSight(Player viewer) {
        ItemStack stack = findEnabledStack(viewer);
        return !stack.isEmpty() && IModuleHelper.INSTANCE.getIfEnabled(stack, MekaArsenalModules.THERMAL_SIGHT) != null;
    }

    private static ItemStack findEnabledStack(Player viewer) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = viewer.getItemBySlot(slot);
            if (!stack.isEmpty() && IModuleHelper.INSTANCE.getIfEnabled(stack, MekaArsenalModules.THERMAL_SIGHT) != null) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
