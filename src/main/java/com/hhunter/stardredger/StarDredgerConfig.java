package com.hhunter.stardredger;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server-side configuration of StarDredger, stored per world and synced to clients.
 *
 * Atributes:
 *     SPEC: Built config spec, registered as a SERVER config.
 *     SPOTS_PER_PLAYER: Fishing spots kept active around each player.
 *     SPAWN_MIN_DISTANCE: Minimum horizontal distance from a player at which a spot spawns.
 *     SPAWN_MAX_DISTANCE: Maximum horizontal distance from a player at which a spot spawns.
 *     DESPAWN_DISTANCE: Spots farther than this from every player are removed.
 *     SPOT_RADIUS: Horizontal radius in which a fishing station counts as over a spot.
 *     MIN_CATCHES: Minimum catches a spot yields before depleting.
 *     MAX_CATCHES: Maximum catches a spot yields before depleting.
 */
public final class StarDredgerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue SPOTS_PER_PLAYER;
    public static final ModConfigSpec.IntValue SPAWN_MIN_DISTANCE;
    public static final ModConfigSpec.IntValue SPAWN_MAX_DISTANCE;
    public static final ModConfigSpec.IntValue DESPAWN_DISTANCE;
    public static final ModConfigSpec.DoubleValue SPOT_RADIUS;
    public static final ModConfigSpec.IntValue MIN_CATCHES;
    public static final ModConfigSpec.IntValue MAX_CATCHES;

    static {
        BUILDER.push("fishing_spots");
        SPOTS_PER_PLAYER = BUILDER
                .comment("Fishing spots kept active around each player in the ocean.")
                .defineInRange("spotsPerPlayer", 4, 0, 32);
        SPAWN_MIN_DISTANCE = BUILDER
                .comment("Minimum horizontal distance from a player at which a spot spawns.")
                .defineInRange("spawnMinDistance", 24, 0, 256);
        SPAWN_MAX_DISTANCE = BUILDER
                .comment("Maximum horizontal distance from a player at which a spot spawns.")
                .defineInRange("spawnMaxDistance", 96, 8, 256);
        DESPAWN_DISTANCE = BUILDER
                .comment("Spots farther than this from every player are removed.")
                .defineInRange("despawnDistance", 160, 16, 512);
        SPOT_RADIUS = BUILDER
                .comment("Horizontal radius in which a fishing station counts as being over a spot.")
                .defineInRange("spotRadius", 4.0, 1.0, 16.0);
        MIN_CATCHES = BUILDER
                .comment("Minimum catches a spot yields before depleting.")
                .defineInRange("minCatches", 3, 1, 64);
        MAX_CATCHES = BUILDER
                .comment("Maximum catches a spot yields before depleting.")
                .defineInRange("maxCatches", 5, 1, 64);
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private StarDredgerConfig() {
    }
}
