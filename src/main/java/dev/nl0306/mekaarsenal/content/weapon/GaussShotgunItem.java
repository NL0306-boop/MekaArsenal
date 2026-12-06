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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class GaussShotgunItem extends ItemEnergyWeapon {

    private static final double MAX_SPREAD_OFFSET = 0.5;

    public GaussShotgunItem(Properties properties) {
        super(properties);
    }

    @Override
    protected long getBaseCapacity() {
        return MekaArsenalConfig.GAUSS_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.GAUSS_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.GAUSS_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.GAUSS_RANGE.get();
    }

    @Override
    protected double getDamage() {
        return MekaArsenalConfig.GAUSS_DAMAGE_PER_PELLET.get();
    }

    @Override
    protected int getMaxTargets() {
        return 1;
    }

    @Override
    protected SoundEvent getFireSound() {
        return SoundEvents.GENERIC_EXPLODE.value();
    }

    @Override
    protected float getFirePitch() {
        return 1.4F;
    }

    @Override
    protected ParticleOptions getBeamParticle() {
        return ParticleTypes.CRIT;
    }

    @Override
    protected int getBeamColor() {
        return ArsenalFx.GAUSS_COLOR;
    }

    @Override
    protected double getBeamStep() {
        return 1.6;
    }

    @Override
    protected void fire(ServerLevel level, Player player, ItemStack stack, float damageMult, int extraTargets, float costMult) {
        int pellets = MekaArsenalConfig.GAUSS_PELLETS.get();
        double spread = MekaArsenalConfig.GAUSS_SPREAD.get();
        Vec3 from = player.getEyePosition();
        float damage = (float) (getDamage() * getDamageMultiplier(stack) * damageMult);
        AmmoCanisterItem.Type ammo = consumeAmmo(stack, player);
        for (int i = 0; i < pellets; i++) {
            Vec3 direction = player.getViewVector(1.0F);
            double dx = (level.random.nextDouble() * 2.0 - 1.0) * spread;
            double dy = (level.random.nextDouble() * 2.0 - 1.0) * spread;
            double dz = (level.random.nextDouble() * 2.0 - 1.0) * spread;
            Vec3 scattered = direction.add(dx, dy, dz).normalize();
            Vec3 end = traceEnd(level, from, scattered, getRange());
            spawnBeam(level, from, end, getBeamColor(), getBeamParticle(), getBeamStep());
            LivingEntity target = firstTarget(level, player, from, end);
            if (target != null) {
                target.hurt(player.damageSources().source(MekaArsenalDamageTypes.GAUSS.getKey(), player), damage);
                applyAmmoEffect(level, ammo, target);
                ArsenalFx.impact(level, end, scattered, getBeamColor());
            }
        }
        Vec3 muzzle = from.add(player.getViewVector(1.0F).scale(1.1));
        ArsenalFx.muzzleFlash(level, muzzle, player.getViewVector(1.0F), getBeamColor());
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy != null) {
            energy.extractEnergy((int) Math.min(Integer.MAX_VALUE, getEnergyCost() * costMult), false);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), getFireSound(), SoundSource.PLAYERS, 1.2F, getFirePitch());
    }

    private static Vec3 traceEnd(ServerLevel level, Vec3 from, Vec3 direction, double range) {
        BlockHitResult hit = level.clip(new ClipContext(from, from.add(direction.scale(range)),
              ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS ? from.add(direction.scale(range)) : hit.getLocation();
    }

    private static LivingEntity firstTarget(ServerLevel level, Player shooter, Vec3 from, Vec3 end) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class,
              new net.minecraft.world.phys.AABB(from, end).inflate(0.5),
              e -> e != shooter && e.isAlive() && e.isPickable())) {
            Vec3 hit = entity.getBoundingBox().inflate(0.1).clip(from, end).orElse(null);
            if (hit != null) {
                double dist = hit.distanceToSqr(from);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = entity;
                }
            }
        }
        return best;
    }

    @Override
    protected void onHit(ServerLevel level, Player player, ItemStack stack, List<LivingEntity> targets, Vec3 end,
          AmmoCanisterItem.Type ammo, float damageMult) {
    }
}
