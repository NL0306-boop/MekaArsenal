package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import dev.nl0306.mekaarsenal.registries.MekaArsenalSounds;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MinigunItem extends ItemEnergyWeapon {

    public MinigunItem(Properties properties) {
        super(properties);
    }

    @Override
    protected long getBaseCapacity() {
        return MekaArsenalConfig.MINIGUN_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.MINIGUN_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.MINIGUN_FIRE_INTERVAL.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.MINIGUN_RANGE.get();
    }

    @Override
    protected double getDamage() {
        return MekaArsenalConfig.MINIGUN_DAMAGE.get();
    }

    @Override
    protected int getMaxTargets() {
        return 2;
    }

    @Override
    protected SoundEvent getFireSound() {
        return MekaArsenalSounds.MINIGUN_FIRE.get();
    }

    @Override
    protected float getFirePitch() {
        return 1.0F;
    }

    @Override
    protected float getPushFactor() {
        return 0.01F;
    }

    @Override
    protected ParticleOptions getBeamParticle() {
        return ParticleTypes.ELECTRIC_SPARK;
    }

    @Override
    protected int getBeamColor() {
        return 0x9FE8FF;
    }

    @Override
    protected double getBeamStep() {
        return 0.35;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy == null || energy.getEnergyStored() < getEnergyCost()) {
            return InteractionResultHolder.fail(stack);
        }
        if (player.isShiftKeyDown()) {
            return cycleLoadedCartridge(level, player, stack);
        }
        stack.set(MekaArsenalDataComponents.SPUN.get(), false);
        player.startUsingItem(hand);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                  MekaArsenalSounds.MINIGUN_SPINUP.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Player player)) {
            return;
        }
        int ticksUsed = getUseDuration(stack, entity) - remainingTicks;
        int spinup = MekaArsenalConfig.MINIGUN_SPINUP_TICKS.get();
        int interval = MekaArsenalConfig.MINIGUN_FIRE_INTERVAL.get();
        if (ticksUsed < spinup) {
            if (ticksUsed == 0) {
                stack.set(MekaArsenalDataComponents.SPUN.get(), false);
            }
            return;
        }
        if (!stack.getOrDefault(MekaArsenalDataComponents.SPUN.get(), false)) {
            stack.set(MekaArsenalDataComponents.SPUN.get(), true);
        }
        if ((ticksUsed - spinup) % interval != 0) {
            return;
        }
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy == null || energy.getEnergyStored() < getEnergyCost()) {
            player.stopUsingItem();
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                  MekaArsenalSounds.MINIGUN_SPINDOWN.get(), SoundSource.PLAYERS, 1.0F, 1.4F);
            return;
        }
        fire(serverLevel, player, stack, 1.0F, 1, 1.0F);
        player.getCooldowns().addCooldown(this, interval);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                  MekaArsenalSounds.MINIGUN_SPINDOWN.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        }
        stack.remove(MekaArsenalDataComponents.SPUN.get());
    }

    @Override
    protected void onHit(ServerLevel level, Player player, ItemStack stack, List<LivingEntity> targets, Vec3 end,
          AmmoCanisterItem.Type ammo, float damageMult) {
        for (LivingEntity target : targets) {
            if (target.hurt(player.damageSources().source(MekaArsenalDamageTypes.PLASMA.getKey(), player),
                  (float) (getDamage() * getDamageMultiplier(stack)))) {
                target.igniteForTicks(20);
            }
            applyAmmoEffect(level, ammo, target);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 3, 0.08, 0.08, 0.08, 0.01);
    }
}
