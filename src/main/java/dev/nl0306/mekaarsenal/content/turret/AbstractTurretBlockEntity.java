package dev.nl0306.mekaarsenal.content.turret;

import com.mojang.authlib.GameProfile;
import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.ModulePhotonCloak;
import dev.nl0306.mekaarsenal.content.fx.ArsenalFx;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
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
import net.minecraft.world.entity.Entity;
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

    private static final float TURN_SPEED = (float) Math.toRadians(11.0);
    private static final float AIM_TOLERANCE = (float) Math.toRadians(6.0);
    private static final float SYNC_EPSILON = (float) Math.toRadians(0.4);

    private final EnergyStorage energyStorage;
    private int cooldown;
    private TurretTier tier = TurretTier.BASIC;
    @Nullable
    private UUID ownerUUID;
    private float headYaw;
    private float headPitch;
    private float prevHeadYaw;
    private float prevHeadPitch;
    private boolean hasTarget;
    private boolean prevSyncedHasTarget;
    private long lastFireGameTime = Long.MIN_VALUE / 2;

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

    protected abstract int getBeamColor();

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
        }
        long cost = Math.round(getEnergyCost() * tier.energyMultiplier);
        boolean powered = energyStorage.getEnergyStored() >= cost;
        BlockPos pos = getBlockPos();
        Vec3 center = Vec3.atCenterOf(pos);
        Vec3 muzzle = center.add(0.0, 0.55, 0.0);
        Entity target = powered ? findTarget(level, center, muzzle, pos) : null;
        if (target == null) {
            if (hasTarget) {
                hasTarget = false;
                syncClient();
            }
            return;
        }
        Vec3 aim = target.getEyePosition().subtract(muzzle);
        double horizontal = Math.sqrt(aim.x * aim.x + aim.z * aim.z);
        float desiredYaw = (float) Math.atan2(-aim.x, -aim.z);
        float desiredPitch = (float) Math.atan2(aim.y, horizontal);
        headYaw = approachAngle(headYaw, desiredYaw);
        headPitch = approachAngle(headPitch, desiredPitch);
        hasTarget = true;
        boolean aligned = Math.abs(Mth.wrapDegrees((float) Math.toDegrees(desiredYaw - headYaw))) < (float) Math.toDegrees(AIM_TOLERANCE)
              && Math.abs((float) Math.toDegrees(desiredPitch - headPitch)) < (float) Math.toDegrees(AIM_TOLERANCE);
        boolean moved = Math.abs(Mth.wrapDegrees((float) Math.toDegrees(desiredYaw - headYaw))) > (float) Math.toDegrees(SYNC_EPSILON)
              || Math.abs((float) Math.toDegrees(desiredPitch - headPitch)) > (float) Math.toDegrees(SYNC_EPSILON)
              || hasTarget != prevSyncedHasTarget;
        if (moved) {
            syncClient();
        }
        if (aligned && cooldown <= 0) {
            energyStorage.extractEnergy((int) cost, false);
            attackEntity((ServerLevel) level, target);
            int beamColor = getBeamColor();
            Vec3 aimDir = aim.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 1.0, 0.0) : aim.normalize();
            ArsenalFx.muzzleFlash((ServerLevel) level, muzzle, aimDir, beamColor);
            ArsenalFx.beam((ServerLevel) level, muzzle, target.getEyePosition(), beamColor, 0.3);
            ArsenalFx.impact((ServerLevel) level, target.getEyePosition(), aimDir, beamColor);
            cooldown = (int) Math.max(1L, Math.round(getCooldownTicks() * tier.cooldownMultiplier));
            lastFireGameTime = level.getGameTime();
            syncClient();
        }
    }

    @Nullable
    protected Entity findTarget(Level level, Vec3 center, Vec3 muzzle, BlockPos pos) {
        double range = getRange() + tier.rangeBonus;
        AABB box = new AABB(pos).inflate(range);
        Entity target = null;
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
        return target;
    }

    protected void attackEntity(ServerLevel level, Entity target) {
        if (target instanceof LivingEntity living) {
            attack(level, living);
        }
    }

    private static float approachAngle(float current, float desired) {
        float diff = Mth.wrapDegrees((float) Math.toDegrees(desired - current));
        float step = Mth.clamp(diff, -(float) Math.toDegrees(TURN_SPEED), (float) Math.toDegrees(TURN_SPEED));
        return current + step * ((float) Math.PI / 180F);
    }

    private void syncClient() {
        setChanged();
        Level level = this.level;
        if (level instanceof ServerLevel serverLevel) {
            prevSyncedHasTarget = hasTarget;
            serverLevel.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 2);
        }
    }

    public float getHeadYaw(float partialTick) {
        return Mth.lerp(partialTick, prevHeadYaw, headYaw);
    }

    public float getHeadPitch(float partialTick) {
        return Mth.lerp(partialTick, prevHeadPitch, headPitch);
    }

    public boolean hasTarget() {
        return hasTarget;
    }

    public long getLastFireGameTime() {
        return lastFireGameTime;
    }

    protected static boolean hasLineOfSight(Level level, Vec3 from, Vec3 to, BlockPos self) {
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(self);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putFloat("head_yaw", headYaw);
        tag.putFloat("head_pitch", headPitch);
        tag.putBoolean("has_target", hasTarget);
        tag.putLong("fire_time", lastFireGameTime);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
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
        if (tag.contains("head_yaw")) {
            prevHeadYaw = headYaw;
            prevHeadPitch = headPitch;
            headYaw = tag.getFloat("head_yaw");
            headPitch = tag.getFloat("head_pitch");
            hasTarget = tag.getBoolean("has_target");
        }
        if (tag.contains("fire_time")) {
            lastFireGameTime = tag.getLong("fire_time");
        }
    }
}
