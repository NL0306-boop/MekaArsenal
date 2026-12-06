package dev.nl0306.mekaarsenal;

import net.neoforged.neoforge.common.ModConfigSpec;

public class MekaArsenalConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue BARRIER_RATIO = BUILDER
          .comment("Fraction of incoming damage absorbed by each installed Barrier Unit (0..1).")
          .defineInRange("barrier.absorptionRatioPerUnit", 0.2, 0.0, 1.0);

    public static final ModConfigSpec.LongValue BARRIER_ENERGY_PER_DAMAGE = BUILDER
          .comment("Energy (FE) consumed per point of damage absorbed by the Barrier Unit.")
          .defineInRange("barrier.energyPerDamage", 2500L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue IMPULSE_RADIUS = BUILDER
          .comment("Radius of the Impulse Unit's push/pull effect.")
          .defineInRange("impulse.radius", 6.0, 1.0, 32.0);

    public static final ModConfigSpec.LongValue IMPULSE_ENERGY_PER_ENTITY = BUILDER
          .comment("Energy (J) consumed per entity affected by the Impulse Unit.")
          .defineInRange("impulse.energyPerEntity", 10000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue RESONANCE_DAMAGE_PERCENT = BUILDER
          .comment("Fraction of the target's max health dealt as armor-ignoring damage by Absolute Resonance.")
          .defineInRange("resonance.damagePercent", 0.1, 0.0, 1.0);

    public static final ModConfigSpec.LongValue RESONANCE_ENERGY_BASE = BUILDER
          .comment("Base energy (J) cost of a Resonance strike.")
          .defineInRange("resonance.energyBase", 500000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue RESONANCE_ENERGY_PER_MAX_HEALTH = BUILDER
          .comment("Additional energy (J) per point of the target's max health for a Resonance strike.")
          .defineInRange("resonance.energyPerMaxHealth", 50000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue RESONANCE_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Resonance strikes per player.")
          .defineInRange("resonance.cooldownTicks", 60, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private MekaArsenalConfig() {
    }
}
