package com.hhunter.stardredger.powers;

import com.hhunter.stardredger.StarDredgerConfig;
import dev.ryanhcode.sable.Sable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lit warding lanterns on the server, so spawners can keep sea threats out of their light.
 */
public final class Wards {
    private static final Set<WardingLanternBlockEntity> LIT = ConcurrentHashMap.newKeySet();

    private Wards() {
    }

    /**
     * Records whether a lantern is lit.
     *
     * Args:
     *     lantern: Lantern that changed.
     *     lit: Whether it is lit and still loaded.
     */
    static void update(WardingLanternBlockEntity lantern, boolean lit) {
        if (lit) LIT.add(lantern);
        else LIT.remove(lantern);
    }

    /**
     * Checks whether a point lies within the light of a lit lantern.
     *
     * Args:
     *     level: Level of the point.
     *     worldPos: World-space point.
     *
     * Returns:
     *     True if a lit lantern protects the point.
     */
    public static boolean isWarded(ServerLevel level, Vec3 worldPos) {
        double radius = StarDredgerConfig.WARD_RADIUS.get();
        for (WardingLanternBlockEntity lantern : LIT) {
            if (lantern.getLevel() != level || lantern.isRemoved()) continue;
            if (centerOf(level, lantern).distanceToSqr(worldPos) <= radius * radius) return true;
        }
        return false;
    }

    /**
     * World-space center of a lantern, also when it is aboard a ship.
     *
     * Args:
     *     level: Level of the lantern.
     *     lantern: Lantern to locate.
     *
     * Returns:
     *     Center of the lantern block in world space.
     */
    static Vec3 centerOf(ServerLevel level, WardingLanternBlockEntity lantern) {
        return Sable.HELPER.projectOutOfSubLevel(level, lantern.getBlockPos().getCenter());
    }
}
