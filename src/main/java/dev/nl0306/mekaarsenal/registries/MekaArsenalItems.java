package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.weapon.PlasmaRifleItem;
import dev.nl0306.mekaarsenal.content.weapon.PoloniumCanisterItem;
import dev.nl0306.mekaarsenal.content.weapon.RailgunItem;
import mekanism.common.item.ItemModule;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekaArsenalItems {

    private MekaArsenalItems() {
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MekaArsenal.MODID);

    public static final DeferredItem<ItemModule> MODULE_BARRIER_UNIT = ITEMS.register("module_barrier_unit",
          () -> new ItemModule(() -> MekaArsenalModules.BARRIER_UNIT, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_IMPULSE_UNIT = ITEMS.register("module_impulse_unit",
          () -> new ItemModule(() -> MekaArsenalModules.IMPULSE_UNIT, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_RESONANCE_UNIT = ITEMS.register("module_resonance_unit",
          () -> new ItemModule(() -> MekaArsenalModules.RESONANCE_UNIT, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_ARC_UNIT = ITEMS.register("module_arc_unit",
          () -> new ItemModule(() -> MekaArsenalModules.ARC_UNIT, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_ANCHOR_UNIT = ITEMS.register("module_anchor_unit",
          () -> new ItemModule(() -> MekaArsenalModules.ANCHOR_UNIT, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_ENERGY_CELL_UNIT = ITEMS.register("module_energy_cell_unit",
          () -> new ItemModule(() -> MekaArsenalModules.ENERGY_CELL_UNIT, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_AMPLIFIER_UNIT = ITEMS.register("module_amplifier_unit",
          () -> new ItemModule(() -> MekaArsenalModules.AMPLIFIER_UNIT, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_POLONIUM_INJECTOR = ITEMS.register("module_polonium_injector",
          () -> new ItemModule(() -> MekaArsenalModules.POLONIUM_INJECTOR, new Item.Properties()));

    public static final DeferredItem<PoloniumCanisterItem> POLONIUM_CANISTER = ITEMS.register("polonium_canister",
          () -> new PoloniumCanisterItem(new Item.Properties().stacksTo(1)
                .component(MekaArsenalDataComponents.DOSES.get(), PoloniumCanisterItem.MAX_DOSES)));

    public static final DeferredItem<RailgunItem> RAILGUN = ITEMS.register("railgun",
          () -> new RailgunItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<PlasmaRifleItem> PLASMA_RIFLE = ITEMS.register("plasma_rifle",
          () -> new PlasmaRifleItem(new Item.Properties().stacksTo(1)));
}
