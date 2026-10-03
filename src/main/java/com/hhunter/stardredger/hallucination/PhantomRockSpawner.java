package com.hhunter.stardredger.hallucination;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.madness.Madness;
import com.hhunter.stardredger.monster.ShipTargets;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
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
import org.joml.Vector3d;

/**
 * Raises phantom rocks in the path of maddened players' moving ships.
 */
public final class PhantomRockSpawner {
    private static final int CHECK_INTERVAL_TICKS = 100;
    private static final double MIN_SHIP_SPEED = 1.5;
    private static final double MIN_AHEAD_DISTANCE = 12.0;
    private static final double MAX_AHEAD_DISTANCE = 20.0;
    private static final double MAX_SIDE_OFFSET = 3.0;
    private static final double ROCK_SEARCH_RANGE = 128.0;
    // Rocks sit half sunk, their base below the water surface.
    private static final double SINK_DEPTH = 0.8;

    private PhantomRockSpawner() {
    }

    /**
     * Runs the periodic rock check on server levels.
     *
     * Args:
     *     event: Post level tick event.
     */
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.getGameTime() % CHECK_INTERVAL_TICKS != 0) return;

        double threshold = StarDredgerConfig.ROCKS_THRESHOLD.get();
        for (ServerPlayer player : level.players()) {
            float madness = Madness.get(player);
            if (madness < threshold) continue;
            SubLevel ship = ShipTargets.huntableShipOf(player);
            if (ship == null) continue;

            double progress = threshold >= Madness.MAX ? 1.0 : (madness - threshold) / (Madness.MAX - threshold);
            if (level.random.nextDouble() >= StarDredgerConfig.ROCK_SPAWN_CHANCE.get() * progress) continue;
            if (countRocksOf(level, player) >= StarDredgerConfig.ROCKS_PER_PLAYER.get()) continue;
            trySpawnAhead(level, player, ship);
        }
    }

    private static int countRocksOf(ServerLevel level, ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(ROCK_SEARCH_RANGE);
        return level.getEntitiesOfClass(PhantomRockEntity.class, area, rock -> rock.isTarget(player)).size();
    }

    private static void trySpawnAhead(ServerLevel level, ServerPlayer player, SubLevel ship) {
        // Per-tick displacement of the ship, scaled to blocks per second.
        Vector3d velocity = new Vector3d(ship.logicalPose().position()).sub(ship.lastPose().position()).mul(20.0);
        velocity.y = 0;
        if (velocity.length() < MIN_SHIP_SPEED) return;
        velocity.normalize();

        RandomSource random = level.random;
        BoundingBox3dc bounds = ship.boundingBox();
        Vector3d center = bounds.center();
        double shipHalfLength = Math.max(bounds.width(), bounds.length()) / 2.0;
        double ahead = shipHalfLength + Mth.lerp(random.nextDouble(), MIN_AHEAD_DISTANCE, MAX_AHEAD_DISTANCE);
        double side = (random.nextDouble() * 2.0 - 1.0) * MAX_SIDE_OFFSET;
        // Sideways direction: the heading rotated 90 degrees around the vertical axis.
        double x = center.x + velocity.x * ahead - velocity.z * side;
        double z = center.z + velocity.z * ahead + velocity.x * side;

        int blockX = Mth.floor(x);
        int blockZ = Mth.floor(z);
        if (!level.hasChunkAt(new BlockPos(blockX, 0, blockZ))) return;
        // WORLD_SURFACE is the first air block above the top, so the water surface is one below.
        BlockPos surface = new BlockPos(blockX, level.getHeight(Heightmap.Types.WORLD_SURFACE, blockX, blockZ) - 1, blockZ);
        if (!level.getFluidState(surface).is(FluidTags.WATER) || !level.getBiome(surface).is(BiomeTags.IS_OCEAN)) return;

        PhantomRockEntity rock = PhantomRockEntity.create(level, player, new Vec3(x, surface.getY() + 1 - SINK_DEPTH, z));
        if (bounds.intersects(rock.getBoundingBox())) return;
        level.addFreshEntity(rock);
    }
}
