package com.hhunter.stardredger.client;

import com.hhunter.stardredger.monster.TentacleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Placeholder look of tentacles: a chain of sculk blocks tapering to the tip. It rises out of the
 * water, sways in a wave running up its length, and curls over towards the ship when it slams.
 */
public class TentacleRenderer extends EntityRenderer<TentacleEntity> {
    private static final BlockState FLESH = Blocks.SCULK.defaultBlockState();
    private static final int SEGMENTS = 8;
    private static final float SEGMENT_LENGTH = 1.0F;
    private static final float BASE_WIDTH = 1.3F;
    private static final float TIP_WIDTH = 0.35F;
    private static final float SWAY_DEGREES = 9.0F;
    // Total bend over all segments at the end of a slam, so the tip comes down onto the deck.
    private static final float SLAM_BEND_DEGREES = 150.0F;
    // How far below the surface the base sits when submerged.
    private static final float SUBMERGED_DEPTH = SEGMENTS * SEGMENT_LENGTH;

    private final BlockRenderDispatcher blockRenderer;

    /**
     * Creates the renderer.
     *
     * Args:
     *     context: Renderer context provided by Minecraft.
     */
    public TentacleRenderer(EntityRendererProvider.Context context) {
        super(context);
        blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(TentacleEntity tentacle, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        float progress = tentacle.phaseProgress(partialTick);
        TentacleEntity.Phase phase = tentacle.phase();
        // How much of the tentacle is above water: 0 submerged, 1 fully out.
        float emerged = switch (phase) {
            case RISING -> easeOut(progress);
            case SINKING -> 1.0F - progress;
            default -> 1.0F;
        };
        float slam = phase == TentacleEntity.Phase.SLAMMING ? progress * progress
                : phase == TentacleEntity.Phase.SINKING ? 1.0F : 0.0F;
        float time = tentacle.tickCount + partialTick;

        poseStack.pushPose();
        poseStack.translate(0.0, -SUBMERGED_DEPTH * (1.0F - emerged), 0.0);
        // Local +Z now points towards the ship, so bending around +X leans the tentacle over it.
        poseStack.mulPose(Axis.YP.rotationDegrees(-tentacle.getYRot()));

        for (int i = 0; i < SEGMENTS; i++) {
            float along = (float) i / (SEGMENTS - 1);
            float sway = Mth.sin(time * 0.12F - i * 0.6F) * SWAY_DEGREES * (0.3F + along);
            float bend = slam * SLAM_BEND_DEGREES / SEGMENTS;
            poseStack.mulPose(Axis.XP.rotationDegrees(bend + sway * (1.0F - slam)));
            poseStack.mulPose(Axis.ZP.rotationDegrees(sway * 0.5F * (1.0F - slam)));

            float width = Mth.lerp(along, BASE_WIDTH, TIP_WIDTH);
            poseStack.pushPose();
            poseStack.scale(width, SEGMENT_LENGTH + 0.1F, width);
            poseStack.translate(-0.5, 0.0, -0.5);
            blockRenderer.renderSingleBlock(FLESH, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();

            poseStack.translate(0.0, SEGMENT_LENGTH, 0.0);
        }

        poseStack.popPose();
        super.render(tentacle, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static float easeOut(float t) {
        return 1.0F - (1.0F - t) * (1.0F - t);
    }

    @Override
    public ResourceLocation getTextureLocation(TentacleEntity tentacle) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
