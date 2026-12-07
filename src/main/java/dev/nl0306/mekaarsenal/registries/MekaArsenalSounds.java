package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekaArsenalSounds {

    private MekaArsenalSounds() {
    }

    public static final DeferredRegister<SoundEvent> SOUNDS =
          DeferredRegister.create(Registries.SOUND_EVENT, MekaArsenal.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> WEAPON_INSERT =
          SOUNDS.register("weapon_insert", () -> SoundEvent.createVariableRangeEvent(MekaArsenal.id("weapon_insert")));

    public static final DeferredHolder<SoundEvent, SoundEvent> WEAPON_REMOVE =
          SOUNDS.register("weapon_remove", () -> SoundEvent.createVariableRangeEvent(MekaArsenal.id("weapon_remove")));

    public static final DeferredHolder<SoundEvent, SoundEvent> WEAPON_RECHARGE =
          SOUNDS.register("weapon_recharge", () -> SoundEvent.createVariableRangeEvent(MekaArsenal.id("weapon_recharge")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MINIGUN_SPINUP =
          SOUNDS.register("minigun_spinup", () -> SoundEvent.createVariableRangeEvent(MekaArsenal.id("minigun_spinup")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MINIGUN_FIRE =
          SOUNDS.register("minigun_fire", () -> SoundEvent.createVariableRangeEvent(MekaArsenal.id("minigun_fire")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MINIGUN_SPINDOWN =
          SOUNDS.register("minigun_spindown", () -> SoundEvent.createVariableRangeEvent(MekaArsenal.id("minigun_spindown")));

    public static final DeferredHolder<SoundEvent, SoundEvent> LAUNCHER_SHOT =
          SOUNDS.register("launcher_shot", () -> SoundEvent.createVariableRangeEvent(MekaArsenal.id("launcher_shot")));

    public static final DeferredHolder<SoundEvent, SoundEvent> FLAK_FIRE =
          SOUNDS.register("flak_fire", () -> SoundEvent.createVariableRangeEvent(MekaArsenal.id("flak_fire")));

    public static final DeferredHolder<SoundEvent, SoundEvent> ROCKET_LAUNCH =
          SOUNDS.register("rocket_launch", () -> SoundEvent.createVariableRangeEvent(MekaArsenal.id("rocket_launch")));
}
