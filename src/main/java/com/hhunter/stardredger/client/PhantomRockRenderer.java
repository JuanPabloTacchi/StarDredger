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

/**
 * Placeholder look of phantom rocks: a jagged pile of scaled stone blocks.
 */
public class PhantomRockRenderer extends EntityRenderer<PhantomRockEntity> {
    private static final BlockState MAIN_BLOCK = Blocks.STONE.defaultBlockState();
    private static final BlockState SIDE_BLOCK = Blocks.ANDESITE.defaultBlockState();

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
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-rock.getYRot()));

        // Main slab of stone, slightly tilted.
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(8.0F));
        poseStack.scale(2.4F, 2.5F, 2.2F);
        poseStack.translate(-0.5, 0.0, -0.5);
        blockRenderer.renderSingleBlock(MAIN_BLOCK, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();

        // Smaller rock leaning against it.
        poseStack.pushPose();
        poseStack.translate(1.0, 0.0, 0.6);
        poseStack.mulPose(Axis.YP.rotationDegrees(35.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(-12.0F));
        poseStack.scale(1.4F, 1.6F, 1.4F);
        poseStack.translate(-0.5, 0.0, -0.5);
        blockRenderer.renderSingleBlock(SIDE_BLOCK, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();

        poseStack.popPose();
        super.render(rock, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(PhantomRockEntity rock) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
