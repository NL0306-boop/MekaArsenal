package dev.nl0306.mekaarsenal.content.turret;

import dev.nl0306.mekaarsenal.registries.MekaArsenalBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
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

public abstract class AbstractTurretBlockEntity extends BlockEntity {

    private final EnergyStorage energyStorage;
    private int cooldown;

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

    protected abstract void attack(ServerLevel level, LivingEntity target);

    public void serverTick() {
        Level level = this.level;
        if (level == null || level.isClientSide) {
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        long cost = getEnergyCost();
        if (energyStorage.getEnergyStored() < cost) {
            return;
        }
        double range = getRange();
        BlockPos pos = getBlockPos();
        Vec3 center = Vec3.atCenterOf(pos);
        AABB box = new AABB(pos).inflate(range);
        LivingEntity target = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box,
              e -> e instanceof Enemy && e.isAlive() && e.isPickable())) {
            double dist = entity.distanceToSqr(center);
            if (dist < bestDist && hasLineOfSight(level, center, entity.getEyePosition())) {
                bestDist = dist;
                target = entity;
            }
        }
        if (target == null) {
            return;
        }
        energyStorage.extractEnergy((int) cost, false);
        attack((ServerLevel) level, target);
        cooldown = getCooldownTicks();
        setChanged();
    }

    private static boolean hasLineOfSight(Level level, Vec3 from, Vec3 to) {
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("energy", energyStorage.serializeNBT(registries));
        tag.putInt("cooldown", cooldown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("energy")) {
            energyStorage.deserializeNBT(registries, tag.get("energy"));
        }
        cooldown = tag.getInt("cooldown");
    }
}
