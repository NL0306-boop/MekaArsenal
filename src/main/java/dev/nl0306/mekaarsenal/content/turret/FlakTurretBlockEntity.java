package dev.nl0306.mekaarsenal.content.turret;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.drone.TurretDroneEntity;
import dev.nl0306.mekaarsenal.content.grenade.HomingRocketEntity;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlockEntities;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.registries.MekaArsenalSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FlakTurretBlockEntity extends AbstractTurretBlockEntity {

    public FlakTurretBlockEntity(BlockPos pos, BlockState state) {
        this(MekaArsenalBlockEntities.FLAK_TURRET.get(), pos, state);
    }

    public FlakTurretBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected long getCapacity() {
        return MekaArsenalConfig.FLAK_TURRET_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.FLAK_TURRET_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.FLAK_TURRET_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.FLAK_TURRET_RANGE.get();
    }

    @Override
    protected double getDamagePerShot() {
        return MekaArsenalConfig.FLAK_TURRET_DAMAGE.get();
    }

    @Override
    protected int getBeamColor() {
        return 0xFFB300;
    }

    @Override
    protected Entity findTarget(Level level, Vec3 center, Vec3 muzzle, BlockPos pos) {
        double range = getRangeValue();
        AABB box = new AABB(pos).inflate(range);
        Entity target = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity entity : level.getEntities((Entity) null, box, e -> e.isAlive() && e.isPickable() && isThreat(e))) {
            double dist = entity.distanceToSqr(center);
            if (dist < bestDist && hasLineOfSight(level, muzzle, entity.getEyePosition(), pos)) {
                bestDist = dist;
                target = entity;
            }
        }
        return target;
    }

    private boolean isThreat(Entity entity) {
        if (entity instanceof TurretDroneEntity drone && drone.getOwnerUUID() != null
              && drone.getOwnerUUID().equals(getOwnerUUID())) {
            return false;
        }
        if (entity instanceof Projectile projectile) {
            return !(projectile.getOwner() instanceof TurretDroneEntity);
        }
        if (entity instanceof ServerPlayer player) {
            return shouldAttackPlayer(player);
        }
        return !entity.onGround();
    }

    @Override
    protected void attackEntity(ServerLevel level, Entity target) {
        float damage = (float) (MekaArsenalConfig.FLAK_TURRET_DAMAGE.get() * getTierDamageMultiplier());
        DamageSource source = level.damageSources().source(MekaArsenalDamageTypes.GAUSS.getKey());
        if (target instanceof Projectile projectile) {
            projectile.discard();
        } else if (target instanceof LivingEntity living) {
            fireRocket(level, living);
            return;
        } else {
            target.hurt(source, damage);
        }
        Vec3 hit = target.position().add(0, target.getBbHeight() * 0.5, 0);
        level.sendParticles(ParticleTypes.FLASH, hit.x, hit.y, hit.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.EXPLOSION, hit.x, hit.y, hit.z, 2, 0.3, 0.3, 0.3, 0.0);
        level.sendParticles(ParticleTypes.CRIT, hit.x, hit.y, hit.z, 16, 0.5, 0.5, 0.5, 0.25);
        level.playSound(null, getBlockPos(), MekaArsenalSounds.FLAK_FIRE.get(), SoundSource.BLOCKS, 0.9F, 1.0F);
    }

    private void fireRocket(ServerLevel level, LivingEntity target) {
        Vec3 muzzle = Vec3.atCenterOf(getBlockPos()).add(0.0, 0.9, 0.0);
        Vec3 aim = target.getEyePosition().subtract(muzzle);
        Vec3 launchDir = aim.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 1.0, 0.0) : aim.normalize();
        HomingRocketEntity rocket = new HomingRocketEntity(level, muzzle, launchDir,
              new ItemStack(MekaArsenalItems.SUIT_ROCKET.get()), target);
        rocket.configureExplosion(MekaArsenalConfig.FLAK_TURRET_ROCKET_EXPLOSION.get().floatValue(), false);
        rocket.setDeployPhase(launchDir);
        level.addFreshEntity(rocket);
        level.playSound(null, getBlockPos(), MekaArsenalSounds.ROCKET_LAUNCH.get(), SoundSource.BLOCKS, 0.9F, 1.1F);
        level.sendParticles(ParticleTypes.CLOUD, muzzle.x, muzzle.y, muzzle.z, 6, 0.15, 0.15, 0.15, 0.02);
    }

    @Override
    protected void attack(ServerLevel level, LivingEntity target) {
    }
}
