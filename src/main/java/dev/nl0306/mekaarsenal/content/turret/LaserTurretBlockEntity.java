package dev.nl0306.mekaarsenal.content.turret;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.fx.ArsenalFx;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class LaserTurretBlockEntity extends AbstractTurretBlockEntity {

    public LaserTurretBlockEntity(BlockPos pos, BlockState state) {
        this(MekaArsenalBlockEntities.LASER_TURRET.get(), pos, state);
    }

    public LaserTurretBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected long getCapacity() {
        return MekaArsenalConfig.TURRET_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.TURRET_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.TURRET_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.TURRET_RANGE.get();
    }

    @Override
    protected double getDamagePerShot() {
        return MekaArsenalConfig.TURRET_DAMAGE.get();
    }

    @Override
    protected int getBeamColor() {
        return ArsenalFx.LASER_TURRET_COLOR;
    }

    @Override
    protected void attack(ServerLevel level, LivingEntity target) {
        DamageSource source = level.damageSources().magic();
        target.hurt(source, (float) (MekaArsenalConfig.TURRET_DAMAGE.get() * getTierDamageMultiplier()));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.6), target.getZ(), 15, 0.3, 0.4, 0.3, 0.05);
        level.sendParticles(ParticleTypes.GLOW, target.getX(), target.getY(0.6), target.getZ(), 3, 0.2, 0.3, 0.2, 0.0);
        level.playSound(null, getBlockPos(), SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.8F, 1.6F);
    }
}
