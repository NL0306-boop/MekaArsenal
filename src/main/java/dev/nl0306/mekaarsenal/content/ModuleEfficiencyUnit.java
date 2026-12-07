package dev.nl0306.mekaarsenal.content;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;

public class ModuleEfficiencyUnit implements ICustomModule<ModuleEfficiencyUnit> {

    public ModuleEfficiencyUnit(IModule<ModuleEfficiencyUnit> module) {
    }

    public static double getReduction(int installedCount) {
        return Math.min(0.9, MekaArsenalConfig.EFFICIENCY_UNIT_REDUCTION.get() * installedCount);
    }
}
