package dev.nl0306.mekaarsenal;

import com.mojang.logging.LogUtils;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlockEntities;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlocks;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import mekanism.api.security.IBlockSecurityUtils;
import mekanism.common.registries.MekanismCreativeTabs;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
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

    public MekaArsenal(IEventBus modEventBus, ModContainer modContainer) {
        MekaArsenalModules.MODULES.register(modEventBus);
        MekaArsenalItems.ITEMS.register(modEventBus);
        MekaArsenalBlocks.BLOCKS.register(modEventBus);
        MekaArsenalBlocks.ITEMS.register(modEventBus);
        MekaArsenalBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        MekaArsenalDamageTypes.DAMAGE_TYPES.register(modEventBus);
        MekaArsenalDataComponents.DATA_COMPONENTS.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::registerCapabilities);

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
            event.accept(MekaArsenalBlocks.LASER_TURRET_ITEM.get());
            event.accept(MekaArsenalBlocks.CHEMICAL_TURRET_ITEM.get());
            event.accept(MekaArsenalBlocks.RESONANCE_TURRET_ITEM.get());
            event.accept(MekaArsenalItems.RAILGUN.get());
            event.accept(MekaArsenalItems.PLASMA_RIFLE.get());
        } else if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(MekaArsenalBlocks.LASER_TURRET_ITEM.get());
            event.accept(MekaArsenalBlocks.CHEMICAL_TURRET_ITEM.get());
            event.accept(MekaArsenalBlocks.RESONANCE_TURRET_ITEM.get());
            event.accept(MekaArsenalItems.RAILGUN.get());
            event.accept(MekaArsenalItems.PLASMA_RIFLE.get());
        }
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
        ICapabilityProvider<ItemStack, Void, IEnergyStorage> railgunEnergy =
              (stack, side) -> new ComponentEnergyStorage(stack, MekaArsenalDataComponents.ENERGY.get(),
                    (int) Math.min(Integer.MAX_VALUE, MekaArsenalConfig.RAILGUN_CAPACITY.get()));
        ICapabilityProvider<ItemStack, Void, IEnergyStorage> plasmaRifleEnergy =
              (stack, side) -> new ComponentEnergyStorage(stack, MekaArsenalDataComponents.ENERGY.get(),
                    (int) Math.min(Integer.MAX_VALUE, MekaArsenalConfig.PLASMA_RIFLE_CAPACITY.get()));
        event.registerItem(Capabilities.EnergyStorage.ITEM, railgunEnergy, MekaArsenalItems.RAILGUN.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM, plasmaRifleEnergy, MekaArsenalItems.PLASMA_RIFLE.get());
    }
}
