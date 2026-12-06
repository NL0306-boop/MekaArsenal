package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.fx.ArsenalFx;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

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
    protected int getBeamColor() {
        return ArsenalFx.RAILGUN_COLOR;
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
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }
        int held = getUseDuration(stack, entity) - remaining;
        int chargeTicks = MekaArsenalConfig.RAILGUN_CHARGE_TICKS.get();
        if (held >= chargeTicks || player.tickCount % 4 != 0) {
            return;
        }
        float progress = held / (float) chargeTicks;
        double radius = 1.4 - progress;
        ((ServerLevel) level).sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(1.0), player.getZ(),
              (int) (2 + progress * 6), radius * 0.4, radius * 0.5, radius * 0.4, 0.02);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        if (level.isClientSide || !(entity instanceof Player player) || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int held = getUseDuration(stack, entity) - remaining;
        float charge = Math.min(1.0F, held / (float) MekaArsenalConfig.RAILGUN_CHARGE_TICKS.get());
        float mult = 1.0F + charge * (MekaArsenalConfig.RAILGUN_CHARGE_MAX_MULTIPLIER.get().floatValue() - 1.0F);
        int extraTargets = Math.round(charge * MekaArsenalConfig.RAILGUN_CHARGE_EXTRA_TARGETS.get());
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy == null || energy.getEnergyStored() < getEnergyCost()) {
            return;
        }
        fire(serverLevel, player, stack, mult, extraTargets, mult);
        player.getCooldowns().addCooldown(this, getCooldownTicks());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.mekaarsenal.railgun.charge",
              MekaArsenalConfig.RAILGUN_CHARGE_MAX_MULTIPLIER.get(), MekaArsenalConfig.RAILGUN_CHARGE_EXTRA_TARGETS.get()));
    }

    @Override
    protected void onHit(ServerLevel level, Player player, ItemStack stack, List<LivingEntity> targets, Vec3 end,
          AmmoCanisterItem.Type ammo, float damageMult) {
        level.sendParticles(ParticleTypes.END_ROD, end.x, end.y, end.z, 6, 0.1, 0.1, 0.1, 0.02);
        float damage = (float) (getDamage() * getDamageMultiplier(stack) * damageMult);
        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().source(MekaArsenalDamageTypes.RAILGUN.getKey(), player), damage);
            applyAmmoEffect(level, ammo, target);
        }
    }
}
