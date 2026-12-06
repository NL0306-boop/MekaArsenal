package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.ModuleAmplifierUnit;
import dev.nl0306.mekaarsenal.content.ModuleArcUnit;
import dev.nl0306.mekaarsenal.content.ModuleAnchorUnit;
import dev.nl0306.mekaarsenal.content.ModuleBarrierUnit;
import dev.nl0306.mekaarsenal.content.ModuleEnergyCellUnit;
import dev.nl0306.mekaarsenal.content.ModuleImpulseUnit;
import dev.nl0306.mekaarsenal.content.ModulePoloniumInjector;
import dev.nl0306.mekaarsenal.content.ModuleResonanceUnit;
import mekanism.api.MekanismAPI;
import mekanism.api.gear.ModuleData;
import mekanism.api.gear.ModuleData.ModuleDataBuilder;
import mekanism.api.gear.config.ModuleEnumConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekaArsenalModules {

    private MekaArsenalModules() {
    }

    public static final DeferredRegister<ModuleData<?>> MODULES = DeferredRegister.create(MekanismAPI.MODULE_REGISTRY_NAME, MekaArsenal.MODID);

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

    public static final DeferredHolder<ModuleData<?>, ModuleData<ModulePoloniumInjector>> POLONIUM_INJECTOR =
          MODULES.register("polonium_injector", () -> new ModuleData<>(
                ModuleDataBuilder.custom(ModulePoloniumInjector::new, (Holder<Item>) MekaArsenalItems.MODULE_POLONIUM_INJECTOR)
                      .maxStackSize(1)
          ));
}
