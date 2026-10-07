package com.hhunter.stardredger.client;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.client.model.AnglerModel;
import com.hhunter.stardredger.client.model.ModModelLayers;
import com.hhunter.stardredger.monster.LureShipEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Draws the lure ship: a modern trawler built from blocks, worn like a shell on the back of the
 * abyssal angler lurking right under its hull. When the angler attacks it rears up, lifting the
 * boat bow first, and its jaw drops open in front.
 */
public class LureShipRenderer extends EntityRenderer<LureShipEntity> {
    private static final ResourceLocation ANGLER_TEXTURE = StarDredger.id("textures/entity/angler_ai.png");
    private static final RenderType ANGLER_GLOW = RenderType.eyes(StarDredger.id("textures/entity/angler_glow_ai.png"));
    private static final float BOB_AMPLITUDE = 0.08F;
    // The boat sits with its deck just above the water line.
    private static final float HULL_OFFSET_Y = -1.3F;
    private static final float ANGLER_SCALE = 2.5F;
    // Bottom of the hull, in ship space: the angler's back presses against it.
    private static final float HULL_BOTTOM = -2.0F;
    // From the angler model's ground (y 24) up to its flat back (y -2), in blocks at ANGLER_SCALE.
    private static final float GROUND_TO_BACK = 26.0F / 16.0F * ANGLER_SCALE;
    private static final float ATTACK_RISE = 1.5F;
    private static final float ATTACK_PITCH_DEGREES = 14.0F;
    private static final BlockShip BOAT = buildBoat();

    private final BlockRenderDispatcher blockRenderer;
    private final AnglerModel angler;

    /**
     * Creates the renderer.
     *
     * Args:
     *     context: Renderer context provided by Minecraft.
     */
    public LureShipRenderer(EntityRendererProvider.Context context) {
        super(context);
        blockRenderer = context.getBlockRenderDispatcher();
        angler = new AnglerModel(context.bakeLayer(ModModelLayers.ANGLER));
        shadowRadius = 0.0F;
    }

    // A small modern trawler: red bottom, white hull with a blue stripe, wheelhouse, mast light, net gantry.
    private static BlockShip buildBoat() {
        BlockShip boat = new BlockShip();
        BlockState bottom = Blocks.RED_CONCRETE.defaultBlockState();
        BlockState hull = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState stripe = Blocks.BLUE_CONCRETE.defaultBlockState();
        BlockState deck = Blocks.GRAY_CONCRETE.defaultBlockState();
        BlockState roof = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
        BlockState window = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
        BlockState post = Blocks.IRON_BARS.defaultBlockState();
        BlockState chain = Blocks.CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        BlockState light = Blocks.LANTERN.defaultBlockState();
        BlockState crate = Blocks.BARREL.defaultBlockState();
        BlockState buoy = Blocks.ORANGE_CONCRETE.defaultBlockState();

        for (int z = -4; z <= 4; z++) boat.put(0, -2, z, bottom);
        for (int z = -5; z <= 5; z++) {
            int halfWidth = z >= 4 ? 5 - z : 2;
            for (int x = -halfWidth; x <= halfWidth; x++) {
                boat.put(x, -1, z, bottom);
                boat.put(x, 0, z, Math.abs(x) == halfWidth ? stripe : deck);
            }
            // White gunwale along the sides.
            boat.put(halfWidth, 1, z, hull).put(-halfWidth, 1, z, hull);
        }
        boat.put(0, 0, 6, stripe).put(0, 1, 6, hull);
        for (int x = -2; x <= 2; x++) boat.put(x, 1, -5, hull);
        // Wheelhouse with windows all round and a roof.
        for (int x = -1; x <= 1; x++) {
            for (int z = -3; z <= -1; z++) {
                boolean wall = Math.abs(x) == 1 || z == -3 || z == -1;
                if (wall) {
                    boat.put(x, 1, z, hull);
                    boat.put(x, 2, z, x == 0 || z == -2 ? window : hull);
                }
                boat.put(x, 3, z, roof);
            }
        }
        // Mast with the glowing lamp that lures fishermen in.
        for (int y = 4; y <= 6; y++) boat.put(0, y, -2, post);
        boat.put(0, 7, -2, light);
        // Net gantry over the stern.
        for (int y = 2; y <= 4; y++) boat.put(2, y, -5, post).put(-2, y, -5, post);
        for (int x = -1; x <= 1; x++) boat.put(x, 4, -5, chain);
        boat.put(1, 1, 2, crate).put(-1, 1, 3, crate).put(0, 1, 4, buoy);
        return boat;
    }

    @Override
    public void render(LureShipEntity ship, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        float yaw = Mth.rotLerp(partialTick, ship.yRotO, ship.getYRot());
        float time = ship.tickCount + partialTick;
        float progress = ship.revealProgress(partialTick);
        float eased = progress * progress * (3.0F - 2.0F * progress);

        poseStack.pushPose();
        poseStack.translate(0.0F, HULL_OFFSET_Y + Mth.sin(time * 0.08F) * BOB_AMPLITUDE, 0.0F);
        // Local +Z becomes the direction the boat sails.
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(time * 0.05F) * (2.0F + eased * 4.0F)));
        // Attacking, the angler rears up: boat and fish rise together, bow first.
        poseStack.translate(0.0F, eased * ATTACK_RISE, 0.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-eased * ATTACK_PITCH_DEGREES));
        BOAT.render(poseStack, buffer.getBuffer(Sheets.cutoutBlockSheet()), blockRenderer, 1.0F, 1.0F, 1.0F, 1.0F, packedLight);

        // The angler's flat back carries the hull.
        poseStack.pushPose();
        poseStack.translate(0.0F, HULL_BOTTOM - GROUND_TO_BACK, 0.0F);
        // Turn its mouth (model -Z) towards the bow, then into model space.
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(-ANGLER_SCALE, -ANGLER_SCALE, ANGLER_SCALE);
        poseStack.translate(0.0F, -1.5F, 0.0F);
        angler.pose(time, eased);
        angler.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(ANGLER_TEXTURE)),
                packedLight, OverlayTexture.NO_OVERLAY, -1);
        angler.renderToBuffer(poseStack, buffer.getBuffer(ANGLER_GLOW), 0xF000F0, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();

        poseStack.popPose();
        super.render(ship, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(LureShipEntity ship) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
