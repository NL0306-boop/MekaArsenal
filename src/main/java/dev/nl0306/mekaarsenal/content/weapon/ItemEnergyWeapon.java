package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.fx.ArsenalFx;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.registries.MekaArsenalModules;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.gear.ModuleData;
import mekanism.common.lib.radiation.RadiationManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.ChatFormatting;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.registries.DeferredHolder;

public abstract class ItemEnergyWeapon extends Item {

    private static final int BAR_COLOR = 0x00E5FF;

    protected ItemEnergyWeapon(Properties properties) {
        super(properties);
    }

    protected abstract long getBaseCapacity();

    protected abstract long getEnergyCost();

    protected abstract int getCooldownTicks();

    protected abstract double getRange();

    protected abstract double getDamage();

    protected abstract int getMaxTargets();

    protected abstract SoundEvent getFireSound();

    protected abstract float getFirePitch();

    protected abstract ParticleOptions getBeamParticle();

    protected abstract int getBeamColor();

    protected abstract double getBeamStep();

    protected abstract void onHit(ServerLevel level, Player player, ItemStack stack, List<LivingEntity> targets, Vec3 end,
          AmmoCanisterItem.Type ammo, float damageMult);

    public int getMuzzleColor() {
        return getBeamColor();
    }

    public long getCapacity(ItemStack stack) {
        return getBaseCapacity() + (long) getInstalledUnits(stack, MekaArsenalModules.ENERGY_CELL_UNIT) * MekaArsenalConfig.CELL_UNIT_ENERGY.get();
    }

    protected double getDamageMultiplier(ItemStack stack) {
        return (1.0 + getInstalledUnits(stack, MekaArsenalModules.AMPLIFIER_UNIT)
              * MekaArsenalConfig.AMPLIFIER_UNIT_DAMAGE_PERCENT.get()) * WeaponAttachments.damageBonus(stack);
    }

    protected double energyMultiplier(ItemStack stack) {
        return 1.0 - dev.nl0306.mekaarsenal.content.ModuleEfficiencyUnit.getReduction(
              getInstalledUnits(stack, MekaArsenalModules.EFFICIENCY_UNIT));
    }

    protected float getPushFactor() {
        return 0.12F;
    }

    protected static <MODULE extends ICustomModule<MODULE>> int getInstalledUnits(ItemStack stack,
          DeferredHolder<ModuleData<?>, ModuleData<MODULE>> type) {
        IModule<MODULE> module = IModuleHelper.INSTANCE.getModule(stack, type);
        return module == null ? 0 : module.getInstalledCount();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            return cycleLoadedCartridge(level, player, stack);
        }
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        long cost = getEnergyCost();
        if (energy == null || energy.getEnergyStored() < cost) {
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel serverLevel) {
            fire(serverLevel, player, stack, 1.0F, 0, 1.0F);
        }
        player.getCooldowns().addCooldown(this, getCooldownTicks());
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    protected void fire(ServerLevel level, Player player, ItemStack stack, float damageMult, int extraTargets, float costMult) {
        Vec3 from = player.getEyePosition();
        Vec3 direction = player.getViewVector(1.0F);
        double range = getRange();
        BlockHitResult blockHit = level.clip(new ClipContext(from, from.add(direction.scale(range)),
              ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        Vec3 end = blockHit.getType() == HitResult.Type.MISS ? from.add(direction.scale(range)) : blockHit.getLocation();
        AmmoCanisterItem.Type ammo = consumeAmmo(stack, player);
        int beamColor = getBeamColor();
        spawnBeam(level, from, end, beamColor, getBeamParticle(), getBeamStep());
        Vec3 muzzle = from.add(direction.scale(1.1));
        ArsenalFx.muzzleFlash(level, muzzle, direction, beamColor);
        onHit(level, player, stack, collectTargets(level, player, from, end, extraTargets), end, ammo, damageMult);
        ArsenalFx.impact(level, end, direction, beamColor);
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy != null) {
            energy.extractEnergy((int) Math.min(Integer.MAX_VALUE,
                  Math.round(getEnergyCost() * costMult * energyMultiplier(stack))), false);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), getFireSound(), SoundSource.PLAYERS, 1.0F, getFirePitch());
        level.playSound(null, player.getX(), player.getY(), player.getZ(), getFireSound(), SoundSource.PLAYERS, 0.4F, getFirePitch() * 0.55F);
        float push = getPushFactor();
        player.push(-direction.x * push, push * 0.5, -direction.z * push);
        player.hurtMarked = true;
    }

    public static ChemicalStack getLoadedChemical(ItemStack stack) {
        ChemicalStack loaded = stack.get(MekaArsenalDataComponents.CHEMICAL_CONTENT.get());
        return loaded == null ? ChemicalStack.EMPTY : loaded;
    }

    protected AmmoCanisterItem.Type consumeAmmo(ItemStack weapon, Player player) {
        long perShot = MekaArsenalConfig.CARTRIDGE_MILLIBUCKETS_PER_SHOT.get();
        ChemicalStack loaded = getLoadedChemical(weapon);
        if (!loaded.isEmpty() && loaded.getAmount() >= perShot) {
            AmmoCanisterItem.Type type = ChemicalAmmoMapping.effectOf(loaded);
            long left = loaded.getAmount() - perShot;
            if (left <= 0) {
                weapon.remove(MekaArsenalDataComponents.CHEMICAL_CONTENT.get());
            } else {
                weapon.set(MekaArsenalDataComponents.CHEMICAL_CONTENT.get(), loaded.copyWithAmount(left));
            }
            return type;
        }
        AmmoCanisterItem.Type loadedType = AmmoCanisterItem.getLoadedType(weapon);
        if (loadedType != null) {
            int doses = AmmoCanisterItem.getLoadedDoses(weapon);
            if (doses > 1) {
                weapon.set(MekaArsenalDataComponents.DOSES.get(), doses - 1);
            } else {
                weapon.remove(MekaArsenalDataComponents.AMMO_TYPE.get());
                weapon.remove(MekaArsenalDataComponents.DOSES.get());
            }
            return loadedType;
        }
        IModule<?> injector = IModuleHelper.INSTANCE.getIfEnabled(weapon, MekaArsenalModules.AMMO_INJECTOR);
        if (injector == null) {
            return null;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (candidate.getItem() instanceof AmmoCanisterItem canister && AmmoCanisterItem.getDoses(candidate) > 0) {
                candidate.set(MekaArsenalDataComponents.DOSES.get(), AmmoCanisterItem.getDoses(candidate) - 1);
                return canister.getType();
            }
        }
        return null;
    }

    protected static InteractionResultHolder<ItemStack> cycleLoadedCartridge(Level level, Player player, ItemStack stack) {
        if (!level.isClientSide) {
            ChemicalStack loaded = getLoadedChemical(stack);
            List<ChemicalStack> available = new ArrayList<>();
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack candidate = player.getInventory().getItem(i);
                if (!(candidate.getItem() instanceof ChemicalCartridgeItem)) {
                    continue;
                }
                ChemicalStack content = ChemicalCartridgeItem.getContent(candidate);
                if (content.isEmpty() || content.getAmount() <= 0) {
                    continue;
                }
                boolean duplicate = false;
                for (ChemicalStack existing : available) {
                    if (ChemicalStack.isSameChemical(existing, content)) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    available.add(content);
                }
            }
            int current = -1;
            for (int i = 0; i < available.size(); i++) {
                if (!loaded.isEmpty() && ChemicalStack.isSameChemical(loaded, available.get(i))) {
                    current = i;
                    break;
                }
            }
            int next = current + 1;
            if (next >= available.size()) {
                unloadChemical(player, stack);
                player.displayClientMessage(Component.translatable("msg.mekaarsenal.weapon.cartridge_none"), true);
            } else {
                loadChemical(player, stack, available.get(next));
                player.displayClientMessage(Component.translatable("msg.mekaarsenal.weapon.cartridge_loaded",
                      available.get(next).getTextComponent()), true);
            }
            player.swing(InteractionHand.MAIN_HAND, true);
            level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.PLAYERS, 0.7F, 1.25F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static List<ChemicalStack> listCartridgeChemicals(Player player) {
        List<ChemicalStack> available = new ArrayList<>();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (!(candidate.getItem() instanceof ChemicalCartridgeItem)) {
                continue;
            }
            ChemicalStack content = ChemicalCartridgeItem.getContent(candidate);
            if (content.isEmpty() || content.getAmount() <= 0) {
                continue;
            }
            boolean duplicate = false;
            for (ChemicalStack existing : available) {
                if (ChemicalStack.isSameChemical(existing, content)) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) {
                available.add(content);
            }
        }
        return available;
    }

    public static boolean loadChemical(Player player, ItemStack weapon, ChemicalStack content) {
        ChemicalStack loaded = getLoadedChemical(weapon);
        if (!loaded.isEmpty() && ChemicalStack.isSameChemical(loaded, content)) {
            return false;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (!(candidate.getItem() instanceof ChemicalCartridgeItem)) {
                continue;
            }
            ChemicalStack cartridgeContent = ChemicalCartridgeItem.getContent(candidate);
            if (!cartridgeContent.isEmpty() && ChemicalStack.isSameChemical(cartridgeContent, content)) {
                if (!loaded.isEmpty()) {
                    giveBackCartridge(player, loaded);
                }
                weapon.remove(MekaArsenalDataComponents.AMMO_TYPE.get());
                weapon.remove(MekaArsenalDataComponents.DOSES.get());
                weapon.set(MekaArsenalDataComponents.CHEMICAL_CONTENT.get(), cartridgeContent.copy());
                candidate.shrink(1);
                return true;
            }
        }
        return false;
    }

    public static boolean loadCanister(Player player, ItemStack weapon, AmmoCanisterItem.Type type) {
        AmmoCanisterItem.Type loadedType = AmmoCanisterItem.getLoadedType(weapon);
        if (loadedType == type) {
            return false;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (candidate.getItem() instanceof AmmoCanisterItem canister
                  && canister.getType() == type && AmmoCanisterItem.getDoses(candidate) > 0) {
                giveBackLoadedCanister(player, weapon);
                weapon.remove(MekaArsenalDataComponents.CHEMICAL_CONTENT.get());
                int doses = Math.min(AmmoCanisterItem.getDoses(candidate), AmmoCanisterItem.MAX_WEAPON_DOSES);
                weapon.set(MekaArsenalDataComponents.AMMO_TYPE.get(), type);
                weapon.set(MekaArsenalDataComponents.DOSES.get(), doses);
                int left = AmmoCanisterItem.getDoses(candidate) - doses;
                if (left > 0) {
                    candidate.set(MekaArsenalDataComponents.DOSES.get(), left);
                } else {
                    candidate.shrink(1);
                }
                return true;
            }
        }
        return false;
    }

    public static boolean unloadChemical(Player player, ItemStack weapon) {
        ChemicalStack loaded = getLoadedChemical(weapon);
        if (!loaded.isEmpty()) {
            giveBackCartridge(player, loaded);
            weapon.remove(MekaArsenalDataComponents.CHEMICAL_CONTENT.get());
            return true;
        }
        return giveBackLoadedCanister(player, weapon);
    }

    private static boolean giveBackLoadedCanister(Player player, ItemStack weapon) {
        AmmoCanisterItem.Type loadedType = AmmoCanisterItem.getLoadedType(weapon);
        if (loadedType == null) {
            return false;
        }
        int doses = AmmoCanisterItem.getLoadedDoses(weapon);
        Item item = canisterItemOf(loadedType);
        if (item != null) {
            ItemStack canister = new ItemStack(item);
            canister.set(MekaArsenalDataComponents.DOSES.get(), doses);
            player.getInventory().placeItemBackInInventory(canister);
        }
        weapon.remove(MekaArsenalDataComponents.AMMO_TYPE.get());
        weapon.remove(MekaArsenalDataComponents.DOSES.get());
        return true;
    }

    public static Item canisterItemOf(AmmoCanisterItem.Type type) {
        return switch (type) {
            case POLONIUM -> MekaArsenalItems.POLONIUM_CANISTER.get();
            case YELLOWCAKE -> MekaArsenalItems.YELLOWCAKE_CANISTER.get();
            case INCENDIARY -> MekaArsenalItems.INCENDIARY_CANISTER.get();
            case CRYO -> MekaArsenalItems.CRYO_CANISTER.get();
            case EXPLOSIVE -> MekaArsenalItems.EXPLOSIVE_CANISTER.get();
            case POISON, ACID -> null;
        };
    }

    private static void giveBackCartridge(Player player, ChemicalStack content) {
        ItemStack cartridge = new ItemStack(MekaArsenalItems.CHEMICAL_CARTRIDGE.get());
        cartridge.set(MekaArsenalDataComponents.CHEMICAL_CONTENT.get(), content.copy());
        player.getInventory().placeItemBackInInventory(cartridge);
    }

    private static void takeCartridge(Player player, ChemicalStack content) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (!(candidate.getItem() instanceof ChemicalCartridgeItem)) {
                continue;
            }
            ChemicalStack cartridgeContent = ChemicalCartridgeItem.getContent(candidate);
            if (!cartridgeContent.isEmpty() && ChemicalStack.isSameChemical(cartridgeContent, content)) {
                candidate.shrink(1);
                return;
            }
        }
    }

    protected void applyAmmoEffect(ServerLevel level, AmmoCanisterItem.Type ammo, LivingEntity target) {
        if (ammo == null) {
            return;
        }
        switch (ammo) {
            case POLONIUM -> RadiationManager.get().radiate(target, MekaArsenalConfig.AMMO_POLONIUM_DOSE.get());
            case YELLOWCAKE -> RadiationManager.get().radiate(target, MekaArsenalConfig.AMMO_YELLOWCAKE_DOSE.get());
            case INCENDIARY -> target.igniteForTicks(MekaArsenalConfig.AMMO_INCENDIARY_FIRE_TICKS.get());
            case CRYO -> {
                target.clearFire();
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                      MekaArsenalConfig.AMMO_CRYO_TICKS.get(), MekaArsenalConfig.AMMO_CRYO_AMPLIFIER.get()));
            }
            case EXPLOSIVE -> level.explode(null, target.getX(), target.getY(), target.getZ(),
                  MekaArsenalConfig.AMMO_EXPLOSIVE_POWER.get().floatValue(), false, Level.ExplosionInteraction.NONE);
            case POISON -> target.addEffect(new MobEffectInstance(MobEffects.POISON,
                  MekaArsenalConfig.AMMO_POISON_TICKS.get(), MekaArsenalConfig.AMMO_POISON_AMPLIFIER.get()));
            case ACID -> {
                target.hurt(level.damageSources().magic(), MekaArsenalConfig.AMMO_ACID_DAMAGE.get().floatValue());
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,
                      MekaArsenalConfig.AMMO_ACID_WEAKNESS_TICKS.get(), 0));
            }
        }
    }

    protected List<LivingEntity> collectTargets(ServerLevel level, Player shooter, Vec3 from, Vec3 end, int extraTargets) {
        List<LivingEntity> targets = new ArrayList<>();
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, end).inflate(1.0),
              e -> e != shooter && e.isAlive() && e.isPickable())) {
            if (entity.getBoundingBox().clip(from, end).isPresent()) {
                targets.add(entity);
            }
        }
        targets.sort(Comparator.comparingDouble(e -> e.getBoundingBox().clip(from, end)
              .map(v -> v.distanceToSqr(from)).orElse(Double.MAX_VALUE)));
        int limit = getMaxTargets() + extraTargets;
        return targets.size() > limit ? targets.subList(0, limit) : targets;
    }

    protected static void spawnBeam(ServerLevel level, Vec3 from, Vec3 to, int color, ParticleOptions particle, double step) {
        ArsenalFx.beam(level, from, to, color, Math.min(step, 0.3));
        Vec3 delta = to.subtract(from);
        double length = delta.length();
        if (length < 0.1) {
            return;
        }
        Vec3 dir = delta.scale(1.0 / length);
        int steps = (int) Math.ceil(length / step);
        for (int i = 0; i <= steps; i++) {
            Vec3 point = from.add(dir.scale(Math.min(i * step, length)));
            level.sendParticles(particle, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.getCount() == 1;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy == null || energy.getMaxEnergyStored() == 0) {
            return 0;
        }
        return Math.round(13.0F * energy.getEnergyStored() / (float) energy.getMaxEnergyStored());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy != null) {
            tooltip.add(Component.literal(String.format("%,d / %,d FE", energy.getEnergyStored(), energy.getMaxEnergyStored()))
                  .withStyle(ChatFormatting.AQUA));
        }
        ChemicalStack loaded = getLoadedChemical(stack);
        if (!loaded.isEmpty() && loaded.getAmount() > 0) {
            tooltip.add(Component.translatable("tooltip.mekaarsenal.weapon.loaded", loaded.getTextComponent(),
                  String.format("%,d", loaded.getAmount())).withStyle(ChemicalAmmoMapping.effectOf(loaded).color));
        } else {
            tooltip.add(Component.translatable("tooltip.mekaarsenal.weapon.loaded_none").withStyle(ChatFormatting.GRAY));
        }
        AmmoCanisterItem.Type loadedType = AmmoCanisterItem.getLoadedType(stack);
        if (loadedType != null) {
            tooltip.add(Component.translatable("tooltip.mekaarsenal.weapon.loaded_doses",
                  Component.translatable("ammo.mekaarsenal." + loadedType.name().toLowerCase()),
                  AmmoCanisterItem.getLoadedDoses(stack)).withStyle(loadedType.color));
        }
        tooltip.add(Component.translatable("tooltip.mekaarsenal.weapon.swap_hint").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.mekaarsenal.weapon.aim_hint").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.mekaarsenal.weapon.wheel_hint").withStyle(ChatFormatting.DARK_GRAY));
        WeaponAttachments.appendTooltips(stack, tooltip);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}
