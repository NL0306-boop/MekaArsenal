package dev.nl0306.mekaarsenal;

import dev.nl0306.mekaarsenal.content.ModuleArcUnit;
import dev.nl0306.mekaarsenal.content.ModuleAnchorUnit;
import dev.nl0306.mekaarsenal.content.ModuleResonanceUnit;
import dev.nl0306.mekaarsenal.content.ModuleUtils;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import mekanism.common.item.gear.ItemMekaTool;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

public class MekaArsenalEvents {

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        if (source.is(MekaArsenalDamageTypes.RESONANCE.getKey())) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (!target.isAlive() || !(source.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof ItemMekaTool)) {
            return;
        }
        IModule<ModuleResonanceUnit> module = IModuleHelper.INSTANCE.getIfEnabled(held, MekaArsenalModules.RESONANCE_UNIT);
        if (module == null) {
            return;
        }
        ModuleResonanceUnit.tryResonanceStrike(player, target, module, held);
    }

    @SubscribeEvent
    public void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (source.is(MekaArsenalDamageTypes.ARC.getKey()) || source.is(MekaArsenalDamageTypes.RESONANCE.getKey())) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (!(target instanceof Player player) || !(source.getEntity() instanceof LivingEntity attacker) || attacker == player) {
            return;
        }
        ItemStack stack = ModuleUtils.findStack(player, MekaArsenalModules.ARC_UNIT);
        if (stack.isEmpty()) {
            return;
        }
        IModule<ModuleArcUnit> module = IModuleHelper.INSTANCE.getIfEnabled(stack, MekaArsenalModules.ARC_UNIT);
        if (module == null) {
            return;
        }
        ModuleArcUnit.tryCounterStrike(player, attacker, module, stack);
    }

    @SubscribeEvent
    public void onKnockBack(LivingKnockBackEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack stack = ModuleUtils.findStack(player, MekaArsenalModules.ANCHOR_UNIT);
        if (stack.isEmpty()) {
            return;
        }
        IModule<ModuleAnchorUnit> module = IModuleHelper.INSTANCE.getIfEnabled(stack, MekaArsenalModules.ANCHOR_UNIT);
        if (module == null) {
            return;
        }
        long cost = MekaArsenalConfig.ANCHOR_ENERGY_PER_BLOCK.get();
        if (cost > 0 && module.useEnergy(player, module.getEnergyContainer(stack), cost, true) < cost) {
            return;
        }
        event.setCanceled(true);
    }
}
