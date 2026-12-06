package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.ModuleBarrierUnit;
import mekanism.api.MekanismAPI;
import mekanism.api.gear.ModuleData;
import mekanism.api.gear.ModuleData.ModuleDataBuilder;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.Holder;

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
}
