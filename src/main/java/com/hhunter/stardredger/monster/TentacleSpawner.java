package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.madness.Madness;
import com.hhunter.stardredger.powers.Wards;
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
 * Springs tentacle ambushes around the ships of badly maddened players, and near the brink of
 * madness sends single tentacles to strike at them again and again.
 */
public final class TentacleSpawner {
    private static final int AMBUSH_CHECK_INTERVAL_TICKS = 400;
    private static final int STRIKE_CHECK_INTERVAL_TICKS = 200;
    private static final int MIN_TENTACLES = 2;
    private static final int MAX_TENTACLES = 4;
    private static final int MIN_AMBUSH_SWAY_TICKS = 60;
    private static final int MAX_AMBUSH_SWAY_TICKS = 120;
    // A lone strike barely hesitates before slamming.
    private static final int MIN_STRIKE_SWAY_TICKS = 20;
    private static final int MAX_STRIKE_SWAY_TICKS = 40;
    // No more strikes while this many tentacles already surround the player.
    private static final int MAX_NEARBY_TENTACLES = 6;
    // Gap between the ship's hull and the tentacles, in blocks.
    private static final double MIN_GAP = 2.0;
    private static final double MAX_GAP = 4.0;
    private static final double ONE_AMBUSH_RANGE = 64.0;

    private TentacleSpawner() {
    }

    /**
     * Runs the periodic ambush and strike checks on server levels.
     *
     * Args:
     *     event: Post level tick event.
     */
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        boolean ambushCheck = level.getGameTime() % AMBUSH_CHECK_INTERVAL_TICKS == 0;
        boolean strikeCheck = level.getGameTime() % STRIKE_CHECK_INTERVAL_TICKS == 0;
        if (!ambushCheck && !strikeCheck) return;

        for (ServerPlayer player : level.players()) {
            SubLevel ship = ShipTargets.huntableShipOf(player);
            if (ship == null || Wards.isWarded(level, player.position())) continue;
            if (!level.getBiome(player.blockPosition()).is(BiomeTags.IS_OCEAN)) continue;

            float madness = Madness.get(player);
            if (ambushCheck && rolls(level, madness, StarDredgerConfig.TENTACLE_MADNESS_THRESHOLD.get(), StarDredgerConfig.TENTACLE_CHANCE.get())
                    && countTentaclesNear(level, player) == 0) {
                ambush(level, player, ship);
            }
            if (strikeCheck && rolls(level, madness, StarDredgerConfig.TENTACLE_STRIKE_THRESHOLD.get(), StarDredgerConfig.TENTACLE_STRIKE_CHANCE.get())
                    && countTentaclesNear(level, player) < MAX_NEARBY_TENTACLES) {
                strike(level, player, ship);
            }
        }
    }

    // Chance scales linearly from zero at the threshold up to fullChance at full madness.
    private static boolean rolls(ServerLevel level, float madness, double threshold, double fullChance) {
        if (madness < threshold) return false;
        double progress = threshold >= Madness.MAX ? 1.0 : (madness - threshold) / (Madness.MAX - threshold);
        return level.random.nextDouble() < fullChance * progress;
    }

    private static int countTentaclesNear(ServerLevel level, ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(ONE_AMBUSH_RANGE);
        return level.getEntitiesOfClass(TentacleEntity.class, area).size();
    }

    /**
     * Raises a single fast tentacle at a random side of a ship.
     *
     * Args:
     *     level: Level of the ship.
     *     player: Player whose ship is struck.
     *     ship: Ship to strike.
     *
     * Returns:
     *     True if the tentacle rose; it fails over land.
     */
    public static boolean strike(ServerLevel level, ServerPlayer player, SubLevel ship) {
        RandomSource random = level.random;
        int swayTicks = Mth.randomBetweenInclusive(random, MIN_STRIKE_SWAY_TICKS, MAX_STRIKE_SWAY_TICKS);
        return raise(level, player, ship, random.nextDouble() * Math.PI * 2, swayTicks);
    }

    /**
     * Raises tentacles evenly spread around a ship, each leaning towards its center.
     *
     * Args:
     *     level: Level of the ship.
     *     player: Player whose ship is ambushed.
     *     ship: Ship to surround.
     *
     * Returns:
     *     Number of tentacles raised; spots over land are skipped.
     */
    public static int ambush(ServerLevel level, ServerPlayer player, SubLevel ship) {
        RandomSource random = level.random;
        int count = Mth.randomBetweenInclusive(random, MIN_TENTACLES, MAX_TENTACLES);
        double startAngle = random.nextDouble() * Math.PI * 2;
        int raised = 0;

        for (int i = 0; i < count; i++) {
            double angle = startAngle + Math.PI * 2 * i / count + (random.nextDouble() - 0.5) * 0.6;
            int swayTicks = Mth.randomBetweenInclusive(random, MIN_AMBUSH_SWAY_TICKS, MAX_AMBUSH_SWAY_TICKS);
            if (raise(level, player, ship, angle, swayTicks)) raised++;
        }
        return raised;
    }

    // Raises one tentacle beside the ship in the given direction from its center, leaning towards it.
    private static boolean raise(ServerLevel level, ServerPlayer player, SubLevel ship, double angle, int swayTicks) {
        RandomSource random = level.random;
        BoundingBox3dc bounds = ship.boundingBox();
        Vector3d center = bounds.center();
        double shipRadius = Math.max(bounds.width(), bounds.length()) / 2.0;
        double distance = shipRadius + Mth.lerp(random.nextDouble(), MIN_GAP, MAX_GAP);
        int x = Mth.floor(center.x + Math.cos(angle) * distance);
        int z = Mth.floor(center.z + Math.sin(angle) * distance);
        if (!level.hasChunkAt(new BlockPos(x, 0, z))) return false;

        // WORLD_SURFACE is the first air block above the top, so the water surface is one below.
        BlockPos surface = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
        if (!level.getFluidState(surface).is(FluidTags.WATER)) return false;

        Vec3 base = new Vec3(x + 0.5, surface.getY() + 0.5, z + 0.5);
        Vec3 facing = new Vec3(center.x, center.y, center.z);
        return level.addFreshEntity(TentacleEntity.create(level, player, base, facing, swayTicks));
    }
}
