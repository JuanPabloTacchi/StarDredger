package com.hhunter.stardredger.client;

import com.hhunter.stardredger.StarDredgerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Pairs of glowing eyes that watch a maddened player from the water and close when looked at.
 * Client-only: nobody else sees them.
 */
public final class HallucinatedEyes {
    // Pairs of eyes at once, from the threshold up to full madness: a few at first, a ring of them at the end.
    private static final int MIN_EYES = 3;
    private static final int MAX_EYES = 30;
    private static final int MIN_LIFETIME_TICKS = 160;
    private static final int MAX_LIFETIME_TICKS = 400;
    private static final int TICKS_BETWEEN_GLOWS = 3;
    private static final double MIN_DISTANCE = 8.0;
    private static final double MAX_DISTANCE = 30.0;
    private static final double CLOSE_DISTANCE = 6.0;
    // Cosine of the angle within which the player counts as staring at the eyes.
    private static final double STARE_COSINE = 0.985;
    private static final double EYE_SPACING = 0.22;
    // Chance per tick of a new pair while below the cap, from the threshold up to full madness.
    private static final float MIN_CHANCE = 1.0F / 100.0F;
    private static final float MAX_CHANCE = 1.0F / 4.0F;
    private static final DustParticleOptions EYE_GLOW = new DustParticleOptions(new Vector3f(1.0F, 0.15F, 0.1F), 0.9F);

    private static final List<Eyes> EYES = new ArrayList<>();

    private record Eyes(Vec3 pos, long expiresAt) {
    }

    private HallucinatedEyes() {
    }

    /**
     * Forgets every pair of eyes.
     */
    public static void clear() {
        EYES.clear();
    }

    /**
     * Spawns, glows and closes eyes every client tick.
     *
     * Args:
     *     event: Post client tick event.
     */
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Player player = minecraft.player;
        if (level == null || player == null) {
            clear();
            return;
        }
        if (minecraft.isPaused()) return;

        float madness = ClientMadness.get();
        float threshold = StarDredgerConfig.EYES_THRESHOLD.get().floatValue();
        if (madness < threshold) {
            clear();
            return;
        }

        long time = level.getGameTime();
        EYES.removeIf(eyes -> time >= eyes.expiresAt() || isNoticed(player, eyes.pos()));
        if (time % TICKS_BETWEEN_GLOWS == 0) EYES.forEach(eyes -> glow(level, player, eyes.pos()));

        float progress = threshold >= 100.0F ? 1.0F : (madness - threshold) / (100.0F - threshold);
        int maxEyes = Math.round(Mth.lerp(progress, MIN_EYES, MAX_EYES));
        if (EYES.size() < maxEyes && level.random.nextFloat() < Mth.lerp(progress, MIN_CHANCE, MAX_CHANCE)) {
            Vec3 pos = pickWaterSurface(level, player, level.random);
            int lifetime = Mth.randomBetweenInclusive(level.random, MIN_LIFETIME_TICKS, MAX_LIFETIME_TICKS);
            if (pos != null) EYES.add(new Eyes(pos, time + lifetime));
        }
    }

    // The eyes close when the player gets close or stares straight at them.
    private static boolean isNoticed(Player player, Vec3 pos) {
        Vec3 toEyes = pos.subtract(player.getEyePosition());
        if (toEyes.length() < CLOSE_DISTANCE) return true;
        return player.getLookAngle().dot(toEyes.normalize()) > STARE_COSINE;
    }

    private static void glow(ClientLevel level, Player player, Vec3 pos) {
        // The two eyes sit side by side, facing the player.
        Vec3 toPlayer = player.position().subtract(pos);
        Vec3 side = new Vec3(-toPlayer.z, 0, toPlayer.x).normalize().scale(EYE_SPACING);
        level.addAlwaysVisibleParticle(EYE_GLOW, pos.x + side.x, pos.y, pos.z + side.z, 0, 0, 0);
        level.addAlwaysVisibleParticle(EYE_GLOW, pos.x - side.x, pos.y, pos.z - side.z, 0, 0, 0);
    }

    private static Vec3 pickWaterSurface(ClientLevel level, Player player, RandomSource random) {
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = Mth.lerp(random.nextDouble(), MIN_DISTANCE, MAX_DISTANCE);
        int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
        int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
        // WORLD_SURFACE is the first air block above the top, so the water surface is one below.
        BlockPos surface = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
        if (!level.getFluidState(surface).is(FluidTags.WATER)) return null;
        return new Vec3(x + 0.5, surface.getY() + 1.05, z + 0.5);
    }
}
