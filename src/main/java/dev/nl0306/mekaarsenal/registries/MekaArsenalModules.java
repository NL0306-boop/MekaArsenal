package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.ModuleAntimatterShield;
import dev.nl0306.mekaarsenal.content.ModuleAmmoInjector;
import dev.nl0306.mekaarsenal.content.ModuleEfficiencyUnit;
import dev.nl0306.mekaarsenal.content.ModuleAmplifierUnit;
import dev.nl0306.mekaarsenal.content.ModuleArcUnit;
import dev.nl0306.mekaarsenal.content.ModuleAnchorUnit;
import dev.nl0306.mekaarsenal.content.ModuleBarrierUnit;
import dev.nl0306.mekaarsenal.content.ModuleEnergyCellUnit;
import dev.nl0306.mekaarsenal.content.ModuleGasFilter;
import dev.nl0306.mekaarsenal.content.ModuleImpulseUnit;
import dev.nl0306.mekaarsenal.content.ModuleKineticAccumulator;
import dev.nl0306.mekaarsenal.content.ModulePhotonCloak;
import dev.nl0306.mekaarsenal.content.ModuleResonanceUnit;
import dev.nl0306.mekaarsenal.content.ModuleThermalSight;
import dev.nl0306.mekaarsenal.content.suit.ModuleShoulderRockets;
import dev.nl0306.mekaarsenal.content.suit.ModuleWristBlades;
import mekanism.api.MekanismAPI;
import mekanism.api.gear.ModuleData;
import mekanism.api.gear.ModuleData.ModuleDataBuilder;
import mekanism.api.gear.config.ModuleColorConfig;
import mekanism.api.gear.config.ModuleEnumConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekaArsenalModules {

    private MekaArsenalModules() {
    }

    public static final DeferredRegister<ModuleData<?>> MODULES = DeferredRegister.create(MekanismAPI.MODULE_REGISTRY_NAME, MekaArsenal.MODID);

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleWristBlades>> WRIST_BLADES =
          MODULES.register("wrist_blades", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleWristBlades::new, (Holder<Item>) MekaArsenalItems.MODULE_WRIST_BLADES)
                      .maxStackSize(1)
                      .rendersHUD()
                      .addConfig(ModuleColorConfig.argb(MekaArsenal.id("blade_color"), ModuleWristBlades.DEFAULT_BLADE_COLOR),
                            ModuleColorConfig.ARGB_CODEC, ModuleColorConfig.ARGB_STREAM_CODEC)
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleShoulderRockets>> SHOULDER_ROCKETS =
          MODULES.register("shoulder_rockets", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleShoulderRockets::new, (Holder<Item>) MekaArsenalItems.MODULE_SHOULDER_ROCKETS)
                      .maxStackSize(1)
                      .rendersHUD()
                      .addConfig(ModuleColorConfig.argb(MekaArsenal.id("rocket_color"), ModuleShoulderRockets.DEFAULT_ROCKET_COLOR),
                            ModuleColorConfig.ARGB_CODEC, ModuleColorConfig.ARGB_STREAM_CODEC)
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleBarrierUnit>> BARRIER_UNIT =
          MODULES.register("barrier_unit", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleBarrierUnit::new, (Holder<Item>) MekaArsenalItems.MODULE_BARRIER_UNIT)
                      .maxStackSize(4)
                      .rendersHUD()
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleImpulseUnit>> IMPULSE_UNIT =
          MODULES.register("impulse_unit", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleImpulseUnit::new, (Holder<Item>) MekaArsenalItems.MODULE_IMPULSE_UNIT)
                      .maxStackSize(1)
                      .handlesModeChange()
                      .rendersHUD()
                      .addConfig(
                            ModuleEnumConfig.create(ModuleImpulseUnit.IMPULSE_MODE, ModuleImpulseUnit.Mode.PUSH),
                            ModuleEnumConfig.codec(ModuleImpulseUnit.Mode.CODEC),
                            ModuleEnumConfig.streamCodec(ModuleImpulseUnit.Mode.STREAM_CODEC)
                      )
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleResonanceUnit>> RESONANCE_UNIT =
          MODULES.register("resonance_unit", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleResonanceUnit::new, (Holder<Item>) MekaArsenalItems.MODULE_RESONANCE_UNIT)
                      .maxStackSize(1)
                      .rendersHUD()
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleArcUnit>> ARC_UNIT =
          MODULES.register("arc_unit", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleArcUnit::new, (Holder<Item>) MekaArsenalItems.MODULE_ARC_UNIT)
                      .maxStackSize(1)
                      .rendersHUD()
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleAnchorUnit>> ANCHOR_UNIT =
          MODULES.register("anchor_unit", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleAnchorUnit::new, (Holder<Item>) MekaArsenalItems.MODULE_ANCHOR_UNIT)
                      .maxStackSize(1)
                      .rendersHUD()
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleEnergyCellUnit>> ENERGY_CELL_UNIT =
          MODULES.register("energy_cell_unit", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleEnergyCellUnit::new, (Holder<Item>) MekaArsenalItems.MODULE_ENERGY_CELL_UNIT)
                      .maxStackSize(8)
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleAmplifierUnit>> AMPLIFIER_UNIT =
          MODULES.register("amplifier_unit", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleAmplifierUnit::new, (Holder<Item>) MekaArsenalItems.MODULE_AMPLIFIER_UNIT)
                      .maxStackSize(4)
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleKineticAccumulator>> KINETIC_ACCUMULATOR =
          MODULES.register("kinetic_accumulator", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleKineticAccumulator::new, (Holder<Item>) MekaArsenalItems.MODULE_KINETIC_ACCUMULATOR)
                      .maxStackSize(4)
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModulePhotonCloak>> PHOTON_CLOAK =
          MODULES.register("photon_cloak", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModulePhotonCloak::new, (Holder<Item>) MekaArsenalItems.MODULE_PHOTON_CLOAK)
                      .maxStackSize(1)
                      .rendersHUD()
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleThermalSight>> THERMAL_SIGHT =
          MODULES.register("thermal_sight", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleThermalSight::new, (Holder<Item>) MekaArsenalItems.MODULE_THERMAL_SIGHT)
                      .maxStackSize(1)
                      .rendersHUD()
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleAntimatterShield>> ANTIMATTER_SHIELD =
          MODULES.register("antimatter_shield", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleAntimatterShield::new, (Holder<Item>) MekaArsenalItems.MODULE_ANTIMATTER_SHIELD)
                      .maxStackSize(1)
                      .rendersHUD()
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleEfficiencyUnit>> EFFICIENCY_UNIT =
          MODULES.register("efficiency_unit", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleEfficiencyUnit::new, (Holder<Item>) MekaArsenalItems.MODULE_EFFICIENCY_UNIT)
                      .maxStackSize(4)
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleGasFilter>> GAS_FILTER =
          MODULES.register("gas_filter", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleGasFilter::new, (Holder<Item>) MekaArsenalItems.MODULE_GAS_FILTER)
                      .maxStackSize(1)
                      .rendersHUD()
          ));

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModuleAmmoInjector>> AMMO_INJECTOR =
          MODULES.register("ammo_injector", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModuleAmmoInjector::new, (Holder<Item>) MekaArsenalItems.MODULE_AMMO_INJECTOR)
                      .maxStackSize(1)
          ));
}
