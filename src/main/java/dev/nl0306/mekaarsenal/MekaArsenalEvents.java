package dev.nl0306.mekaarsenal;

import dev.nl0306.mekaarsenal.content.ModuleResonanceUnit;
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
}
