package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.fx.ArsenalFx;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class PlasmaRifleItem extends ItemEnergyWeapon {

    public PlasmaRifleItem(Properties properties) {
        super(properties);
    }

    @Override
    protected long getBaseCapacity() {
        return MekaArsenalConfig.PLASMA_RIFLE_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.PLASMA_RIFLE_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.PLASMA_RIFLE_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.PLASMA_RIFLE_RANGE.get();
    }

    @Override
    protected double getDamage() {
        return MekaArsenalConfig.PLASMA_RIFLE_DAMAGE.get();
    }

    @Override
    protected int getMaxTargets() {
        return 1;
    }

    @Override
    protected SoundEvent getFireSound() {
        return SoundEvents.GUARDIAN_ATTACK;
    }

    @Override
    protected float getFirePitch() {
        return 1.8F;
    }

    @Override
    protected ParticleOptions getBeamParticle() {
        return ParticleTypes.FLAME;
    }

    @Override
    protected int getBeamColor() {
        return ArsenalFx.PLASMA_COLOR;
    }

    @Override
    protected double getBeamStep() {
        return 1.2;
    }

    @Override
    protected void onHit(ServerLevel level, Player player, ItemStack stack, List<LivingEntity> targets, Vec3 end,
          AmmoCanisterItem.Type ammo, float damageMult) {
        level.sendParticles(ParticleTypes.LAVA, end.x, end.y, end.z, 4, 0.1, 0.1, 0.1, 0.0);
        if (targets.isEmpty()) {
            return;
        }
        LivingEntity target = targets.get(0);
        if (target.hurt(player.damageSources().source(MekaArsenalDamageTypes.PLASMA.getKey(), player),
              (float) (getDamage() * getDamageMultiplier(stack)))) {
            target.igniteForTicks(MekaArsenalConfig.PLASMA_RIFLE_FIRE_TICKS.get());
        }
        applyAmmoEffect(level, ammo, target);
    }
}
