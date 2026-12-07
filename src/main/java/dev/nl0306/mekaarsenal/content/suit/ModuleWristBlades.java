package dev.nl0306.mekaarsenal.content.suit;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.gear.IModuleHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ModuleWristBlades implements ICustomModule<ModuleWristBlades> {

    public static final int DEFAULT_BLADE_COLOR = 0xFF3FA9F5;
    private static final net.minecraft.resources.ResourceLocation BLADE_COLOR =
          dev.nl0306.mekaarsenal.MekaArsenal.id("blade_color");

    private static final Map<UUID, Long> HINT_COOLDOWNS = new HashMap<>();

    public static int getBladeColor(ItemStack armor) {
        IModule<ModuleWristBlades> module = IModuleHelper.INSTANCE.getIfEnabled(armor, dev.nl0306.mekaarsenal.registries.MekaArsenalModules.WRIST_BLADES);
        if (module == null) {
            return DEFAULT_BLADE_COLOR;
        }
        return module.<Integer>getConfigOrThrow(BLADE_COLOR).get();
    }

    public ModuleWristBlades(IModule<ModuleWristBlades> module) {
    }

    public static boolean isActive(ItemStack armor) {
        return armor.getOrDefault(MekaArsenalDataComponents.BLADES_ACTIVE.get(), false);
    }

    public static void toggle(Player player, ItemStack armor, IModule<ModuleWristBlades> module) {
        boolean active = !isActive(armor);
        if (active) {
            IEnergyContainer energy = module.getEnergyContainer(armor);
            if (module.useEnergy(player, energy, MekaArsenalConfig.BLADES_ENERGY_PER_TICK.get(), true)
                  < MekaArsenalConfig.BLADES_ENERGY_PER_TICK.get()) {
                player.displayClientMessage(Component.translatable("msg.mekaarsenal.blades.no_energy"), true);
                return;
            }
        }
        armor.set(MekaArsenalDataComponents.BLADES_ACTIVE.get(), active);
        player.displayClientMessage(Component.translatable(active
              ? "msg.mekaarsenal.blades.on" : "msg.mekaarsenal.blades.off"), true);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, player.blockPosition(),
                  active ? SoundEvents.TRIDENT_THUNDER.value() : SoundEvents.TRIDENT_RETURN,
                  SoundSource.PLAYERS, 0.5F, active ? 1.6F : 0.8F);
        }
    }

    @Override
    public void tickServer(IModule<ModuleWristBlades> module, IModuleContainer moduleContainer, ItemStack stack, Player player) {
        if (!isActive(stack)) {
            return;
        }
        IEnergyContainer energy = module.getEnergyContainer(stack);
        if (module.useEnergy(player, energy, MekaArsenalConfig.BLADES_ENERGY_PER_TICK.get(), true)
              < MekaArsenalConfig.BLADES_ENERGY_PER_TICK.get()) {
            stack.set(MekaArsenalDataComponents.BLADES_ACTIVE.get(), false);
            player.displayClientMessage(Component.translatable("msg.mekaarsenal.blades.no_energy"), true);
            return;
        }
        module.useEnergy(player, energy, MekaArsenalConfig.BLADES_ENERGY_PER_TICK.get(), false);
    }

    public static float tryHit(Player player, ItemStack armor, IModule<ModuleWristBlades> module, float baseDamage) {
        if (!isActive(armor)) {
            return baseDamage;
        }
        IEnergyContainer energy = module.getEnergyContainer(armor);
        if (module.useEnergy(player, energy, MekaArsenalConfig.BLADES_ENERGY_PER_HIT.get(), true)
              < MekaArsenalConfig.BLADES_ENERGY_PER_HIT.get()) {
            return baseDamage;
        }
        module.useEnergy(player, energy, MekaArsenalConfig.BLADES_ENERGY_PER_HIT.get(), false);
        return baseDamage + MekaArsenalConfig.BLADES_DAMAGE_BONUS.get().floatValue();
    }

    @Override
    public void addHUDStrings(IModule<ModuleWristBlades> module, IModuleContainer moduleContainer, ItemStack stack,
          Player player, Consumer<Component> hudStringAdder) {
        hudStringAdder.accept(Component.translatable(isActive(stack)
              ? "msg.mekaarsenal.blades.hud_on" : "msg.mekaarsenal.blades.hud_off"));
    }
}
