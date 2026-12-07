package dev.nl0306.mekaarsenal.content.weapon;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import dev.nl0306.mekaarsenal.network.MekaArsenalNetwork;
import dev.nl0306.mekaarsenal.network.StunPayload;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = MekaArsenal.MODID)
public class TaserItem extends Item {

    private static final Map<UUID, Stun> STUNNED = new HashMap<>();

    private record Stun(long untilGameTime, boolean player) {
    }

    public TaserItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ServerLevel serverLevel = (ServerLevel) level;
            player.getCooldowns().addCooldown(this, MekaArsenalConfig.TASER_COOLDOWN_TICKS.get());
            double range = MekaArsenalConfig.TASER_RANGE.get();
            Vec3 from = player.getEyePosition();
            Vec3 dir = player.getViewVector(1.0F);
            BlockHitResult blockHit = level.clip(new ClipContext(from, from.add(dir.scale(range)),
                  ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            double maxDist = blockHit.getType() == HitResult.Type.MISS ? range : blockHit.getLocation().distanceTo(from);
            Vec3 end = from.add(dir.scale(maxDist));
            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level, player, from, end,
                  player.getBoundingBox().expandTowards(dir.scale(range)).inflate(1.0),
                  e -> e instanceof LivingEntity living && living.isAlive() && e != player && !e.isSpectator());
            if (entityHit != null) {
                LivingEntity target = (LivingEntity) entityHit.getEntity();
                end = target.position().add(0.0, target.getBbHeight() * 0.55, 0.0);
                target.hurt(level.damageSources().indirectMagic(player, player),
                      MekaArsenalConfig.TASER_DAMAGE.get().floatValue());
                stun(target);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 25, 0.3, 0.4, 0.3, 0.15);
                serverLevel.sendParticles(ParticleTypes.CRIT, end.x, end.y, end.z, 6, 0.2, 0.3, 0.2, 0.1);
            } else {
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 8, 0.1, 0.1, 0.1, 0.05);
            }
            Vec3 muzzle = from.add(dir.scale(0.5)).add(0.0, -0.12, 0.0);
            MekaArsenalNetwork.sendBeam(serverLevel, muzzle, end, 0x8FF3FF);
            level.playSound(null, player.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE,
                  SoundSource.PLAYERS, 0.9F, 1.8F);
        }
        return InteractionResultHolder.consume(stack);
    }

    public static void stun(LivingEntity target) {
        int ticks = MekaArsenalConfig.TASER_STUN_TICKS.get();
        long until = target.level().getGameTime() + ticks;
        STUNNED.put(target.getUUID(), new Stun(until, target instanceof ServerPlayer));
        if (target instanceof ServerPlayer player) {
            player.setForcedPose(Pose.SWIMMING);
            StunPayload.sendTo(player, true);
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6, false, false, false));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 2, false, false, false));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (STUNNED.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Stun>> it = STUNNED.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Stun> entry = it.next();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                it.remove();
                continue;
            }
            if (player.level().getGameTime() >= entry.getValue().untilGameTime()) {
                player.setForcedPose(null);
                StunPayload.sendTo(player, false);
                it.remove();
            }
        }
    }
}
