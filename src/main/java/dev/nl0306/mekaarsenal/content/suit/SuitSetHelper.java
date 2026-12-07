package dev.nl0306.mekaarsenal.content.suit;

import mekanism.api.gear.IModuleHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

public final class SuitSetHelper {

    private static final EquipmentSlot[] SUIT_SLOTS = {
          EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private SuitSetHelper() {
    }

    public static boolean hasFullMekaSuit(LivingEntity entity) {
        for (EquipmentSlot slot : SUIT_SLOTS) {
            if (IModuleHelper.INSTANCE.getModuleContainer(entity.getItemBySlot(slot)) == null) {
                return false;
            }
        }
        return true;
    }
}
