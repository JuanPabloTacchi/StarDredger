package com.hhunter.stardredger.monster;

import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Breaks blocks of Sable ships at an impact point.
 */
public final class ShipDamage {
    private ShipDamage() {
    }

    /**
     * Breaks the ship blocks closest to a world-space impact point.
     *
     * Args:
     *     ship: Ship that takes the hit.
     *     impact: World-space point of the impact.
     *     reach: Radius in blocks, in the ship's local space, searched for blocks to break.
     *     maxBlocks: Maximum number of blocks to break.
     *     dropBlocks: Whether broken blocks drop as items.
     *     breaker: Entity responsible for the damage.
     *
     * Returns:
     *     Number of blocks broken.
     */
    public static int breakBlocksNear(SubLevel ship, Vec3 impact, int reach, int maxBlocks, boolean dropBlocks, Entity breaker) {
        Level level = breaker.level();
        // Ship blocks live in Sable's plot grid; bring the impact point into the ship's local space.
        Vec3 local = ship.logicalPose().transformPositionInverse(impact);
        BlockPos localCenter = BlockPos.containing(local);

        List<BlockPos> candidates = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(localCenter.offset(-reach, -reach, -reach), localCenter.offset(reach, reach, reach))) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0) candidates.add(pos.immutable());
        }

        candidates.sort(Comparator.comparingDouble(pos -> pos.distToCenterSqr(local)));
        int broken = Math.min(maxBlocks, candidates.size());
        for (int i = 0; i < broken; i++) {
            level.destroyBlock(candidates.get(i), dropBlocks, breaker);
        }
        return broken;
    }
}
