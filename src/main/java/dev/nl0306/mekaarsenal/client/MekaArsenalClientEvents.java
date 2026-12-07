package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.ModulePhotonCloak;
import dev.nl0306.mekaarsenal.content.weapon.AmmoCanisterItem;
import dev.nl0306.mekaarsenal.content.weapon.BinocularsItem;
import dev.nl0306.mekaarsenal.content.weapon.WeaponAttachments;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.content.weapon.GaussShotgunItem;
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
import net.neoforged.neoforge.client.event.InputEvent;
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
    public static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.screen != null) {
            return;
        }
        while (MekaArsenalClient.AMMO_KEY.consumeClick()) {
            if (findWeapon(player).getItem() instanceof ItemEnergyWeapon) {
                mc.setScreen(new AmmoWheelScreen());
            }
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        if (player.isUsingItem() && player.getUseItem().getItem() instanceof BinocularsItem) {
            event.setNewFovModifier(event.getNewFovModifier() * BinocularsItem.zoomFactor());
            return;
        }
        if (!(findWeapon(player).getItem() instanceof ItemEnergyWeapon weapon)) {
            return;
        }
        if (MekaArsenalClient.AIM_KEY.isDown() && !player.isUsingItem()) {
            float zoom;
            if (weapon instanceof RailgunItem) {
                zoom = RailgunScope.zoomFactor();
            } else if (weapon instanceof PlasmaRifleItem) {
                zoom = 0.5F;
            } else {
                zoom = 0.7F;
            }
            if (!(weapon instanceof RailgunItem)) {
                if (WeaponAttachments.has(findWeapon(player), WeaponAttachments.Slot.OPTIC)) {
                    zoom *= 0.45F;
                } else if (WeaponAttachments.has(findWeapon(player), WeaponAttachments.Slot.COLLIMATOR)) {
                    zoom *= 0.85F;
                }
            }
            event.setNewFovModifier(event.getNewFovModifier() * zoom);
        }
    }

    @SubscribeEvent
    public static void onScopeOverlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.screen != null) {
            return;
        }
        if (player.isUsingItem()) {
            if (player.getUseItem().getItem() instanceof BinocularsItem) {
                renderBinoculars(event.getGuiGraphics());
            }
            return;
        }
        Item held = player.getMainHandItem().getItem();
        if (held instanceof RailgunItem) {
            return;
        }
        int frame;
        int divisor;
        if (held instanceof PlasmaRifleItem) {
            frame = 0xFF00E5FF;
            divisor = 6;
        } else if (held instanceof GaussShotgunItem) {
            frame = 0xFFFFA63E;
            divisor = 4;
        } else {
            return;
        }
        if (!MekaArsenalClient.AIM_KEY.isDown()) {
            return;
        }
        boolean optic = WeaponAttachments.has(player.getMainHandItem(), WeaponAttachments.Slot.OPTIC);
        if (optic) {
            divisor = Math.min(3, divisor - 2);
            frame = 0xFF8CFFE8;
        }
        GuiGraphics gfx = event.getGuiGraphics();
        int w = gfx.guiWidth();
        int h = gfx.guiHeight();
        int cx = w / 2;
        int cy = h / 2;
        int r = Math.min(w, h) / divisor;

        int outer = r + 2;
        for (int y = 0; y < h; y++) {
            int dy = y - cy;
            int ady = Math.abs(dy);
            if (ady > outer) {
                gfx.fill(0, y, w, y + 1, 0xE9000000);
                continue;
            }
            int span = (int) Math.ceil(Math.sqrt((double) outer * outer - (double) dy * dy));
            gfx.fill(0, y, Math.max(0, cx - span), y + 1, 0xE9000000);
            gfx.fill(Math.min(w, cx + span), y, w, y + 1, 0xE9000000);
        }

        int dim = (frame & 0x00FFFFFF) | 0x8C000000;
        int bright = (frame & 0x00FFFFFF) | 0xE6000000;

        drawRing(gfx, cx, cy, r + 2, 0x90000000);
        drawRing(gfx, cx, cy, r - 1, dim);

        int gap = Math.max(4, r / 7);
        for (int i = gap; i <= r - 3; i++) {
            gfx.fill(cx + i, cy, cx + i + 1, cy + 1, dim);
            gfx.fill(cx - i - 1, cy, cx - i, cy + 1, dim);
            gfx.fill(cx, cy + i, cx + 1, cy + i + 1, dim);
            gfx.fill(cx, cy - i - 1, cx + 1, cy - i, dim);
        }
        int dotStep = Math.max(gap + 2, r / 4);
        for (int i = dotStep; i <= r - 4; i += dotStep) {
            gfx.fill(cx + i - 1, cy - 1, cx + i + 1, cy + 1, dim);
            gfx.fill(cx - i - 1, cy - 1, cx - i + 1, cy + 1, dim);
            gfx.fill(cx - 1, cy + i - 1, cx + 1, cy + i + 1, dim);
            gfx.fill(cx - 1, cy - i - 1, cx + 1, cy - i + 1, dim);
        }
        gfx.fill(cx - 1, cy - 1, cx + 1, cy + 1, bright);

        int boxY = cy + r - 12;
        gfx.fill(cx - 48, boxY, cx + 48, boxY + 11, 0x59000000);
        net.minecraft.world.item.ItemStack weapon = player.getMainHandItem();
        IEnergyStorage energy = weapon.getCapability(Capabilities.EnergyStorage.ITEM);
        String energyText = energy != null ? String.format("%,d FE", energy.getEnergyStored()) : "--";
        Component left = Component.literal(energyText);
        gfx.drawString(mc.font, left, cx - 45, boxY + 2, 0xFF00E5FF, false);
        ChemicalStack loaded = ItemEnergyWeapon.getLoadedChemical(weapon);
        if (!loaded.isEmpty() && loaded.getAmount() > 0) {
            String chem = String.format("%,d mB", loaded.getAmount());
            gfx.drawString(mc.font, chem, cx + 45 - mc.font.width(chem), boxY + 2, 0xFF000000 | loaded.getChemical().getTint(), false);
        }
    }

    private static void renderBinoculars(GuiGraphics gfx) {
        int w = gfx.guiWidth();
        int h = gfx.guiHeight();
        int cx = w / 2;
        int cy = h / 2;
        int r = (int) (Math.min(w, h) * 0.32);
        int offset = (int) (w * 0.18);
        int ax = cx - offset;
        int bx = cx + offset;
        int mask = 0xE9000000;

        for (int y = 0; y < h; y++) {
            int dy = y - cy;
            if (Math.abs(dy) >= r) {
                gfx.fill(0, y, w, y + 1, mask);
                continue;
            }
            int span = (int) Math.ceil(Math.sqrt((double) r * r - (double) dy * dy));
            int a0 = Math.max(0, ax - span);
            int a1 = Math.min(w, ax + span);
            int b0 = Math.max(0, bx - span);
            int b1 = Math.min(w, bx + span);
            int leftEdge = Math.min(a0, b0);
            int rightEdge = Math.max(a1, b1);
            if (leftEdge > 0) {
                gfx.fill(0, y, leftEdge, y + 1, mask);
            }
            if (rightEdge < w) {
                gfx.fill(rightEdge, y, w, y + 1, mask);
            }
            if (b0 > a1) {
                gfx.fill(a1, y, b0, y + 1, mask);
            }
        }

        int frame = 0xFF67E8F9;
        drawRing(gfx, ax, cy, r, frame);
        drawRing(gfx, bx, cy, r, frame);
        gfx.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFF4040);
        String zoom = "\u00d7" + (int) BinocularsItem.ZOOM_STEPS[BinocularsItem.zoomIndex()];
        gfx.drawCenteredString(mc().font, zoom, cx, cy + r + 8, frame);
    }

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    @SubscribeEvent
    public static void onBinocularsScroll(InputEvent.MouseScrollingEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.isUsingItem()
              && player.getUseItem().getItem() instanceof BinocularsItem
              && event.getScrollDeltaY() != 0) {
            BinocularsItem.cycleZoom(event.getScrollDeltaY() > 0 ? 1 : -1);
            event.setCanceled(true);
        }
    }

    private static void drawRing(GuiGraphics gfx, int cx, int cy, int radius, int color) {
        int x = radius;
        int y = 0;
        int err = 1 - radius;
        while (x >= y) {
            gfx.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, color);
            gfx.fill(cx + y, cy + x, cx + y + 1, cy + x + 1, color);
            gfx.fill(cx - y, cy + x, cx - y + 1, cy + x + 1, color);
            gfx.fill(cx - x, cy + y, cx - x + 1, cy + y + 1, color);
            gfx.fill(cx - x, cy - y, cx - x + 1, cy - y + 1, color);
            gfx.fill(cx - y, cy - x, cx - y + 1, cy - x + 1, color);
            gfx.fill(cx + y, cy - x, cx + y + 1, cy - x + 1, color);
            gfx.fill(cx + x, cy - y, cx + x + 1, cy - y + 1, color);
            y++;
            if (err < 0) {
                err += 2 * y + 1;
            } else {
                x--;
                err += 2 * (y - x) + 1;
            }
        }
    }

    @SubscribeEvent
    public static void onRenderName(RenderNameTagEvent event) {
        if (event.getEntity() instanceof Player player && player != Minecraft.getInstance().player
              && ModulePhotonCloak.isCloaked(player)) {
            event.setCanRender(TriState.FALSE);
        }
    }

    @SubscribeEvent
    public static void onRenderBeams(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            BeamRenderer.render(event);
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
            AmmoCanisterItem.Type loadedType = AmmoCanisterItem.getLoadedType(weapon);
            if (loadedType != null) {
                gfx.drawString(mc.font, Component.translatable("hud.mekaarsenal.weapon.doses",
                      Component.translatable("ammo.mekaarsenal." + loadedType.name().toLowerCase()),
                      AmmoCanisterItem.getLoadedDoses(weapon)), x, y + 14, 0xFFFFFF);
            } else {
                gfx.drawString(mc.font, Component.translatable("hud.mekaarsenal.weapon.no_cartridge"), x, y + 14, 0xFF8A8F98);
            }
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
