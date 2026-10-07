package com.hhunter.stardredger.client.model;

import com.hhunter.stardredger.monster.TentacleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Tentacle model: eight chained segments, one block tall each, tapering to the tip, with suckers on
 * the side facing the ship. Generated from the stand-in Blockbench model art/blockbench/tentacle_ai.bbmodel.
 */
public class TentacleModel extends EntityModel<TentacleEntity> {
    private static final int SEGMENTS = 8;
    private static final float SWAY_DEGREES = 9.0F;
    // Total bend over all segments at the end of a slam, so the tip comes down onto the deck.
    private static final float SLAM_BEND_DEGREES = 150.0F;

    private final ModelPart base;
    private final ModelPart[] segments = new ModelPart[SEGMENTS];

    /**
     * Creates the model from its baked layer.
     *
     * Args:
     *     root: Baked root part of the tentacle layer.
     */
    public TentacleModel(ModelPart root) {
        base = root.getChild("segment_0");
        ModelPart part = base;
        for (int i = 0; i < SEGMENTS; i++) {
            segments[i] = part;
            if (i + 1 < SEGMENTS) part = part.getChild("segment_" + (i + 1));
        }
    }

    /**
     * Returns:
     *     Layer definition of the tentacle.
     */
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition segment_0 = root.addOrReplaceChild("segment_0", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -16F, -5.0F, 10F, 16F, 10F)
                        .texOffs(100, 26).addBox(-1.0F, -13F, 5.0F, 2F, 2F, 1F)
                        .texOffs(106, 26).addBox(-1.0F, -6F, 5.0F, 2F, 2F, 1F),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition segment_1 = segment_0.addOrReplaceChild("segment_1", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-4.5F, -16F, -4.5F, 9F, 16F, 9F)
                        .texOffs(112, 26).addBox(-1.0F, -13F, 4.5F, 2F, 2F, 1F)
                        .texOffs(118, 26).addBox(-1.0F, -6F, 4.5F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        PartDefinition segment_2 = segment_1.addOrReplaceChild("segment_2", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-4.0F, -16F, -4.0F, 8F, 16F, 8F)
                        .texOffs(0, 49).addBox(-1.0F, -13F, 4.0F, 2F, 2F, 1F)
                        .texOffs(6, 49).addBox(-1.0F, -6F, 4.0F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        PartDefinition segment_3 = segment_2.addOrReplaceChild("segment_3", CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-3.5F, -16F, -3.5F, 7F, 16F, 7F)
                        .texOffs(12, 49).addBox(-1.0F, -13F, 3.5F, 2F, 2F, 1F)
                        .texOffs(18, 49).addBox(-1.0F, -6F, 3.5F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        PartDefinition segment_4 = segment_3.addOrReplaceChild("segment_4", CubeListBuilder.create()
                        .texOffs(28, 26).addBox(-3.0F, -16F, -3.0F, 6F, 16F, 6F)
                        .texOffs(24, 49).addBox(-1.0F, -13F, 3.0F, 2F, 2F, 1F)
                        .texOffs(30, 49).addBox(-1.0F, -6F, 3.0F, 2F, 2F, 1F),
                PartPose.offset(0F, -16F, 0F));
        PartDefinition segment_5 = segment_4.addOrReplaceChild("segment_5", CubeListBuilder.create()
                        .texOffs(52, 26).addBox(-2.5F, -16F, -2.5F, 5F, 16F, 5F)
                        .texOffs(36, 49).addBox(-0.5F, -13F, 2.5F, 1F, 1F, 1F)
                        .texOffs(40, 49).addBox(-0.5F, -6F, 2.5F, 1F, 1F, 1F),
                PartPose.offset(0F, -16F, 0F));
        PartDefinition segment_6 = segment_5.addOrReplaceChild("segment_6", CubeListBuilder.create()
                        .texOffs(72, 26).addBox(-2.0F, -16F, -2.0F, 4F, 16F, 4F)
                        .texOffs(44, 49).addBox(-0.5F, -13F, 2.0F, 1F, 1F, 1F)
                        .texOffs(48, 49).addBox(-0.5F, -6F, 2.0F, 1F, 1F, 1F),
                PartPose.offset(0F, -16F, 0F));
        PartDefinition segment_7 = segment_6.addOrReplaceChild("segment_7", CubeListBuilder.create()
                        .texOffs(88, 26).addBox(-1.5F, -16F, -1.5F, 3F, 16F, 3F),
                PartPose.offset(0F, -16F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /**
     * Poses the segments: a wave running up the tentacle, curling over towards the ship as it slams.
     *
     * Args:
     *     time: Ticks lived plus partial tick.
     *     slam: 0 while swaying, rising to 1 as the slam lands.
     */
    public void pose(float time, float slam) {
        for (int i = 0; i < SEGMENTS; i++) {
            float along = (float) i / (SEGMENTS - 1);
            float sway = Mth.sin(time * 0.12F - i * 0.6F) * SWAY_DEGREES * (0.3F + along);
            float bend = slam * SLAM_BEND_DEGREES / SEGMENTS;
            // Negative X rotation leans a segment towards +Z, where the ship is.
            segments[i].xRot = -(bend + sway * (1.0F - slam)) * Mth.DEG_TO_RAD;
            segments[i].zRot = sway * 0.5F * (1.0F - slam) * Mth.DEG_TO_RAD;
        }
    }

    @Override
    public void setupAnim(TentacleEntity tentacle, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // Posed by the renderer through pose(), which knows the slam progress.
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        base.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
