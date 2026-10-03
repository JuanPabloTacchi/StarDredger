package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.economy.ReinforcedBlock;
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
 * Damages blocks of Sable ships at an impact point.
 */
public final class ShipDamage {
    private ShipDamage() {
    }

    /**
     * Hits the ship blocks closest to a world-space impact point. Reinforced blocks lose integrity
     * instead of breaking until they run out of it.
     *
     * Args:
     *     ship: Ship that takes the hit.
     *     impact: World-space point of the impact.
     *     reach: Radius in blocks, in the ship's local space, searched for blocks to hit.
     *     maxBlocks: Maximum number of blocks hit.
     *     dropBlocks: Whether broken blocks drop as items.
     *     breaker: Entity responsible for the damage.
     *
     * Returns:
     *     Number of blocks hit, broken or damaged.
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
        int hit = Math.min(maxBlocks, candidates.size());
        for (int i = 0; i < hit; i++) {
            BlockPos pos = candidates.get(i);
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ReinforcedBlock reinforced && reinforced.absorbHit(level, pos, state)) continue;
            level.destroyBlock(pos, dropBlocks, breaker);
        }
        return hit;
    }
}
