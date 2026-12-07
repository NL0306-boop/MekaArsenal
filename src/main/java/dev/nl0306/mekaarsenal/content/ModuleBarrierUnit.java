package dev.nl0306.mekaarsenal.content;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import java.util.function.Consumer;
import mekanism.api.functions.FloatSupplier;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.ICustomModule.ModuleDamageAbsorbInfo;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ModuleBarrierUnit implements ICustomModule<ModuleBarrierUnit> {

    public ModuleBarrierUnit(IModule<ModuleBarrierUnit> module) {
    }

    public static float getAbsorptionRatio(int installedCount) {
        return (float) Math.min(1.0, MekaArsenalConfig.BARRIER_RATIO.get() * installedCount);
    }

    public static long getEnergyCost(float ratio) {
        return Math.round(MekaArsenalConfig.BARRIER_ENERGY_PER_DAMAGE.get() * ratio);
    }

    @Override
    public ModuleDamageAbsorbInfo getDamageAbsorbInfo(IModule<ModuleBarrierUnit> module, DamageSource damageSource) {
        float ratio = getAbsorptionRatio(module.getInstalledCount());
        FloatSupplier absorptionRatio = () -> ratio;
        return new ModuleDamageAbsorbInfo(absorptionRatio, () -> getEnergyCost(ratio));
    }

    @Override
    public void addHUDStrings(IModule<ModuleBarrierUnit> module, IModuleContainer moduleContainer, ItemStack stack, Player player,
          Consumer<Component> hudStringAdder) {
        float ratio = getAbsorptionRatio(module.getInstalledCount());
        hudStringAdder.accept(Component.translatable("hud." + module.getData().getTranslationKey(), Math.round(ratio * 100)));
    }
}
