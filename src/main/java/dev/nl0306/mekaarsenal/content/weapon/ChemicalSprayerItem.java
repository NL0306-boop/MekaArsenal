package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.ModuleGasFilter;
import dev.nl0306.mekaarsenal.content.suit.SuitSetHelper;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class ChemicalSprayerItem extends ItemEnergyWeapon {

    private static final double CONE_COS = Math.cos(Math.PI * 0.22);

    public ChemicalSprayerItem(Properties properties) {
        super(properties);
    }

    @Override
    protected long getBaseCapacity() {
        return MekaArsenalConfig.SPRAYER_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.SPRAYER_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.SPRAYER_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.SPRAYER_RANGE.get();
    }

    @Override
    protected double getDamage() {
        return MekaArsenalConfig.SPRAYER_DAMAGE.get();
    }

    @Override
    protected int getMaxTargets() {
        return 1;
    }

    @Override
    protected SoundEvent getFireSound() {
        return SoundEvents.FIRE_EXTINGUISH;
    }

    @Override
    protected float getFirePitch() {
        return 1.15F;
    }

    @Override
    protected ParticleOptions getBeamParticle() {
        return ParticleTypes.CLOUD;
    }

    @Override
    protected int getBeamColor() {
        return 0x8CFF6A;
    }

    @Override
    protected double getBeamStep() {
        return 0.8;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            return cycleLoadedCartridge(level, player, stack);
        }
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy == null || energy.getEnergyStored() < getEnergyCost()) {
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel serverLevel) {
            spray(serverLevel, player, stack);
            player.getCooldowns().addCooldown(this, getCooldownTicks());
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void spray(ServerLevel level, Player player, ItemStack stack) {
        Vec3 origin = player.getEyePosition();
        Vec3 dir = player.getViewVector(1.0F);
        double range = getRange();
        AmmoCanisterItem.Type ammo = consumeAmmo(stack, player);

        var random = player.getRandom();
        int rings = (int) (range / 0.75);
        for (int i = 2; i <= rings; i++) {
            double dist = i * 0.75;
            double spread = dist * 0.22;
            for (int p = 0; p < 2; p++) {
                Vec3 point = origin.add(dir.scale(dist)).add(
                      (random.nextDouble() - 0.5) * spread,
                      (random.nextDouble() - 0.5) * spread,
                      (random.nextDouble() - 0.5) * spread);
                level.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z, 1, 0.05, 0.05, 0.05, 0.004);
            }
        }
        Vec3 muzzle = origin.add(dir.scale(1.1)).add(0.0, -0.1, 0.0);
        for (int p = 0; p < 6; p++) {
            level.sendParticles(ParticleTypes.CLOUD, muzzle.x, muzzle.y, muzzle.z, 1,
                  (random.nextDouble() - 0.5) * 0.2, (random.nextDouble() - 0.5) * 0.2,
                  (random.nextDouble() - 0.5) * 0.2, 0.01);
        }

        float damage = (float) (getDamage() * getDamageMultiplier(stack));
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
              player.getBoundingBox().inflate(range + 2.0),
              e -> e != player && e.isAlive() && e.isPickable() && !e.isSpectator())) {
            Vec3 to = target.getEyePosition().subtract(origin);
            double dist = to.length();
            if (dist > range || to.normalize().dot(dir) < CONE_COS) {
                continue;
            }
            if (losBlocked(level, origin, target.getEyePosition(), player)) {
                continue;
            }
            if (ModuleGasFilter.isProtected(target) || SuitSetHelper.hasFullMekaSuit(target)
                  || dev.nl0306.mekaarsenal.content.ModuleAntimatterShield.isActive(target)) {
                level.sendParticles(ParticleTypes.SNEEZE, target.getX(), target.getEyeY(), target.getZ(),
                      4, 0.2, 0.2, 0.2, 0.0);
                continue;
            }
            if (target.hurt(level.damageSources().magic(), damage)) {
                target.addEffect(new MobEffectInstance(MobEffects.POISON,
                      MekaArsenalConfig.SPRAYER_POISON_TICKS.get(), 0, false, true, true));
                applyAmmoEffect(level, ammo, target);
            }
        }

        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy != null) {
            energy.extractEnergy((int) Math.min(Integer.MAX_VALUE,
                  Math.round(getEnergyCost() * energyMultiplier(stack))), false);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), getFireSound(),
              net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, getFirePitch());
    }

    private static boolean losBlocked(ServerLevel level, Vec3 from, Vec3 to, Player player) {
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
              ClipContext.Fluid.NONE, player));
        return hit.getType() != HitResult.Type.MISS;
    }

    @Override
    protected void onHit(ServerLevel level, Player player, ItemStack stack, List<LivingEntity> targets, Vec3 end,
          AmmoCanisterItem.Type ammo, float damageMult) {
    }
}
