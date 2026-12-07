package dev.nl0306.mekaarsenal.content.grenade;

import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.content.suit.SuitSetHelper;
import dev.nl0306.mekaarsenal.registries.MekaArsenalEntities;
import dev.nl0306.mekaarsenal.registries.MekaArsenalItems;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class HomingRocketEntity extends ThrowableItemProjectile {

    public static final int DEPLOY_TICKS = 8;

    private static final double TURN_RATE = 0.12;
    private static final int MAX_LIFE = 120;

    private UUID targetUuid;
    private Vec3 flyDir = Vec3.ZERO;
    private Vec3 deployDir = new Vec3(0.0, 1.0, 0.0);
    private float explosionRadius = -1.0F;
    private boolean breakBlocks = true;
    private int colorRgb = 0xFFFFB300;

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

    public HomingRocketEntity(Level level, Vec3 pos, Vec3 deployDir, ItemStack item, LivingEntity target) {
        super(MekaArsenalEntities.HOMING_ROCKET.get(), pos.x, pos.y, pos.z, level);
        setItem(item);
        this.deployDir = deployDir.normalize();
        this.flyDir = this.deployDir;
        if (target != null) {
            targetUuid = target.getUUID();
        }
        setNoGravity(true);
    }

    public void setDeployPhase(Vec3 deployDirection) {
        this.deployDir = deployDirection.normalize();
        this.flyDir = this.deployDir;
    }

    public void configureExplosion(float radius, boolean breakBlocks) {
        this.explosionRadius = radius;
        this.breakBlocks = breakBlocks;
    }

    public void setColor(int rgb) {
        this.colorRgb = rgb;
    }

    public boolean isDeploying() {
        return tickCount < DEPLOY_TICKS;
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
        Vec3 moveDir;
        double speed;
        if (isDeploying()) {
            moveDir = deployDir;
            speed = 0.15 + 0.05 * tickCount;
            level.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0.005);
            level.sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 1, 0.02, 0.02, 0.02, 0.0);
        } else {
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
            int boost = tickCount - DEPLOY_TICKS;
            speed = 0.8 + Math.min(1.2, boost * 0.035);
            moveDir = flyDir;
        }
        if (tickCount % 20 == 0 && target instanceof ServerPlayer watcher && watcher.isAlive()
              && SuitSetHelper.hasFullMekaSuit(watcher)) {
            watcher.displayClientMessage(net.minecraft.network.chat.Component
                  .translatable("msg.mekaarsenal.rocket_warning").withStyle(net.minecraft.ChatFormatting.RED), true);
            watcher.playNotifySound(SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 0.8F, 1.9F);
        }
        setDeltaMovement(moveDir.scale(speed));
        Vec3 next = position().add(getDeltaMovement());
        if (!isDeploying()) {
            if (pickBlock(level, position(), next).getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                detonate(level);
                return;
            }
            EntityHitResult entityHit = findEntityHit(level, position(), next);
            if (entityHit != null && entityHit.getEntity() != getOwner()) {
                detonate(level);
                return;
            }
        }
        setPos(next.x, next.y, next.z);
        if (!isDeploying()) {
            float r = ((colorRgb >> 16) & 0xFF) / 255.0F;
            float g = ((colorRgb >> 8) & 0xFF) / 255.0F;
            float b = (colorRgb & 0xFF) / 255.0F;
            level.sendParticles(new DustParticleOptions(new org.joml.Vector3f(r, g, b), 0.8F),
                  getX(), getY(), getZ(), 2, 0.04, 0.04, 0.04, 0.0);
            level.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 1, 0.04, 0.04, 0.04, 0.0);
            level.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 1, 0.05, 0.05, 0.05, 0.005);
            if (tickCount % 5 == 0) {
                level.playSound(null, blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.35F, 1.6F);
            }
        }
    }

    private LivingEntity resolveTarget(ServerLevel level) {
        if (targetUuid == null) {
            return null;
        }
        Entity entity = level.getEntity(targetUuid);
        return entity instanceof LivingEntity living && living.isAlive() ? living : null;
    }

    private static net.minecraft.world.phys.HitResult pickBlock(ServerLevel level, Vec3 from, Vec3 to) {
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
        float radius = explosionRadius >= 0.0F ? explosionRadius
              : MekaArsenalConfig.ROCKETS_EXPLOSION_RADIUS.get().floatValue();
        Level.ExplosionInteraction interaction = breakBlocks
              ? Level.ExplosionInteraction.TNT
              : Level.ExplosionInteraction.NONE;
        level.explode(this, getX(), getY(), getZ(), radius, interaction);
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
        tag.putFloat("explosionRadius", explosionRadius);
        tag.putBoolean("breakBlocks", breakBlocks);
        tag.putInt("trailColor", colorRgb);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("target")) {
            targetUuid = tag.getUUID("target");
        }
        explosionRadius = tag.getFloat("explosionRadius");
        breakBlocks = !tag.contains("breakBlocks") || tag.getBoolean("breakBlocks");
        colorRgb = tag.contains("trailColor") ? tag.getInt("trailColor") : 0xFFFFB300;
        setNoGravity(true);
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
