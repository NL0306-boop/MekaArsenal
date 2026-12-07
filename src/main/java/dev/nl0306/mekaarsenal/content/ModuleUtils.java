package dev.nl0306.mekaarsenal.content;

import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.gear.ModuleData;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModuleUtils {

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
          EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    private ModuleUtils() {
    }

    public static <M extends ICustomModule<M>> ItemStack findStack(LivingEntity entity, DeferredHolder<ModuleData<?>, ModuleData<M>> type) {
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (!stack.isEmpty() && IModuleHelper.INSTANCE.getIfEnabled(stack, type) != null) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static <M extends ICustomModule<M>> IModule<M> findEnabled(LivingEntity entity, DeferredHolder<ModuleData<?>, ModuleData<M>> type) {
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = entity.getItemBySlot(slot);
            IModule<M> module = IModuleHelper.INSTANCE.getIfEnabled(stack, type);
            if (module != null) {
                return module;
            }
        }
        return null;
    }

    public static <M extends ICustomModule<M>> boolean hasEnabled(LivingEntity entity, DeferredHolder<ModuleData<?>, ModuleData<M>> type) {
        return findEnabled(entity, type) != null;
    }
}
