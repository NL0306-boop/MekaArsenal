package dev.nl0306.mekaarsenal.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.turret.TurretMenu;
import dev.nl0306.mekaarsenal.content.turret.TurretTier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class TurretScreen extends AbstractContainerScreen<TurretMenu> {

    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(MekaArsenal.MODID,
          "textures/gui/turret_screen.png");

    public TurretScreen(TurretMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = Integer.MAX_VALUE;
        this.inventoryLabelY = Integer.MAX_VALUE;
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        renderBackground(gfx, mouseX, mouseY, partialTick);
        super.render(gfx, mouseX, mouseY, partialTick);
        renderTooltip(gfx, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        gfx.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        RenderSystem.disableBlend();

        long energy = menu.getEnergy();
        long max = Math.max(1L, menu.getMaxEnergy());
        float fill = Mth.clamp(energy / (float) max, 0.0F, 1.0F);
        int x = this.leftPos + 144;
        int y = this.topPos + 22;
        int barH = 100;
        int fh = Math.round((barH - 2) * fill);
        int color = fill < 0.05F ? 0xFFE8506A : 0xFF00E5FF;
        gfx.fill(x, y, x + 14, y + barH, 0xFF0C1216);
        gfx.fill(x + 1, y + 1, x + 13, y + barH - 1, 0xFF131B21);
        gfx.fill(x + 2, y + barH - 2 - fh, x + 12, y + barH - 2, color);
        for (int i = 4; i < fh; i += 6) {
            int by = y + barH - 2 - i;
            gfx.fill(x + 2, by, x + 12, by + 1, 0xFF000000);
        }
        int scanY = y + barH - 2 - (int) (((System.currentTimeMillis() % 2400L) / 2400.0F) * (barH - 4));
        gfx.fill(x + 2, scanY, x + 12, scanY + 1, 0x50FFFFFF);

        long pct = (long) (fill * 100.0F);
        String pctText = pct + "%";
        gfx.drawString(font, pctText, x + 7 - font.width(pctText) / 2, y + barH + 5, 0xB9C4CF, false);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(font, this.title, this.titleLabelX, this.titleLabelY, 0xEFF3F7, false);

        int x = 8;
        int y = 22;
        Component tier = Component.translatable("turret_tier.mekaarsenal." + tierName());
        gfx.drawString(font, label("gui.mekaarsenal.turret.tier"), x, y, 0x8A939E, false);
        gfx.drawString(font, tier, x + 58, y, 0x00E5FF, false);
        y += 12;
        gfx.drawString(font, label("gui.mekaarsenal.turret.range"), x, y, 0x8A939E, false);
        gfx.drawString(font, Component.literal(String.format("%.0f %s", menu.getRange(),
              Component.translatable("gui.mekaarsenal.turret.blocks").getString())), x + 58, y, 0xEFF3F7, false);
        y += 12;
        gfx.drawString(font, label("gui.mekaarsenal.turret.damage"), x, y, 0x8A939E, false);
        gfx.drawString(font, Component.literal(String.format("%.1f", menu.getDamage())), x + 58, y, 0xEFF3F7, false);
        y += 12;
        gfx.drawString(font, label("gui.mekaarsenal.turret.cost"), x, y, 0x8A939E, false);
        gfx.drawString(font, Component.literal(String.format("%,d FE", menu.getEnergyCost())), x + 58, y, 0xEFF3F7, false);
        y += 12;
        gfx.drawString(font, label("gui.mekaarsenal.turret.energy"), x, y, 0x8A939E, false);
        gfx.drawString(font, Component.literal(String.format("%,d / %,d FE", menu.getEnergy(), menu.getMaxEnergy())),
              x + 58, y, 0xB9C4CF, false);
        y += 16;
        Component status;
        int color;
        if (menu.isActive()) {
            status = Component.translatable("gui.mekaarsenal.turret.status.scanning");
            color = 0xFF7CE24C;
        } else {
            status = Component.translatable("gui.mekaarsenal.turret.status.no_power");
            color = 0xFFFF5C7A;
        }
        gfx.fill(x - 1, y - 2, x + 74, y + 9, 0x30000000);
        gfx.fill(x - 1, y - 2, x, y + 9, color);
        gfx.drawString(font, label("gui.mekaarsenal.turret.status"), x + 4, y, 0xFF8A939E, false);
        gfx.drawString(font, status, x + 58, y, color, false);

        float pulse = (Mth.sin((System.currentTimeMillis() % 1000L) / 1000.0F * Mth.TWO_PI) + 1.0F) / 2.0F;
        int alpha = Math.round(0x60 + pulse * 0x90);
        gfx.fill(151, 14, 156, 19, 0xFF000000 | (alpha << 16) | (0xE2 << 8) | 0x4C);
    }

    private String tierName() {
        return TurretTier.byOrdinal(menu.getTierOrdinal()).name().toLowerCase();
    }

    private Component label(String key) {
        return Component.translatable(key).withStyle(ChatFormatting.GRAY);
    }
}
