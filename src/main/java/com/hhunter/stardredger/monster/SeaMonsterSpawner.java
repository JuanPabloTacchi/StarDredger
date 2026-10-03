package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.madness.Madness;
import com.hhunter.stardredger.powers.Wards;
import com.hhunter.stardredger.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Spawns ghost ships on the ocean around maddened players aboard ships, far enough to be seen
 * drifting in the distance before they notice the player.
 */
public final class SeaMonsterSpawner {
    private static final int CHECK_INTERVAL_TICKS = 200;
    // How deep the ghost ship's hull sits in the water.
    private static final double DRAFT = 0.3;
    private static final double NEARBY_MONSTER_RANGE = 96.0;

    private SeaMonsterSpawner() {
    }

    /**
     * Runs the periodic spawn check on server levels.
     *
     * Args:
     *     event: Post level tick event.
     */
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.getGameTime() % CHECK_INTERVAL_TICKS != 0) return;
        if (!StarDredgerConfig.MONSTERS_ENABLED.get()) return;

        for (ServerPlayer player : level.players()) {
            if (ShipTargets.huntableShipOf(player) == null || !Madness.attractsMonsters(player)) continue;
            if (Wards.isWarded(level, player.position())) continue;
            if (level.random.nextDouble() >= spawnChance(player)) continue;
            if (countMonstersNear(level, player) >= StarDredgerConfig.MONSTERS_PER_PLAYER.get()) continue;
            trySpawnNear(level, player);
        }
    }

    // Zero at the madness threshold, the configured chance at full madness.
    private static double spawnChance(ServerPlayer player) {
        double threshold = StarDredgerConfig.MONSTER_MADNESS_THRESHOLD.get();
        double progress = threshold >= Madness.MAX ? 1.0 : (Madness.get(player) - threshold) / (Madness.MAX - threshold);
        return StarDredgerConfig.MONSTER_SPAWN_CHANCE.get() * Math.max(0.0, progress);
    }

    private static int countMonstersNear(ServerLevel level, ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(NEARBY_MONSTER_RANGE);
        return level.getEntitiesOfClass(GhostShipEntity.class, area).size();
    }

    private static void trySpawnNear(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;
        double minDistance = StarDredgerConfig.MONSTER_SPAWN_MIN_DISTANCE.get();
        double maxDistance = Math.max(minDistance + 1, StarDredgerConfig.MONSTER_SPAWN_MAX_DISTANCE.get());

        double angle = random.nextDouble() * Math.PI * 2;
        double distance = Mth.lerp(random.nextDouble(), minDistance, maxDistance);
        int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
        int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
        if (!level.hasChunkAt(new BlockPos(x, 0, z))) return;

        // WORLD_SURFACE is the first air block above the top, so the water surface is one below.
        BlockPos surface = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
        if (!level.getFluidState(surface).is(FluidTags.WATER) || !level.getBiome(surface).is(BiomeTags.IS_OCEAN)) return;

        GhostShipEntity ghostShip = ModEntityTypes.GHOST_SHIP.get().create(level);
        if (ghostShip == null) return;
        ghostShip.moveTo(x + 0.5, surface.getY() + 1 - DRAFT, z + 0.5, random.nextFloat() * 360.0F, 0.0F);
        ghostShip.finalizeSpawn(level, level.getCurrentDifficultyAt(surface), MobSpawnType.EVENT, null);
        level.addFreshEntity(ghostShip);
    }
}
