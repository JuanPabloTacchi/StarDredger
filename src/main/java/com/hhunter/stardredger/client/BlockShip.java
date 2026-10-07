package com.hhunter.stardredger.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A ship built from block models, drawn inside an entity renderer. Faces pressed against another
 * full block of the ship are skipped, so translucent ships do not show their insides.
 *
 * Atributes:
 *     blocks: Block of each position, in ship space (bow towards +Z, deck at y 0).
 */
public class BlockShip {
    private final Map<BlockPos, BlockState> blocks = new HashMap<>();
    private final Set<BlockPos> fullBlocks = new HashSet<>();

    /**
     * Places a block, replacing whatever was there.
     *
     * Args:
     *     x: Position across the ship, port side positive.
     *     y: Height above the deck.
     *     z: Position along the ship, bow positive.
     *     state: Block to place.
     *
     * Returns:
     *     This ship, for chaining.
     */
    public BlockShip put(int x, int y, int z, BlockState state) {
        BlockPos pos = new BlockPos(x, y, z);
        blocks.put(pos, state);
        // Only opaque cubes hide their neighbours' faces.
        if (state.canOcclude() && state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) fullBlocks.add(pos);
        else fullBlocks.remove(pos);
        return this;
    }

    /**
     * Draws every block of the ship around the current pose origin.
     *
     * Args:
     *     poseStack: Pose with the ship's origin and rotation applied.
     *     consumer: Buffer for a block-atlas entity render type.
     *     blockRenderer: Source of the block models.
     *     red: Red tint, 0 to 1.
     *     green: Green tint, 0 to 1.
     *     blue: Blue tint, 0 to 1.
     *     alpha: Opacity, 0 to 1.
     *     light: Packed light to draw with.
     */
    public void render(PoseStack poseStack, VertexConsumer consumer, BlockRenderDispatcher blockRenderer,
                       float red, float green, float blue, float alpha, int light) {
        RandomSource random = RandomSource.create();
        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState state = entry.getValue();
            BakedModel model = blockRenderer.getBlockModel(state);
            poseStack.pushPose();
            poseStack.translate(pos.getX() - 0.5F, pos.getY(), pos.getZ() - 0.5F);
            PoseStack.Pose pose = poseStack.last();
            for (Direction direction : Direction.values()) {
                if (fullBlocks.contains(pos) && fullBlocks.contains(pos.relative(direction))) continue;
                random.setSeed(42L);
                emit(consumer, pose, model.getQuads(state, direction, random, ModelData.EMPTY, null), red, green, blue, alpha, light);
            }
            random.setSeed(42L);
            emit(consumer, pose, model.getQuads(state, null, random, ModelData.EMPTY, null), red, green, blue, alpha, light);
            poseStack.popPose();
        }
    }

    private static void emit(VertexConsumer consumer, PoseStack.Pose pose, List<BakedQuad> quads,
                             float red, float green, float blue, float alpha, int light) {
        for (BakedQuad quad : quads) {
            consumer.putBulkData(pose, quad, red, green, blue, alpha, light, OverlayTexture.NO_OVERLAY);
        }
    }
}
