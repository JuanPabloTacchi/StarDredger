package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.madness.Madness;
import com.hhunter.stardredger.powers.Wards;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Now and then sends a leviathan across the horizon in front of a player sailing the deep ocean.
 */
public final class LeviathanSpawner {
    private static final int CHECK_INTERVAL_TICKS = 600;
    private static final double MIN_DISTANCE = 100.0;
    private static final double MAX_DISTANCE = 140.0;
    // Starts this far back along its path, so it crosses in front of the player rather than appearing there.
    private static final double RUN_UP = 40.0;
    private static final double START_DEPTH = 12.0;
    private static final double ONE_AT_A_TIME_RANGE = 300.0;

    private LeviathanSpawner() {
    }

    /**
     * Runs the periodic leviathan check on server levels.
     *
     * Args:
     *     event: Post level tick event.
     */
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.getGameTime() % CHECK_INTERVAL_TICKS != 0) return;

        for (ServerPlayer player : level.players()) {
            if (ShipTargets.huntableShipOf(player) == null) continue;
            if (Wards.isWarded(level, player.position())) continue;
            if (!level.getBiome(player.blockPosition()).is(BiomeTags.IS_DEEP_OCEAN)) continue;

            double chance = StarDredgerConfig.LEVIATHAN_SPAWN_CHANCE.get()
                    + StarDredgerConfig.LEVIATHAN_MADNESS_BONUS.get() * Madness.get(player) / Madness.MAX;
            if (level.random.nextDouble() >= chance) continue;

            AABB area = player.getBoundingBox().inflate(ONE_AT_A_TIME_RANGE);
            if (!level.getEntitiesOfClass(LeviathanEntity.class, area).isEmpty()) continue;
            boolean aggressive = level.random.nextDouble() < StarDredgerConfig.LEVIATHAN_ATTACK_CHANCE.get();
            trySpawnPassingBy(level, player, aggressive);
        }
    }

    /**
     * Sends a leviathan across the sea in front of a player, if the water there is deep ocean.
     *
     * Args:
     *     level: Level of the player.
     *     player: Player who sees it pass.
     *     aggressive: Whether it will turn and charge the player's ship.
     *
     * Returns:
     *     True if a leviathan was spawned.
     */
    public static boolean trySpawnPassingBy(ServerLevel level, ServerPlayer player, boolean aggressive) {
        RandomSource random = level.random;
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = Mth.lerp(random.nextDouble(), MIN_DISTANCE, MAX_DISTANCE);
        Vec3 toPoint = new Vec3(Math.cos(angle), 0, Math.sin(angle));
        // Crossing the player's line of sight: perpendicular to the direction towards the player.
        Vec3 heading = new Vec3(-toPoint.z, 0, toPoint.x).scale(random.nextBoolean() ? 1 : -1);
        Vec3 start = player.position().add(toPoint.scale(distance)).subtract(heading.scale(RUN_UP));

        int x = Mth.floor(start.x);
        int z = Mth.floor(start.z);
        if (!level.hasChunkAt(new BlockPos(x, 0, z))) return false;
        // WORLD_SURFACE is the first air block above the top, so the water surface is one below.
        BlockPos surface = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
        if (!level.getFluidState(surface).is(FluidTags.WATER) || !level.getBiome(surface).is(BiomeTags.IS_DEEP_OCEAN)) return false;

        Vec3 pos = new Vec3(start.x, surface.getY() + 1 - START_DEPTH, start.z);
        return level.addFreshEntity(LeviathanEntity.create(level, pos, heading, aggressive));
    }
}
