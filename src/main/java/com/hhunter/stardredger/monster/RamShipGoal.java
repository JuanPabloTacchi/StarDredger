package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * Swims towards the closest player's ship and rams its hull, breaking the blocks at the impact point.
 */
public class RamShipGoal extends Goal {
    private static final int SEARCH_INTERVAL_TICKS = 20;
    private static final int REPATH_INTERVAL_TICKS = 10;
    private static final int RETRY_AFTER_MISS_TICKS = 10;
    private static final double CONTACT_MARGIN = 1.5;

    private final PathfinderMob mob;
    private final double speedModifier;
    private Player target;
    private SubLevel ship;
    private int cooldown;

    /**
     * Creates the goal.
     *
     * Args:
     *     mob: Monster that rams ships.
     *     speedModifier: Multiplier of the monster's speed while chasing.
     */
    public RamShipGoal(PathfinderMob mob, double speedModifier) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (mob.tickCount % SEARCH_INTERVAL_TICKS != 0) return false;
        target = ShipTargets.closestPlayerOnShip(mob, StarDredgerConfig.MONSTER_GIVE_UP_DISTANCE.get());
        ship = target == null ? null : ShipTargets.huntableShipOf(target);
        return ship != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (target == null || ship == null || ship.isRemoved()) return false;
        if (ShipTargets.huntableShipOf(target) != ship) return false;
        double giveUpDistance = StarDredgerConfig.MONSTER_GIVE_UP_DISTANCE.get();
        return target.distanceToSqr(mob) <= giveUpDistance * giveUpDistance;
    }

    @Override
    public void start() {
        cooldown = 0;
    }

    @Override
    public void stop() {
        target = null;
        ship = null;
        mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        BoundingBox3dc bounds = ship.boundingBox();
        Vector3d center = bounds.center();
        // Aim under the hull, where a swimming monster can reach it.
        Vec3 aim = new Vec3(center.x, bounds.minY() + 0.5, center.z);

        mob.getLookControl().setLookAt(aim.x, aim.y, aim.z, 30.0F, 30.0F);
        if (mob.tickCount % REPATH_INTERVAL_TICKS == 0 || mob.getNavigation().isDone()) {
            mob.getNavigation().moveTo(aim.x, aim.y, aim.z, speedModifier);
        }

        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (!bounds.intersects(mob.getBoundingBox().inflate(CONTACT_MARGIN))) return;

        cooldown = ram() ? StarDredgerConfig.MONSTER_ATTACK_COOLDOWN.get() : RETRY_AFTER_MISS_TICKS;
    }

    // Breaks the ship blocks closest to the monster. Returns true if any block broke.
    private boolean ram() {
        Level level = mob.level();
        // Ship blocks live in Sable's plot grid; bring the monster into the ship's local space.
        Vec3 local = ship.logicalPose().transformPositionInverse(mob.getBoundingBox().getCenter());
        BlockPos localCenter = BlockPos.containing(local);
        int reach = (int) Math.ceil(mob.getBbWidth() / 2.0 + CONTACT_MARGIN);

        List<BlockPos> candidates = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(localCenter.offset(-reach, -reach, -reach), localCenter.offset(reach, reach, reach))) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0) candidates.add(pos.immutable());
        }
        if (candidates.isEmpty()) return false;

        candidates.sort(Comparator.comparingDouble(pos -> pos.distToCenterSqr(local)));
        int blocksPerHit = StarDredgerConfig.MONSTER_BLOCKS_PER_HIT.get();
        boolean dropBlocks = StarDredgerConfig.MONSTER_DROP_BROKEN_BLOCKS.get();
        for (int i = 0; i < Math.min(blocksPerHit, candidates.size()); i++) {
            level.destroyBlock(candidates.get(i), dropBlocks, mob);
        }

        level.playSound(null, mob.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.0F, 0.6F);
        return true;
    }
}
