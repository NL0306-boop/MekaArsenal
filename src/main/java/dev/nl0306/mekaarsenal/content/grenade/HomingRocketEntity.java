package dev.nl0306.mekaarsenal.content.grenade;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.registries.MekaArsenalEntities;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class HomingRocketEntity extends ThrowableItemProjectile {

    private static final double TURN_RATE = 0.12;
    private static final int MAX_LIFE = 120;

    private UUID targetUuid;
    private Vec3 flyDir = Vec3.ZERO;

    public HomingRocketEntity(EntityType<? extends HomingRocketEntity> type, Level level) {
        super(type, level);
    }

    public HomingRocketEntity(Level level, LivingEntity shooter, ItemStack item, LivingEntity target) {
        super(MekaArsenalEntities.HOMING_ROCKET.get(), shooter, level);
        setItem(item);
        if (target != null) {
            targetUuid = target.getUUID();
        }
        flyDir = shooter.getViewVector(1.0F);
        setNoGravity(true);
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel serverLevel) {
            serverTick(serverLevel);
        }
        if (tickCount > MAX_LIFE) {
            if (level() instanceof ServerLevel serverLevel) {
                detonate(serverLevel);
            }
        }
    }

    private void serverTick(ServerLevel level) {
        LivingEntity target = resolveTarget(level);
        Vec3 desired = flyDir;
        if (target != null && target.isAlive()) {
            desired = target.getEyePosition().subtract(position());
            if (desired.lengthSqr() < 1.0E-4) {
                desired = flyDir;
            } else {
                desired = desired.normalize();
            }
        }
        flyDir = flyDir.normalize().scale(1.0 - TURN_RATE).add(desired.scale(TURN_RATE)).normalize();
        double speed = 1.1 + Math.min(0.9, tickCount * 0.02);
        setDeltaMovement(flyDir.scale(speed));
        Vec3 next = position().add(getDeltaMovement());
        HitResult hit = pickBlock(level, position(), next);
        if (hit.getType() == HitResult.Type.BLOCK) {
            detonate(level);
            return;
        }
        EntityHitResult entityHit = findEntityHit(level, position(), next);
        if (entityHit != null && entityHit.getEntity() != getOwner()) {
            detonate(level);
            return;
        }
        setPos(next.x, next.y, next.z);
        level.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0.0);
        level.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 1, 0.05, 0.05, 0.05, 0.005);
        if (tickCount % 5 == 0) {
            level.playSound(null, blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.35F, 1.6F);
        }
    }

    private LivingEntity resolveTarget(ServerLevel level) {
        if (targetUuid == null) {
            return null;
        }
        Entity entity = level.getEntity(targetUuid);
        return entity instanceof LivingEntity living && living.isAlive() ? living : null;
    }

    private static HitResult pickBlock(ServerLevel level, Vec3 from, Vec3 to) {
        return level.clip(new net.minecraft.world.level.ClipContext(from, to,
              net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE,
              (net.minecraft.world.entity.Entity) null));
    }

    private EntityHitResult findEntityHit(ServerLevel level, Vec3 from, Vec3 to) {
        AABB box = new AABB(from, to).inflate(0.6);
        EntityHitResult best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity entity : level.getEntities(getOwner(), box, e -> e.isAlive() && e.isPickable())) {
            if (entity instanceof HomingRocketEntity) {
                continue;
            }
            Vec3 hit = entity.getBoundingBox().getCenter();
            double dist = hit.distanceToSqr(from);
            if (dist < bestDist) {
                bestDist = dist;
                best = new EntityHitResult(entity);
            }
        }
        return best;
    }

    private void detonate(ServerLevel level) {
        float radius = MekaArsenalConfig.ROCKETS_EXPLOSION_RADIUS.get().floatValue();
        level.explode(this, getX(), getY(), getZ(), radius, Level.ExplosionInteraction.TNT);
        discard();
    }

    @Override
    protected Item getDefaultItem() {
        return MekaArsenalItems.SUIT_ROCKET.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (targetUuid != null) {
            tag.putUUID("target", targetUuid);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("target")) {
            targetUuid = tag.getUUID("target");
        }
        setNoGravity(true);
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
