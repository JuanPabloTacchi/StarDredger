package com.hhunter.stardredger.fishing;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.network.FishingSpotsPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Spawns, depletes, despawns and syncs the fishing spots of every server level.
 */
public final class FishingSpotManager {
    private static final int UPDATE_INTERVAL_TICKS = 100;
    private static final int SPAWN_ATTEMPTS_PER_SPOT = 8;
    private static final double MIN_DISTANCE_BETWEEN_SPOTS = 16.0;
    private static final double MAX_STATION_HEIGHT_ABOVE_SPOT = 16.0;

    private FishingSpotManager() {
    }

    /**
     * Runs the periodic spot update on server levels.
     *
     * Args:
     *     event: Post level tick event.
     */
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.getGameTime() % UPDATE_INTERVAL_TICKS != 0) return;
        if (level.players().isEmpty()) return;

        FishingSpotSavedData data = FishingSpotSavedData.get(level);
        despawnFarSpots(level, data);
        for (ServerPlayer player : level.players()) {
            if (!player.isSpectator()) fillSpotsAround(level, data, player);
        }
        syncAll(level, data);
    }

    /**
     * Finds the spot a world position is over.
     *
     * Args:
     *     level: Level to search.
     *     worldPos: World position, already projected out of any ship.
     *
     * Returns:
     *     The closest spot within the configured radius below the position, or null.
     */
    public static FishingSpot findSpotAt(ServerLevel level, Vec3 worldPos) {
        double radius = StarDredgerConfig.SPOT_RADIUS.get();
        FishingSpot closest = null;
        double closestDistance = radius * radius;
        for (FishingSpot spot : FishingSpotSavedData.get(level).spots()) {
            double heightAbove = worldPos.y - spot.pos().getY();
            if (heightAbove < -2 || heightAbove > MAX_STATION_HEIGHT_ABOVE_SPOT) continue;
            double distance = spot.horizontalDistanceSqr(worldPos.x, worldPos.z);
            if (distance <= closestDistance) {
                closest = spot;
                closestDistance = distance;
            }
        }
        return closest;
    }

    /**
     * Spends one catch of a spot, removing it when depleted.
     *
     * Args:
     *     level: Level that owns the spot.
     *     spotId: Identifier of the spot.
     */
    public static void consumeCatch(ServerLevel level, UUID spotId) {
        FishingSpotSavedData data = FishingSpotSavedData.get(level);
        FishingSpot spot = data.get(spotId);
        if (spot == null) return;
        if (spot.consumeCatch()) data.remove(spotId);
        else data.setDirty();
        syncAll(level, data);
    }

    private static void despawnFarSpots(ServerLevel level, FishingSpotSavedData data) {
        double despawnDistance = StarDredgerConfig.DESPAWN_DISTANCE.get();
        List<UUID> far = new ArrayList<>();
        for (FishingSpot spot : data.spots()) {
            if (!isNearAnyPlayer(level, spot, despawnDistance)) far.add(spot.id());
        }
        far.forEach(data::remove);
    }

    private static void fillSpotsAround(ServerLevel level, FishingSpotSavedData data, ServerPlayer player) {
        int target = StarDredgerConfig.SPOTS_PER_PLAYER.get();
        double maxDistance = StarDredgerConfig.SPAWN_MAX_DISTANCE.get();
        int missing = target - countSpotsNear(data, player.getX(), player.getZ(), maxDistance);

        for (int i = 0; i < missing; i++) {
            for (int attempt = 0; attempt < SPAWN_ATTEMPTS_PER_SPOT; attempt++) {
                BlockPos pos = pickSpawnPos(level, data, player);
                if (pos != null) {
                    data.add(new FishingSpot(UUID.randomUUID(), pos, rollCatches(level.random)));
                    break;
                }
            }
        }
    }

    private static BlockPos pickSpawnPos(ServerLevel level, FishingSpotSavedData data, ServerPlayer player) {
        RandomSource random = level.random;
        double minDistance = StarDredgerConfig.SPAWN_MIN_DISTANCE.get();
        double maxDistance = Math.max(minDistance + 1, StarDredgerConfig.SPAWN_MAX_DISTANCE.get());

        double angle = random.nextDouble() * Math.PI * 2;
        double distance = Mth.lerp(random.nextDouble(), minDistance, maxDistance);
        int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
        int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);

        if (!level.hasChunkAt(new BlockPos(x, 0, z))) return null;

        // WORLD_SURFACE is the first air block above the top, so the water surface is one below.
        BlockPos surface = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
        if (!level.getFluidState(surface).is(FluidTags.WATER) || !level.getFluidState(surface).isSource()) return null;
        if (!level.getBiome(surface).is(BiomeTags.IS_OCEAN)) return null;
        if (countSpotsNear(data, x + 0.5, z + 0.5, MIN_DISTANCE_BETWEEN_SPOTS) > 0) return null;

        return surface;
    }

    private static int rollCatches(RandomSource random) {
        int min = StarDredgerConfig.MIN_CATCHES.get();
        int max = Math.max(min, StarDredgerConfig.MAX_CATCHES.get());
        return Mth.randomBetweenInclusive(random, min, max);
    }

    private static int countSpotsNear(FishingSpotSavedData data, double x, double z, double distance) {
        double distanceSqr = distance * distance;
        int count = 0;
        for (FishingSpot spot : data.spots()) {
            if (spot.horizontalDistanceSqr(x, z) <= distanceSqr) count++;
        }
        return count;
    }

    private static boolean isNearAnyPlayer(ServerLevel level, FishingSpot spot, double distance) {
        double distanceSqr = distance * distance;
        for (ServerPlayer player : level.players()) {
            if (spot.horizontalDistanceSqr(player.getX(), player.getZ()) <= distanceSqr) return true;
        }
        return false;
    }

    private static void syncAll(ServerLevel level, FishingSpotSavedData data) {
        double syncDistance = StarDredgerConfig.DESPAWN_DISTANCE.get();
        double syncDistanceSqr = syncDistance * syncDistance;
        for (ServerPlayer player : level.players()) {
            List<FishingSpot> visible = new ArrayList<>();
            for (FishingSpot spot : data.spots()) {
                if (spot.horizontalDistanceSqr(player.getX(), player.getZ()) <= syncDistanceSqr) visible.add(spot);
            }
            PacketDistributor.sendToPlayer(player, new FishingSpotsPayload(visible));
        }
    }
}
