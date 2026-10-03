package com.hhunter.stardredger.monster;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Finds players aboard Sable ships, the prey of sea monsters.
 */
public final class ShipTargets {
    private ShipTargets() {
    }

    /**
     * Gets the ship a player is aboard, if the player can be hunted.
     *
     * Args:
     *     player: Player to check.
     *
     * Returns:
     *     The ship the player stands on or rides, or null if there is none or the player is
     *     in creative, spectating or dead.
     */
    public static SubLevel huntableShipOf(Player player) {
        if (player.isCreative() || player.isSpectator() || !player.isAlive()) return null;
        SubLevel ship = Sable.HELPER.getTrackingOrVehicleSubLevel(player);
        return ship == null || ship.isRemoved() ? null : ship;
    }

    /**
     * Finds the closest huntable player aboard a ship.
     *
     * Args:
     *     origin: Entity to measure distances from.
     *     range: Maximum distance to the player.
     *
     * Returns:
     *     The closest such player, or null if none is in range.
     */
    public static Player closestPlayerOnShip(Entity origin, double range) {
        Player closest = null;
        double closestDistance = range * range;
        for (Player player : origin.level().players()) {
            if (huntableShipOf(player) == null) continue;
            double distance = player.distanceToSqr(origin);
            if (distance <= closestDistance) {
                closest = player;
                closestDistance = distance;
            }
        }
        return closest;
    }
}
