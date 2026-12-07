package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.drone.TurretDroneItem;
import dev.nl0306.mekaarsenal.content.grenade.GrenadeLauncherItem;
import dev.nl0306.mekaarsenal.content.grenade.SmokeGrenadeItem;
import dev.nl0306.mekaarsenal.content.weapon.AmmoCanisterItem;
import dev.nl0306.mekaarsenal.content.weapon.AttachmentItem;
import dev.nl0306.mekaarsenal.content.weapon.BinocularsItem;
import dev.nl0306.mekaarsenal.content.weapon.TaserItem;
import dev.nl0306.mekaarsenal.content.weapon.ChemicalCartridgeItem;
import dev.nl0306.mekaarsenal.content.weapon.GaussShotgunItem;
import dev.nl0306.mekaarsenal.content.weapon.MinigunItem;
import dev.nl0306.mekaarsenal.content.weapon.WeaponAttachments;
import dev.nl0306.mekaarsenal.content.weapon.PlasmaRifleItem;
import dev.nl0306.mekaarsenal.content.weapon.RailgunItem;
import dev.nl0306.mekaarsenal.content.grenade.GasGrenadeItem;
import dev.nl0306.mekaarsenal.content.weapon.ChemicalSprayerItem;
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

    public static final DeferredItem<ItemModule> MODULE_KINETIC_ACCUMULATOR = ITEMS.register("module_kinetic_accumulator",
          () -> new ItemModule(() -> MekaArsenalModules.KINETIC_ACCUMULATOR, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_PHOTON_CLOAK = ITEMS.register("module_photon_cloak",
          () -> new ItemModule(() -> MekaArsenalModules.PHOTON_CLOAK, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_THERMAL_SIGHT = ITEMS.register("module_thermal_sight",
          () -> new ItemModule(() -> MekaArsenalModules.THERMAL_SIGHT, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_AMMO_INJECTOR = ITEMS.register("ammo_injector",
          () -> new ItemModule(() -> MekaArsenalModules.AMMO_INJECTOR, new Item.Properties()));

    public static final DeferredItem<AmmoCanisterItem> POLONIUM_CANISTER = ITEMS.register("polonium_canister",
          () -> new AmmoCanisterItem(AmmoCanisterItem.Type.POLONIUM, new Item.Properties().stacksTo(1)
                .component(MekaArsenalDataComponents.DOSES.get(), AmmoCanisterItem.MAX_DOSES)));

    public static final DeferredItem<AmmoCanisterItem> YELLOWCAKE_CANISTER = ITEMS.register("yellowcake_canister",
          () -> new AmmoCanisterItem(AmmoCanisterItem.Type.YELLOWCAKE, new Item.Properties().stacksTo(1)
                .component(MekaArsenalDataComponents.DOSES.get(), AmmoCanisterItem.MAX_DOSES)));

    public static final DeferredItem<AmmoCanisterItem> INCENDIARY_CANISTER = ITEMS.register("incendiary_canister",
          () -> new AmmoCanisterItem(AmmoCanisterItem.Type.INCENDIARY, new Item.Properties().stacksTo(1)
                .component(MekaArsenalDataComponents.DOSES.get(), AmmoCanisterItem.MAX_DOSES)));

    public static final DeferredItem<AmmoCanisterItem> CRYO_CANISTER = ITEMS.register("cryo_canister",
          () -> new AmmoCanisterItem(AmmoCanisterItem.Type.CRYO, new Item.Properties().stacksTo(1)
                .component(MekaArsenalDataComponents.DOSES.get(), AmmoCanisterItem.MAX_DOSES)));

    public static final DeferredItem<AmmoCanisterItem> EXPLOSIVE_CANISTER = ITEMS.register("explosive_canister",
          () -> new AmmoCanisterItem(AmmoCanisterItem.Type.EXPLOSIVE, new Item.Properties().stacksTo(1)
                .component(MekaArsenalDataComponents.DOSES.get(), AmmoCanisterItem.MAX_DOSES)));

    public static final DeferredItem<ChemicalCartridgeItem> CHEMICAL_CARTRIDGE = ITEMS.register("chemical_cartridge",
          () -> new ChemicalCartridgeItem(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<RailgunItem> RAILGUN = ITEMS.register("railgun",
          () -> new RailgunItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<PlasmaRifleItem> PLASMA_RIFLE = ITEMS.register("plasma_rifle",
          () -> new PlasmaRifleItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<GaussShotgunItem> GAUSS_SHOTGUN = ITEMS.register("gauss_shotgun",
          () -> new GaussShotgunItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<MinigunItem> MINIGUN = ITEMS.register("minigun",
          () -> new MinigunItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<GrenadeLauncherItem> GRENADE_LAUNCHER = ITEMS.register("grenade_launcher",
          () -> new GrenadeLauncherItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<SmokeGrenadeItem> SMOKE_GRENADE_SMALL = ITEMS.register("smoke_grenade_small",
          () -> new SmokeGrenadeItem(false, new Item.Properties().stacksTo(16)));

    public static final DeferredItem<SmokeGrenadeItem> SMOKE_GRENADE_LARGE = ITEMS.register("smoke_grenade_large",
          () -> new SmokeGrenadeItem(true, new Item.Properties().stacksTo(16)));

    public static final DeferredItem<Item> SUIT_ROCKET = ITEMS.register("suit_rocket",
          () -> new Item(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<ItemModule> MODULE_WRIST_BLADES = ITEMS.register("module_wrist_blades",
          () -> new ItemModule(() -> MekaArsenalModules.WRIST_BLADES, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_SHOULDER_ROCKETS = ITEMS.register("module_shoulder_rockets",
          () -> new ItemModule(() -> MekaArsenalModules.SHOULDER_ROCKETS, new Item.Properties()));

    public static final DeferredItem<AttachmentItem> ATTACHMENT_OPTIC = ITEMS.register("attachment_optic",
          () -> new AttachmentItem(WeaponAttachments.Slot.OPTIC, new Item.Properties()));

    public static final DeferredItem<AttachmentItem> ATTACHMENT_COLLIMATOR = ITEMS.register("attachment_collimator",
          () -> new AttachmentItem(WeaponAttachments.Slot.COLLIMATOR, new Item.Properties()));

    public static final DeferredItem<AttachmentItem> ATTACHMENT_LASER = ITEMS.register("attachment_laser",
          () -> new AttachmentItem(WeaponAttachments.Slot.LASER, new Item.Properties()));

    public static final DeferredItem<AttachmentItem> ATTACHMENT_ACCELERATOR = ITEMS.register("attachment_accelerator",
          () -> new AttachmentItem(WeaponAttachments.Slot.ACCELERATOR, new Item.Properties()));

    public static final DeferredItem<AttachmentItem> ATTACHMENT_LONG_SCOPE = ITEMS.register("attachment_long_scope",
          () -> new AttachmentItem(WeaponAttachments.Slot.LONG_SCOPE, new Item.Properties()));

    public static final DeferredItem<TaserItem> TASER = ITEMS.register("taser",
          () -> new TaserItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<BinocularsItem> BINOCULARS = ITEMS.register("binoculars",
          () -> new BinocularsItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<ChemicalSprayerItem> CHEMICAL_SPRAYER = ITEMS.register("chemical_sprayer",
          () -> new ChemicalSprayerItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<ItemModule> MODULE_GAS_FILTER = ITEMS.register("module_gas_filter",
          () -> new ItemModule(() -> MekaArsenalModules.GAS_FILTER, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_ANTIMATTER_SHIELD = ITEMS.register("module_antimatter_shield",
          () -> new ItemModule(() -> MekaArsenalModules.ANTIMATTER_SHIELD, new Item.Properties()));

    public static final DeferredItem<ItemModule> MODULE_EFFICIENCY_UNIT = ITEMS.register("module_efficiency_unit",
          () -> new ItemModule(() -> MekaArsenalModules.EFFICIENCY_UNIT, new Item.Properties()));

    public static final DeferredItem<Item> ANTIMATTER_SLUG = ITEMS.register("antimatter_slug",
          () -> new Item(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<GasGrenadeItem> GAS_GRENADE = ITEMS.register("gas_grenade",
          () -> new GasGrenadeItem(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<Item> TURRET_UPGRADE_ADVANCED = ITEMS.register("turret_upgrade_advanced",
          () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> TURRET_UPGRADE_ELITE = ITEMS.register("turret_upgrade_elite",
          () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> TURRET_UPGRADE_ATOMIC = ITEMS.register("turret_upgrade_atomic",
          () -> new Item(new Item.Properties()));

    public static final DeferredItem<TurretDroneItem> TURRET_DRONE_ITEM = ITEMS.register("turret_drone",
          () -> new TurretDroneItem(new Item.Properties().stacksTo(1)));
}
