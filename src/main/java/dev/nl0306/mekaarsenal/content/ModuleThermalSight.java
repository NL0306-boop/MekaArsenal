package dev.nl0306.mekaarsenal.content;

import java.util.function.Consumer;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ModuleThermalSight implements ICustomModule<ModuleThermalSight> {

    public ModuleThermalSight(IModule<ModuleThermalSight> module) {
    }

    @Override
    public void addHUDStrings(IModule<ModuleThermalSight> module, IModuleContainer moduleContainer, ItemStack stack, Player player,
          Consumer<Component> hudStringAdder) {
        if (module.isEnabled()) {
            hudStringAdder.accept(Component.translatable("hud.module.mekaarsenal.thermal_sight.active"));
        }
    }
}
