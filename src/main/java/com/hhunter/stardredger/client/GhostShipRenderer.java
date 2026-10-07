package com.hhunter.stardredger.client;

import com.hhunter.stardredger.monster.GhostShipEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Draws the ghost ship as a small sailing ship built from blocks: plank hull and deck, a mast with
 * torn sails and soul lanterns, all translucent and pale green. Faces hidden against other blocks of
 * the ship are skipped so the see-through hull does not show its insides.
 */
public class GhostShipRenderer extends EntityRenderer<GhostShipEntity> {
    private static final float ALPHA = 0.55F;
    private static final float TINT_RED = 0.72F;
    private static final float TINT_GREEN = 1.0F;
    private static final float TINT_BLUE = 0.85F;
    private static final float BOB_AMPLITUDE = 0.08F;
    // The ship sits with its deck just above the water line.
    private static final float HULL_OFFSET_Y = -1.3F;

    private record Part(BlockPos pos, BlockState state) {
    }

    private static final List<Part> SHIP = buildShip();
    private static final Set<BlockPos> SOLID = solidPositions();

    private final BlockRenderDispatcher blockRenderer;

    /**
     * Creates the renderer.
     *
     * Args:
     *     context: Renderer context provided by Minecraft.
     */
    public GhostShipRenderer(EntityRendererProvider.Context context) {
        super(context);
        blockRenderer = context.getBlockRenderDispatcher();
        shadowRadius = 0.0F;
    }

    // Bow points to +Z, port side to +X; y 0 is the deck.
    private static List<Part> buildShip() {
        Map<BlockPos, BlockState> blocks = new HashMap<>();
        BlockState hull = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        BlockState deck = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState keel = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z);
        BlockState mast = Blocks.DARK_OAK_LOG.defaultBlockState();
        BlockState yard = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        BlockState sail = Blocks.LIGHT_GRAY_WOOL.defaultBlockState();
        BlockState torn = Blocks.COBWEB.defaultBlockState();
        BlockState lantern = Blocks.SOUL_LANTERN.defaultBlockState();
        BlockState rail = Blocks.DARK_OAK_FENCE.defaultBlockState();

        // Keel along the bottom, from stern to bow.
        for (int z = -4; z <= 4; z++) blocks.put(new BlockPos(0, -2, z), keel);
        // Hull: widest amidships, narrowing to a pointed bow and a flat stern.
        for (int z = -5; z <= 5; z++) {
            int halfWidth = z >= 4 ? 5 - z : (z <= -5 ? 1 : 2);
            for (int x = -halfWidth; x <= halfWidth; x++) {
                blocks.put(new BlockPos(x, -1, z), hull);
                blocks.put(new BlockPos(x, 0, z), Math.abs(x) == halfWidth ? hull : deck);
            }
        }
        blocks.put(new BlockPos(0, 0, 6), hull);
        // Broken railing along the sides; gaps where it rotted away.
        for (int z = -4; z <= 3; z++) {
            if (z % 3 != 0) {
                blocks.put(new BlockPos(2, 1, z), rail);
                blocks.put(new BlockPos(-2, 1, z), rail);
            }
        }
        // Stern cabin.
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= 2; y++) blocks.put(new BlockPos(x, y, -5), hull);
        }
        // Mast, yard and torn sail.
        for (int y = 1; y <= 8; y++) blocks.put(new BlockPos(0, y, 0), mast);
        for (int x = -2; x <= 2; x++) blocks.put(new BlockPos(x, 7, 0), yard);
        for (int x = -2; x <= 2; x++) {
            for (int y = 3; y <= 6; y++) {
                boolean hole = (x == 1 && y == 4) || (x == -2 && y == 3) || (x == 2 && y == 6) || (x == 0 && y == 3);
                blocks.put(new BlockPos(x, y, 1), hole ? torn : sail);
            }
        }
        // Bowsprit and soul lanterns at bow and stern.
        blocks.put(new BlockPos(0, 1, 6), rail);
        blocks.put(new BlockPos(0, 1, 7), rail);
        blocks.put(new BlockPos(0, 1, 5), lantern);
        blocks.put(new BlockPos(0, 3, -5), lantern);

        List<Part> parts = new ArrayList<>();
        blocks.forEach((pos, state) -> parts.add(new Part(pos, state)));
        return parts;
    }

    private static Set<BlockPos> solidPositions() {
        Set<BlockPos> solid = new HashSet<>();
        for (Part part : SHIP) {
            BlockState state = part.state();
            if (state.is(Blocks.DARK_OAK_PLANKS) || state.is(Blocks.SPRUCE_PLANKS) || state.is(Blocks.DARK_OAK_LOG)
                    || state.is(Blocks.STRIPPED_DARK_OAK_LOG) || state.is(Blocks.LIGHT_GRAY_WOOL)) {
                solid.add(part.pos());
            }
        }
        return solid;
    }

    @Override
    public void render(GhostShipEntity ship, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        float yaw = Mth.rotLerp(partialTick, ship.yRotO, ship.getYRot());
        float bob = Mth.sin((ship.tickCount + partialTick) * 0.08F) * BOB_AMPLITUDE;
        float roll = Mth.sin((ship.tickCount + partialTick) * 0.05F) * 2.5F;
        VertexConsumer consumer = buffer.getBuffer(Sheets.translucentCullBlockSheet());
        RandomSource random = RandomSource.create();

        poseStack.pushPose();
        poseStack.translate(0.0F, HULL_OFFSET_Y + bob, 0.0F);
        // Local +Z becomes the direction the ship sails.
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll));

        for (Part part : SHIP) {
            BlockPos pos = part.pos();
            BakedModel model = blockRenderer.getBlockModel(part.state());
            poseStack.pushPose();
            poseStack.translate(pos.getX() - 0.5F, pos.getY(), pos.getZ() - 0.5F);
            PoseStack.Pose pose = poseStack.last();
            for (Direction direction : Direction.values()) {
                if (SOLID.contains(pos) && SOLID.contains(pos.relative(direction))) continue;
                random.setSeed(42L);
                emit(consumer, pose, model.getQuads(part.state(), direction, random, ModelData.EMPTY, null));
            }
            random.setSeed(42L);
            emit(consumer, pose, model.getQuads(part.state(), null, random, ModelData.EMPTY, null));
            poseStack.popPose();
        }

        poseStack.popPose();
        super.render(ship, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void emit(VertexConsumer consumer, PoseStack.Pose pose, List<BakedQuad> quads) {
        for (BakedQuad quad : quads) {
            consumer.putBulkData(pose, quad, TINT_RED, TINT_GREEN, TINT_BLUE, ALPHA, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(GhostShipEntity ship) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
