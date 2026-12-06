package dev.nl0306.mekaarsenal.content.suit;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.grenade.HomingRocketEntity;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDamageTypes;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ModuleShoulderRockets implements ICustomModule<ModuleShoulderRockets> {

    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    public ModuleShoulderRockets(IModule<ModuleShoulderRockets> module) {
    }

    public static void tryFireSalvo(Player player, ItemStack armor, IModule<ModuleShoulderRockets> module) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        long readyAt = COOLDOWNS.getOrDefault(player.getUUID(), 0L);
        if (now < readyAt) {
            player.displayClientMessage(Component.translatable("msg.mekaarsenal.rockets.cooldown"), true);
            return;
        }
        long cost = MekaArsenalConfig.ROCKETS_ENERGY_PER_SHOT.get();
        IEnergyContainer energy = module.getEnergyContainer(armor);
        if (module.useEnergy(player, energy, cost, true) < cost) {
            player.displayClientMessage(Component.translatable("msg.mekaarsenal.rockets.no_energy"), true);
            return;
        }
        module.useEnergy(player, energy, cost, false);
        COOLDOWNS.put(player.getUUID(), now + MekaArsenalConfig.ROCKETS_COOLDOWN_TICKS.get());
        LivingEntity target = findTarget(player);
        ItemStack rocketItem = new ItemStack(MekaArsenalItems.SUIT_ROCKET.get());
        Vec3 base = player.getEyePosition();
        Vec3 up = player.getUpVector(1.0F);
        double yawRad = Math.toRadians(player.getYRot());
        Vec3 right = new Vec3(-Math.cos(yawRad), 0.0, -Math.sin(yawRad));
        for (double side : new double[] {-0.45, 0.45}) {
            HomingRocketEntity rocket = new HomingRocketEntity(level, player, rocketItem, target);
            Vec3 shoulder = base.add(right.scale(side)).add(up.scale(0.35));
            rocket.setPos(shoulder.x, shoulder.y, shoulder.z);
            Vec3 launch = player.getViewVector(1.0F).scale(0.8).add(up.scale(0.5)).normalize();
            rocket.setDeltaMovement(launch);
            rocket.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.0F, 0.0F);
            rocket.setDeltaMovement(launch);
            level.addFreshEntity(rocket);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0F, 0.9F);
        player.displayClientMessage(Component.translatable("msg.mekaarsenal.rockets.fired"), true);
    }

    private static LivingEntity findTarget(Player player) {
        ServerLevel level = (ServerLevel) player.level();
        Vec3 from = player.getEyePosition();
        Vec3 view = player.getViewVector(1.0F);
        Vec3 to = from.add(view.scale(48.0));
        LivingEntity crosshair = null;
        double best = Double.MAX_VALUE;
        AABB search = player.getBoundingBox().expandTowards(view.scale(48.0)).inflate(4.0);
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, search,
              e -> e.isAlive() && e != player && e.isPickable())) {
            Vec3 rel = candidate.getEyePosition().subtract(from);
            double dist = rel.length();
            if (dist > 48.0 || view.dot(rel.normalize()) < 0.985) {
                continue;
            }
            if (dist < best) {
                best = dist;
                crosshair = candidate;
            }
        }
        if (crosshair != null) {
            return crosshair;
        }
        LivingEntity nearest = null;
        double nearestDist = Double.MAX_VALUE;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class,
              player.getBoundingBox().inflate(24.0), e -> e.isAlive() && e != player && e.isPickable()
                    && e != player.getVehicle())) {
            Vec3 rel = candidate.getEyePosition().subtract(from);
            double dist = rel.length();
            double dot = view.dot(rel.normalize());
            if (dot < 0.5 || dist > 24.0 || dist >= nearestDist) {
                continue;
            }
            nearestDist = dist;
            nearest = candidate;
        }
        return nearest;
    }

    @Override
    public void addHUDStrings(IModule<ModuleShoulderRockets> module, IModuleContainer moduleContainer, ItemStack stack,
          Player player, Consumer<Component> hudStringAdder) {
        hudStringAdder.accept(Component.translatable("msg.mekaarsenal.rockets.hud"));
    }
}
