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
 *     MADNESS_RISE_PER_SECOND: Madness gained per second at sea at night.
 *     MADNESS_DAY_FALL_PER_SECOND: Madness lost per second at sea during the day.
 *     MADNESS_LAND_FALL_PER_SECOND: Madness lost per second on land.
 *     MONSTER_MADNESS_THRESHOLD: Madness from which sea monsters hunt the player.
 *     MONSTERS_ENABLED: Whether sea monsters spawn.
 *     MONSTER_SPAWN_CHANCE: Chance per spawn check that a monster spawns near a player on a ship,
 *         at full madness; scales down linearly to zero at the madness threshold.
 *     MONSTERS_PER_PLAYER: Maximum sea monsters near each player.
 *     MONSTER_SPAWN_MIN_DISTANCE: Minimum horizontal distance from the player at which a monster spawns.
 *     MONSTER_SPAWN_MAX_DISTANCE: Maximum horizontal distance from the player at which a monster spawns.
 *     MONSTER_GIVE_UP_DISTANCE: A monster leaves when no player on a ship is this close.
 *     MONSTER_ATTACK_COOLDOWN: Ticks between two rams of the same monster.
 *     MONSTER_BLOCKS_PER_HIT: Maximum ship blocks broken by each ram.
 *     MONSTER_DROP_BROKEN_BLOCKS: Whether ship blocks broken by monsters drop as items.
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

    public static final ModConfigSpec.DoubleValue MADNESS_RISE_PER_SECOND;
    public static final ModConfigSpec.DoubleValue MADNESS_DAY_FALL_PER_SECOND;
    public static final ModConfigSpec.DoubleValue MADNESS_LAND_FALL_PER_SECOND;
    public static final ModConfigSpec.DoubleValue MONSTER_MADNESS_THRESHOLD;

    public static final ModConfigSpec.BooleanValue MONSTERS_ENABLED;
    public static final ModConfigSpec.DoubleValue MONSTER_SPAWN_CHANCE;
    public static final ModConfigSpec.IntValue MONSTERS_PER_PLAYER;
    public static final ModConfigSpec.IntValue MONSTER_SPAWN_MIN_DISTANCE;
    public static final ModConfigSpec.IntValue MONSTER_SPAWN_MAX_DISTANCE;
    public static final ModConfigSpec.IntValue MONSTER_GIVE_UP_DISTANCE;
    public static final ModConfigSpec.IntValue MONSTER_ATTACK_COOLDOWN;
    public static final ModConfigSpec.IntValue MONSTER_BLOCKS_PER_HIT;
    public static final ModConfigSpec.BooleanValue MONSTER_DROP_BROKEN_BLOCKS;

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

        BUILDER.push("madness");
        MADNESS_RISE_PER_SECOND = BUILDER
                .comment("Madness gained per second while at sea at night (madness ranges from 0 to 100).")
                .defineInRange("risePerSecond", 0.25, 0.0, 100.0);
        MADNESS_DAY_FALL_PER_SECOND = BUILDER
                .comment("Madness lost per second while at sea during the day.")
                .defineInRange("dayFallPerSecond", 0.5, 0.0, 100.0);
        MADNESS_LAND_FALL_PER_SECOND = BUILDER
                .comment("Madness lost per second while on land.")
                .defineInRange("landFallPerSecond", 2.0, 0.0, 100.0);
        MONSTER_MADNESS_THRESHOLD = BUILDER
                .comment("Madness from which sea monsters start hunting the player.")
                .defineInRange("monsterThreshold", 50.0, 0.0, 100.0);
        BUILDER.pop();

        BUILDER.push("sea_monsters");
        MONSTERS_ENABLED = BUILDER
                .comment("Whether sea monsters spawn near maddened players on ships.")
                .define("enabled", true);
        MONSTER_SPAWN_CHANCE = BUILDER
                .comment("Chance per check (every 10 seconds) that a monster spawns near a player on a ship at full madness.",
                        "Scales down linearly to zero at the madness threshold.")
                .defineInRange("spawnChance", 0.3, 0.0, 1.0);
        MONSTERS_PER_PLAYER = BUILDER
                .comment("Maximum sea monsters near each player.")
                .defineInRange("maxPerPlayer", 1, 0, 8);
        MONSTER_SPAWN_MIN_DISTANCE = BUILDER
                .comment("Minimum horizontal distance from the player at which a monster spawns.")
                .defineInRange("spawnMinDistance", 24, 8, 128);
        MONSTER_SPAWN_MAX_DISTANCE = BUILDER
                .comment("Maximum horizontal distance from the player at which a monster spawns.")
                .defineInRange("spawnMaxDistance", 40, 8, 128);
        MONSTER_GIVE_UP_DISTANCE = BUILDER
                .comment("A monster leaves when no player on a ship is within this distance.")
                .defineInRange("giveUpDistance", 80, 16, 256);
        MONSTER_ATTACK_COOLDOWN = BUILDER
                .comment("Ticks between two rams of the same monster.")
                .defineInRange("attackCooldownTicks", 60, 10, 1200);
        MONSTER_BLOCKS_PER_HIT = BUILDER
                .comment("Maximum ship blocks broken by each ram.")
                .defineInRange("blocksPerHit", 3, 0, 27);
        MONSTER_DROP_BROKEN_BLOCKS = BUILDER
                .comment("Whether ship blocks broken by monsters drop as items.")
                .define("dropBrokenBlocks", false);
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private StarDredgerConfig() {
    }
}
