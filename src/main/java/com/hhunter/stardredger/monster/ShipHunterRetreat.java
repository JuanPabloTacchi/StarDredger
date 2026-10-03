package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.madness.Madness;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Decides when a ship hunter gives up: when no ship is close for a while, or in daylight once no
 * nearby player is maddened enough to draw it. Each hunter owns one instance.
 */
public class ShipHunterRetreat {
    /**
     * Ticks between two calls of shouldLeave; checks are spaced out to stay cheap.
     */
    public static final int CHECK_INTERVAL_TICKS = 20;
    private static final int TICKS_WITHOUT_PREY_BEFORE_LEAVING = 200;

    private int ticksWithoutPrey;

    /**
     * Updates the retreat state; call once every CHECK_INTERVAL_TICKS.
     *
     * Args:
     *     hunter: Hunter that may leave.
     *
     * Returns:
     *     True if the hunter should leave now.
     */
    public boolean shouldLeave(Entity hunter) {
        double giveUpDistance = StarDredgerConfig.MONSTER_GIVE_UP_DISTANCE.get();
        Player prey = ShipTargets.closestPlayerOnShip(hunter, giveUpDistance);
        if (prey == null) ticksWithoutPrey += CHECK_INTERVAL_TICKS;
        else ticksWithoutPrey = 0;

        boolean calmedByDaylight = hunter.level().isDay() && (prey == null || !Madness.attractsMonsters(prey));
        return calmedByDaylight || ticksWithoutPrey >= TICKS_WITHOUT_PREY_BEFORE_LEAVING;
    }
}
