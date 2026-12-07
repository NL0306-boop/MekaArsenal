package dev.nl0306.mekaarsenal;

import dev.nl0306.mekaarsenal.content.ModuleArcUnit;
import dev.nl0306.mekaarsenal.content.ModuleAnchorUnit;
import dev.nl0306.mekaarsenal.content.ModuleKineticAccumulator;
import dev.nl0306.mekaarsenal.content.ModulePhotonCloak;
import dev.nl0306.mekaarsenal.content.ModuleResonanceUnit;
import dev.nl0306.mekaarsenal.content.ModuleUtils;
import dev.nl0306.mekaarsenal.content.weapon.ChemicalCartridgeItem;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class MekaArsenalEvents {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack held = event.getItemStack();
        if (!(held.getItem() instanceof ChemicalCartridgeItem)) {
            return;
        }
        Level level = event.getLevel();
        IChemicalHandler handler = level.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.block(), event.getPos(), event.getFace());
        if (handler == null) {
            return;
        }
        Player player = event.getEntity();
        InteractionResult result = ChemicalCartridgeItem.tryFillFromHandler(held, level, event.getPos(), player, handler);
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack held = event.getItemStack();
        if (!(held.getItem() instanceof mekanism.common.item.ItemModule)) {
            return;
        }
        if (event.getLevel().isClientSide) {
            return;
        }
        dev.nl0306.mekaarsenal.content.ModuleInstaller.tryInstall(event.getEntity(), held);
    }

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        if (source.is(MekaArsenalDamageTypes.RESONANCE.getKey())) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (!target.isAlive()) {
            return;
        }
        if (target instanceof Player player) {
            ModulePhotonCloak.maybeBreakCloak(player, source.getEntity());
            ModuleKineticAccumulator.tryHarvestEnergy(player, event.getNewDamage());
        }
        if (!(source.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        IModule<ModuleResonanceUnit> module = IModuleHelper.INSTANCE.getIfEnabled(held, MekaArsenalModules.RESONANCE_UNIT);
        if (module == null) {
            return;
        }
        ModuleResonanceUnit.tryResonanceStrike(player, target, module, held);
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        ModulePhotonCloak.tickCloak(event.getEntity());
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
