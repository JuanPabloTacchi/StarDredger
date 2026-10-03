package com.hhunter.stardredger.client;

import com.hhunter.stardredger.hallucination.PhantomRockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Random;

/**
 * Placeholder look of phantom rocks: a jagged sea stack of stacked, tilted stone blocks that
 * narrows towards the tip. Each rock is shaped differently, seeded by its UUID.
 */
public class PhantomRockRenderer extends EntityRenderer<PhantomRockEntity> {
    private record Segment(BlockState block, float width, float height) {
    }

    // From the base upwards; heights add up to the rock's hitbox height.
    private static final Segment[] SEGMENTS = {
            new Segment(Blocks.STONE.defaultBlockState(), 2.6F, 2.4F),
            new Segment(Blocks.ANDESITE.defaultBlockState(), 2.0F, 2.0F),
            new Segment(Blocks.STONE.defaultBlockState(), 1.4F, 1.6F),
            new Segment(Blocks.TUFF.defaultBlockState(), 0.7F, 1.0F),
    };
    private static final BlockState BOULDER = Blocks.COBBLESTONE.defaultBlockState();
    private static final float MAX_TILT = 7.0F;
    private static final float MAX_SHIFT = 0.18F;

    private final BlockRenderDispatcher blockRenderer;

    /**
     * Creates the renderer.
     *
     * Args:
     *     context: Renderer context provided by Minecraft.
     */
    public PhantomRockRenderer(EntityRendererProvider.Context context) {
        super(context);
        blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(PhantomRockEntity rock, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        Random random = new Random(rock.getUUID().getLeastSignificantBits());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-rock.getYRot()));

        float y = 0.0F;
        for (Segment segment : SEGMENTS) {
            poseStack.pushPose();
            poseStack.translate(shift(random), y, shift(random));
            poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 90.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(tilt(random)));
            poseStack.mulPose(Axis.ZP.rotationDegrees(tilt(random)));
            // Each segment overlaps the previous one a little so no gaps show between them.
            poseStack.scale(segment.width(), segment.height() + 0.3F, segment.width());
            poseStack.translate(-0.5, 0.0, -0.5);
            blockRenderer.renderSingleBlock(segment.block(), poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
            y += segment.height();
        }

        // Fallen boulder at the foot of the stack.
        poseStack.pushPose();
        poseStack.translate(1.3, 0.2, 0.4);
        poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(tilt(random) * 3));
        poseStack.scale(1.1F, 1.0F, 1.1F);
        poseStack.translate(-0.5, 0.0, -0.5);
        blockRenderer.renderSingleBlock(BOULDER, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();

        poseStack.popPose();
        super.render(rock, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static float tilt(Random random) {
        return (random.nextFloat() * 2.0F - 1.0F) * MAX_TILT;
    }

    private static float shift(Random random) {
        return (random.nextFloat() * 2.0F - 1.0F) * MAX_SHIFT;
    }

    @Override
    public ResourceLocation getTextureLocation(PhantomRockEntity rock) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
