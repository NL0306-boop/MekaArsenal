package dev.nl0306.mekaarsenal;

import com.mojang.logging.LogUtils;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlockEntities;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import mekanism.api.MekanismAPI;
import mekanism.api.MekanismIMC;
import mekanism.api.gear.ModuleData;
import dev.nl0306.mekaarsenal.content.ArmorModuleSupport;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlocks;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import dev.nl0306.mekaarsenal.registries.MekaArsenalEntities;
import dev.nl0306.mekaarsenal.registries.MekaArsenalSounds;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.registries.MekaArsenalMenus;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import mekanism.api.security.IBlockSecurityUtils;
import mekanism.common.registries.MekanismCreativeTabs;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

@Mod(MekaArsenal.MODID)
public class MekaArsenal {
    public static final String MODID = "mekaarsenal";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public MekaArsenal(IEventBus modEventBus, ModContainer modContainer) {
        MekaArsenalModules.MODULES.register(modEventBus);
        MekaArsenalItems.ITEMS.register(modEventBus);
        MekaArsenalBlocks.BLOCKS.register(modEventBus);
        MekaArsenalBlocks.ITEMS.register(modEventBus);
        MekaArsenalBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        MekaArsenalMenus.MENUS.register(modEventBus);
        MekaArsenalEntities.ENTITY_TYPES.register(modEventBus);
        MekaArsenalDamageTypes.DAMAGE_TYPES.register(modEventBus);
        MekaArsenalDataComponents.DATA_COMPONENTS.register(modEventBus);
        MekaArsenalSounds.SOUNDS.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::enqueueIMC);

        NeoForge.EVENT_BUS.register(new MekaArsenalEvents());

        modContainer.registerConfig(ModConfig.Type.COMMON, MekaArsenalConfig.SPEC);
        LOGGER.info("MekaArsenal loaded");
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == MekanismCreativeTabs.MEKANISM.getKey()) {
            event.accept(MekaArsenalItems.MODULE_BARRIER_UNIT.get());
            event.accept(MekaArsenalItems.MODULE_IMPULSE_UNIT.get());
            event.accept(MekaArsenalItems.MODULE_RESONANCE_UNIT.get());
            event.accept(MekaArsenalItems.MODULE_ARC_UNIT.get());
            event.accept(MekaArsenalItems.MODULE_ANCHOR_UNIT.get());
            event.accept(MekaArsenalItems.MODULE_ENERGY_CELL_UNIT.get());
            event.accept(MekaArsenalItems.MODULE_AMPLIFIER_UNIT.get());
            event.accept(MekaArsenalItems.MODULE_AMMO_INJECTOR.get());
            event.accept(MekaArsenalItems.MODULE_KINETIC_ACCUMULATOR.get());
            event.accept(MekaArsenalItems.MODULE_PHOTON_CLOAK.get());
            event.accept(MekaArsenalItems.MODULE_THERMAL_SIGHT.get());
            event.accept(MekaArsenalItems.MODULE_WRIST_BLADES.get());
            event.accept(MekaArsenalItems.MODULE_SHOULDER_ROCKETS.get());
            event.accept(MekaArsenalItems.MODULE_GAS_FILTER.get());
            event.accept(MekaArsenalItems.MODULE_ANTIMATTER_SHIELD.get());
            event.accept(MekaArsenalItems.MODULE_EFFICIENCY_UNIT.get());
            event.accept(MekaArsenalItems.ANTIMATTER_SLUG.get());
            event.accept(MekaArsenalItems.GAS_GRENADE.get());
            event.accept(MekaArsenalItems.POLONIUM_CANISTER.get());
            event.accept(MekaArsenalItems.YELLOWCAKE_CANISTER.get());
            event.accept(MekaArsenalItems.INCENDIARY_CANISTER.get());
            event.accept(MekaArsenalItems.CRYO_CANISTER.get());
            event.accept(MekaArsenalItems.EXPLOSIVE_CANISTER.get());
            event.accept(MekaArsenalItems.CHEMICAL_CARTRIDGE.get());
            event.accept(MekaArsenalBlocks.LASER_TURRET_ITEM.get());
            event.accept(MekaArsenalBlocks.CHEMICAL_TURRET_ITEM.get());
            event.accept(MekaArsenalBlocks.RESONANCE_TURRET_ITEM.get());
            event.accept(MekaArsenalItems.RAILGUN.get());
            event.accept(MekaArsenalItems.PLASMA_RIFLE.get());
            event.accept(MekaArsenalItems.GAUSS_SHOTGUN.get());
            event.accept(MekaArsenalItems.MINIGUN.get());
            event.accept(MekaArsenalItems.CHEMICAL_SPRAYER.get());
            event.accept(MekaArsenalItems.ATTACHMENT_OPTIC.get());
            event.accept(MekaArsenalItems.ATTACHMENT_COLLIMATOR.get());
            event.accept(MekaArsenalItems.ATTACHMENT_LASER.get());
            event.accept(MekaArsenalItems.ATTACHMENT_ACCELERATOR.get());
            event.accept(MekaArsenalItems.ATTACHMENT_LONG_SCOPE.get());
            event.accept(MekaArsenalItems.TURRET_UPGRADE_ADVANCED.get());
            event.accept(MekaArsenalItems.TURRET_UPGRADE_ELITE.get());
            event.accept(MekaArsenalItems.TURRET_UPGRADE_ATOMIC.get());
            event.accept(MekaArsenalItems.TURRET_DRONE_ITEM.get());
            event.accept(MekaArsenalItems.GRENADE_LAUNCHER.get());
            event.accept(MekaArsenalItems.CHEMICAL_SPRAYER.get());
            event.accept(MekaArsenalItems.SMOKE_GRENADE_SMALL.get());
            event.accept(MekaArsenalItems.SMOKE_GRENADE_LARGE.get());
            event.accept(MekaArsenalItems.SUIT_ROCKET.get());
            event.accept(MekaArsenalBlocks.FLAK_TURRET_ITEM.get());
            event.accept(MekaArsenalBlocks.AA_CANNON_TURRET_ITEM.get());
            event.accept(MekaArsenalItems.TASER.get());
            event.accept(MekaArsenalItems.BINOCULARS.get());
        } else if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(MekaArsenalBlocks.LASER_TURRET_ITEM.get());
            event.accept(MekaArsenalBlocks.CHEMICAL_TURRET_ITEM.get());
            event.accept(MekaArsenalBlocks.RESONANCE_TURRET_ITEM.get());
            event.accept(MekaArsenalItems.RAILGUN.get());
            event.accept(MekaArsenalItems.PLASMA_RIFLE.get());
            event.accept(MekaArsenalItems.GAUSS_SHOTGUN.get());
            event.accept(MekaArsenalItems.MINIGUN.get());
            event.accept(MekaArsenalItems.GRENADE_LAUNCHER.get());
            event.accept(MekaArsenalItems.CHEMICAL_SPRAYER.get());
            event.accept(MekaArsenalItems.SMOKE_GRENADE_SMALL.get());
            event.accept(MekaArsenalItems.SMOKE_GRENADE_LARGE.get());
            event.accept(MekaArsenalItems.GAS_GRENADE.get());
            event.accept(MekaArsenalItems.ANTIMATTER_SLUG.get());
            event.accept(MekaArsenalBlocks.FLAK_TURRET_ITEM.get());
            event.accept(MekaArsenalBlocks.AA_CANNON_TURRET_ITEM.get());
            event.accept(MekaArsenalItems.TASER.get());
            event.accept(MekaArsenalItems.BINOCULARS.get());
        }
    }

    private void enqueueIMC(InterModEnqueueEvent event) {
        MekanismIMC.addMekaSuitBodyarmorModules(MekaArsenalModules.WRIST_BLADES, MekaArsenalModules.SHOULDER_ROCKETS,
              MekaArsenalModules.ANTIMATTER_SHIELD);
        MekanismIMC.addMekaSuitHelmetModules(MekaArsenalModules.GAS_FILTER);
        registerGunModuleContainer(MekaArsenalItems.RAILGUN);
        registerGunModuleContainer(MekaArsenalItems.PLASMA_RIFLE);
        registerGunModuleContainer(MekaArsenalItems.GAUSS_SHOTGUN);
        registerGunModuleContainer(MekaArsenalItems.MINIGUN);
        registerGunModuleContainer(MekaArsenalItems.CHEMICAL_SPRAYER);
        registerGunModuleContainer(MekaArsenalItems.GRENADE_LAUNCHER);
        for (java.util.Map.Entry<Item, java.util.Set<Holder<? extends ModuleData<?>>>> entry
              : ArmorModuleSupport.table().entrySet()) {
            String method = MODID + ":add_modules_" + BuiltInRegistries.ITEM.getKey(entry.getKey()).getPath();
            MekanismIMC.addModuleContainer(BuiltInRegistries.ITEM.wrapAsHolder(entry.getKey()), method);
            for (Holder<? extends ModuleData<?>> module : entry.getValue()) {
                InterModComms.sendTo(MekanismAPI.MEKANISM_MODID, method, () -> module);
            }
        }
    }

    private void registerGunModuleContainer(net.neoforged.neoforge.registries.DeferredItem<? extends Item> weapon) {
        String method = MODID + ":add_gun_modules_" + weapon.getId().getPath();
        MekanismIMC.addModuleContainer(BuiltInRegistries.ITEM.wrapAsHolder(weapon.get()), method);
        InterModComms.sendTo(MekanismAPI.MEKANISM_MODID, method, () -> MekaArsenalModules.ENERGY_CELL_UNIT);
        InterModComms.sendTo(MekanismAPI.MEKANISM_MODID, method, () -> MekaArsenalModules.AMPLIFIER_UNIT);
        InterModComms.sendTo(MekanismAPI.MEKANISM_MODID, method, () -> MekaArsenalModules.AMMO_INJECTOR);
        InterModComms.sendTo(MekanismAPI.MEKANISM_MODID, method, () -> MekaArsenalModules.EFFICIENCY_UNIT);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, MekaArsenalBlockEntities.LASER_TURRET.get(),
              (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, MekaArsenalBlockEntities.CHEMICAL_TURRET.get(),
              (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, MekaArsenalBlockEntities.RESONANCE_TURRET.get(),
              (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(IBlockSecurityUtils.INSTANCE.securityCapability(), MekaArsenalBlockEntities.LASER_TURRET.get(),
              (be, side) -> be);
        event.registerBlockEntity(IBlockSecurityUtils.INSTANCE.ownerCapability(), MekaArsenalBlockEntities.LASER_TURRET.get(),
              (be, side) -> be);
        event.registerBlockEntity(IBlockSecurityUtils.INSTANCE.securityCapability(), MekaArsenalBlockEntities.CHEMICAL_TURRET.get(),
              (be, side) -> be);
        event.registerBlockEntity(IBlockSecurityUtils.INSTANCE.ownerCapability(), MekaArsenalBlockEntities.CHEMICAL_TURRET.get(),
              (be, side) -> be);
        event.registerBlockEntity(IBlockSecurityUtils.INSTANCE.securityCapability(), MekaArsenalBlockEntities.RESONANCE_TURRET.get(),
              (be, side) -> be);
        event.registerBlockEntity(IBlockSecurityUtils.INSTANCE.ownerCapability(), MekaArsenalBlockEntities.RESONANCE_TURRET.get(),
              (be, side) -> be);
        ICapabilityProvider<ItemStack, Void, IEnergyStorage> weaponEnergy = (stack, side) -> new ComponentEnergyStorage(stack,
              MekaArsenalDataComponents.ENERGY.get(),
              stack.getItem() instanceof ItemEnergyWeapon weapon
                    ? (int) Math.min(Integer.MAX_VALUE, weapon.getCapacity(stack))
                    : 0);
        event.registerItem(Capabilities.EnergyStorage.ITEM, weaponEnergy, MekaArsenalItems.RAILGUN.get(),
              MekaArsenalItems.PLASMA_RIFLE.get(), MekaArsenalItems.GAUSS_SHOTGUN.get(),
              MekaArsenalItems.MINIGUN.get(), MekaArsenalItems.GRENADE_LAUNCHER.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM,
              (stack, side) -> new ComponentEnergyStorage(stack, MekaArsenalDataComponents.ENERGY.get(),
                    (int) Math.min(Integer.MAX_VALUE, dev.nl0306.mekaarsenal.MekaArsenalConfig.DRONE_CAPACITY.get())),
              MekaArsenalItems.TURRET_DRONE_ITEM.get());
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(MekaArsenalEntities.TURRET_DRONE.get(), dev.nl0306.mekaarsenal.content.drone.TurretDroneEntity.createAttributes().build());
    }
}
