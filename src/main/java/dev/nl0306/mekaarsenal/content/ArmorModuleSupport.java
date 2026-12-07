package dev.nl0306.mekaarsenal.content;

import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import mekanism.api.gear.ModuleData;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ArmorModuleSupport {

    private static final Map<Item, Set<Holder<? extends ModuleData<?>>>> SUPPORT = new HashMap<>();

    static {
        register(new Item[] {Items.LEATHER_HELMET, Items.CHAINMAIL_HELMET, Items.IRON_HELMET, Items.GOLDEN_HELMET,
              Items.DIAMOND_HELMET, Items.NETHERITE_HELMET, Items.TURTLE_HELMET},
              MekaArsenalModules.THERMAL_SIGHT, MekaArsenalModules.GAS_FILTER);
        register(new Item[] {Items.LEATHER_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE, Items.IRON_CHESTPLATE, Items.GOLDEN_CHESTPLATE,
              Items.DIAMOND_CHESTPLATE, Items.NETHERITE_CHESTPLATE},
              MekaArsenalModules.BARRIER_UNIT, MekaArsenalModules.PHOTON_CLOAK,
              MekaArsenalModules.IMPULSE_UNIT, MekaArsenalModules.ARC_UNIT, MekaArsenalModules.RESONANCE_UNIT,
              MekaArsenalModules.ENERGY_CELL_UNIT);
        register(new Item[] {Items.LEATHER_LEGGINGS, Items.CHAINMAIL_LEGGINGS, Items.IRON_LEGGINGS, Items.GOLDEN_LEGGINGS,
              Items.DIAMOND_LEGGINGS, Items.NETHERITE_LEGGINGS},
              MekaArsenalModules.ENERGY_CELL_UNIT, MekaArsenalModules.ANCHOR_UNIT);
        register(new Item[] {Items.LEATHER_BOOTS, Items.CHAINMAIL_BOOTS, Items.IRON_BOOTS, Items.GOLDEN_BOOTS,
              Items.DIAMOND_BOOTS, Items.NETHERITE_BOOTS},
              MekaArsenalModules.KINETIC_ACCUMULATOR, MekaArsenalModules.ANCHOR_UNIT,
              MekaArsenalModules.ENERGY_CELL_UNIT);
    }

    private ArmorModuleSupport() {
    }

    @SafeVarargs
    private static void register(Item[] pieces, Holder<? extends ModuleData<?>>... modules) {
        for (Item piece : pieces) {
            SUPPORT.computeIfAbsent(piece, k -> new HashSet<>()).addAll(java.util.Arrays.asList(modules));
        }
    }

    public static boolean isVanillaArmor(Item item) {
        return SUPPORT.containsKey(item);
    }

    public static boolean supports(Item armor, Holder<? extends ModuleData<?>> module) {
        Set<Holder<? extends ModuleData<?>>> modules = SUPPORT.get(armor);
        return modules != null && modules.contains(module);
    }

    public static boolean supports(ItemStack armor, Holder<? extends ModuleData<?>> module) {
        return supports(armor.getItem(), module);
    }

    public static Map<Item, Set<Holder<? extends ModuleData<?>>>> table() {
        return SUPPORT;
    }
}
