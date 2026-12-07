package dev.nl0306.mekaarsenal.client;

import dev.nl0306.mekaarsenal.content.weapon.AmmoCanisterItem;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.content.weapon.WeaponAttachments;
import dev.nl0306.mekaarsenal.network.AmmoSelectPayload;
import dev.nl0306.mekaarsenal.network.AttachmentSelectPayload;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import java.util.ArrayList;
import java.util.List;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class AmmoWheelScreen extends Screen {

    private record Entry(String command, ItemStack icon, Component label, int ringColor, boolean enabled) {
    }

    private static final int RING = 46;
    private static final int BUTTON = 14;

    private final List<Entry> entries = new ArrayList<>();
    private int page;
    private int hovered = -1;

    public AmmoWheelScreen() {
        super(Component.translatable("screen.mekaarsenal.ammo_wheel"));
    }

    @Override
    protected void init() {
        rebuild();
    }

    private void rebuild() {
        entries.clear();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ItemStack weapon = mc.player.getMainHandItem();
        if (page == 0) {
            boolean[] seen = new boolean[AmmoCanisterItem.Type.values().length];
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack candidate = mc.player.getInventory().getItem(i);
                if (candidate.getItem() instanceof AmmoCanisterItem canister && AmmoCanisterItem.getDoses(candidate) > 0) {
                    int ordinal = canister.getType().ordinal();
                    if (seen[ordinal]) {
                        continue;
                    }
                    seen[ordinal] = true;
                    entries.add(new Entry("canister:" + ordinal, candidate.copy(),
                          Component.translatable("ammo.mekaarsenal." + canister.getType().name().toLowerCase())
                                .withStyle(canister.getType().color),
                          0xFF000000 | tintOf(canister.getType()), true));
                }
            }
            for (ChemicalStack content : ItemEnergyWeapon.listCartridgeChemicals(mc.player)) {
                String key = content.getChemical().getRegistryName().toString();
                entries.add(new Entry("chem:" + key, new ItemStack(MekaArsenalItems.CHEMICAL_CARTRIDGE.get()),
                          content.getTextComponent(), 0xFF000000 | content.getChemical().getTint(), true));
            }
            boolean loaded = !ItemEnergyWeapon.getLoadedChemical(weapon).isEmpty()
                  || AmmoCanisterItem.getLoadedType(weapon) != null;
            if (loaded) {
                entries.add(new Entry("unload", new ItemStack(MekaArsenalItems.CHEMICAL_CARTRIDGE.get()),
                      Component.translatable("action.mekaarsenal.unload").withStyle(ChatFormatting.RED),
                      0xFFB04040, true));
            }
        } else if (weapon.getItem() instanceof dev.nl0306.mekaarsenal.content.weapon.RailgunItem) {
            boolean slugArmed = dev.nl0306.mekaarsenal.content.weapon.RailgunItem.getSlugCount(weapon) > 0;
            entries.add(new Entry("slug", new ItemStack(MekaArsenalItems.ANTIMATTER_SLUG.get()),
                  Component.translatable(slugArmed ? "action.mekaarsenal.slug_unload" : "action.mekaarsenal.slug_load")
                        .withStyle(slugArmed ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY),
                  slugArmed ? 0xFFE0B3FF : 0xFF9060C0, true));
            WeaponAttachments.Slot slot = WeaponAttachments.Slot.LONG_SCOPE;
            boolean installed = WeaponAttachments.has(weapon, slot);
            boolean owned = hasAttachment(mc, slot);
            entries.add(new Entry("attach:" + slot.ordinal(), WeaponAttachments.icon(slot),
                  slot.displayName().copy().withStyle(installed ? ChatFormatting.GREEN : ChatFormatting.GRAY),
                  installed ? 0xFF30D070 : (owned ? 0xFF00A8C8 : 0xFF555555), true));
        } else {
            for (WeaponAttachments.Slot slot : WeaponAttachments.Slot.values()) {
                boolean installed = WeaponAttachments.has(weapon, slot);
                boolean owned = hasAttachment(mc, slot);
                entries.add(new Entry("attach:" + slot.ordinal(), WeaponAttachments.icon(slot),
                      slot.displayName().copy().withStyle(installed ? ChatFormatting.GREEN : ChatFormatting.GRAY),
                      installed ? 0xFF30D070 : (owned ? 0xFF00A8C8 : 0xFF555555), true));
            }
        }
    }

    private static boolean hasAttachment(Minecraft mc, WeaponAttachments.Slot slot) {
        if (mc.player == null) {
            return false;
        }
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = mc.player.getInventory().getItem(i);
            if (candidate.getItem() instanceof dev.nl0306.mekaarsenal.content.weapon.AttachmentItem attachment
                  && attachment.getSlot() == slot) {
                return true;
            }
        }
        return false;
    }

    private static int tintOf(AmmoCanisterItem.Type type) {
        return switch (type) {
            case POLONIUM -> 0x66FF66;
            case YELLOWCAKE -> 0xFFE866;
            case INCENDIARY -> 0xFFA63E;
            case CRYO -> 0x66E8FF;
            case EXPLOSIVE -> 0xFF6666;
            case POISON -> 0x33AA33;
            case ACID -> 0xCC66FF;
        };
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        int cx = gfx.guiWidth() / 2;
        int cy = gfx.guiHeight() / 2;
        gfx.fill(0, 0, gfx.guiWidth(), gfx.guiHeight(), 0x66000000);

        hovered = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < entries.size(); i++) {
            double angle = angleOf(i);
            int ex = cx + (int) Math.round(Math.cos(angle) * RING);
            int ey = cy + (int) Math.round(Math.sin(angle) * RING);
            double dist = Math.hypot(mouseX - ex, mouseY - ey);
            if (dist < BUTTON + 6 && dist < bestDist) {
                bestDist = dist;
                hovered = i;
            }
        }

        for (int i = 0; i < entries.size(); i++) {
            double angle = angleOf(i);
            int ex = cx + (int) Math.round(Math.cos(angle) * RING);
            int ey = cy + (int) Math.round(Math.sin(angle) * RING);
            boolean active = i == hovered;
            int bg = active ? 0xE0152A33 : 0xC0121E26;
            fillCircle(gfx, ex, ey, BUTTON, bg);
            drawRing(gfx, ex, ey, BUTTON, active ? 0xFFFFFFFF : entries.get(i).ringColor());
            gfx.renderItem(entries.get(i).icon(), ex - 8, ey - 8);
        }

        String title = page == 0 ? "screen.mekaarsenal.ammo_wheel" : "screen.mekaarsenal.attach_wheel";
        Component head = Component.translatable(title).withStyle(ChatFormatting.AQUA);
        gfx.drawCenteredString(mc.font, head, cx, cy - 18, 0xFF00E5FF);
        ItemStack weapon = mc.player != null ? mc.player.getMainHandItem() : ItemStack.EMPTY;
        if (!weapon.isEmpty()) {
            gfx.drawCenteredString(mc.font, weapon.getHoverName(), cx, cy - 6, 0xFFB8C4CC);
        }
        if (hovered >= 0) {
            Entry entry = entries.get(hovered);
            gfx.drawCenteredString(mc.font, entry.label(), cx, cy + 10, 0xFFFFFFFF);
            if (page == 1) {
                WeaponAttachments.Slot slot = WeaponAttachments.Slot.values()[Integer.parseInt(
                      entry.command().substring("attach:".length()))];
                boolean installed = WeaponAttachments.has(weapon, slot);
                Component hint = Component.translatable(installed ? "action.mekaarsenal.detach" : "action.mekaarsenal.attach")
                      .withStyle(ChatFormatting.DARK_GRAY);
                gfx.drawCenteredString(mc.font, hint, cx, cy + 22, 0xFF6A747C);
            }
        }
        Component hint = Component.translatable("screen.mekaarsenal.wheel_hint").withStyle(ChatFormatting.DARK_GRAY);
        gfx.drawCenteredString(mc.font, hint, cx, gfx.guiHeight() - 18, 0xFF6A747C);
    }

    private double angleOf(int index) {
        int count = Math.max(entries.size(), 1);
        double base = -Math.PI / 2.0;
        return base + (Math.PI * 2.0 * index) / count;
    }

    private static void fillCircle(GuiGraphics gfx, int cx, int cy, int radius, int color) {
        for (int dy = -radius; dy <= radius; dy++) {
            int span = (int) Math.floor(Math.sqrt((double) radius * radius - (double) dy * dy));
            gfx.fill(cx - span, cy + dy, cx + span + 1, cy + dy + 1, color);
        }
    }

    private static void drawRing(GuiGraphics gfx, int cx, int cy, int radius, int color) {
        int x = radius;
        int y = 0;
        int err = 1 - radius;
        while (x >= y) {
            plot8(gfx, cx, cy, x, y, color);
            y++;
            if (err < 0) {
                err += 2 * y + 1;
            } else {
                x--;
                err += 2 * (y - x) + 1;
            }
        }
    }

    private static void plot8(GuiGraphics gfx, int cx, int cy, int x, int y, int color) {
        gfx.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, color);
        gfx.fill(cx + y, cy + x, cx + y + 1, cy + x + 1, color);
        gfx.fill(cx - y, cy + x, cx - y + 1, cy + x + 1, color);
        gfx.fill(cx - x, cy + y, cx - x + 1, cy + y + 1, color);
        gfx.fill(cx - x, cy - y, cx - x + 1, cy - y + 1, color);
        gfx.fill(cx - y, cy - x, cx - y + 1, cy - x + 1, color);
        gfx.fill(cx + y, cy - x, cx + y + 1, cy - x + 1, color);
        gfx.fill(cx + x, cy - y, cx + x + 1, cy - y + 1, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (hovered >= 0 && button == 0) {
            Entry entry = entries.get(hovered);
            if (entry.command().startsWith("attach:")) {
                int slot = Integer.parseInt(entry.command().substring("attach:".length()));
                dev.nl0306.mekaarsenal.network.MekaArsenalNetwork.sendToServer(new AttachmentSelectPayload(slot));
            } else {
                dev.nl0306.mekaarsenal.network.MekaArsenalNetwork.sendToServer(new AmmoSelectPayload(entry.command()));
            }
            onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_TAB) {
            page = 1 - page;
            rebuild();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_R || keyCode == GLFW.GLFW_KEY_B) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
