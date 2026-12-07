package dev.nl0306.mekaarsenal.content;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ModuleArcUnit implements ICustomModule<ModuleArcUnit> {

    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    public ModuleArcUnit(IModule<ModuleArcUnit> module) {
    }

    public static void tryCounterStrike(Player player, LivingEntity attacker, IModule<ModuleArcUnit> module, ItemStack stack) {
        if (!attacker.isAlive()) {
            return;
        }
        long now = player.level().getGameTime();
        long readyAt = COOLDOWNS.getOrDefault(player.getUUID(), 0L);
        if (now < readyAt) {
            return;
        }
        long cost = MekaArsenalConfig.ARC_ENERGY_PER_STRIKE.get();
        IEnergyContainer energyContainer = module.getEnergyContainer(stack);
        if (module.useEnergy(player, energyContainer, cost, true) < cost) {
            return;
        }
        COOLDOWNS.put(player.getUUID(), now + MekaArsenalConfig.ARC_COOLDOWN_TICKS.get());
        float damage = MekaArsenalConfig.ARC_DAMAGE.get().floatValue();
        DamageSource source = player.damageSources().source(MekaArsenalDamageTypes.ARC.getKey(), player);
        attacker.hurt(source, damage);
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 origin = player.position().add(0, player.getBbHeight() * 0.6, 0);
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, origin.x, origin.y, origin.z, 12, 0.2, 0.3, 0.2, 0.05);
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, attacker.getX(), attacker.getY(0.6), attacker.getZ(), 20, 0.3, 0.4, 0.3, 0.1);
            player.level().playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.4F, 2.0F);
        }
    }

    @Override
    public void addHUDStrings(IModule<ModuleArcUnit> module, IModuleContainer moduleContainer, ItemStack stack, Player player,
          Consumer<Component> hudStringAdder) {
        if (module.isEnabled()) {
            hudStringAdder.accept(Component.translatable("hud.module.mekaarsenal.arc_unit",
                  Component.translatable("hud.module.mekaarsenal.arc_unit.damage", MekaArsenalConfig.ARC_DAMAGE.get().floatValue())));
        }
    }
}
