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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ChemicalTurretBlockEntity extends AbstractTurretBlockEntity {

    public ChemicalTurretBlockEntity(BlockPos pos, BlockState state) {
        this(MekaArsenalBlockEntities.CHEMICAL_TURRET.get(), pos, state);
    }

    public ChemicalTurretBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected long getCapacity() {
        return MekaArsenalConfig.CHEMICAL_TURRET_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.CHEMICAL_TURRET_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.CHEMICAL_TURRET_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.CHEMICAL_TURRET_RANGE.get();
    }

    @Override
    protected double getDamagePerShot() {
        return MekaArsenalConfig.CHEMICAL_TURRET_DAMAGE.get();
    }

    @Override
    protected int getBeamColor() {
        return ArsenalFx.CHEMICAL_TURRET_COLOR;
    }

    @Override
    protected void attack(ServerLevel level, LivingEntity target) {
        DamageSource source = level.damageSources().magic();
        target.hurt(source, (float) (MekaArsenalConfig.CHEMICAL_TURRET_DAMAGE.get() * getTierDamageMultiplier()));
        target.addEffect(new MobEffectInstance(MobEffects.POISON, MekaArsenalConfig.CHEMICAL_TURRET_POISON_TICKS.get(),
              MekaArsenalConfig.CHEMICAL_TURRET_POISON_AMPLIFIER.get()));
        level.sendParticles(ParticleTypes.COMPOSTER, target.getX(), target.getY(0.6), target.getZ(), 12, 0.3, 0.4, 0.3, 0.0);
        level.playSound(null, getBlockPos(), SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.7F, 0.8F);
    }
}
