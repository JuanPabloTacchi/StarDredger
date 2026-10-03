package com.hhunter.stardredger.client;

import com.hhunter.stardredger.StarDredger;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Screen effects of madness: a tinted vignette that closes in as madness grows, and a placeholder meter.
 */
public final class MadnessOverlay {
    private static final float VIGNETTE_START = 25.0F;
    private static final int VIGNETTE_RINGS = 24;
    // Fraction of the smaller screen side the vignette reaches inwards at full intensity.
    private static final float MAX_VIGNETTE_DEPTH = 0.4F;
    private static final int VIGNETTE_RGB = 0x1A0026;
    private static final float PULSE_START = 75.0F;
    private static final float PULSE_SPEED = 0.2F;
    private static final float PULSE_AMPLITUDE = 0.25F;

    private static final int BAR_X = 6;
    private static final int BAR_Y = 6;
    private static final int BAR_WIDTH = 50;
    private static final int BAR_HEIGHT = 4;
    private static final int BAR_BACKGROUND = 0x80000000;
    private static final int BAR_FILL = 0xFF8A3FD1;

    private MadnessOverlay() {
    }

    /**
     * Registers the madness GUI layers.
     *
     * Args:
     *     event: GUI layer registration event.
     */
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, StarDredger.id("madness_vignette"), MadnessOverlay::renderVignette);
        event.registerAbove(VanillaGuiLayers.HOTBAR, StarDredger.id("madness_meter"), MadnessOverlay::renderMeter);
    }

    private static void renderVignette(GuiGraphics graphics, DeltaTracker deltaTracker) {
        float madness = ClientMadness.get();
        if (madness <= VIGNETTE_START) return;

        float intensity = (madness - VIGNETTE_START) / (100.0F - VIGNETTE_START);
        intensity = Mth.clamp(intensity * StarDredgerClientConfig.MADNESS_VIGNETTE_STRENGTH.get().floatValue(), 0.0F, 1.0F);
        if (intensity <= 0.0F) return;

        // Heartbeat: the vignette swells and shrinks, stronger the closer madness is to the maximum.
        float pulse = 1.0F;
        if (madness > PULSE_START) {
            float time = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime() + deltaTracker.getGameTimeDeltaPartialTick(false);
            float pulseStrength = (madness - PULSE_START) / (100.0F - PULSE_START);
            pulse += Mth.sin(time * PULSE_SPEED) * PULSE_AMPLITUDE * pulseStrength;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        // Concentric rings from the screen edge inwards, each more transparent than the last.
        float depth = Math.min(width, height) * MAX_VIGNETTE_DEPTH * intensity * pulse;
        float edgeAlpha = Math.min(1.0F, 0.95F * intensity * pulse);

        for (int ring = 0; ring < VIGNETTE_RINGS; ring++) {
            float fade = 1.0F - (float) ring / VIGNETTE_RINGS;
            int alpha = Math.round(255 * edgeAlpha * fade * fade);
            if (alpha <= 0) break;
            int color = (alpha << 24) | VIGNETTE_RGB;

            int inner = Math.round(depth * ring / VIGNETTE_RINGS);
            int outer = Math.round(depth * (ring + 1) / VIGNETTE_RINGS);
            if (outer == inner) continue;
            if (outer * 2 >= Math.min(width, height)) break;
            graphics.fill(inner, inner, width - inner, outer, color);
            graphics.fill(inner, height - outer, width - inner, height - inner, color);
            graphics.fill(inner, outer, outer, height - outer, color);
            graphics.fill(width - outer, outer, width - inner, height - outer, color);
        }
    }

    private static void renderMeter(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || !StarDredgerClientConfig.SHOW_MADNESS_METER.get()) return;
        float fraction = ClientMadness.fraction();
        if (fraction <= 0.0F) return;

        graphics.fill(BAR_X - 1, BAR_Y - 1, BAR_X + BAR_WIDTH + 1, BAR_Y + BAR_HEIGHT + 1, BAR_BACKGROUND);
        graphics.fill(BAR_X, BAR_Y, BAR_X + Math.round(BAR_WIDTH * fraction), BAR_Y + BAR_HEIGHT, BAR_FILL);
    }
}
