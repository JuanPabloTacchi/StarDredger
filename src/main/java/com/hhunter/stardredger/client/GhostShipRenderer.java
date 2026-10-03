package com.hhunter.stardredger.client;

import com.hhunter.stardredger.monster.GhostShipEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;

/**
 * Placeholder look of ghost ships: a vanilla dark oak boat blown up to ship size, translucent,
 * pale green and glowing in the dark.
 */
public class GhostShipRenderer extends EntityRenderer<GhostShipEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/boat/dark_oak.png");
    private static final float SCALE = 3.0F;
    // Translucent pale green, as ARGB.
    private static final int GHOST_COLOR = 0xA0B8FFD8;
    private static final float BOB_AMPLITUDE = 0.08F;

    private final BoatModel model;

    /**
     * Creates the renderer.
     *
     * Args:
     *     context: Renderer context provided by Minecraft.
     */
    public GhostShipRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new BoatModel(context.bakeLayer(ModelLayers.createBoatModelName(Boat.Type.DARK_OAK)));
        shadowRadius = 0.0F;
    }

    @Override
    public void render(GhostShipEntity ship, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        float yaw = Mth.rotLerp(partialTick, ship.yRotO, ship.getYRot());
        float bob = Mth.sin((ship.tickCount + partialTick) * 0.08F) * BOB_AMPLITUDE;

        poseStack.pushPose();
        // Same transform as the vanilla boat renderer, scaled up.
        poseStack.translate(0.0F, 0.375F * SCALE + bob, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(TEXTURE)),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, GHOST_COLOR);
        poseStack.popPose();

        super.render(ship, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(GhostShipEntity ship) {
        return TEXTURE;
    }
}
