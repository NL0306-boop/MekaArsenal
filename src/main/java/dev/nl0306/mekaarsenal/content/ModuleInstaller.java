package dev.nl0306.mekaarsenal.content;

import dev.nl0306.mekaarsenal.MekaArsenal;
import mekanism.api.gear.ModuleData;
import mekanism.common.content.gear.ModuleContainer;
import mekanism.common.content.gear.ModuleHelper;
import mekanism.common.item.ItemModule;
import mekanism.common.registries.MekanismDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ModuleInstaller {

    private ModuleInstaller() {
    }

    public static InteractionResult tryInstall(Player player, ItemStack moduleStack) {
        if (!(moduleStack.getItem() instanceof ItemModule moduleItem)) {
            return InteractionResult.PASS;
        }
        Holder<ModuleData<?>> data = moduleItem.getModuleData();
        if (data.unwrapKey().map(key -> !key.location().getNamespace().equals(MekaArsenal.MODID)).orElse(true)) {
            return InteractionResult.PASS;
        }
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
              EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack armor = player.getItemBySlot(slot);
            if (armor.isEmpty() || !ArmorModuleSupport.supports(armor, data)) {
                continue;
            }
            ModuleContainer container = ModuleHelper.get().getModuleContainer(armor);
            if (container == null) {
                container = armor.getOrDefault(MekanismDataComponents.MODULE_CONTAINER.get(), ModuleContainer.EMPTY);
            }
            if (container.installedCount(data.value()) >= data.value().getMaxStackSize()) {
                player.displayClientMessage(Component.translatable("msg.mekaarsenal.module.full", armor.getHoverName()), true);
                return InteractionResult.FAIL;
            }
            int added = container.addModule(player.registryAccess(), armor, data, moduleStack.getCount());
            if (added > 0) {
                player.setItemSlot(slot, armor);
                moduleStack.shrink(added);
                player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(),
                      SoundSource.PLAYERS, 0.8F, 1.2F);
                player.displayClientMessage(Component.translatable("msg.mekaarsenal.module.installed",
                      data.value(), armor.getHoverName()), true);
                return InteractionResult.SUCCESS;
            }
        }
        player.displayClientMessage(Component.translatable("msg.mekaarsenal.module.no_armor", data.value()), true);
        return InteractionResult.PASS;
    }
}
