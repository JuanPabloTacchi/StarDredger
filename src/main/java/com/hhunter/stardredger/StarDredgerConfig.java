package com.hhunter.stardredger;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server-side configuration of StarDredger, synced to clients on join (clients read the hallucination thresholds).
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
 *     EYES_THRESHOLD: Madness from which hallucinated eyes appear.
 *     ROCKS_THRESHOLD: Madness from which phantom rocks appear.
 *     PHANTOM_MONSTERS_THRESHOLD: Madness from which phantom sea monsters appear.
 *     ROCK_SPAWN_CHANCE: Chance per check of a phantom rock at full madness.
 *     ROCKS_PER_PLAYER: Maximum phantom rocks at once for each player.
 *     ROCK_BLOCKS_PER_HIT: Maximum ship blocks broken by a phantom rock.
 *     MONSTERS_ENABLED: Whether sea monsters spawn.
 *     MONSTER_SPAWN_CHANCE: Chance per spawn check that a monster spawns near a player on a ship,
 *         at full madness; scales down linearly to zero at the madness threshold.
 *     MONSTERS_PER_PLAYER: Maximum sea monsters near each player.
 *     MONSTER_SPAWN_MIN_DISTANCE: Minimum horizontal distance from the player at which a monster spawns.
 *     MONSTER_SPAWN_MAX_DISTANCE: Maximum horizontal distance from the player at which a monster spawns.
 *     MONSTER_GIVE_UP_DISTANCE: A monster leaves when no player on a ship is this close.
 *     LURE_SHIP_ENGAGE_RANGE: Distance to a player's ship at which a lure ship's angler surfaces to attack.
 *     GHOST_SHIP_CHANCE: Chance per check of a ghost ship sighting at night.
 *     GHOST_SHIP_VANISH_DISTANCE: A ghost ship fades away when anyone comes this close.
 *     MONSTER_ATTACK_COOLDOWN: Ticks between two rams of the same monster.
 *     MONSTER_BLOCKS_PER_HIT: Maximum ship blocks broken by each ram.
 *     MONSTER_DROP_BROKEN_BLOCKS: Whether ship blocks broken by monsters drop as items.
 *     LEVIATHAN_SPAWN_CHANCE: Chance per check that a leviathan passes by a player on a ship in the deep ocean.
 *     LEVIATHAN_MADNESS_BONUS: Chance added to LEVIATHAN_SPAWN_CHANCE at full madness.
 *     LEVIATHAN_ATTACK_CHANCE: Chance that a passing leviathan turns and charges the ship.
 *     LEVIATHAN_BLOCKS_PER_HIT: Maximum ship blocks broken by a leviathan's charge.
 *     TENTACLE_MADNESS_THRESHOLD: Madness from which tentacles ambush the player's ship.
 *     TENTACLE_CHANCE: Chance per check of a tentacle ambush at full madness.
 *     TENTACLE_BLOCKS_PER_SLAM: Maximum ship blocks broken by each tentacle slam.
 *     TENTACLE_GRIP: Fraction of the ship's speed each nearby tentacle takes away every tick.
 *     TENTACLE_STRIKE_THRESHOLD: Madness from which single tentacles strike the ship again and again.
 *     TENTACLE_STRIKE_CHANCE: Chance per check of a single tentacle strike at full madness.
 *     SURGE_SPEED: Speed in blocks per second a surge engine pushes its ship up to.
 *     SURGE_DURATION: Ticks a surge lasts.
 *     SURGE_COOLDOWN: Ticks before a surge engine can be used again.
 *     SURGE_MADNESS_COST: Madness gained by the player who fires a surge engine.
 *     WARD_RADIUS: Radius in blocks a warding lantern protects.
 *     WARD_DURATION: Ticks a warding lantern stays lit.
 *     WARD_RECHARGE: Ticks a warding lantern needs to recharge after burning out.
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

    public static final ModConfigSpec.DoubleValue EYES_THRESHOLD;
    public static final ModConfigSpec.DoubleValue ROCKS_THRESHOLD;
    public static final ModConfigSpec.DoubleValue PHANTOM_MONSTERS_THRESHOLD;
    public static final ModConfigSpec.DoubleValue ROCK_SPAWN_CHANCE;
    public static final ModConfigSpec.IntValue ROCKS_PER_PLAYER;
    public static final ModConfigSpec.IntValue ROCK_BLOCKS_PER_HIT;

    public static final ModConfigSpec.BooleanValue MONSTERS_ENABLED;
    public static final ModConfigSpec.DoubleValue MONSTER_SPAWN_CHANCE;
    public static final ModConfigSpec.IntValue MONSTERS_PER_PLAYER;
    public static final ModConfigSpec.IntValue MONSTER_SPAWN_MIN_DISTANCE;
    public static final ModConfigSpec.IntValue MONSTER_SPAWN_MAX_DISTANCE;
    public static final ModConfigSpec.IntValue MONSTER_GIVE_UP_DISTANCE;
    public static final ModConfigSpec.IntValue LURE_SHIP_ENGAGE_RANGE;
    public static final ModConfigSpec.DoubleValue GHOST_SHIP_CHANCE;
    public static final ModConfigSpec.IntValue GHOST_SHIP_VANISH_DISTANCE;
    public static final ModConfigSpec.IntValue MONSTER_ATTACK_COOLDOWN;
    public static final ModConfigSpec.IntValue MONSTER_BLOCKS_PER_HIT;
    public static final ModConfigSpec.BooleanValue MONSTER_DROP_BROKEN_BLOCKS;

    public static final ModConfigSpec.DoubleValue LEVIATHAN_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue LEVIATHAN_MADNESS_BONUS;
    public static final ModConfigSpec.DoubleValue LEVIATHAN_ATTACK_CHANCE;
    public static final ModConfigSpec.IntValue LEVIATHAN_BLOCKS_PER_HIT;

    public static final ModConfigSpec.DoubleValue TENTACLE_MADNESS_THRESHOLD;
    public static final ModConfigSpec.DoubleValue TENTACLE_CHANCE;
    public static final ModConfigSpec.IntValue TENTACLE_BLOCKS_PER_SLAM;
    public static final ModConfigSpec.DoubleValue TENTACLE_GRIP;
    public static final ModConfigSpec.DoubleValue TENTACLE_STRIKE_THRESHOLD;
    public static final ModConfigSpec.DoubleValue TENTACLE_STRIKE_CHANCE;

    public static final ModConfigSpec.DoubleValue SURGE_SPEED;
    public static final ModConfigSpec.IntValue SURGE_DURATION;
    public static final ModConfigSpec.IntValue SURGE_COOLDOWN;
    public static final ModConfigSpec.DoubleValue SURGE_MADNESS_COST;
    public static final ModConfigSpec.IntValue WARD_RADIUS;
    public static final ModConfigSpec.IntValue WARD_DURATION;
    public static final ModConfigSpec.IntValue WARD_RECHARGE;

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

        BUILDER.push("hallucinations");
        EYES_THRESHOLD = BUILDER
                .comment("Madness from which glowing eyes watch the player from the water. Only the player sees them.")
                .defineInRange("eyesThreshold", 40.0, 0.0, 100.0);
        ROCKS_THRESHOLD = BUILDER
                .comment("Madness from which phantom rocks rise ahead of the player's ship.",
                        "Only that player sees them, but they damage the ship like real rocks.")
                .defineInRange("rocksThreshold", 60.0, 0.0, 100.0);
        PHANTOM_MONSTERS_THRESHOLD = BUILDER
                .comment("Madness from which phantom sea monsters swim at the player and vanish. Only the player sees them.")
                .defineInRange("phantomMonstersThreshold", 75.0, 0.0, 100.0);
        ROCK_SPAWN_CHANCE = BUILDER
                .comment("Chance per check (every 5 seconds) of a phantom rock at full madness; scales down to zero at the threshold.")
                .defineInRange("rockSpawnChance", 0.35, 0.0, 1.0);
        ROCKS_PER_PLAYER = BUILDER
                .comment("Maximum phantom rocks at once for each player.")
                .defineInRange("maxRocksPerPlayer", 2, 0, 8);
        ROCK_BLOCKS_PER_HIT = BUILDER
                .comment("Maximum ship blocks broken when the ship hits a phantom rock.")
                .defineInRange("rockBlocksPerHit", 4, 0, 27);
        BUILDER.pop();

        BUILDER.push("sea_monsters");
        MONSTERS_ENABLED = BUILDER
                .comment("Whether lure ships spawn near maddened players on ships.")
                .define("enabled", true);
        MONSTER_SPAWN_CHANCE = BUILDER
                .comment("Chance per check (every 10 seconds) that a lure ship spawns near a player on a ship at full madness.",
                        "Scales down linearly to zero at the madness threshold.")
                .defineInRange("spawnChance", 0.3, 0.0, 1.0);
        MONSTERS_PER_PLAYER = BUILDER
                .comment("Maximum lure ships near each player.")
                .defineInRange("maxPerPlayer", 1, 0, 8);
        MONSTER_SPAWN_MIN_DISTANCE = BUILDER
                .comment("Minimum horizontal distance from the player at which a lure ship spawns.")
                .defineInRange("spawnMinDistance", 50, 8, 128);
        MONSTER_SPAWN_MAX_DISTANCE = BUILDER
                .comment("Maximum horizontal distance from the player at which a lure ship spawns.")
                .defineInRange("spawnMaxDistance", 70, 8, 128);
        MONSTER_GIVE_UP_DISTANCE = BUILDER
                .comment("A monster leaves when no player on a ship is within this distance.")
                .defineInRange("giveUpDistance", 80, 16, 256);
        LURE_SHIP_ENGAGE_RANGE = BUILDER
                .comment("A lure ship's angler surfaces and attacks when a player's ship comes this close.")
                .defineInRange("lureShipEngageRange", 32, 4, 128);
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

        BUILDER.push("ghost_ships");
        GHOST_SHIP_CHANCE = BUILDER
                .comment("Chance per check (every 30 seconds at night) that a ghost ship drifts by a player sailing the ocean.")
                .defineInRange("sightingChance", 0.03, 0.0, 1.0);
        GHOST_SHIP_VANISH_DISTANCE = BUILDER
                .comment("A ghost ship fades away when anyone comes this close.")
                .defineInRange("vanishDistance", 32, 4, 128);
        BUILDER.pop();

        BUILDER.push("leviathan");
        LEVIATHAN_SPAWN_CHANCE = BUILDER
                .comment("Chance per check (every 30 seconds) that a leviathan passes by a player on a ship in the deep ocean.")
                .defineInRange("spawnChance", 0.01, 0.0, 1.0);
        LEVIATHAN_MADNESS_BONUS = BUILDER
                .comment("Chance added to spawnChance at full madness, scaling linearly with madness.")
                .defineInRange("madnessBonus", 0.03, 0.0, 1.0);
        LEVIATHAN_ATTACK_CHANCE = BUILDER
                .comment("Chance that a passing leviathan turns and charges the player's ship.")
                .defineInRange("attackChance", 0.05, 0.0, 1.0);
        LEVIATHAN_BLOCKS_PER_HIT = BUILDER
                .comment("Maximum ship blocks broken by a leviathan's charge.")
                .defineInRange("blocksPerHit", 60, 0, 500);
        BUILDER.pop();

        BUILDER.push("tentacles");
        TENTACLE_MADNESS_THRESHOLD = BUILDER
                .comment("Madness from which tentacles ambush the player's ship.")
                .defineInRange("madnessThreshold", 70.0, 0.0, 100.0);
        TENTACLE_CHANCE = BUILDER
                .comment("Chance per check (every 20 seconds) of a tentacle ambush at full madness; scales down to zero at the threshold.")
                .defineInRange("chance", 0.2, 0.0, 1.0);
        TENTACLE_BLOCKS_PER_SLAM = BUILDER
                .comment("Maximum ship blocks broken by each tentacle slam.")
                .defineInRange("blocksPerSlam", 8, 0, 100);
        TENTACLE_GRIP = BUILDER
                .comment("Fraction of the ship's speed each nearby tentacle takes away every tick.")
                .defineInRange("grip", 0.04, 0.0, 1.0);
        TENTACLE_STRIKE_THRESHOLD = BUILDER
                .comment("Madness from which single tentacles strike the ship again and again, on top of ambushes.")
                .defineInRange("strikeThreshold", 90.0, 0.0, 100.0);
        TENTACLE_STRIKE_CHANCE = BUILDER
                .comment("Chance per check (every 10 seconds) of a single tentacle strike at full madness; scales down to zero at the threshold.")
                .defineInRange("strikeChance", 0.35, 0.0, 1.0);
        BUILDER.pop();

        BUILDER.push("powers");
        SURGE_SPEED = BUILDER
                .comment("Speed in blocks per second a surge engine pushes its ship up to, along its current heading.")
                .defineInRange("surgeSpeed", 14.0, 1.0, 100.0);
        SURGE_DURATION = BUILDER
                .comment("Ticks a surge lasts.")
                .defineInRange("surgeDurationTicks", 160, 20, 2400);
        SURGE_COOLDOWN = BUILDER
                .comment("Ticks before a surge engine can be used again.")
                .defineInRange("surgeCooldownTicks", 1200, 0, 72000);
        SURGE_MADNESS_COST = BUILDER
                .comment("Madness gained by the player who fires a surge engine.")
                .defineInRange("surgeMadnessCost", 15.0, 0.0, 100.0);
        WARD_RADIUS = BUILDER
                .comment("Radius in blocks a lit warding lantern protects from sea threats.")
                .defineInRange("wardRadius", 48, 4, 256);
        WARD_DURATION = BUILDER
                .comment("Ticks a warding lantern stays lit.")
                .defineInRange("wardDurationTicks", 1200, 20, 72000);
        WARD_RECHARGE = BUILDER
                .comment("Ticks a warding lantern needs to recharge after burning out.")
                .defineInRange("wardRechargeTicks", 6000, 0, 720000);
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private StarDredgerConfig() {
    }
}
