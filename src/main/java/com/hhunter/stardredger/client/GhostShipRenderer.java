package com.hhunter.stardredger.client;

import com.hhunter.stardredger.monster.GhostShipEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Draws the ghost ship as an old sailing ship built from blocks: plank hull and deck, a mast with
 * a torn sail and soul lanterns, all translucent and pale green.
 */
public class GhostShipRenderer extends EntityRenderer<GhostShipEntity> {
    private static final float ALPHA = 0.55F;
    private static final float BOB_AMPLITUDE = 0.08F;
    // The ship sits with its deck just above the water line.
    private static final float HULL_OFFSET_Y = -1.3F;
    private static final BlockShip SHIP = buildShip();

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

    private static BlockShip buildShip() {
        BlockShip ship = new BlockShip();
        BlockState hull = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        BlockState deck = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState keel = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z);
        BlockState mast = Blocks.DARK_OAK_LOG.defaultBlockState();
        BlockState yard = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        BlockState sail = Blocks.LIGHT_GRAY_WOOL.defaultBlockState();
        BlockState torn = Blocks.COBWEB.defaultBlockState();
        BlockState lantern = Blocks.SOUL_LANTERN.defaultBlockState();
        BlockState rail = Blocks.DARK_OAK_FENCE.defaultBlockState();

        for (int z = -4; z <= 4; z++) ship.put(0, -2, z, keel);
        // Hull: widest amidships, narrowing to a pointed bow and a flat stern.
        for (int z = -5; z <= 5; z++) {
            int halfWidth = z >= 4 ? 5 - z : (z <= -5 ? 1 : 2);
            for (int x = -halfWidth; x <= halfWidth; x++) {
                ship.put(x, -1, z, hull);
                ship.put(x, 0, z, Math.abs(x) == halfWidth ? hull : deck);
            }
        }
        ship.put(0, 0, 6, hull);
        // Broken railing along the sides; gaps where it rotted away.
        for (int z = -4; z <= 3; z++) {
            if (z % 3 != 0) {
                ship.put(2, 1, z, rail);
                ship.put(-2, 1, z, rail);
            }
        }
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= 2; y++) ship.put(x, y, -5, hull);
        }
        for (int y = 1; y <= 8; y++) ship.put(0, y, 0, mast);
        for (int x = -2; x <= 2; x++) ship.put(x, 7, 0, yard);
        for (int x = -2; x <= 2; x++) {
            for (int y = 3; y <= 6; y++) {
                boolean hole = (x == 1 && y == 4) || (x == -2 && y == 3) || (x == 2 && y == 6) || (x == 0 && y == 3);
                ship.put(x, y, 1, hole ? torn : sail);
            }
        }
        ship.put(0, 1, 6, rail).put(0, 1, 7, rail).put(0, 1, 5, lantern).put(0, 3, -5, lantern);
        return ship;
    }

    @Override
    public void render(GhostShipEntity ship, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        float yaw = Mth.rotLerp(partialTick, ship.yRotO, ship.getYRot());
        float time = ship.tickCount + partialTick;

        poseStack.pushPose();
        poseStack.translate(0.0F, HULL_OFFSET_Y + Mth.sin(time * 0.08F) * BOB_AMPLITUDE, 0.0F);
        // Local +Z becomes the direction the ship sails.
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(time * 0.05F) * 2.5F));
        SHIP.render(poseStack, buffer.getBuffer(Sheets.translucentCullBlockSheet()), blockRenderer,
                0.72F, 1.0F, 0.85F, ALPHA, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
        super.render(ship, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(GhostShipEntity ship) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
