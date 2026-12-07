package dev.nl0306.mekaarsenal.content.grenade;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.ModuleAntimatterShield;
import dev.nl0306.mekaarsenal.content.ModuleGasFilter;
import dev.nl0306.mekaarsenal.content.suit.SuitSetHelper;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalEntities;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class GrenadeEntity extends ThrowableItemProjectile {

    public static final int SMALL_SMOKE_TICKS = 160;
    public static final int LARGE_SMOKE_TICKS = 400;

    private boolean smoking;
    private boolean stuck;
    private int stuckTicks;
    private int smokeLeft;
    private Vec3 sprayDir = Vec3.ZERO;

    public GrenadeEntity(EntityType<? extends GrenadeEntity> type, Level level) {
        super(type, level);
    }

    public GrenadeEntity(Level level, LivingEntity thrower, ItemStack stack) {
        super(MekaArsenalEntities.GRENADE.get(), thrower, level);
        setItem(stack);
    }

    public GrenadeEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(MekaArsenalEntities.GRENADE.get(), x, y, z, level);
        setItem(stack);
    }

    public boolean isLarge() {
        return getItem().getItem() instanceof SmokeGrenadeItem grenade && grenade.isLarge();
    }

    public boolean isChemical() {
        return getItem().getOrDefault(MekaArsenalDataComponents.CHEMICAL_CHARGE.get(), false);
    }

    public boolean isUranium() {
        return getItem().getOrDefault(MekaArsenalDataComponents.URANIUM_ROUND.get(), false);
    }

    public boolean isGas() {
        return getItem().getItem() instanceof GasGrenadeItem;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!smoking && !stuck) {
            detonate(result.getLocation());
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (smoking) {
            return;
        }
        if (isLarge() && !stuck) {
            stuck = true;
            stuckTicks = 0;
            sprayDir = Vec3.atLowerCornerOf(result.getDirection().getNormal()).normalize();
            setDeltaMovement(Vec3.ZERO);
            setNoGravity(true);
            if (level() instanceof ServerLevel serverLevel) {
                serverLevel.playSound(null, blockPosition(), SoundEvents.METAL_PLACE, SoundSource.PLAYERS, 0.8F, 0.7F);
            }
        } else {
            detonate(result.getLocation());
        }
    }

    private void detonate(Vec3 at) {
        if (level() instanceof ServerLevel serverLevel) {
            if (isUranium()) {
                float radius = MekaArsenalConfig.URANIUM_ROUND_EXPLOSION.get().floatValue();
                if (radius > 0.0F) {
                    serverLevel.explode(this, getX(), getY(), getZ(), radius, Level.ExplosionInteraction.TNT);
                }
                smokeLeft = MekaArsenalConfig.URANIUM_ROUND_RADIATION_TICKS.get();
            } else if (isGas()) {
                smokeLeft = MekaArsenalConfig.GAS_GRENADE_DURATION_TICKS.get();
            } else {
                smokeLeft = isLarge() ? LARGE_SMOKE_TICKS : SMALL_SMOKE_TICKS;
            }
            serverLevel.playSound(null, blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.9F, 0.6F);
        }
        smoking = true;
        stuck = true;
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
    }

    @Override
    public void tick() {
        if (!smoking) {
            super.tick();
            if (stuck && !isLarge()) {
                stuckTicks++;
                if (stuckTicks >= 15) {
                    detonate(position());
                    return;
                }
            }
            if (stuck && isLarge() && !smoking) {
                stuckTicks++;
                if (stuckTicks >= 50) {
                    detonate(position());
                    return;
                }
            }
            if (stuck && isLarge() && sprayDir.lengthSqr() > 0.5 && tickCount % 5 == 0
                  && level() instanceof ServerLevel hintLevel) {
                for (double d = 0.5; d <= 2.5; d += 0.5) {
                    Vec3 at = position().add(sprayDir.scale(d));
                    hintLevel.sendParticles(new DustParticleOptions(new Vector3f(0.95F, 0.95F, 0.75F), 1.0F),
                          at.x, at.y, at.z, 1, 0.02, 0.02, 0.02, 0.0);
                }
            }
            if (tickCount > 300) {
                discard();
            }
            return;
        }
        if (level() instanceof ServerLevel serverLevel) {
            emitSmoke(serverLevel);
            if (isChemical()) {
                applyChemical(serverLevel);
            }
            if (isGas()) {
                applyGas(serverLevel);
            }
        }
        if (smokeLeft-- <= 0) {
            discard();
        }
    }

    private void emitSmoke(ServerLevel level) {
        Vec3 pos = position();
        float colorR = isChemical() ? 0.25F : 0.75F;
        float colorG = isChemical() ? 0.9F : 0.75F;
        float colorB = isChemical() ? 0.25F : 0.75F;
        ParticleOptions smoke = isGas() ? ParticleTypes.CLOUD
              : (isChemical()
              ? new DustParticleOptions(new Vector3f(colorR, colorG, colorB), 1.6F)
              : ParticleTypes.CAMPFIRE_COSY_SMOKE);
        if (isLarge() && sprayDir.lengthSqr() > 0.5) {
            Vec3 side = Math.abs(sprayDir.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
            Vec3 u = sprayDir.cross(side).normalize();
            Vec3 v = u.cross(sprayDir).normalize();
            double drift = (isLarge() ? LARGE_SMOKE_TICKS - smokeLeft : SMALL_SMOKE_TICKS - smokeLeft) * 0.03;
            int every = 3;
            if (tickCount % every == 0) {
                for (int ix = -4; ix <= 4; ix++) {
                    for (int iy = 0; iy <= 3; iy++) {
                        if ((ix + iy) % 2 != 0) {
                            continue;
                        }
                        Vec3 at = pos.add(sprayDir.scale(0.8 + drift))
                              .add(u.scale(ix * 0.75))
                              .add(v.scale(iy * 0.7 + level.random.nextDouble() * 0.4));
                        level.sendParticles(isChemical()
                                    ? new DustParticleOptions(new Vector3f(colorR, colorG, colorB), 1.8F)
                                    : ParticleTypes.CAMPFIRE_COSY_SMOKE,
                              at.x, at.y, at.z, 1, 0.12, 0.12, 0.12, isChemical() ? 0.0 : 0.01);
                    }
                }
            }
            if (tickCount % 40 == 0) {
                level.playSound(null, blockPosition(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.PLAYERS, 0.6F, 0.8F);
            }
        } else {
            if (tickCount % 2 == 0) {
                double radius = 1.0 + (isLarge() ? LARGE_SMOKE_TICKS - smokeLeft : SMALL_SMOKE_TICKS - smokeLeft) * 0.012;
                for (int i = 0; i < 5; i++) {
                    double angle = level.random.nextDouble() * Math.PI * 2;
                    double r = radius * (0.55 + level.random.nextDouble() * 0.45);
                    level.sendParticles(smoke, pos.x + Math.cos(angle) * r, pos.y + level.random.nextDouble() * 1.4,
                          pos.z + Math.sin(angle) * r, 1, 0.08, 0.08, 0.08, isChemical() ? 0.0 : 0.005);
                }
            }
        }
    }

    private void applyGas(ServerLevel level) {
        if (tickCount % 20 != 0) {
            return;
        }
        double radius = MekaArsenalConfig.GAS_GRENADE_RADIUS.get();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius),
              e -> e.isAlive() && e != getOwner());
        for (LivingEntity target : targets) {
            if (ModuleGasFilter.isProtected(target) || SuitSetHelper.hasFullMekaSuit(target)
                  || ModuleAntimatterShield.isActive(target)) {
                continue;
            }
            target.hurt(damageSources().magic(), MekaArsenalConfig.GAS_GRENADE_DAMAGE.get().floatValue());
            target.addEffect(new MobEffectInstance(MobEffects.POISON,
                  MekaArsenalConfig.GAS_GRENADE_POISON_TICKS.get(), 0));
        }
    }

    private void applyChemical(ServerLevel level) {
        if (tickCount % 20 != 0) {
            return;
        }
        double radius = isUranium() ? 4.5 : (isLarge() ? 5.5 : 3.5);
        DamageSource source = damageSources().magic();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius),
              e -> e.isAlive() && e != getOwner());
        for (LivingEntity target : targets) {
            target.hurt(source, isUranium() ? 2.0F : 1.5F);
            target.addEffect(new MobEffectInstance(MobEffects.POISON, isUranium() ? 200 : 120, isUranium() ? 1 : 0));
            if (isUranium()) {
                target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
            } else if (isLarge()) {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0));
            }
        }
    }

    @Override
    protected Item getDefaultItem() {
        return MekaArsenalItems.SMOKE_GRENADE_SMALL.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("smoking", smoking);
        tag.putBoolean("stuck", stuck);
        tag.putInt("smoke_left", smokeLeft);
        if (sprayDir.lengthSqr() > 0.5) {
            tag.putDouble("spray_x", sprayDir.x);
            tag.putDouble("spray_y", sprayDir.y);
            tag.putDouble("spray_z", sprayDir.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        smoking = tag.getBoolean("smoking");
        stuck = tag.getBoolean("stuck");
        smokeLeft = tag.getInt("smoke_left");
        if (tag.contains("spray_x")) {
            sprayDir = new Vec3(tag.getDouble("spray_x"), tag.getDouble("spray_y"), tag.getDouble("spray_z"));
        }
        if (smoking || stuck) {
            setNoGravity(true);
            setDeltaMovement(Vec3.ZERO);
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
