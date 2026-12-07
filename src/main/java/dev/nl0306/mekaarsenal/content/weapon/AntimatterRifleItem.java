package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import java.util.List;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.registries.MekanismChemicals;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AntimatterRifleItem extends ItemEnergyWeapon {

    public AntimatterRifleItem(Properties properties) {
        super(properties);
    }

    @Override
    protected long getBaseCapacity() {
        return MekaArsenalConfig.ANTIMATTER_RIFLE_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.ANTIMATTER_RIFLE_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.ANTIMATTER_RIFLE_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return MekaArsenalConfig.ANTIMATTER_RIFLE_RANGE.get();
    }

    @Override
    protected double getDamage() {
        return MekaArsenalConfig.ANTIMATTER_RIFLE_DAMAGE.get();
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
        return 0.55F;
    }

    @Override
    protected ParticleOptions getBeamParticle() {
        return ParticleTypes.END_ROD;
    }

    @Override
    protected int getBeamColor() {
        return 0xE0B3FF;
    }

    @Override
    protected double getBeamStep() {
        return 1.5;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            return cycleLoadedCartridge(level, player, stack);
        }
        if (!hasAntimatterCharge(stack)) {
            if (level instanceof ServerLevel serverLevel) {
                player.displayClientMessage(Component.translatable("msg.mekaarsenal.antimatter.empty"), true);
                serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                      SoundEvents.UI_BUTTON_CLICK.value(), net.minecraft.sounds.SoundSource.PLAYERS, 0.4F, 0.6F);
            }
            return InteractionResultHolder.fail(stack);
        }
        return super.use(level, player, hand);
    }

    private static boolean hasAntimatterCharge(ItemStack stack) {
        ChemicalStack loaded = getLoadedChemical(stack);
        return !loaded.isEmpty() && loaded.getChemical() == MekanismChemicals.ANTIMATTER.get()
              && loaded.getAmount() >= MekaArsenalConfig.ANTIMATTER_RIFLE_MB_PER_SHOT.get();
    }

    @Override
    protected AmmoCanisterItem.Type consumeAmmo(ItemStack weapon, Player player) {
        long perShot = MekaArsenalConfig.ANTIMATTER_RIFLE_MB_PER_SHOT.get();
        ChemicalStack loaded = getLoadedChemical(weapon);
        if (!loaded.isEmpty() && loaded.getAmount() >= perShot) {
            long left = loaded.getAmount() - perShot;
            if (left <= 0) {
                weapon.remove(MekaArsenalDataComponents.CHEMICAL_CONTENT.get());
            } else {
                weapon.set(MekaArsenalDataComponents.CHEMICAL_CONTENT.get(), loaded.copyWithAmount(left));
            }
        }
        return null;
    }

    @Override
    protected void onHit(ServerLevel level, Player player, ItemStack stack, List<LivingEntity> targets, Vec3 end,
          AmmoCanisterItem.Type ammo, float damageMult) {
        float damage = (float) (getDamage() * damageMult);
        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().source(MekaArsenalDamageTypes.PLASMA.getKey(), player), damage);
        }
        float power = MekaArsenalConfig.ANTIMATTER_RIFLE_EXPLOSION.get().floatValue();
        if (power > 0.0F) {
            level.explode(player, end.x, end.y, end.z, power, false, Level.ExplosionInteraction.NONE);
        }
        level.sendParticles(ParticleTypes.END_ROD, end.x, end.y, end.z, 24, 0.6, 0.6, 0.6, 0.12);
        level.sendParticles(ParticleTypes.FLASH, end.x, end.y, end.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, end.x, end.y, end.z, 12, 0.5, 0.5, 0.5, 0.03);
    }
}
