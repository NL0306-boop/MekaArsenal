package dev.nl0306.mekaarsenal.content.suit;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.grenade.HomingRocketEntity;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.registries.MekaArsenalSounds;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ModuleShoulderRockets implements ICustomModule<ModuleShoulderRockets> {

    public static final int DEFAULT_ROCKET_COLOR = 0xFFFFB300;
    private static final net.minecraft.resources.ResourceLocation ROCKET_COLOR =
          dev.nl0306.mekaarsenal.MekaArsenal.id("rocket_color");

    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    public static int getRocketColor(ItemStack armor) {
        IModule<ModuleShoulderRockets> module = IModuleHelper.INSTANCE.getIfEnabled(armor,
              dev.nl0306.mekaarsenal.registries.MekaArsenalModules.SHOULDER_ROCKETS);
        if (module == null) {
            return DEFAULT_ROCKET_COLOR;
        }
        return module.<Integer>getConfigOrThrow(ROCKET_COLOR).get();
    }

    public ModuleShoulderRockets(IModule<ModuleShoulderRockets> module) {
    }

    public static void tryFireSalvo(Player player, ItemStack armor, IModule<ModuleShoulderRockets> module) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (!SuitSetHelper.hasFullMekaSuit(player)) {
            player.displayClientMessage(Component.translatable("msg.mekaarsenal.suit.need_full_set"), true);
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
        int salvoSize = MekaArsenalConfig.ROCKETS_PER_SALVO.get();
        if (countRockets(player) < salvoSize) {
            player.displayClientMessage(Component.translatable("msg.mekaarsenal.rockets.no_ammo"), true);
            return;
        }
        module.useEnergy(player, energy, cost, false);
        consumeRockets(player, salvoSize);
        COOLDOWNS.put(player.getUUID(), now + MekaArsenalConfig.ROCKETS_COOLDOWN_TICKS.get());
        LivingEntity target = findTarget(player);
        ItemStack rocketItem = new ItemStack(MekaArsenalItems.SUIT_ROCKET.get());
        float radius = MekaArsenalConfig.ROCKETS_EXPLOSION_RADIUS.get().floatValue();
        Vec3 base = player.getEyePosition();
        Vec3 up = player.getUpVector(1.0F);
        double yawRad = Math.toRadians(player.getYRot());
        Vec3 right = new Vec3(-Math.cos(yawRad), 0.0, -Math.sin(yawRad));
        int tint = getRocketColor(armor);
        Vec3 back = player.getViewVector(1.0F).scale(-1.0);
        back = new Vec3(back.x, 0.0, back.z);
        if (back.lengthSqr() < 1.0E-4) {
            back = new Vec3(0.0, 0.0, -1.0);
        } else {
            back = back.normalize();
        }
        double[] sides = shoulderSides(salvoSize);
        for (double side : sides) {
            HomingRocketEntity rocket = new HomingRocketEntity(level, player, rocketItem, target);
            Vec3 pod = base.add(back.scale(0.28)).add(right.scale(side * 0.35)).add(0.0, 0.15, 0.0);
            rocket.setPos(pod.x, pod.y, pod.z);
            Vec3 deployDir = new Vec3(right.x * side * 0.25, 1.0, right.z * side * 0.25).normalize();
            rocket.configureExplosion(radius, true);
            rocket.setDeployPhase(deployDir);
            rocket.setColor(tint);
            level.addFreshEntity(rocket);
        }
        level.playSound(null, player.blockPosition(), MekaArsenalSounds.ROCKET_LAUNCH.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable("msg.mekaarsenal.rockets.fired"), true);
    }

    private static double[] shoulderSides(int salvoSize) {
        double[] sides = new double[salvoSize];
        for (int i = 0; i < salvoSize; i++) {
            double offset = i / 2.0 + 0.45;
            sides[i] = i % 2 == 0 ? -offset : offset;
        }
        return sides;
    }

    public static int countRockets(Player player) {
        int count = 0;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(MekaArsenalItems.SUIT_ROCKET.get())) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void consumeRockets(Player player, int amount) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize() && amount > 0; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(MekaArsenalItems.SUIT_ROCKET.get())) {
                int taken = Math.min(amount, stack.getCount());
                stack.shrink(taken);
                amount -= taken;
            }
        }
    }

    private static LivingEntity findTarget(Player player) {
        ServerLevel level = (ServerLevel) player.level();
        Vec3 from = player.getEyePosition();
        Vec3 view = player.getViewVector(1.0F);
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
        hudStringAdder.accept(Component.translatable("msg.mekaarsenal.rockets.hud", countRockets(player)));
    }
}
