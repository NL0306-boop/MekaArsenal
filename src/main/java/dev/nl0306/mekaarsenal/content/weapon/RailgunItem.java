package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import java.util.List;
import mekanism.common.lib.radiation.RadiationManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class RailgunItem extends ItemEnergyWeapon {

    public RailgunItem(Properties properties) {
        super(properties);
    }

    @Override
    protected long getBaseCapacity() {
        return MekaArsenalConfig.RAILGUN_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.RAILGUN_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.RAILGUN_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.RAILGUN_RANGE.get();
    }

    @Override
    protected double getDamage() {
        return MekaArsenalConfig.RAILGUN_DAMAGE.get();
    }

    @Override
    protected int getMaxTargets() {
        return MekaArsenalConfig.RAILGUN_MAX_TARGETS.get();
    }

    @Override
    protected SoundEvent getFireSound() {
        return SoundEvents.WARDEN_SONIC_BOOM;
    }

    @Override
    protected float getFirePitch() {
        return 1.6F;
    }

    @Override
    protected ParticleOptions getBeamParticle() {
        return ParticleTypes.ELECTRIC_SPARK;
    }

    @Override
    protected double getBeamStep() {
        return 0.8;
    }

    @Override
    protected void onHit(ServerLevel level, Player player, ItemStack stack, List<LivingEntity> targets, Vec3 end,
          boolean irradiating) {
        level.sendParticles(ParticleTypes.END_ROD, end.x, end.y, end.z, 6, 0.1, 0.1, 0.1, 0.02);
        float damage = (float) (getDamage() * getDamageMultiplier(stack));
        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().source(MekaArsenalDamageTypes.RAILGUN.getKey(), player), damage);
            if (irradiating) {
                RadiationManager.get().radiate(target, MekaArsenalConfig.POLONIUM_RADIATION_DOSE.get());
            }
        }
    }
}
