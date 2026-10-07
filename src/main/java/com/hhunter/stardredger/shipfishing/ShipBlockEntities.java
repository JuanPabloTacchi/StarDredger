package com.hhunter.stardredger.shipfishing;

import com.hhunter.stardredger.monster.ShipTargets;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Collection;

/**
 * Finds block entities aboard the Sable ship a player is on, for controls used from the helm.
 */
public final class ShipBlockEntities {
    private ShipBlockEntities() {
    }

    /**
     * Gets the block entity closest to a player among those on the player's ship.
     *
     * Args:
     *     player: Player aboard a ship.
     *     loaded: Candidate block entities, typically all loaded ones of a type.
     *
     * Returns:
     *     The closest candidate on the same ship, or null if the player is not on a ship or none is aboard.
     */
    public static <T extends BlockEntity> T closestOnShipOf(ServerPlayer player, Collection<T> loaded) {
        SubLevel ship = ShipTargets.shipOf(player);
        if (ship == null) return null;

        T closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (T blockEntity : loaded) {
            if (blockEntity.getLevel() != player.level() || blockEntity.isRemoved()) continue;
            if (Sable.HELPER.getContaining(blockEntity) != ship) continue;

            double distance = Sable.HELPER.distanceSquaredWithSubLevels(player.level(),
                    player.position(), blockEntity.getBlockPos().getCenter());
            if (distance < closestDistance) {
                closest = blockEntity;
                closestDistance = distance;
            }
        }
        return closest;
    }
}
