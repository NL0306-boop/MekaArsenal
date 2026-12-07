package dev.nl0306.mekaarsenal.content.fx;

import dev.nl0306.mekaarsenal.network.MekaArsenalNetwork;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Layered energy-shot FX: dense colored beam core with a hot inner line and glow,
 * muzzle flash cone, and a perpendicular impact ring burst.
 */
public final class ArsenalFx {

    private ArsenalFx() {
    }

    public static final int RAILGUN_COLOR = 0xFF4632;
    public static final int PLASMA_COLOR = 0xFF9A1F;
    public static final int GAUSS_COLOR = 0x62E8FF;
    public static final int DRONE_COLOR = 0x5FE0F2;
    public static final int LASER_TURRET_COLOR = 0xFF5238;
    public static final int CHEMICAL_TURRET_COLOR = 0x6FE84C;
    public static final int RESONANCE_TURRET_COLOR = 0xD84CFF;

    public static DustParticleOptions dust(int color, float scale) {
        return new DustParticleOptions(new Vector3f(
              ((color >> 16) & 0xFF) / 255.0F,
              ((color >> 8) & 0xFF) / 255.0F,
              (color & 0xFF) / 255.0F), scale);
    }

    public static void beam(ServerLevel level, Vec3 from, Vec3 to, int color, double step) {
        Vec3 delta = to.subtract(from);
        double length = delta.length();
        if (length < 0.1) {
            return;
        }
        MekaArsenalNetwork.sendBeam(level, from, to, color);
        Vec3 dir = delta.scale(1.0 / length);
        int steps = (int) Math.ceil(length / step);
        int glowEvery = Math.max(3, (int) Math.round(1.4 / step));
        for (int i = 0; i <= steps; i++) {
            Vec3 point = from.add(dir.scale(Math.min(i * step, length)));
            level.sendParticles(dust(color, 1.15F), point.x, point.y, point.z, 1, 0.012, 0.012, 0.012, 0.0);
            if (i % 2 == 0) {
                level.sendParticles(dust(0xF4F8FF, 0.6F), point.x, point.y, point.z, 1, 0.008, 0.008, 0.008, 0.0);
            }
            if (i % glowEvery == 0) {
                level.sendParticles(ParticleTypes.END_ROD, point.x, point.y, point.z, 1, 0.01, 0.01, 0.01, 0.0);
            }
            if (i % 2 == 1) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0.008);
            }
        }
    }

    public static void muzzleFlash(ServerLevel level, Vec3 pos, Vec3 dir, int color) {
        level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
        for (int i = 1; i <= 5; i++) {
            Vec3 point = pos.add(dir.scale(i * 0.14));
            level.sendParticles(dust(color, 1.0F), point.x, point.y, point.z, 2, 0.05, 0.05, 0.05, 0.1);
        }
        level.sendParticles(dust(0xF4F8FF, 0.8F), pos.x, pos.y, pos.z, 4, 0.06, 0.06, 0.06, 0.22);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 8, 0.08, 0.08, 0.08, 0.3);
        level.sendParticles(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 2, 0.04, 0.04, 0.04, 0.015);
    }

    public static void impact(ServerLevel level, Vec3 pos, Vec3 dir, int color) {
        Vec3 up = Math.abs(dir.y) > 0.9 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 u = dir.cross(up).normalize();
        Vec3 v = dir.cross(u).normalize();
        int ringPoints = 10;
        for (int i = 0; i < ringPoints; i++) {
            double angle = Math.PI * 2.0 * i / ringPoints;
            Vec3 point = pos.add(u.scale(Math.cos(angle) * 0.3)).add(v.scale(Math.sin(angle) * 0.3));
            level.sendParticles(dust(color, 0.9F), point.x, point.y, point.z, 1, 0.015, 0.015, 0.015, 0.05);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 12, 0.18, 0.18, 0.18, 0.35);
        level.sendParticles(dust(color, 1.3F), pos.x, pos.y, pos.z, 6, 0.12, 0.12, 0.12, 0.2);
        level.sendParticles(ParticleTypes.CRIT, pos.x, pos.y, pos.z, 4, 0.14, 0.14, 0.14, 0.08);
        level.sendParticles(ParticleTypes.GLOW, pos.x, pos.y, pos.z, 1, 0.05, 0.05, 0.05, 0.0);
        level.sendParticles(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 3, 0.12, 0.12, 0.12, 0.01);
    }
}
