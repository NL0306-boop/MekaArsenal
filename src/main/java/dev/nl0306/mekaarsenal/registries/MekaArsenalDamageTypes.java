package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekaArsenalDamageTypes {

    private MekaArsenalDamageTypes() {
    }

    public static final DeferredRegister<DamageType> DAMAGE_TYPES = DeferredRegister.create(Registries.DAMAGE_TYPE, MekaArsenal.MODID);

    public static final DeferredHolder<DamageType, DamageType> RESONANCE = DAMAGE_TYPES.register("resonance",
          () -> new DamageType("mekaarsenal.resonance", DamageScaling.NEVER, 0.0F));

    public static final DeferredHolder<DamageType, DamageType> ARC = DAMAGE_TYPES.register("arc",
          () -> new DamageType("mekaarsenal.arc", DamageScaling.NEVER, 0.1F));

    public static final DeferredHolder<DamageType, DamageType> RAILGUN = DAMAGE_TYPES.register("railgun",
          () -> new DamageType("mekaarsenal.railgun", DamageScaling.NEVER, 0.1F));

    public static final DeferredHolder<DamageType, DamageType> PLASMA = DAMAGE_TYPES.register("plasma",
          () -> new DamageType("mekaarsenal.plasma", DamageScaling.NEVER, 0.1F));

    public static final DeferredHolder<DamageType, DamageType> GAUSS = DAMAGE_TYPES.register("gauss",
          () -> new DamageType("mekaarsenal.gauss", DamageScaling.NEVER, 0.1F));
}
