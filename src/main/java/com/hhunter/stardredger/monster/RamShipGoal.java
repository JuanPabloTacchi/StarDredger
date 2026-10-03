package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

import java.util.EnumSet;
import java.util.function.DoubleSupplier;

/**
 * Hunts the closest player's ship and rams its hull, breaking the blocks at the impact point.
 * Shared by every ship hunter; each one brings its own way of moving.
 */
public class RamShipGoal extends Goal {
    private static final int SEARCH_INTERVAL_TICKS = 20;
    private static final int RETRY_AFTER_MISS_TICKS = 10;
    private static final double CONTACT_MARGIN = 1.5;

    private final PathfinderMob mob;
    private final ShipHunterMovement movement;
    private final DoubleSupplier engageRange;
    private final double speedModifier;
    private Player target;
    private SubLevel ship;
    private int cooldown;

    /**
     * Creates the goal.
     *
     * Args:
     *     mob: Hunter that rams ships.
     *     movement: How the hunter moves towards the ship.
     *     engageRange: Distance to a player on a ship at which the hunt starts.
     *     speedModifier: Speed multiplier of the hunter while chasing.
     */
    public RamShipGoal(PathfinderMob mob, ShipHunterMovement movement, DoubleSupplier engageRange, double speedModifier) {
        this.mob = mob;
        this.movement = movement;
        this.engageRange = engageRange;
        this.speedModifier = speedModifier;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /**
     * Returns:
     *     True while the goal is chasing a ship.
     */
    public boolean isHunting() {
        return ship != null;
    }

    @Override
    public boolean canUse() {
        if (mob.tickCount % SEARCH_INTERVAL_TICKS != 0) return false;
        target = ShipTargets.closestPlayerOnShip(mob, engageRange.getAsDouble());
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
        movement.stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        BoundingBox3dc bounds = ship.boundingBox();
        Vector3d center = bounds.center();
        // Aim under the hull: swimmers reach it from below, surface hunters only use its X and Z.
        Vec3 aim = new Vec3(center.x, bounds.minY() + 0.5, center.z);

        mob.getLookControl().setLookAt(aim.x, aim.y, aim.z, 30.0F, 30.0F);
        movement.moveTowards(aim, speedModifier);

        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (!bounds.intersects(mob.getBoundingBox().inflate(CONTACT_MARGIN))) return;

        cooldown = ram() ? StarDredgerConfig.MONSTER_ATTACK_COOLDOWN.get() : RETRY_AFTER_MISS_TICKS;
    }

    // Breaks the ship blocks closest to the hunter. Returns true if any block broke.
    private boolean ram() {
        int reach = (int) Math.ceil(mob.getBbWidth() / 2.0 + CONTACT_MARGIN);
        int broken = ShipDamage.breakBlocksNear(ship, mob.getBoundingBox().getCenter(), reach,
                StarDredgerConfig.MONSTER_BLOCKS_PER_HIT.get(), StarDredgerConfig.MONSTER_DROP_BROKEN_BLOCKS.get(), mob);
        if (broken == 0) return false;

        mob.level().playSound(null, mob.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.0F, 0.6F);
        return true;
    }
}
