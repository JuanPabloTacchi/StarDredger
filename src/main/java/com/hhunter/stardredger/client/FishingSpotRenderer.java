package com.hhunter.stardredger.client;

import com.hhunter.stardredger.fishing.FishingSpot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Draws fishing spots on the client with placeholder glow particles, visible from afar.
 */
public final class FishingSpotRenderer {
    private static final double RENDER_DISTANCE = 96.0;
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

        RandomSource random = level.random;
        for (FishingSpot spot : ClientFishingSpots.get()) {
            if (spot.horizontalDistanceSqr(player.getX(), player.getZ()) > RENDER_DISTANCE * RENDER_DISTANCE) continue;

            Vec3 center = spot.surfaceCenter();
            for (int i = 0; i < 3; i++) {
                // Random point inside the spot, biased towards the center.
                double angle = random.nextDouble() * Math.PI * 2;
                double radius = random.nextDouble() * random.nextDouble() * 3.0;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                level.addAlwaysVisibleParticle(ParticleTypes.GLOW, x, center.y, z, 0, 0.05, 0);
            }
            if (random.nextInt(3) == 0) {
                level.addAlwaysVisibleParticle(ParticleTypes.END_ROD, center.x, center.y + 0.2, center.z, 0, 0.08, 0);
            }
        }
    }
}
