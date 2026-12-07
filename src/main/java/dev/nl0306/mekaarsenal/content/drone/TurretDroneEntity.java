package dev.nl0306.mekaarsenal.content.drone;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalDataComponents;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import dev.nl0306.mekaarsenal.content.fx.ArsenalFx;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.energy.EnergyStorage;
import org.jetbrains.annotations.Nullable;

public class TurretDroneEntity extends PathfinderMob {

    @Nullable
    private UUID ownerUUID;
    private final EnergyStorage energyStorage = new EnergyStorage(
          (int) Math.min(Integer.MAX_VALUE, MekaArsenalConfig.DRONE_CAPACITY.get()), Integer.MAX_VALUE, Integer.MAX_VALUE);
    private int cooldown;
    @Nullable
    private Vec3 orbitPoint;

    private static final EntityDataAccessor<Integer> DATA_SHOT_TIME =
          SynchedEntityData.defineId(TurretDroneEntity.class, EntityDataSerializers.INT);

    public TurretDroneEntity(EntityType<? extends TurretDroneEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(MekaArsenalConfig.DRONE_HEALTH.get());
        this.setHealth(this.getMaxHealth());
        this.entityData.set(DATA_SHOT_TIME, -10000);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SHOT_TIME, -10000);
    }

    public int getShotGameTime() {
        return this.entityData.get(DATA_SHOT_TIME);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
              .add(Attributes.MAX_HEALTH, 20.0)
              .add(Attributes.FLYING_SPEED, 0.6)
              .add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        navigation.setCanPassDoors(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new OrbitOwnerGoal(this));
    }

    public void setEnergy(int energy) {
        energyStorage.deserializeNBT(this.registryAccess(), IntTag.valueOf(energy));
    }

    public int getEnergy() {
        return energyStorage.getEnergyStored();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (tickCount % 3 == 0) {
                level().addParticle(ParticleTypes.END_ROD, getX() + (random.nextDouble() - 0.5) * 0.3,
                      getY() + 0.3, getZ() + (random.nextDouble() - 0.5) * 0.3, 0.0, 0.01, 0.0);
            }
            return;
        }
        if (cooldown > 0) {
            cooldown--;
        }
        if (tickCount % 20 == 0) {
            tryShoot();
        }
    }

    private void tryShoot() {
        if (cooldown > 0) {
            return;
        }
        long cost = MekaArsenalConfig.DRONE_ENERGY_PER_SHOT.get();
        if (energyStorage.getEnergyStored() < cost) {
            return;
        }
        double range = MekaArsenalConfig.DRONE_RANGE.get();
        LivingEntity target = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(range),
              e -> e instanceof Enemy && e.isAlive() && e.isPickable())) {
            double dist = distanceToSqr(entity);
            if (dist < bestDist && hasLineOfSight(entity)) {
                bestDist = dist;
                target = entity;
            }
        }
        if (target == null) {
            return;
        }
        Player owner = getOwnerPlayer();
        DamageSource source = level().damageSources().indirectMagic(this, owner == null ? this : owner);
        target.hurt(source, MekaArsenalConfig.DRONE_DAMAGE.get().floatValue());
        energyStorage.extractEnergy((int) cost, false);
        cooldown = MekaArsenalConfig.DRONE_COOLDOWN_TICKS.get();
        this.entityData.set(DATA_SHOT_TIME, (int) level().getGameTime());
        if (level() instanceof ServerLevel serverLevel) {
            Vec3 yaw = Vec3.directionFromRotation(0.0F, getYRot());
            Vec3 from = position().add(0.0, 0.02, 0.0).add(yaw.scale(0.42));
            Vec3 to = target.position().add(0, target.getBbHeight() * 0.6, 0);
            Vec3 aim = to.subtract(from);
            Vec3 aimDir = aim.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 1.0, 0.0) : aim.normalize();
            ArsenalFx.muzzleFlash(serverLevel, from, aimDir, ArsenalFx.DRONE_COLOR);
            ArsenalFx.beam(serverLevel, from, to, ArsenalFx.DRONE_COLOR, 0.3);
            ArsenalFx.impact(serverLevel, to, aimDir, ArsenalFx.DRONE_COLOR);
            serverLevel.playSound(null, blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.NEUTRAL, 0.9F, 1.9F);
            serverLevel.playSound(null, blockPosition(), SoundEvents.DISPENSER_LAUNCH, SoundSource.NEUTRAL, 0.4F, 1.6F);
        }
    }

    private boolean hasLineOfSight(LivingEntity target) {
        Vec3 from = getEyePosition();
        Vec3 to = target.getEyePosition();
        BlockHitResult hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
              CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS;
    }

    @Nullable
    public Player getOwnerPlayer() {
        if (ownerUUID == null || level().isClientSide || level().getServer() == null) {
            return null;
        }
        return level().getServer().getPlayerList().getPlayer(ownerUUID);
    }

    @Nullable
    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    public void setOwnerUUID(@Nullable UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() && player.getUUID().equals(ownerUUID)) {
            if (!level().isClientSide) {
                ItemStack stack = new ItemStack(MekaArsenalItems.TURRET_DRONE_ITEM.get());
                stack.set(MekaArsenalDataComponents.ENERGY.get(), energyStorage.getEnergyStored());
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
                this.discard();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        ItemStack stack = new ItemStack(MekaArsenalItems.TURRET_DRONE_ITEM.get());
        stack.set(MekaArsenalDataComponents.ENERGY.get(), energyStorage.getEnergyStored());
        this.spawnAtLocation(stack);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("energy", energyStorage.getEnergyStored());
        if (ownerUUID != null) {
            tag.putUUID("owner", ownerUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        energyStorage.deserializeNBT(this.registryAccess(), IntTag.valueOf(tag.getInt("energy")));
        ownerUUID = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }

    static class OrbitOwnerGoal extends Goal {

        private final TurretDroneEntity drone;

        OrbitOwnerGoal(TurretDroneEntity drone) {
            this.drone = drone;
        }

        @Override
        public boolean canUse() {
            return drone.getOwnerPlayer() != null;
        }

        @Override
        public void tick() {
            Player owner = drone.getOwnerPlayer();
            if (owner == null || drone.tickCount % 10 != 0) {
                return;
            }
            if (drone.distanceToSqr(owner) > 32 * 32) {
                drone.teleportTo(owner.getX(), owner.getY() + 2.0, owner.getZ());
                drone.orbitPoint = null;
                return;
            }
            if (drone.orbitPoint == null || drone.distanceToSqr(drone.orbitPoint) < 1.0 || drone.getNavigation().isDone()) {
                double angle = (drone.tickCount + drone.getId()) * (Math.PI / 40.0);
                Vec3 point = owner.position().add(Math.cos(angle) * 3.0, 1.8, Math.sin(angle) * 3.0);
                drone.orbitPoint = point;
                drone.getNavigation().moveTo(point.x, point.y, point.z, 1.1);
            }
        }
    }
}
