package dev.nl0306.mekaarsenal.content;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ModuleResonanceUnit implements ICustomModule<ModuleResonanceUnit> {

    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    public ModuleResonanceUnit(IModule<ModuleResonanceUnit> module) {
    }

    public static void tryResonanceStrike(Player player, LivingEntity target, IModule<ModuleResonanceUnit> module, ItemStack stack) {
        long now = player.level().getGameTime();
        long readyAt = COOLDOWNS.getOrDefault(player.getUUID(), 0L);
        if (now < readyAt) {
            return;
        }
        long cost = getEnergyCost(target.getMaxHealth());
        IEnergyContainer energyContainer = module.getEnergyContainer(stack);
        if (energyContainer.getEnergy() < cost) {
            return;
        }
        if (module.useEnergy(player, energyContainer, cost, true) < cost) {
            return;
        }
        COOLDOWNS.put(player.getUUID(), now + MekaArsenalConfig.RESONANCE_COOLDOWN_TICKS.get());
        float amount = (float) (target.getMaxHealth() * MekaArsenalConfig.RESONANCE_DAMAGE_PERCENT.get());
        DamageSource source = player.damageSources().source(MekaArsenalDamageTypes.RESONANCE.getKey());
        target.hurt(source, amount);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.5), target.getZ(), 25, 0.4, 0.6, 0.4, 0.1);
            serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, target.getX(), target.getY(0.9), target.getZ(), 1, 0, 0, 0, 0);
        }
    }

    public static long getEnergyCost(float targetMaxHealth) {
        return Math.round(MekaArsenalConfig.RESONANCE_ENERGY_BASE.get()
              + targetMaxHealth * MekaArsenalConfig.RESONANCE_ENERGY_PER_MAX_HEALTH.get());
    }
}
