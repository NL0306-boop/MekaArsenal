package dev.nl0306.mekaarsenal.content;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.gear.IModuleContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ModulePhotonCloak implements ICustomModule<ModulePhotonCloak> {

    private static final Map<UUID, Long> LOCKOUTS = new HashMap<>();

    public ModulePhotonCloak(IModule<ModulePhotonCloak> module) {
    }

    public static boolean isCloaked(LivingEntity entity) {
        return entity.hasEffect(MobEffects.INVISIBILITY) && ModuleUtils.hasEnabled(entity, MekaArsenalModules.PHOTON_CLOAK);
    }

    public static void maybeBreakCloak(Player player, net.minecraft.world.entity.Entity attacker) {
        if (attacker == null || !isCloaked(player) || attacker == player) {
            return;
        }
        breakCloak(player);
    }

    public static void breakCloak(Player player) {
        LOCKOUTS.put(player.getUUID(), player.level().getGameTime() + MekaArsenalConfig.CLOAK_LOCKOUT_TICKS.get());
        player.removeEffect(MobEffects.INVISIBILITY);
    }

    public static boolean isLockedOut(Player player) {
        Long until = LOCKOUTS.get(player.getUUID());
        return until != null && player.level().getGameTime() < until;
    }

    public static void tickCloak(Player player) {
        if (player.level().isClientSide || player.tickCount % 10 != 0 || player.isSpectator()) {
            return;
        }
        if (player.hasEffect(MobEffects.INVISIBILITY) || isLockedOut(player)) {
            return;
        }
        ItemStack stack = ModuleUtils.findStack(player, MekaArsenalModules.PHOTON_CLOAK);
        if (stack.isEmpty()) {
            return;
        }
        IModule<ModulePhotonCloak> module = IModuleHelper.INSTANCE.getIfEnabled(stack, MekaArsenalModules.PHOTON_CLOAK);
        if (module == null) {
            return;
        }
        long cost = MekaArsenalConfig.CLOAK_ENERGY_PER_TICK.get() * 10;
        if (module.useEnergy(player, module.getEnergyContainer(stack), cost, false) < cost) {
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, true, false, false));
    }

    @Override
    public void addHUDStrings(IModule<ModulePhotonCloak> module, IModuleContainer moduleContainer, ItemStack stack, Player player,
          Consumer<Component> hudStringAdder) {
        if (module.isEnabled()) {
            hudStringAdder.accept(Component.translatable(isLockedOut(player) ? "hud.module.mekaarsenal.photon_cloak.recharging"
                  : "hud.module.mekaarsenal.photon_cloak.active"));
        }
    }
}
