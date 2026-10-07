package com.hhunter.stardredger.client;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.client.model.LeviathanModel;
import com.hhunter.stardredger.client.model.ModModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * Draws the leviathan-shaped sea creatures at a given size, with eyes that glow in the dark.
 *
 * Atributes:
 *     T: Creature drawn.
 */
public class AbyssalCreatureRenderer<T extends Mob> extends MobRenderer<T, LeviathanModel<T>> {
    private static final ResourceLocation TEXTURE = StarDredger.id("textures/entity/leviathan_ai.png");
    private static final RenderType GLOW = RenderType.eyes(StarDredger.id("textures/entity/leviathan_glow_ai.png"));

    private final float scale;

    /**
     * Creates the renderer.
     *
     * Args:
     *     context: Renderer context provided by Minecraft.
     *     scale: Size multiplier of the model.
     */
    public AbyssalCreatureRenderer(EntityRendererProvider.Context context, float scale) {
        super(context, new LeviathanModel<>(context.bakeLayer(ModModelLayers.LEVIATHAN)), 0.6F * scale);
        this.scale = scale;
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Override
    protected void scale(T creature, PoseStack poseStack, float partialTick) {
        poseStack.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(T creature) {
        return TEXTURE;
    }
}
