package com.example.crimsonstorm.ability;

import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public class CrimsonVfx {
    public static final DustParticleEffect ANIME_CRIMSON = new DustParticleEffect(new Vector3f(1.0f, 0.03f, 0.12f), 1.65f);
    public static final DustParticleEffect ANIME_SCARLET = new DustParticleEffect(new Vector3f(1.0f, 0.22f, 0.30f), 1.35f);
    public static final DustParticleEffect ANIME_OBSIDIAN = new DustParticleEffect(new Vector3f(0.08f, 0.01f, 0.02f), 1.8f);
    public static final DustParticleEffect ANIME_BLOOD_FLARE = new DustParticleEffect(new Vector3f(0.68f, 0.01f, 0.06f), 1.5f);

    public static void spawnShockwaveRing(ServerWorld world, Vec3d center, double radius, int points, DustParticleEffect primary, DustParticleEffect accent, double yOffset) {
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0 / points) * i;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            double y = center.y + yOffset;
            world.spawnParticles(primary, x, y, z, 1, 0.0, 0.03, 0.0, 0.015);
            if (i % 3 == 0) {
                world.spawnParticles(accent, x, y + 0.08, z, 1, 0.0, 0.06, 0.0, 0.03);
            }
        }
    }

    // Sweeping anime crescent slash arc in front of the player/target
    public static void spawnSlashArc(ServerWorld world, Vec3d origin, Vec3d forward, double radius, double arcAngleRad, double tiltDeg) {
        Vec3d up = new Vec3d(0, 1, 0);
        Vec3d right = forward.crossProduct(up).normalize();
        if (right.lengthSquared() < 1e-4) {
            right = new Vec3d(1, 0, 0);
        }
        Vec3d realUp = right.crossProduct(forward).normalize();
        double tiltRad = Math.toRadians(tiltDeg);
        Vec3d planeU = right.multiply(Math.cos(tiltRad)).add(realUp.multiply(Math.sin(tiltRad))).normalize();
        Vec3d planeV = realUp.multiply(Math.cos(tiltRad)).subtract(right.multiply(Math.sin(tiltRad))).normalize();

        int steps = 36;
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps - 0.5;
            double theta = t * arcAngleRad;
            // Taper thickness at both tips like an anime blade crescent
            double taper = Math.cos(t * Math.PI);
            double r = radius * (0.85 + 0.15 * taper);
            Vec3d offset = planeU.multiply(Math.cos(theta) * r).add(planeV.multiply(Math.sin(theta) * r));
            Vec3d pos = origin.add(offset);

            world.spawnParticles(ANIME_CRIMSON, pos.x, pos.y, pos.z, 2, 0.04, 0.04, 0.04, 0.01);
            if (taper > 0.35) {
                world.spawnParticles(ANIME_SCARLET, pos.x, pos.y, pos.z, 1, 0.02, 0.02, 0.02, 0.02);
            }
            if (i % 2 == 0) {
                world.spawnParticles(ANIME_OBSIDIAN, pos.x, pos.y - 0.05, pos.z, 1, 0.02, 0.02, 0.02, 0.01);
            }
        }
    }

    // Dual counter-rotating anime vortex column
    public static void spawnAnimeVortex(ServerWorld world, Vec3d center, double maxRadius, double height, int turns) {
        int points = turns * 28;
        for (int i = 0; i < points; i++) {
            double t = (double) i / points;
            double angleA = t * Math.PI * 2.0 * turns;
            double angleB = angleA + Math.PI;
            double r = maxRadius * (0.25 + 0.75 * Math.sin(t * Math.PI));
            double y = center.y + t * height;

            double xA = center.x + Math.cos(angleA) * r;
            double zA = center.z + Math.sin(angleA) * r;
            double xB = center.x + Math.cos(angleB) * r;
            double zB = center.z + Math.sin(angleB) * r;

            world.spawnParticles(ANIME_CRIMSON, xA, y, zA, 1, 0.0, 0.02, 0.0, 0.01);
            world.spawnParticles(ANIME_SCARLET, xB, y, zB, 1, 0.0, 0.02, 0.0, 0.01);
            if (i % 4 == 0) {
                world.spawnParticles(ANIME_OBSIDIAN, xA, y, zA, 1, 0.0, 0.04, 0.0, 0.02);
            }
        }
    }

    // Crimson Dash: twin anime slash arcs + high-speed crimson/obsidian streak
    public static void playDashVfx(ServerWorld world, Vec3d start, Vec3d dir) {
        Vec3d horizDir = new Vec3d(dir.x, 0, dir.z);
        if (horizDir.lengthSquared() < 1e-4) {
            horizDir = new Vec3d(0, 0, 1);
        } else {
            horizDir = horizDir.normalize();
        }

        for (int step = 0; step <= 22; step++) {
            double t = step / 22.0;
            Vec3d p = start.add(dir.multiply(t * 6.5)).add(0, 1.0, 0);
            world.spawnParticles(ANIME_CRIMSON, p.x, p.y, p.z, 5, 0.25, 0.25, 0.25, 0.03);
            world.spawnParticles(ANIME_OBSIDIAN, p.x, p.y, p.z, 3, 0.2, 0.2, 0.2, 0.02);
            if (step % 2 == 0) {
                world.spawnParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.0);
            }
        }

        spawnSlashArc(world, start.add(horizDir.multiply(2.8)).add(0, 1.1, 0), horizDir, 2.4, Math.PI * 1.15, 28.0);
        spawnSlashArc(world, start.add(horizDir.multiply(4.6)).add(0, 1.1, 0), horizDir, 2.9, Math.PI * 1.25, -32.0);
        spawnShockwaveRing(world, start.add(horizDir.multiply(3.5)), 2.5, 28, ANIME_CRIMSON, ANIME_SCARLET, 0.2);
    }

    // Blood Storm: anime twin-helix cyclone + expanding crimson rings + sweeping wind slashes
    public static void playBloodStormVfx(ServerWorld world, Vec3d center) {
        spawnAnimeVortex(world, center, 5.6, 4.2, 3);
        for (int tier = 0; tier < 4; tier++) {
            double r = 1.8 + tier * 1.5;
            double yOff = 0.2 + tier * 0.7;
            spawnShockwaveRing(world, center, r, 32 + tier * 8, ANIME_CRIMSON, ANIME_SCARLET, yOff);
        }
        for (int k = 0; k < 4; k++) {
            double ang = (Math.PI * 0.5) * k;
            Vec3d outDir = new Vec3d(Math.cos(ang), 0, Math.sin(ang));
            spawnSlashArc(world, center.add(outDir.multiply(2.4)).add(0, 1.2, 0), outDir, 2.2, Math.PI * 0.9, 15.0 * (k % 2 == 0 ? 1 : -1));
        }
        world.spawnParticles(ParticleTypes.FLAME, center.x, center.y + 1.0, center.z, 40, 2.6, 1.2, 2.6, 0.05);
        world.spawnParticles(ANIME_BLOOD_FLARE, center.x, center.y + 1.2, center.z, 50, 3.0, 1.3, 3.0, 0.04);
    }

    // Blitz-Step: anime shadow-step burst at departure + crimson crescent slash behind target
    public static void playBlitzStepVfx(ServerWorld world, Vec3d fromPos, Vec3d toPos, Vec3d faceDir) {
        spawnShockwaveRing(world, fromPos, 1.5, 24, ANIME_OBSIDIAN, ANIME_CRIMSON, 0.3);
        spawnShockwaveRing(world, fromPos, 2.6, 30, ANIME_CRIMSON, ANIME_SCARLET, 1.0);
        world.spawnParticles(ANIME_OBSIDIAN, fromPos.x, fromPos.y + 1.0, fromPos.z, 36, 0.5, 0.9, 0.5, 0.04);
        world.spawnParticles(ParticleTypes.SMOKE, fromPos.x, fromPos.y + 1.0, fromPos.z, 24, 0.45, 0.8, 0.45, 0.05);

        Vec3d dir = faceDir.lengthSquared() < 1e-4 ? new Vec3d(0, 0, 1) : faceDir.normalize();
        spawnShockwaveRing(world, toPos, 1.7, 26, ANIME_CRIMSON, ANIME_SCARLET, 0.25);
        spawnSlashArc(world, toPos.add(dir.multiply(1.4)).add(0, 1.15, 0), dir, 2.5, Math.PI * 1.3, -24.0);
        world.spawnParticles(ANIME_CRIMSON, toPos.x, toPos.y + 1.0, toPos.z, 45, 0.6, 0.9, 0.6, 0.05);
        world.spawnParticles(ParticleTypes.SWEEP_ATTACK, toPos.x + dir.x, toPos.y + 1.1, toPos.z + dir.z, 2, 0.2, 0.2, 0.2, 0.0);
    }

    // Cataclysm Ultimate: anime domain pillar + multi-ring shockwaves + crossed crimson slash waves
    public static void playCataclysmVfx(ServerWorld world, Vec3d center) {
        spawnShockwaveRing(world, center, 2.8, 36, ANIME_CRIMSON, ANIME_SCARLET, 0.25);
        spawnShockwaveRing(world, center, 5.6, 52, ANIME_SCARLET, ANIME_CRIMSON, 0.45);
        spawnShockwaveRing(world, center, 8.4, 68, ANIME_OBSIDIAN, ANIME_CRIMSON, 0.15);
        spawnAnimeVortex(world, center, 5.2, 7.5, 4);

        // Tall anime crimson energy column with orbiting scarlet flares
        for (int h = 0; h < 20; h++) {
            double y = center.y + h * 0.45;
            double swirl = h * 0.55;
            double r = 0.75 + 0.25 * Math.sin(h * 0.4);
            world.spawnParticles(ANIME_CRIMSON, center.x + Math.cos(swirl) * r, y, center.z + Math.sin(swirl) * r, 4, 0.25, 0.1, 0.25, 0.02);
            world.spawnParticles(ANIME_SCARLET, center.x - Math.cos(swirl) * (r + 0.4), y, center.z - Math.sin(swirl) * (r + 0.4), 3, 0.25, 0.1, 0.25, 0.03);
            world.spawnParticles(ANIME_OBSIDIAN, center.x, y, center.z, 3, 0.45, 0.1, 0.45, 0.02);
        }

        // Crossed anime slash waves radiating outward
        for (int s = 0; s < 6; s++) {
            double ang = (Math.PI * 2.0 / 6.0) * s;
            Vec3d d = new Vec3d(Math.cos(ang), 0, Math.sin(ang));
            spawnSlashArc(world, center.add(d.multiply(3.2)).add(0, 1.3, 0), d, 2.8, Math.PI * 1.1, s % 2 == 0 ? 35.0 : -35.0);
        }

        world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y + 0.7, center.z, 60, 3.6, 1.4, 3.6, 0.08);
    }

    // Time Stop activation: anime crimson-and-black temporal pressure rings + expanding field
    public static void playTimeStopVfx(ServerWorld world, Vec3d center) {
        spawnShockwaveRing(world, center, 2.5, 36, ANIME_CRIMSON, ANIME_SCARLET, 0.9);
        spawnShockwaveRing(world, center, 5.0, 48, ANIME_OBSIDIAN, ANIME_CRIMSON, 1.0);
        spawnShockwaveRing(world, center, 7.5, 60, ANIME_CRIMSON, ANIME_OBSIDIAN, 1.1);
        spawnAnimeVortex(world, center, 3.5, 3.0, 2);
        world.spawnParticles(ANIME_CRIMSON, center.x, center.y + 1.1, center.z, 70, 2.8, 1.3, 2.8, 0.04);
        world.spawnParticles(ANIME_OBSIDIAN, center.x, center.y + 1.1, center.z, 55, 2.6, 1.2, 2.6, 0.03);
    }
}
