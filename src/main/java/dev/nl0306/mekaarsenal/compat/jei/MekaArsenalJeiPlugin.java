package dev.nl0306.mekaarsenal.compat.jei;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlocks;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class MekaArsenalJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(MekaArsenal.MODID, "jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(MekaArsenalItems.MODULE_BARRIER_UNIT.get(), Component.translatable("description.mekaarsenal.barrier_unit"));
        registration.addIngredientInfo(MekaArsenalItems.MODULE_IMPULSE_UNIT.get(), Component.translatable("description.mekaarsenal.impulse_unit"));
        registration.addIngredientInfo(MekaArsenalItems.MODULE_RESONANCE_UNIT.get(), Component.translatable("description.mekaarsenal.resonance_unit"));
        registration.addIngredientInfo(MekaArsenalItems.MODULE_ARC_UNIT.get(), Component.translatable("description.mekaarsenal.arc_unit"));
        registration.addIngredientInfo(MekaArsenalItems.MODULE_ANCHOR_UNIT.get(), Component.translatable("description.mekaarsenal.anchor_unit"));
        registration.addIngredientInfo(MekaArsenalItems.MODULE_ENERGY_CELL_UNIT.get(), Component.translatable("description.mekaarsenal.energy_cell_unit"));
        registration.addIngredientInfo(MekaArsenalItems.MODULE_AMPLIFIER_UNIT.get(), Component.translatable("description.mekaarsenal.amplifier_unit"));
        registration.addIngredientInfo(MekaArsenalItems.MODULE_AMMO_INJECTOR.get(), Component.translatable("description.mekaarsenal.ammo_injector"));
        registration.addIngredientInfo(MekaArsenalItems.MODULE_KINETIC_ACCUMULATOR.get(), Component.translatable("description.mekaarsenal.kinetic_accumulator"));
        registration.addIngredientInfo(MekaArsenalItems.MODULE_PHOTON_CLOAK.get(), Component.translatable("description.mekaarsenal.photon_cloak"));
        registration.addIngredientInfo(MekaArsenalItems.MODULE_THERMAL_SIGHT.get(), Component.translatable("description.mekaarsenal.thermal_sight"));
        registration.addIngredientInfo(MekaArsenalItems.POLONIUM_CANISTER.get(), Component.translatable("description.mekaarsenal.polonium_canister"));
        registration.addIngredientInfo(MekaArsenalItems.YELLOWCAKE_CANISTER.get(), Component.translatable("description.mekaarsenal.yellowcake_canister"));
        registration.addIngredientInfo(MekaArsenalItems.INCENDIARY_CANISTER.get(), Component.translatable("description.mekaarsenal.incendiary_canister"));
        registration.addIngredientInfo(MekaArsenalItems.CRYO_CANISTER.get(), Component.translatable("description.mekaarsenal.cryo_canister"));
        registration.addIngredientInfo(MekaArsenalItems.EXPLOSIVE_CANISTER.get(), Component.translatable("description.mekaarsenal.explosive_canister"));
        registration.addIngredientInfo(MekaArsenalItems.CHEMICAL_CARTRIDGE.get(), Component.translatable("description.mekaarsenal.chemical_cartridge"));
        registration.addIngredientInfo(MekaArsenalItems.RAILGUN.get(), Component.translatable("description.mekaarsenal.railgun"));
        registration.addIngredientInfo(MekaArsenalItems.PLASMA_RIFLE.get(), Component.translatable("description.mekaarsenal.plasma_rifle"));
        registration.addIngredientInfo(MekaArsenalItems.GAUSS_SHOTGUN.get(), Component.translatable("description.mekaarsenal.gauss_shotgun"));
        registration.addIngredientInfo(MekaArsenalBlocks.LASER_TURRET_ITEM.get(), Component.translatable("description.mekaarsenal.laser_turret"));
        registration.addIngredientInfo(MekaArsenalBlocks.CHEMICAL_TURRET_ITEM.get(), Component.translatable("description.mekaarsenal.chemical_turret"));
        registration.addIngredientInfo(MekaArsenalBlocks.RESONANCE_TURRET_ITEM.get(), Component.translatable("description.mekaarsenal.resonance_turret"));
        registration.addIngredientInfo(MekaArsenalItems.TURRET_UPGRADE_ADVANCED.get(), Component.translatable("description.mekaarsenal.turret_upgrade_advanced"));
        registration.addIngredientInfo(MekaArsenalItems.TURRET_UPGRADE_ELITE.get(), Component.translatable("description.mekaarsenal.turret_upgrade_elite"));
        registration.addIngredientInfo(MekaArsenalItems.TURRET_UPGRADE_ATOMIC.get(), Component.translatable("description.mekaarsenal.turret_upgrade_atomic"));
        registration.addIngredientInfo(MekaArsenalItems.TURRET_DRONE_ITEM.get(), Component.translatable("description.mekaarsenal.turret_drone"));
    }
}
