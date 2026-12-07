package dev.nl0306.mekaarsenal.content.turret;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.drone.TurretDroneEntity;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlockEntities;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import dev.nl0306.mekaarsenal.registries.MekaArsenalSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AACannonTurretBlockEntity extends AbstractTurretBlockEntity {

    public AACannonTurretBlockEntity(BlockPos pos, BlockState state) {
        this(MekaArsenalBlockEntities.AA_CANNON_TURRET.get(), pos, state);
    }

    public AACannonTurretBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected long getCapacity() {
        return MekaArsenalConfig.AA_CANNON_TURRET_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.AA_CANNON_TURRET_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.AA_CANNON_TURRET_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.AA_CANNON_TURRET_RANGE.get();
    }

    @Override
    protected double getDamagePerShot() {
        return MekaArsenalConfig.AA_CANNON_TURRET_DAMAGE.get();
    }

    @Override
    protected int getBeamColor() {
        return 0x67E8F9;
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
        float damage = (float) (MekaArsenalConfig.AA_CANNON_TURRET_DAMAGE.get() * getTierDamageMultiplier());
        DamageSource source = level.damageSources().source(MekaArsenalDamageTypes.GAUSS.getKey());
        if (target instanceof Projectile projectile) {
            projectile.discard();
        } else {
            target.hurt(source, damage);
        }
        Vec3 hit = target.position().add(0, target.getBbHeight() * 0.5, 0);
        level.sendParticles(ParticleTypes.CRIT, hit.x, hit.y, hit.z, 10, 0.35, 0.35, 0.35, 0.2);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z, 8, 0.3, 0.3, 0.3, 0.05);
        level.playSound(null, getBlockPos(), MekaArsenalSounds.FLAK_FIRE.get(), SoundSource.BLOCKS, 0.8F, 1.35F);
    }

    @Override
    protected void attack(ServerLevel level, LivingEntity target) {
    }
}
