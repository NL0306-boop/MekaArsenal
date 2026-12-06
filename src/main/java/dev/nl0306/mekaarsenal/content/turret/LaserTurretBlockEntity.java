package dev.nl0306.mekaarsenal.content.turret;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.energy.EnergyStorage;

public class LaserTurretBlockEntity extends BlockEntity {

    private final EnergyStorage energyStorage = new EnergyStorage(
          (int) Math.min(Integer.MAX_VALUE, MekaArsenalConfig.TURRET_CAPACITY.get()), Integer.MAX_VALUE, Integer.MAX_VALUE);
    private int cooldown;

    public LaserTurretBlockEntity(BlockPos pos, BlockState state) {
        super(MekaArsenalBlockEntities.LASER_TURRET.get(), pos, state);
    }

    public EnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public void serverTick() {
        Level level = this.level;
        if (level == null || level.isClientSide) {
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        int cost = (int) Math.min(Integer.MAX_VALUE, MekaArsenalConfig.TURRET_ENERGY_PER_SHOT.get());
        if (energyStorage.getEnergyStored() < cost) {
            return;
        }
        double range = MekaArsenalConfig.TURRET_RANGE.get();
        BlockPos pos = getBlockPos();
        Vec3 center = Vec3.atCenterOf(pos);
        AABB box = new AABB(pos).inflate(range);
        LivingEntity target = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box,
              e -> e instanceof Enemy && e.isAlive() && e.isPickable())) {
            double dist = entity.distanceToSqr(center);
            if (dist < bestDist && hasLineOfSight(level, center, entity.getEyePosition())) {
                bestDist = dist;
                target = entity;
            }
        }
        if (target == null) {
            return;
        }
        energyStorage.extractEnergy(cost, false);
        float damage = MekaArsenalConfig.TURRET_DAMAGE.get().floatValue();
        DamageSource source = level.damageSources().magic();
        target.hurt(source, damage);
        cooldown = MekaArsenalConfig.TURRET_COOLDOWN_TICKS.get();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.6), target.getZ(), 15, 0.3, 0.4, 0.3, 0.05);
            serverLevel.sendParticles(ParticleTypes.GLOW, target.getX(), target.getY(0.6), target.getZ(), 3, 0.2, 0.3, 0.2, 0.0);
            level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.8F, 1.6F);
        }
        setChanged();
    }

    private static boolean hasLineOfSight(Level level, Vec3 from, Vec3 to) {
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("energy", energyStorage.serializeNBT(registries));
        tag.putInt("cooldown", cooldown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("energy")) {
            energyStorage.deserializeNBT(registries, tag.get("energy"));
        }
        cooldown = tag.getInt("cooldown");
    }
}
