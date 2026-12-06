package dev.nl0306.mekaarsenal.client;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.world.item.ItemStack;

public final class WeaponCartridgeColor {

    private static final int EMPTY_COLOR = 0xFF2E3238;
    private static final float MIN_BRIGHTNESS = 0.35F;

    private WeaponCartridgeColor() {
    }

    public static int getStripColor(ItemStack stack) {
        ChemicalStack loaded = stack.get(MekaArsenalDataComponents.CHEMICAL_CONTENT.get());
        if (loaded == null || loaded.isEmpty() || loaded.getAmount() <= 0) {
            return EMPTY_COLOR;
        }
        int tint = loaded.getChemical().getTint();
        float fill = Math.min(1.0F, loaded.getAmount() / (float) MekaArsenalConfig.CARTRIDGE_CAPACITY.get());
        float factor = MIN_BRIGHTNESS + (1.0F - MIN_BRIGHTNESS) * fill;
        int r = (int) (((tint >> 16) & 0xFF) * factor);
        int g = (int) (((tint >> 8) & 0xFF) * factor);
        int b = (int) ((tint & 0xFF) * factor);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static int getGasColor(ItemStack stack) {
        ChemicalStack loaded = stack.get(MekaArsenalDataComponents.CHEMICAL_CONTENT.get());
        if (loaded == null || loaded.isEmpty() || loaded.getAmount() <= 0) {
            return 0xFFFFFFFF;
        }
        int tint = loaded.getChemical().getTint();
        if ((tint & 0xFFFFFF) == 0) {
            tint = 0xB9C4CF;
        }
        return 0xFF000000 | tint;
    }
}
