package dev.nl0306.mekaarsenal.content.drone;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalEntities;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class TurretDroneItem extends Item {

    public TurretDroneItem(Properties properties) {
        super(properties);
    }

    public static int getStoredEnergy(ItemStack stack) {
        Integer energy = stack.get(MekaArsenalDataComponents.ENERGY.get());
        return energy == null ? 0 : energy;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy == null || energy.getEnergyStored() < MekaArsenalConfig.DRONE_ENERGY_PER_SHOT.get()) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            TurretDroneEntity drone = MekaArsenalEntities.TURRET_DRONE.get().create(serverLevel);
            if (drone == null) {
                return InteractionResultHolder.fail(stack);
            }
            drone.setOwnerUUID(player.getUUID());
            drone.setEnergy(energy.getEnergyStored());
            drone.setPos(player.position().add(player.getViewVector(1.0F).scale(1.5)).add(0, 1.0, 0));
            serverLevel.addFreshEntity(drone);
            serverLevel.sendParticles(ParticleTypes.POOF, drone.getX(), drone.getY(), drone.getZ(), 8, 0.2, 0.2, 0.2, 0.02);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7F, 1.6F);
            energy.extractEnergy(energy.getEnergyStored(), false);
            player.getCooldowns().addCooldown(this, 40);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getStoredEnergy(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getStoredEnergy(stack)
              / (float) Math.min(Integer.MAX_VALUE, MekaArsenalConfig.DRONE_CAPACITY.get()));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF9030;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(String.format("%,d / %,d FE", getStoredEnergy(stack),
              (int) Math.min(Integer.MAX_VALUE, MekaArsenalConfig.DRONE_CAPACITY.get()))).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.mekaarsenal.turret_drone.usage").withStyle(ChatFormatting.GRAY));
    }
}
