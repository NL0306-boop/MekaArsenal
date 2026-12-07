package dev.nl0306.mekaarsenal.content.turret;

import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import net.minecraft.world.item.Item;

public enum TurretTier {
    BASIC(1.0, 0.0, 1.0, 1.0),
    ADVANCED(2.0, 8.0, 0.75, 1.5),
    ELITE(3.0, 16.0, 0.6, 2.0),
    ATOMIC(5.0, 24.0, 0.5, 3.0);

    public final double damageMultiplier;
    public final double rangeBonus;
    public final double cooldownMultiplier;
    public final double energyMultiplier;

    TurretTier(double damageMultiplier, double rangeBonus, double cooldownMultiplier, double energyMultiplier) {
        this.damageMultiplier = damageMultiplier;
        this.rangeBonus = rangeBonus;
        this.cooldownMultiplier = cooldownMultiplier;
        this.energyMultiplier = energyMultiplier;
    }

    public boolean hasThermalSensor() {
        return ordinal() >= ELITE.ordinal();
    }

    public static TurretTier byOrdinal(int ordinal) {
        TurretTier[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : BASIC;
    }

    public static TurretTier byName(String name) {
        for (TurretTier tier : values()) {
            if (tier.name().equalsIgnoreCase(name)) {
                return tier;
            }
        }
        return BASIC;
    }

    public static TurretTier forUpgradeItem(Item item) {
        if (item == MekaArsenalItems.TURRET_UPGRADE_ADVANCED.get()) {
            return ADVANCED;
        }
        if (item == MekaArsenalItems.TURRET_UPGRADE_ELITE.get()) {
            return ELITE;
        }
        if (item == MekaArsenalItems.TURRET_UPGRADE_ATOMIC.get()) {
            return ATOMIC;
        }
        return null;
    }
}
