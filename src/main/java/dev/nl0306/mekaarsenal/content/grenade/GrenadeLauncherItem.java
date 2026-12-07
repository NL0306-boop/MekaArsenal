package dev.nl0306.mekaarsenal.content.grenade;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.weapon.AmmoCanisterItem;
import dev.nl0306.mekaarsenal.content.weapon.ItemEnergyWeapon;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.registries.MekaArsenalSounds;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class GrenadeLauncherItem extends ItemEnergyWeapon {

    public GrenadeLauncherItem(Properties properties) {
        super(properties);
    }

    @Override
    protected long getBaseCapacity() {
        return MekaArsenalConfig.GRENADE_LAUNCHER_CAPACITY.get();
    }

    @Override
    protected long getEnergyCost() {
        return MekaArsenalConfig.GRENADE_LAUNCHER_ENERGY_PER_SHOT.get();
    }

    @Override
    protected int getCooldownTicks() {
        return MekaArsenalConfig.GRENADE_LAUNCHER_COOLDOWN_TICKS.get();
    }

    @Override
    protected double getRange() {
        return 32.0;
    }

    @Override
    protected double getDamage() {
        return 0.0;
    }

    @Override
    protected int getMaxTargets() {
        return 0;
    }

    @Override
    protected SoundEvent getFireSound() {
        return MekaArsenalSounds.LAUNCHER_SHOT.get();
    }

    @Override
    protected float getFirePitch() {
        return 0.8F;
    }

    @Override
    protected ParticleOptions getBeamParticle() {
        return ParticleTypes.SMOKE;
    }

    @Override
    protected int getBeamColor() {
        return 0xFFB300;
    }

    @Override
    protected double getBeamStep() {
        return 0.5;
    }

    @Override
    protected float getPushFactor() {
        return 0.2F;
    }

    @Override
    public int getMuzzleColor() {
        return 0xFFB300;
    }

    @Override
    protected void onHit(ServerLevel level, Player player, ItemStack stack, List<LivingEntity> targets, Vec3 end,
          AmmoCanisterItem.Type ammo, float damageMult) {
    }

    @Override
    protected void fire(ServerLevel level, Player player, ItemStack stack, float damageMult, int extraTargets, float costMult) {
        ItemStack round = takeRound(player, stack);
        if (round == null) {
            player.displayClientMessage(Component.translatable("msg.mekaarsenal.launcher.no_ammo"), true);
            return;
        }
        Vec3 direction = player.getViewVector(1.0F);
        Vec3 start = player.getEyePosition().add(direction.scale(0.9)).subtract(0, 0.15, 0);
        GrenadeEntity grenade = new GrenadeEntity(level, player, round);
        grenade.setPos(start.x, start.y, start.z);
        grenade.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
              MekaArsenalConfig.GRENADE_LAUNCHER_VELOCITY.get().floatValue(), 0.0F);
        level.addFreshEntity(grenade);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), getFireSound(), SoundSource.PLAYERS, 1.0F, 0.8F);
        level.sendParticles(ParticleTypes.POOF, start.x, start.y, start.z, 6, 0.1, 0.1, 0.1, 0.05);
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy != null) {
            energy.extractEnergy((int) Math.min(Integer.MAX_VALUE, getEnergyCost()), false);
        }
        float push = getPushFactor();
        player.push(-direction.x * push, push * 0.5, -direction.z * push);
        player.hurtMarked = true;
    }

    private ItemStack takeRound(Player player, ItemStack weapon) {
        if (AmmoCanisterItem.getLoadedType(weapon) == AmmoCanisterItem.Type.YELLOWCAKE
              && AmmoCanisterItem.getLoadedDoses(weapon) > 0) {
            int doses = AmmoCanisterItem.getLoadedDoses(weapon);
            if (doses > 1) {
                weapon.set(MekaArsenalDataComponents.DOSES.get(), doses - 1);
            } else {
                weapon.remove(MekaArsenalDataComponents.AMMO_TYPE.get());
                weapon.remove(MekaArsenalDataComponents.DOSES.get());
            }
            ItemStack uranium = new ItemStack(MekaArsenalItems.SMOKE_GRENADE_LARGE.get());
            uranium.set(MekaArsenalDataComponents.URANIUM_ROUND.get(), true);
            return uranium;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (candidate.getItem() instanceof SmokeGrenadeItem || candidate.getItem() instanceof GasGrenadeItem) {
                ItemStack round = candidate.copyWithCount(1);
                candidate.shrink(1);
                return round;
            }
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.mekaarsenal.launcher.ammo").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
