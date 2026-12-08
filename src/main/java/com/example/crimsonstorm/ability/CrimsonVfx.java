package com.example.crimsonstorm.ability;

import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public class CrimsonVfx {
    public static final DustParticleEffect CRIMSON_CORE = new DustParticleEffect(new Vector3f(1.0f, 0.04f, 0.14f), 1.55f);
    public static final DustParticleEffect SCARLET_ARC = new DustParticleEffect(new Vector3f(1.0f, 0.28f, 0.36f), 1.25f);
    public static final DustParticleEffect ABYSSAL_CRIMSON = new DustParticleEffect(new Vector3f(0.28f, 0.01f, 0.04f), 1.75f);

    public static void spawnRing(ServerWorld world, Vec3d center, double radius, int points, DustParticleEffect color, double yOffset) {
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0 / points) * i;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            double y = center.y + yOffset;
            world.spawnParticles(color, x, y, z, 1, 0.0, 0.05, 0.0, 0.025);
        }
    }

    public static void spawnSpiral(ServerWorld world, Vec3d center, double baseRadius, double height, int turns, DustParticleEffect color) {
        int totalPoints = turns * 18;
        for (int i = 0; i < totalPoints; i++) {
            double t = (double) i / totalPoints;
            double angle = t * Math.PI * 2.0 * turns;
            double r = baseRadius * (0.4 + 0.6 * Math.sin(t * Math.PI));
            double x = center.x + Math.cos(angle) * r;
            double y = center.y + t * height;
            double z = center.z + Math.sin(angle) * r;
            world.spawnParticles(color, x, y, z, 1, 0.0, 0.02, 0.0, 0.015);
        }
    }

    public static void playDashVfx(ServerWorld world, Vec3d start, Vec3d dir) {
        for (int step = 0; step <= 18; step++) {
            double t = step / 18.0;
            Vec3d p = start.add(dir.multiply(t * 6.0)).add(0, 0.95, 0);
            world.spawnParticles(CRIMSON_CORE, p.x, p.y, p.z, 5, 0.22, 0.22, 0.22, 0.035);
            world.spawnParticles(SCARLET_ARC, p.x, p.y, p.z, 2, 0.15, 0.15, 0.15, 0.04);
            world.spawnParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 2, 0.14, 0.14, 0.14, 0.02);
        }
        spawnRing(world, start.add(dir.multiply(2.8)), 1.8, 26, SCARLET_ARC, 0.85);
        spawnRing(world, start.add(dir.multiply(4.2)), 2.6, 32, CRIMSON_CORE, 0.95);
    }

    public static void playBloodStormVfx(ServerWorld world, Vec3d center) {
        spawnSpiral(world, center, 5.2, 3.4, 3, CRIMSON_CORE);
        for (int tier = 0; tier < 5; tier++) {
            double r = 1.5 + tier * 1.4;
            double yOff = 0.25 + tier * 0.6;
            spawnRing(world, center, r, 28 + tier * 7, tier % 2 == 0 ? CRIMSON_CORE : SCARLET_ARC, yOff);
        }
        world.spawnParticles(ParticleTypes.FLAME, center.x, center.y + 0.9, center.z, 55, 2.8, 1.3, 2.8, 0.07);
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 1.3, center.z, 45, 3.2, 1.5, 3.2, 0.09);
        world.spawnParticles(ABYSSAL_CRIMSON, center.x, center.y + 1.0, center.z, 45, 2.6, 1.1, 2.6, 0.05);
    }

    public static void playBlitzStepVfx(ServerWorld world, Vec3d fromPos, Vec3d toPos) {
        spawnRing(world, fromPos, 1.3, 20, ABYSSAL_CRIMSON, 1.0);
        spawnRing(world, fromPos, 2.1, 24, CRIMSON_CORE, 1.0);
        world.spawnParticles(ParticleTypes.PORTAL, fromPos.x, fromPos.y + 1.0, fromPos.z, 34, 0.45, 0.85, 0.45, 0.16);

        spawnRing(world, toPos, 1.5, 22, SCARLET_ARC, 1.0);
        spawnRing(world, toPos, 2.6, 30, CRIMSON_CORE, 1.0);
        world.spawnParticles(CRIMSON_CORE, toPos.x, toPos.y + 1.0, toPos.z, 42, 0.55, 0.95, 0.55, 0.07);
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, toPos.x, toPos.y + 1.1, toPos.z, 32, 0.65, 0.9, 0.65, 0.11);
    }

    public static void playCataclysmVfx(ServerWorld world, Vec3d center) {
        spawnRing(world, center, 2.5, 32, CRIMSON_CORE, 0.35);
        spawnRing(world, center, 5.2, 46, SCARLET_ARC, 0.55);
        spawnRing(world, center, 8.0, 60, ABYSSAL_CRIMSON, 0.25);
        spawnSpiral(world, center, 4.5, 6.5, 4, CRIMSON_CORE);

        for (int h = 0; h < 16; h++) {
            double y = center.y + h * 0.55;
            world.spawnParticles(CRIMSON_CORE, center.x, y, center.z, 14, 0.75, 0.15, 0.75, 0.045);
            world.spawnParticles(SCARLET_ARC, center.x, y, center.z, 8, 1.05, 0.18, 1.05, 0.06);
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, center.x, y, center.z, 10, 1.25, 0.22, 1.25, 0.1);
        }

        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y + 0.5, center.z, 2, 0.4, 0.2, 0.4, 0);
        world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y + 0.6, center.z, 65, 3.8, 1.6, 3.8, 0.09);
    }

    public static void playTimeStopVfx(ServerWorld world, Vec3d center) {
        spawnRing(world, center, 2.2, 32, CRIMSON_CORE, 1.0);
        spawnRing(world, center, 4.4, 42, SCARLET_ARC, 1.0);
        spawnRing(world, center, 6.8, 54, ABYSSAL_CRIMSON, 1.0);
        world.spawnParticles(ParticleTypes.END_ROD, center.x, center.y + 1.2, center.z, 45, 2.5, 1.3, 2.5, 0.03);
        world.spawnParticles(CRIMSON_CORE, center.x, center.y + 1.0, center.z, 65, 2.8, 1.3, 2.8, 0.05);
    }
}
