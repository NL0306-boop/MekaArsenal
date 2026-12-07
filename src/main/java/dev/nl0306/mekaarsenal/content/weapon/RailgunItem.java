package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.fx.ArsenalFx;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class RailgunItem extends ItemEnergyWeapon {

    public static final int SLUG_BEAM_COLOR = 0xE0B3FF;

    public RailgunItem(Properties properties) {
        super(properties);
    }

    public static int getSlugCount(ItemStack stack) {
        Integer slugs = stack.get(MekaArsenalDataComponents.SLUGS.get());
        return slugs == null ? 0 : slugs;
    }

    public static boolean loadSlug(Player player, ItemStack weapon) {
        if (getSlugCount(weapon) > 0) {
            return false;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (candidate.getItem() == MekaArsenalItems.ANTIMATTER_SLUG.get()) {
                weapon.set(MekaArsenalDataComponents.SLUGS.get(), 1);
                candidate.shrink(1);
                return true;
            }
        }
        return false;
    }

    public static boolean unloadSlug(Player player, ItemStack weapon) {
        if (getSlugCount(weapon) <= 0) {
            return false;
        }
        weapon.remove(MekaArsenalDataComponents.SLUGS.get());
        ItemStack slug = new ItemStack(MekaArsenalItems.ANTIMATTER_SLUG.get());
        player.getInventory().placeItemBackInInventory(slug);
        return true;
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
        boolean slug = getSlugCount(stack) > 0;
        Vec3 view = player.getViewVector(1.0F);
        Vec3 focus = player.getEyePosition().add(view.scale(1.6 + progress * 0.8));
        double radius = (slug ? 0.55 : 0.9) * (1.0F - progress) + 0.05;
        ParticleOptions particle = slug ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK;
        ((ServerLevel) level).sendParticles(particle, focus.x, focus.y, focus.z,
              (int) (2 + progress * (slug ? 8 : 4)), radius * 0.35, radius, radius * 0.35, 0.0);
        if (slug && progress > 0.55F && player.tickCount % 8 == 0) {
            ((ServerLevel) level).sendParticles(ParticleTypes.FLASH, focus.x, focus.y, focus.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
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
        long cost = Math.round(getEnergyCost() * (getSlugCount(stack) > 0
              ? MekaArsenalConfig.RAILGUN_SLUG_ENERGY_MULT.get() : 1.0) * energyMultiplier(stack));
        if (energy == null || energy.getEnergyStored() < cost) {
            return;
        }
        if (getSlugCount(stack) > 0) {
            fireSlug(serverLevel, player, stack);
            player.getCooldowns().addCooldown(this, MekaArsenalConfig.RAILGUN_SLUG_COOLDOWN_TICKS.get());
        } else {
            fire(serverLevel, player, stack, mult, extraTargets, mult);
            player.getCooldowns().addCooldown(this, getCooldownTicks());
        }
    }

    private void fireSlug(ServerLevel level, Player player, ItemStack stack) {
        stack.set(MekaArsenalDataComponents.SLUGS.get(), getSlugCount(stack) - 1);
        if (getSlugCount(stack) <= 0) {
            stack.remove(MekaArsenalDataComponents.SLUGS.get());
        }
        Vec3 from = player.getEyePosition();
        Vec3 direction = player.getViewVector(1.0F);
        double range = getRange();
        BlockHitResult blockHit = level.clip(new ClipContext(from, from.add(direction.scale(range)),
              ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        Vec3 end = blockHit.getType() == HitResult.Type.MISS ? from.add(direction.scale(range)) : blockHit.getLocation();
        spawnBeam(level, from, end, SLUG_BEAM_COLOR, ParticleTypes.END_ROD, 1.5);
        Vec3 muzzle = from.add(direction.scale(1.4));
        ArsenalFx.muzzleFlash(level, muzzle, direction, SLUG_BEAM_COLOR);
        List<LivingEntity> targets = collectTargets(level, player, from, end, 0);
        for (LivingEntity target : targets) {
            annihilate(level, player, target);
        }
        float power = MekaArsenalConfig.RAILGUN_SLUG_EXPLOSION.get().floatValue();
        if (power > 0.0F) {
            level.explode(player, end.x, end.y, end.z, power, false, Level.ExplosionInteraction.NONE);
        }
        level.sendParticles(ParticleTypes.FLASH, end.x, end.y, end.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.END_ROD, end.x, end.y, end.z, 32, 0.8, 0.8, 0.8, 0.15);
        ArsenalFx.impact(level, end, direction, SLUG_BEAM_COLOR);
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy != null) {
            energy.extractEnergy((int) Math.min(Integer.MAX_VALUE, Math.round(getEnergyCost()
                  * MekaArsenalConfig.RAILGUN_SLUG_ENERGY_MULT.get() * energyMultiplier(stack))), false);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), getFireSound(), SoundSource.PLAYERS, 1.2F, 0.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GUARDIAN_ATTACK,
              SoundSource.PLAYERS, 1.0F, 0.4F);
        float push = getPushFactor() * 3.0F;
        player.push(-direction.x * push, push * 0.5, -direction.z * push);
        player.hurtMarked = true;
    }

    private void annihilate(ServerLevel level, Player player, LivingEntity target) {
        if (target instanceof Player victim && (victim.isCreative() || victim.isSpectator())) {
            level.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getEyeY(), target.getZ(), 6, 0.3, 0.3, 0.3, 0.02);
            return;
        }
        target.invulnerableTime = 0;
        target.hurt(player.damageSources().source(MekaArsenalDamageTypes.RAILGUN.getKey(), player), Float.MAX_VALUE);
        if (target.isAlive()) {
            target.kill();
        }
        if (target.isAlive()) {
            target.setHealth(0.0F);
            target.die(player.damageSources().source(MekaArsenalDamageTypes.RAILGUN.getKey(), player));
        }
        level.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY(0.6), target.getZ(), 20, 0.4, 0.6, 0.4, 0.1);
        level.sendParticles(ParticleTypes.FLASH, target.getX(), target.getEyeY(), target.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable(getSlugCount(stack) > 0
                      ? "tooltip.mekaarsenal.railgun.slug_armed" : "tooltip.mekaarsenal.railgun.slug")
              .withStyle(getSlugCount(stack) > 0 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY));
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
