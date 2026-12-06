package dev.nl0306.mekaarsenal.content.turret;

import com.mojang.authlib.GameProfile;
import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.ModulePhotonCloak;
import java.util.UUID;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.inventory.ContainerData;
import mekanism.api.security.ISecurityObject;
import mekanism.api.security.ISecurityUtils;
import mekanism.api.security.SecurityMode;
import mekanism.common.lib.frequency.FrequencyType;
import mekanism.common.lib.security.SecurityFrequency;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.energy.EnergyStorage;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractTurretBlockEntity extends BlockEntity implements ISecurityObject {

    private final EnergyStorage energyStorage;
    private int cooldown;
    private TurretTier tier = TurretTier.BASIC;
    @Nullable
    private UUID ownerUUID;

    protected AbstractTurretBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.energyStorage = new EnergyStorage((int) Math.min(Integer.MAX_VALUE, getCapacity()), Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    public EnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    protected abstract long getCapacity();

    protected abstract long getEnergyCost();

    protected abstract int getCooldownTicks();

    protected abstract double getRange();

    protected abstract double getDamagePerShot();

    protected abstract ParticleOptions getTracerParticle();

    protected abstract void attack(ServerLevel level, LivingEntity target);

    public long getCapacityValue() {
        return getCapacity();
    }

    public long getEnergyCostValue() {
        return Math.round(getEnergyCost() * tier.energyMultiplier);
    }

    public double getRangeValue() {
        return getRange() + tier.rangeBonus;
    }

    public double getDamageValue() {
        return getDamagePerShot() * getTierDamageMultiplier();
    }

    public boolean isActive() {
        return energyStorage.getEnergyStored() >= getEnergyCostValue();
    }

    public ContainerData createData() {
        return new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> (int) Math.min(Integer.MAX_VALUE, energyStorage.getEnergyStored());
                    case 1 -> (int) Math.min(Integer.MAX_VALUE, getCapacityValue());
                    case 2 -> tier.ordinal();
                    case 3 -> (int) Math.round(getRangeValue() * 10.0);
                    case 4 -> (int) Math.round(getDamageValue() * 10.0);
                    case 5 -> (int) Math.min(Integer.MAX_VALUE, getEnergyCostValue());
                    case 6 -> isActive() ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 7;
            }
        };
    }

    @Override
    @Nullable
    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    @Override
    public void setOwnerUUID(@Nullable UUID owner) {
        this.ownerUUID = owner;
        setChanged();
    }

    @Override
    @Nullable
    public String getOwnerName() {
        if (ownerUUID == null || level == null || level.isClientSide || level.getServer() == null) {
            return null;
        }
        return level.getServer().getProfileCache().get(ownerUUID).map(GameProfile::getName).orElse(null);
    }

    @Override
    public SecurityMode getSecurityMode() {
        if (ownerUUID == null || level == null || level.isClientSide) {
            return SecurityMode.PUBLIC;
        }
        SecurityFrequency frequency = FrequencyType.SECURITY.getManager(null, SecurityMode.PUBLIC).getFrequency(ownerUUID);
        return frequency == null ? SecurityMode.PUBLIC : frequency.getSecurity();
    }

    @Override
    public void setSecurityMode(SecurityMode mode) {
    }

    public TurretTier getTier() {
        return tier;
    }

    public void setTier(TurretTier tier) {
        this.tier = tier;
        setChanged();
    }

    protected double getTierDamageMultiplier() {
        return tier.damageMultiplier;
    }

    protected boolean shouldAttackPlayer(ServerPlayer player) {
        if (!MekaArsenalConfig.TURRET_ATTACK_PLAYERS.get()) {
            return false;
        }
        if (player.isCreative() || player.isSpectator()) {
            return false;
        }
        if (ModulePhotonCloak.isCloaked(player) && !tier.hasThermalSensor()) {
            return false;
        }
        return !ISecurityUtils.INSTANCE.canAccessObject(player, this);
    }

    public void serverTick() {
        Level level = this.level;
        if (level == null || level.isClientSide) {
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        long cost = Math.round(getEnergyCost() * tier.energyMultiplier);
        if (energyStorage.getEnergyStored() < cost) {
            return;
        }
        double range = getRange() + tier.rangeBonus;
        BlockPos pos = getBlockPos();
        Vec3 center = Vec3.atCenterOf(pos);
        Vec3 muzzle = center.add(0.0, 0.55, 0.0);
        AABB box = new AABB(pos).inflate(range);
        LivingEntity target = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box,
              e -> (e instanceof Enemy || (e instanceof ServerPlayer player && shouldAttackPlayer(player)))
                    && e.isAlive() && e.isPickable())) {
            double dist = entity.distanceToSqr(center);
            if (dist < bestDist && hasLineOfSight(level, muzzle, entity.getEyePosition(), pos)) {
                bestDist = dist;
                target = entity;
            }
        }
        if (target == null) {
            return;
        }
        energyStorage.extractEnergy((int) cost, false);
        attack((ServerLevel) level, target);
        spawnTracer((ServerLevel) level, muzzle, target.getEyePosition(), getTracerParticle());
        cooldown = (int) Math.max(1L, Math.round(getCooldownTicks() * tier.cooldownMultiplier));
        setChanged();
    }

    private static void spawnTracer(ServerLevel level, Vec3 from, Vec3 to, ParticleOptions particle) {
        level.sendParticles(ParticleTypes.CRIT, from.x, from.y, from.z, 2, 0.04, 0.04, 0.04, 0.02);
        Vec3 delta = to.subtract(from);
        double length = delta.length();
        if (length < 0.1) {
            return;
        }
        Vec3 dir = delta.scale(1.0 / length);
        int steps = (int) Math.ceil(length / 0.35);
        for (int i = 0; i <= steps; i++) {
            Vec3 point = from.add(dir.scale(Math.min(i * 0.35, length)));
            level.sendParticles(particle, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
    }

    private static boolean hasLineOfSight(Level level, Vec3 from, Vec3 to, BlockPos self) {
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(self);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("energy", energyStorage.serializeNBT(registries));
        tag.putInt("cooldown", cooldown);
        tag.putString("tier", tier.name());
        if (ownerUUID != null) {
            tag.putUUID("owner", ownerUUID);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("energy")) {
            energyStorage.deserializeNBT(registries, tag.get("energy"));
        }
        cooldown = tag.getInt("cooldown");
        tier = TurretTier.byName(tag.getString("tier"));
        ownerUUID = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }
}
