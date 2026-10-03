package com.hhunter.stardredger.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.List;

/**
 * Plays unsettling placeholder sounds around a maddened player, only audible to them.
 */
public final class MadnessSounds {
    private static final float START = 40.0F;
    private static final float HEARTBEAT_START = 80.0F;
    // Chance per tick of a sound, from the start of madness sounds up to full madness.
    private static final float MIN_CHANCE = 1.0F / 600.0F;
    private static final float MAX_CHANCE = 1.0F / 160.0F;

    private MadnessSounds() {
    }

    /**
     * Rolls for a madness sound every client tick.
     *
     * Args:
     *     event: Post client tick event.
     */
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Player player = minecraft.player;
        if (level == null || player == null || minecraft.isPaused()) return;

        float madness = ClientMadness.get();
        if (madness < START) return;

        RandomSource random = level.random;
        float chance = Mth.lerp((madness - START) / (100.0F - START), MIN_CHANCE, MAX_CHANCE);
        if (random.nextFloat() >= chance) return;

        List<SoundEvent> pool = madness >= HEARTBEAT_START
                ? List.of(SoundEvents.AMBIENT_CAVE.value(), SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundEvents.WARDEN_HEARTBEAT,
                        SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.value())
                : List.of(SoundEvents.AMBIENT_CAVE.value(), SoundEvents.ELDER_GUARDIAN_AMBIENT);
        SoundEvent sound = pool.get(random.nextInt(pool.size()));

        // From a random direction a few blocks away, so it feels like something is out there.
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = 4.0 + random.nextDouble() * 6.0;
        double x = player.getX() + Math.cos(angle) * distance;
        double z = player.getZ() + Math.sin(angle) * distance;
        float pitch = 0.5F + random.nextFloat() * 0.4F;
        level.playLocalSound(x, player.getY(), z, sound, SoundSource.AMBIENT, 0.8F, pitch, false);
    }
}
