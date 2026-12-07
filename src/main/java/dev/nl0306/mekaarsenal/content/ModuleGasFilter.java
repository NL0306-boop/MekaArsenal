package dev.nl0306.mekaarsenal.content;

import java.util.function.Consumer;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.gear.IModuleHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;

public class ModuleGasFilter implements ICustomModule<ModuleGasFilter> {

    public ModuleGasFilter(IModule<ModuleGasFilter> module) {
    }

    public static boolean isProtected(LivingEntity entity) {
        ItemStack helmet = entity.getItemBySlot(EquipmentSlot.HEAD);
        return IModuleHelper.INSTANCE.getIfEnabled(helmet, MekaArsenalModules.GAS_FILTER) != null;
    }

    @Override
    public void addHUDStrings(IModule<ModuleGasFilter> module, IModuleContainer moduleContainer, ItemStack stack, Player player,
          Consumer<Component> hudStringAdder) {
        hudStringAdder.accept(Component.translatable("hud." + module.getData().getTranslationKey()));
    }
}
