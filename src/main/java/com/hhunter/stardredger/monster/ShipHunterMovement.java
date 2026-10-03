package com.hhunter.stardredger.monster;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/**
 * How a ship hunter moves towards its prey: swimming monsters path through water, ghost ships glide on the surface.
 */
public interface ShipHunterMovement {
    /**
     * Heads towards a point; called every tick while hunting.
     *
     * Args:
     *     aim: World point under the prey ship's hull.
     *     speed: Speed multiplier of the hunter.
     */
    void moveTowards(Vec3 aim, double speed);

    /**
     * Stops moving.
     */
    void stop();

    /**
     * Movement through the mob's own path navigation, re-pathing periodically.
     *
     * Args:
     *     mob: Mob that moves.
     *
     * Returns:
     *     Navigation-based movement.
     */
    static ShipHunterMovement navigation(PathfinderMob mob) {
        int repathIntervalTicks = 10;
        return new ShipHunterMovement() {
            @Override
            public void moveTowards(Vec3 aim, double speed) {
                if (mob.tickCount % repathIntervalTicks == 0 || mob.getNavigation().isDone()) {
                    mob.getNavigation().moveTo(aim.x, aim.y, aim.z, speed);
                }
            }

            @Override
            public void stop() {
                mob.getNavigation().stop();
            }
        };
    }
}
