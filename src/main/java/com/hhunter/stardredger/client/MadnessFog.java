package com.hhunter.stardredger.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Thick night fog that closes in around a maddened player, fading in with dusk.
 */
public final class MadnessFog {
    private static final float START = 50.0F;
    // Fog end distance, in blocks, at full madness on a dark night.
    private static final float MIN_FAR_PLANE = 14.0F;
    private static final float NEAR_PLANE_FRACTION = 0.05F;
    // Night fog tint the sky fades towards.
    private static final float FOG_RED = 0.04F;
    private static final float FOG_GREEN = 0.05F;
    private static final float FOG_BLUE = 0.08F;

    private MadnessFog() {
    }

    /**
     * Pulls the fog in according to madness and darkness.
     *
     * Args:
     *     event: Fog render event; cancelled when the fog is changed, as NeoForge requires.
     */
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getType() != FogType.NONE) return;
        float strength = strength((float) event.getPartialTick());
        if (strength <= 0.0F) return;

        float far = Mth.lerp(strength, event.getFarPlaneDistance(), Math.min(MIN_FAR_PLANE, event.getFarPlaneDistance()));
        event.setFarPlaneDistance(far);
        event.setNearPlaneDistance(far * NEAR_PLANE_FRACTION);
        event.setCanceled(true);
    }

    /**
     * Darkens the fog color towards a night-sea tint.
     *
     * Args:
     *     event: Fog color event.
     */
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getFluidInCamera() != FogType.NONE) return;
        float strength = strength((float) event.getPartialTick());
        if (strength <= 0.0F) return;

        event.setRed(Mth.lerp(strength, event.getRed(), FOG_RED));
        event.setGreen(Mth.lerp(strength, event.getGreen(), FOG_GREEN));
        event.setBlue(Mth.lerp(strength, event.getBlue(), FOG_BLUE));
    }

    // 0 for no fog, 1 for the thickest: grows with madness above START and with the darkness of the night.
    private static float strength(float partialTick) {
        if (!StarDredgerClientConfig.MADNESS_FOG.get()) return 0.0F;
        ClientLevel level = Minecraft.getInstance().level;
        float madness = ClientMadness.get();
        if (level == null || madness <= START) return 0.0F;

        // Sky brightness goes from 1 at noon down to 0.2 at midnight.
        float night = Mth.clamp((1.0F - level.getSkyDarken(partialTick)) / 0.8F, 0.0F, 1.0F);
        float madnessFactor = (madness - START) / (100.0F - START);
        return night * madnessFactor;
    }
}
