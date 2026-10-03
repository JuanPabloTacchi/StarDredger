package com.hhunter.stardredger.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client-side configuration of StarDredger, local to each player's game.
 *
 * Atributes:
 *     SPEC: Built config spec, registered as a CLIENT config.
 *     SPOT_PARTICLE_SCALE: Size multiplier of the fishing spot particles.
 *     SPOT_PARTICLE_COUNT: Glow particles spawned per spot on each burst.
 *     SPOT_RENDER_DISTANCE: Horizontal distance up to which spots are drawn.
 *     SHOW_MADNESS_METER: Whether the madness meter is drawn on the HUD.
 *     MADNESS_VIGNETTE_STRENGTH: Strength multiplier of the madness screen vignette.
 *     MADNESS_FOG: Whether high madness thickens the fog at night.
 */
public final class StarDredgerClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue SPOT_PARTICLE_SCALE;
    public static final ModConfigSpec.IntValue SPOT_PARTICLE_COUNT;
    public static final ModConfigSpec.IntValue SPOT_RENDER_DISTANCE;
    public static final ModConfigSpec.BooleanValue SHOW_MADNESS_METER;
    public static final ModConfigSpec.DoubleValue MADNESS_VIGNETTE_STRENGTH;
    public static final ModConfigSpec.BooleanValue MADNESS_FOG;

    static {
        BUILDER.push("fishing_spots");
        SPOT_PARTICLE_SCALE = BUILDER
                .comment("Size multiplier of the fishing spot particles.")
                .defineInRange("particleScale", 2.0, 0.5, 5.0);
        SPOT_PARTICLE_COUNT = BUILDER
                .comment("Glow particles spawned per spot on each burst.")
                .defineInRange("particleCount", 3, 1, 20);
        SPOT_RENDER_DISTANCE = BUILDER
                .comment("Horizontal distance up to which fishing spots are drawn.")
                .defineInRange("renderDistance", 96, 16, 256);
        BUILDER.pop();

        BUILDER.push("madness");
        SHOW_MADNESS_METER = BUILDER
                .comment("Whether the madness meter is drawn on the HUD.")
                .define("showMeter", true);
        MADNESS_VIGNETTE_STRENGTH = BUILDER
                .comment("Strength multiplier of the madness screen vignette; 0 disables it.")
                .defineInRange("vignetteStrength", 1.0, 0.0, 2.0);
        MADNESS_FOG = BUILDER
                .comment("Whether high madness thickens the fog at night.")
                .define("fog", true);
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private StarDredgerClientConfig() {
    }
}
