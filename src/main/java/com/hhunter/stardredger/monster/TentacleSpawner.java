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
 * Springs tentacle ambushes around the ships of badly maddened players.
 */
public final class TentacleSpawner {
    private static final int CHECK_INTERVAL_TICKS = 400;
    private static final int MIN_TENTACLES = 2;
    private static final int MAX_TENTACLES = 4;
    // Gap between the ship's hull and the tentacles, in blocks.
    private static final double MIN_GAP = 2.0;
    private static final double MAX_GAP = 4.0;
    private static final double ONE_AMBUSH_RANGE = 64.0;

    private TentacleSpawner() {
    }

    /**
     * Runs the periodic ambush check on server levels.
     *
     * Args:
     *     event: Post level tick event.
     */
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.getGameTime() % CHECK_INTERVAL_TICKS != 0) return;

        double threshold = StarDredgerConfig.TENTACLE_MADNESS_THRESHOLD.get();
        for (ServerPlayer player : level.players()) {
            float madness = Madness.get(player);
            if (madness < threshold) continue;
            SubLevel ship = ShipTargets.huntableShipOf(player);
            if (ship == null || Wards.isWarded(level, player.position())) continue;
            if (!level.getBiome(player.blockPosition()).is(BiomeTags.IS_OCEAN)) continue;

            double progress = threshold >= Madness.MAX ? 1.0 : (madness - threshold) / (Madness.MAX - threshold);
            if (level.random.nextDouble() >= StarDredgerConfig.TENTACLE_CHANCE.get() * progress) continue;

            AABB area = player.getBoundingBox().inflate(ONE_AMBUSH_RANGE);
            if (!level.getEntitiesOfClass(TentacleEntity.class, area).isEmpty()) continue;
            ambush(level, player, ship);
        }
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
        BoundingBox3dc bounds = ship.boundingBox();
        Vector3d center = bounds.center();
        double shipRadius = Math.max(bounds.width(), bounds.length()) / 2.0;
        int count = Mth.randomBetweenInclusive(random, MIN_TENTACLES, MAX_TENTACLES);
        double startAngle = random.nextDouble() * Math.PI * 2;
        int raised = 0;

        for (int i = 0; i < count; i++) {
            double angle = startAngle + Math.PI * 2 * i / count + (random.nextDouble() - 0.5) * 0.6;
            double distance = shipRadius + Mth.lerp(random.nextDouble(), MIN_GAP, MAX_GAP);
            int x = Mth.floor(center.x + Math.cos(angle) * distance);
            int z = Mth.floor(center.z + Math.sin(angle) * distance);
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue;

            // WORLD_SURFACE is the first air block above the top, so the water surface is one below.
            BlockPos surface = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
            if (!level.getFluidState(surface).is(FluidTags.WATER)) continue;

            Vec3 base = new Vec3(x + 0.5, surface.getY() + 0.5, z + 0.5);
            if (level.addFreshEntity(TentacleEntity.create(level, player, base, new Vec3(center.x, center.y, center.z)))) raised++;
        }
        return raised;
    }
}
