package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.drone.TurretDroneEntity;
import dev.nl0306.mekaarsenal.content.grenade.GrenadeEntity;
import dev.nl0306.mekaarsenal.content.grenade.HomingRocketEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekaArsenalEntities {

    private MekaArsenalEntities() {
    }

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
          DeferredRegister.create(Registries.ENTITY_TYPE, MekaArsenal.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<TurretDroneEntity>> TURRET_DRONE =
          ENTITY_TYPES.register("turret_drone", () -> EntityType.Builder.<TurretDroneEntity>of(TurretDroneEntity::new, MobCategory.MISC)
                .sized(0.5F, 0.4F)
                .clientTrackingRange(8)
                .build("turret_drone"));

    public static final DeferredHolder<EntityType<?>, EntityType<GrenadeEntity>> GRENADE =
          ENTITY_TYPES.register("grenade", () -> EntityType.Builder.<GrenadeEntity>of(GrenadeEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(4)
                .updateInterval(10)
                .build("grenade"));

    public static final DeferredHolder<EntityType<?>, EntityType<HomingRocketEntity>> HOMING_ROCKET =
          ENTITY_TYPES.register("homing_rocket", () -> EntityType.Builder.<HomingRocketEntity>of(HomingRocketEntity::new, MobCategory.MISC)
                .sized(0.3F, 0.3F)
                .clientTrackingRange(6)
                .updateInterval(2)
                .build("homing_rocket"));
}
