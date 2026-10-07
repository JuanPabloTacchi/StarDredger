package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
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
 * Now and then, at night, shows a player sailing the ocean a ghost ship drifting across the horizon.
 */
public final class GhostShipSpawner {
    private static final int CHECK_INTERVAL_TICKS = 600;
    private static final double MIN_DISTANCE = 70.0;
    private static final double MAX_DISTANCE = 100.0;
    private static final double ONE_AT_A_TIME_RANGE = 256.0;
    // How deep the hull sits in the water.
    private static final double DRAFT = 0.3;

    private GhostShipSpawner() {
    }

    /**
     * Runs the periodic sighting check on server levels.
     *
     * Args:
     *     event: Post level tick event.
     */
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.getGameTime() % CHECK_INTERVAL_TICKS != 0 || level.isDay()) return;

        for (ServerPlayer player : level.players()) {
            if (ShipTargets.huntableShipOf(player) == null) continue;
            if (!level.getBiome(player.blockPosition()).is(BiomeTags.IS_OCEAN)) continue;
            if (level.random.nextDouble() >= StarDredgerConfig.GHOST_SHIP_CHANCE.get()) continue;
            AABB area = player.getBoundingBox().inflate(ONE_AT_A_TIME_RANGE);
            if (!level.getEntitiesOfClass(GhostShipEntity.class, area).isEmpty()) continue;
            trySpawnSighting(level, player);
        }
    }

    /**
     * Places a ghost ship far from a player, drifting across the player's line of sight.
     *
     * Args:
     *     level: Level of the player.
     *     player: Player who sees the ship.
     *
     * Returns:
     *     True if a ghost ship was spawned; it fails over land.
     */
    public static boolean trySpawnSighting(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = Mth.lerp(random.nextDouble(), MIN_DISTANCE, MAX_DISTANCE);
        int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
        int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
        if (!level.hasChunkAt(new BlockPos(x, 0, z))) return false;

        // WORLD_SURFACE is the first air block above the top, so the water surface is one below.
        BlockPos surface = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
        if (!level.getFluidState(surface).is(FluidTags.WATER) || !level.getBiome(surface).is(BiomeTags.IS_OCEAN)) return false;

        // Heading at right angles to the line towards the player, so it crosses the view.
        float yaw = (float) Math.toDegrees(angle) + (random.nextBoolean() ? 0.0F : 180.0F);
        Vec3 pos = new Vec3(x + 0.5, surface.getY() + 1 - DRAFT, z + 0.5);
        return level.addFreshEntity(GhostShipEntity.create(level, pos, yaw));
    }
}
