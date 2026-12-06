package dev.nl0306.mekaarsenal;

import com.mojang.logging.LogUtils;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import mekanism.common.registries.MekanismCreativeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

@Mod(MekaArsenal.MODID)
public class MekaArsenal {
    public static final String MODID = "mekaarsenal";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MekaArsenal(IEventBus modEventBus, ModContainer modContainer) {
        MekaArsenalModules.MODULES.register(modEventBus);
        MekaArsenalItems.ITEMS.register(modEventBus);
        modEventBus.addListener(this::addCreative);
        modContainer.registerConfig(ModConfig.Type.COMMON, MekaArsenalConfig.SPEC);
        LOGGER.info("MekaArsenal loaded");
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == MekanismCreativeTabs.MEKANISM.getKey()) {
            event.accept(MekaArsenalItems.MODULE_BARRIER_UNIT.get());
        }
    }
}
