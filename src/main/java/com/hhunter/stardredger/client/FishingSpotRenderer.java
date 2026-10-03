package com.hhunter.stardredger.client;

import com.hhunter.stardredger.fishing.FishingSpot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Draws fishing spots on the client with placeholder glow particles, visible from afar.
 */
public final class FishingSpotRenderer {
    private static final int TICKS_BETWEEN_BURSTS = 4;

    private FishingSpotRenderer() {
    }

    /**
     * Spawns the glow particles of every visible spot.
     *
     * Args:
     *     event: Post client tick event.
     */
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Player player = minecraft.player;
        if (level == null || player == null || minecraft.isPaused()) return;
        if (level.getGameTime() % TICKS_BETWEEN_BURSTS != 0) return;

        double renderDistance = StarDredgerClientConfig.SPOT_RENDER_DISTANCE.get();
        int particleCount = StarDredgerClientConfig.SPOT_PARTICLE_COUNT.get();
        float scale = StarDredgerClientConfig.SPOT_PARTICLE_SCALE.get().floatValue();

        RandomSource random = level.random;
        for (FishingSpot spot : ClientFishingSpots.get()) {
            if (spot.horizontalDistanceSqr(player.getX(), player.getZ()) > renderDistance * renderDistance) continue;

            Vec3 center = spot.surfaceCenter();
            for (int i = 0; i < particleCount; i++) {
                // Random point inside the spot, biased towards the center.
                double angle = random.nextDouble() * Math.PI * 2;
                double radius = random.nextDouble() * random.nextDouble() * 3.0;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                spawn(minecraft, ParticleTypes.GLOW, x, center.y, z, 0.05, scale);
            }
            if (random.nextInt(3) == 0) {
                spawn(minecraft, ParticleTypes.END_ROD, center.x, center.y + 0.2, center.z, 0.08, scale);
            }
        }
    }

    // Goes through the particle engine directly: unlike Level#addParticle it skips the
    // distance culling and returns the particle, so it can be scaled.
    private static void spawn(Minecraft minecraft, ParticleOptions type, double x, double y, double z,
                              double upwardSpeed, float scale) {
        Particle particle = minecraft.particleEngine.createParticle(type, x, y, z, 0, upwardSpeed, 0);
        if (particle != null) particle.scale(scale);
    }
}
