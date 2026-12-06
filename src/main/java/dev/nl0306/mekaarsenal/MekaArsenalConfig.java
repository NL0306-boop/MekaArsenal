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

    public static final ModConfigSpec SPEC = BUILDER.build();

    private MekaArsenalConfig() {
    }
}
