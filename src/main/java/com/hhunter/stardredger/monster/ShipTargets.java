package com.hhunter.stardredger.monster;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Finds players aboard Sable ships, the prey of sea monsters.
 */
public final class ShipTargets {
    // How far outside a ship's bounds an entity still counts as aboard, in blocks.
    private static final double ABOARD_MARGIN = 0.5;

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
        return shipOf(player);
    }

    /**
     * Gets the ship an entity is aboard: standing on it, riding a seat on it, or inside its bounds.
     *
     * Args:
     *     entity: Entity to check.
     *
     * Returns:
     *     The ship, or null if the entity is not aboard any.
     */
    public static SubLevel shipOf(Entity entity) {
        SubLevel ship = Sable.HELPER.getTrackingOrVehicleSubLevel(entity);
        if (ship != null && !ship.isRemoved()) return ship;
        // Seats and helms do not always register their rider with the ship; fall back to the ship's bounds.
        BoundingBox3d around = new BoundingBox3d(entity.getBoundingBox().inflate(ABOARD_MARGIN));
        for (SubLevel candidate : Sable.HELPER.getAllIntersecting(entity.level(), around)) {
            if (!candidate.isRemoved()) return candidate;
        }
        return null;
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
