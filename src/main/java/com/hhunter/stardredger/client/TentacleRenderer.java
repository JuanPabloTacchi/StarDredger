package com.hhunter.stardredger.client;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.client.model.ModModelLayers;
import com.hhunter.stardredger.client.model.TentacleModel;
import com.hhunter.stardredger.monster.TentacleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws tentacles: they rise out of the water, sway, curl over towards the ship when they slam,
 * and sink back down.
 */
public class TentacleRenderer extends EntityRenderer<TentacleEntity> {
    private static final ResourceLocation TEXTURE = StarDredger.id("textures/entity/tentacle_ai.png");
    // How far below the surface the base sits when submerged: the full tentacle height.
    private static final float SUBMERGED_DEPTH = 8.0F;
    // Model space puts the ground 24 units (1.5 blocks) below the origin.
    private static final float MODEL_GROUND = 1.5F;

    private final TentacleModel model;

    /**
     * Creates the renderer.
     *
     * Args:
     *     context: Renderer context provided by Minecraft.
     */
    public TentacleRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new TentacleModel(context.bakeLayer(ModModelLayers.TENTACLE));
    }

    @Override
    public void render(TentacleEntity tentacle, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        float progress = tentacle.phaseProgress(partialTick);
        TentacleEntity.Phase phase = tentacle.phase();
        // How much of the tentacle is above water: 0 submerged, 1 fully out.
        float emerged = switch (phase) {
            case RISING -> 1.0F - (1.0F - progress) * (1.0F - progress);
            case SINKING -> 1.0F - progress;
            default -> 1.0F;
        };
        float slam = phase == TentacleEntity.Phase.SLAMMING ? progress * progress
                : phase == TentacleEntity.Phase.SINKING ? 1.0F : 0.0F;
        model.pose(tentacle.tickCount + partialTick, slam);

        poseStack.pushPose();
        poseStack.translate(0.0F, -SUBMERGED_DEPTH * (1.0F - emerged), 0.0F);
        // Local +Z becomes the direction of the ship.
        poseStack.mulPose(Axis.YP.rotationDegrees(-tentacle.getYRot()));
        // Into model space: Y down, ground at 24 units.
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -MODEL_GROUND, 0.0F);
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
                packedLight, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.render(tentacle, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(TentacleEntity tentacle) {
        return TEXTURE;
    }
}
