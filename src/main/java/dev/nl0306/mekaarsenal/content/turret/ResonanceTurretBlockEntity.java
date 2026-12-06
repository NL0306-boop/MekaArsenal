package dev.nl0306.mekaarsenal.content.turret;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.fx.ArsenalFx;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlockEntities;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ResonanceTurretBlockEntity extends AbstractTurretBlockEntity {

    public ResonanceTurretBlockEntity(BlockPos pos, BlockState state) {
        this(MekaArsenalBlockEntities.RESONANCE_TURRET.get(), pos, state);
    }

    public ResonanceTurretBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected long getCapacity() {
        return MekaArsenalConfig.RESONANCE_TURRET_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.RESONANCE_TURRET_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.RESONANCE_TURRET_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.RESONANCE_TURRET_RANGE.get();
    }

    @Override
    protected double getDamagePerShot() {
        return MekaArsenalConfig.RESONANCE_TURRET_DAMAGE_PERCENT.get() * 100.0;
    }

    @Override
    protected int getBeamColor() {
        return ArsenalFx.RESONANCE_TURRET_COLOR;
    }

    @Override
    protected void attack(ServerLevel level, LivingEntity target) {
        float damage = (float) (target.getMaxHealth() * MekaArsenalConfig.RESONANCE_TURRET_DAMAGE_PERCENT.get() * getTierDamageMultiplier());
        target.hurt(level.damageSources().source(MekaArsenalDamageTypes.RESONANCE.getKey()), damage);
        level.sendParticles(ParticleTypes.SONIC_BOOM, target.getX(), target.getY(0.9), target.getZ(), 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.5), target.getZ(), 10, 0.3, 0.5, 0.3, 0.05);
        level.playSound(null, getBlockPos(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 0.3F, 1.5F);
    }
}
