package dev.nl0306.mekaarsenal.content;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class ModuleKineticAccumulator implements ICustomModule<ModuleKineticAccumulator> {

    public ModuleKineticAccumulator(IModule<ModuleKineticAccumulator> module) {
    }

    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
          EquipmentSlot.FEET};

    private ModuleKineticAccumulator() {
    }

    public static void tryHarvestEnergy(Player player, float damage) {
        if (damage <= 0 || !ModuleUtils.hasEnabled(player, MekaArsenalModules.KINETIC_ACCUMULATOR)) {
            return;
        }
        long energy = Math.round(damage * MekaArsenalConfig.KINETIC_ENERGY_PER_DAMAGE.get());
        if (energy <= 0) {
            return;
        }
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (energy <= 0) {
                return;
            }
            ItemStack armor = player.getItemBySlot(slot);
            if (armor.isEmpty()) {
                continue;
            }
            IEnergyStorage storage = armor.getCapability(Capabilities.EnergyStorage.ITEM);
            if (storage != null && storage.getMaxEnergyStored() > storage.getEnergyStored()) {
                energy -= storage.receiveEnergy((int) Math.min(Integer.MAX_VALUE, energy), false);
            }
        }
    }
}
