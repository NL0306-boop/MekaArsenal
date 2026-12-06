package dev.nl0306.mekaarsenal.content.weapon;

import mekanism.api.chemical.ChemicalStack;
import mekanism.common.registries.MekanismChemicals;

final class ChemicalAmmoMapping {

    private ChemicalAmmoMapping() {
    }

    static AmmoCanisterItem.Type effectOf(ChemicalStack content) {
        if (content.isEmpty() || content.getAmount() <= 0) {
            return null;
        }
        var chemical = content.getChemical();
        if (chemical == MekanismChemicals.HYDROGEN.get()) {
            return AmmoCanisterItem.Type.EXPLOSIVE;
        }
        if (chemical == MekanismChemicals.OXYGEN.get() || chemical == MekanismChemicals.ETHENE.get()
              || chemical == MekanismChemicals.SODIUM.get()) {
            return AmmoCanisterItem.Type.INCENDIARY;
        }
        if (chemical == MekanismChemicals.CHLORINE.get()) {
            return AmmoCanisterItem.Type.POISON;
        }
        if (chemical == MekanismChemicals.SULFURIC_ACID.get() || chemical == MekanismChemicals.SULFUR_DIOXIDE.get()) {
            return AmmoCanisterItem.Type.ACID;
        }
        if (chemical == MekanismChemicals.POLONIUM.get()) {
            return AmmoCanisterItem.Type.POLONIUM;
        }
        if (chemical == MekanismChemicals.FISSILE_FUEL.get() || chemical == MekanismChemicals.URANIUM_HEXAFLUORIDE.get()
              || chemical == MekanismChemicals.NUCLEAR_WASTE.get()) {
            return AmmoCanisterItem.Type.YELLOWCAKE;
        }
        return AmmoCanisterItem.Type.POISON;
    }
}
