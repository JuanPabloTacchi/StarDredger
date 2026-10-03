package com.hhunter.stardredger.client;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.monster.SeaMonsterEntity;
import com.hhunter.stardredger.registry.ModEntityTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Phantom sea monsters that swim straight at a maddened player and dissolve before reaching them.
 * Client-only entities: the server never knows about them and nobody else sees them.
 */
public final class PhantomMonsters {
    private static final int LIFETIME_TICKS = 400;
    private static final double MIN_DISTANCE = 28.0;
    private static final double MAX_DISTANCE = 40.0;
    private static final double VANISH_DISTANCE = 8.0;
    private static final double SWIM_SPEED = 0.3;
    private static final double SWIM_DEPTH = 1.5;
    // Chance per tick of a phantom, from the threshold (one every ~5 min) up to full madness (~2 min).
    private static final float MIN_CHANCE = 1.0F / 6000.0F;
    private static final float MAX_CHANCE = 1.0F / 2400.0F;
    // Quiet time after a phantom vanishes, so they never come in a row.
    private static final int COOLDOWN_TICKS = 2400;

    // Negative ids never collide with entities sent by the server.
    private static int nextId = -1_000_000;
    private static SeaMonsterEntity phantom;
    private static long expiresAt;
    private static long cooldownUntil;

    private PhantomMonsters() {
    }

    /**
     * Forgets the current phantom without effects, e.g. when leaving the world.
     */
    public static void clear() {
        phantom = null;
    }

    /**
     * Spawns, moves and dissolves the phantom every client tick.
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
        if (phantom != null && phantom.level() != level) clear();

        float madness = ClientMadness.get();
        float threshold = StarDredgerConfig.PHANTOM_MONSTERS_THRESHOLD.get().floatValue();

        if (phantom != null) {
            if (madness < threshold) vanish(level);
            else swimTowards(level, player);
            return;
        }

        if (madness < threshold || level.getGameTime() < cooldownUntil) return;
        float progress = threshold >= 100.0F ? 1.0F : (madness - threshold) / (100.0F - threshold);
        if (level.random.nextFloat() < Mth.lerp(progress, MIN_CHANCE, MAX_CHANCE)) spawn(level, player, level.random);
    }

    private static void spawn(ClientLevel level, Player player, RandomSource random) {
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = Mth.lerp(random.nextDouble(), MIN_DISTANCE, MAX_DISTANCE);
        int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
        int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
        // WORLD_SURFACE is the first air block above the top, so the water surface is one below.
        BlockPos surface = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
        if (!level.getFluidState(surface).is(FluidTags.WATER)) return;

        SeaMonsterEntity monster = new SeaMonsterEntity(ModEntityTypes.SEA_MONSTER.get(), level);
        monster.setId(nextId--);
        monster.moveTo(x + 0.5, surface.getY() + 1 - SWIM_DEPTH, z + 0.5, 0.0F, 0.0F);
        level.addEntity(monster);
        phantom = monster;
        expiresAt = level.getGameTime() + LIFETIME_TICKS;
    }

    private static void swimTowards(ClientLevel level, Player player) {
        Vec3 toPlayer = new Vec3(player.getX() - phantom.getX(), 0, player.getZ() - phantom.getZ());
        if (toPlayer.length() < VANISH_DISTANCE || level.getGameTime() >= expiresAt) {
            vanish(level);
            return;
        }

        Vec3 step = toPlayer.normalize().scale(SWIM_SPEED);
        float yaw = (float) (Mth.atan2(step.z, step.x) * Mth.RAD_TO_DEG) - 90.0F;
        phantom.setPos(phantom.getX() + step.x, phantom.getY(), phantom.getZ() + step.z);
        phantom.setYRot(yaw);
        phantom.yBodyRot = yaw;
        phantom.yHeadRot = yaw;
    }

    // Dissolves into bubbles with a ghostly wail, then the entity is removed.
    private static void vanish(ClientLevel level) {
        Vec3 pos = phantom.position();
        RandomSource random = level.random;
        for (int i = 0; i < 40; i++) {
            double dx = (random.nextDouble() - 0.5) * phantom.getBbWidth();
            double dy = random.nextDouble() * phantom.getBbHeight();
            double dz = (random.nextDouble() - 0.5) * phantom.getBbWidth();
            level.addParticle(ParticleTypes.BUBBLE, pos.x + dx, pos.y + dy, pos.z + dz, 0, 0.2, 0);
            if (i % 4 == 0) level.addParticle(ParticleTypes.POOF, pos.x + dx, pos.y + dy, pos.z + dz, 0, 0.05, 0);
        }
        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 0.4F, 0.6F, false);
        level.removeEntity(phantom.getId(), Entity.RemovalReason.DISCARDED);
        phantom = null;
        cooldownUntil = level.getGameTime() + COOLDOWN_TICKS;
    }
}
