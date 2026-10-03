package com.hhunter.stardredger.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ElderGuardianRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.GuardianRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;

/**
 * Placeholder look of the leviathan: the Elder Guardian model blown up to leviathan size.
 */
public class LeviathanRenderer extends GuardianRenderer {
    // Matches the leviathan hitbox, four times an Elder Guardian's.
    private static final float SCALE = ElderGuardian.ELDER_SIZE_SCALE * 4.0F;

    /**
     * Creates the renderer.
     *
     * Args:
     *     context: Renderer context provided by Minecraft.
     */
    public LeviathanRenderer(EntityRendererProvider.Context context) {
        super(context, 4.0F, ModelLayers.ELDER_GUARDIAN);
    }

    @Override
    protected void scale(Guardian guardian, PoseStack poseStack, float partialTick) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(Guardian guardian) {
        return ElderGuardianRenderer.GUARDIAN_ELDER_LOCATION;
    }
}
