package dev.nl0306.mekaarsenal.content;

import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import java.util.function.Consumer;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ModuleAnchorUnit implements ICustomModule<ModuleAnchorUnit> {

    public ModuleAnchorUnit(IModule<ModuleAnchorUnit> module) {
    }

    public static boolean isAnchored(LivingEntity entity) {
        return ModuleUtils.hasEnabled(entity, MekaArsenalModules.ANCHOR_UNIT);
    }

    @Override
    public void addHUDStrings(IModule<ModuleAnchorUnit> module, IModuleContainer moduleContainer, ItemStack stack, Player player,
          Consumer<Component> hudStringAdder) {
        if (module.isEnabled()) {
            hudStringAdder.accept(Component.translatable("hud.module.mekaarsenal.anchor_unit"));
        }
    }
}
