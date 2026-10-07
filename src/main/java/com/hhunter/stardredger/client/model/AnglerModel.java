package com.hhunter.stardredger.client.model;

import com.hhunter.stardredger.monster.LureShipEntity;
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
 * Abyssal angler hiding under the lure ship: a huge head full of fangs with two pale eyes, a lure
 * stalk reaching up to the ship's keel, and a finned tail. Generated from the stand-in Blockbench
 * model art/blockbench/angler_ai.bbmodel.
 */
public class AnglerModel extends EntityModel<LureShipEntity> {
    private final ModelPart body;
    private final ModelPart jaw;
    private final ModelPart tail;

    /**
     * Creates the model from its baked layer.
     *
     * Args:
     *     root: Baked root part of the angler layer.
     */
    public AnglerModel(ModelPart root) {
        body = root.getChild("body");
        jaw = body.getChild("jaw");
        tail = body.getChild("tail");
    }

    /**
     * Returns:
     *     Layer definition of the angler.
     */
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-16F, -12F, -14F, 32F, 22F, 28F)
                        .texOffs(72, 72).addBox(-14F, 9F, -14F, 28F, 2F, 2F)
                        .texOffs(48, 72).addBox(-12F, -10F, -12F, 3F, 3F, 3F)
                        .texOffs(60, 72).addBox(9F, -10F, -12F, 3F, 3F, 3F)
                        .texOffs(126, 50).addBox(16F, 0F, -2F, 8F, 2F, 8F)
                        .texOffs(158, 50).addBox(-24F, 0F, -2F, 8F, 2F, 8F)
                        .texOffs(190, 50).addBox(-14F, 12F, -15F, 2F, 5F, 2F)
                        .texOffs(198, 50).addBox(-10F, 12F, -15F, 2F, 5F, 2F)
                        .texOffs(206, 50).addBox(-6F, 12F, -15F, 2F, 5F, 2F)
                        .texOffs(214, 50).addBox(-2F, 12F, -15F, 2F, 5F, 2F)
                        .texOffs(222, 50).addBox(2F, 12F, -15F, 2F, 5F, 2F)
                        .texOffs(230, 50).addBox(6F, 12F, -15F, 2F, 5F, 2F)
                        .texOffs(238, 50).addBox(10F, 12F, -15F, 2F, 5F, 2F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition jaw = body.addOrReplaceChild("jaw", CubeListBuilder.create()
                        .texOffs(152, 0).addBox(-15F, 0F, -12F, 30F, 6F, 18F)
                        .texOffs(44, 50).addBox(-13F, -1F, -11F, 26F, 1F, 15F)
                        .texOffs(246, 50).addBox(-12F, -5F, -11F, 2F, 5F, 2F)
                        .texOffs(0, 72).addBox(-8F, -5F, -11F, 2F, 5F, 2F)
                        .texOffs(8, 72).addBox(-4F, -5F, -11F, 2F, 5F, 2F)
                        .texOffs(16, 72).addBox(0F, -5F, -11F, 2F, 5F, 2F)
                        .texOffs(24, 72).addBox(4F, -5F, -11F, 2F, 5F, 2F)
                        .texOffs(32, 72).addBox(8F, -5F, -11F, 2F, 5F, 2F)
                        .texOffs(40, 72).addBox(12F, -5F, -11F, 2F, 5F, 2F),
                PartPose.offset(0F, 10F, -8F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-6F, -6F, 0F, 12F, 12F, 10F)
                        .texOffs(120, 0).addBox(-1F, -12F, 8F, 2F, 24F, 10F),
                PartPose.offset(0F, 2F, 14F));
        PartDefinition stalk = body.addOrReplaceChild("stalk", CubeListBuilder.create()
                        .texOffs(144, 0).addBox(-1F, -24F, -1F, 2F, 24F, 2F),
                PartPose.offset(0F, -12F, -6F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    /**
     * Poses the angler: the jaw gapes wider as it reveals itself, the tail sways.
     *
     * Args:
     *     time: Ticks lived plus partial tick.
     *     reveal: 0 while hidden under the ship, 1 when fully surfaced to attack.
     */
    public void pose(float time, float reveal) {
        jaw.xRot = (0.1F + reveal * 0.8F) + Mth.sin(time * 0.2F) * 0.05F * reveal;
        tail.yRot = Mth.sin(time * 0.12F) * 0.25F;
    }

    @Override
    public void setupAnim(LureShipEntity ship, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // Posed by the renderer through pose(), which knows how far the angler has surfaced.
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        body.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
