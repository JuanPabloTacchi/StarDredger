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
 * Abyssal angler wearing the lure ship on its flat back like a shell: a huge head with an underbite
 * full of fangs, small pale eyes, pectoral fins and a three-part tail. Generated from the stand-in
 * Blockbench model art/blockbench/angler_ai.bbmodel.
 */
public class AnglerModel extends EntityModel<LureShipEntity> {
    private final ModelPart body;
    private final ModelPart jaw;
    private final ModelPart tail;
    private final ModelPart tail2;
    private final ModelPart finLeft;
    private final ModelPart finRight;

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
        tail2 = tail.getChild("tail_2");
        finLeft = body.getChild("fin_left");
        finRight = body.getChild("fin_right");
    }

    /**
     * Returns:
     *     Layer definition of the angler.
     */
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-16F, -10F, -28F, 32F, 18F, 36F)
                        .texOffs(156, 121).addBox(-17F, -12F, -30F, 34F, 4F, 12F)
                        .texOffs(0, 121).addBox(-15F, 7F, -28F, 30F, 1F, 26F)
                        .texOffs(40, 160).addBox(-14F, -13F, -24F, 3F, 3F, 3F)
                        .texOffs(52, 160).addBox(11F, -13F, -24F, 3F, 3F, 3F)
                        .texOffs(136, 148).addBox(-15F, 8F, -28F, 2F, 6F, 2F)
                        .texOffs(144, 148).addBox(-11F, 8F, -28F, 2F, 6F, 2F)
                        .texOffs(152, 148).addBox(-7F, 8F, -28F, 2F, 6F, 2F)
                        .texOffs(160, 148).addBox(-3F, 8F, -28F, 2F, 6F, 2F)
                        .texOffs(168, 148).addBox(1F, 8F, -28F, 2F, 6F, 2F)
                        .texOffs(176, 148).addBox(5F, 8F, -28F, 2F, 6F, 2F)
                        .texOffs(184, 148).addBox(9F, 8F, -28F, 2F, 6F, 2F)
                        .texOffs(192, 148).addBox(13F, 8F, -28F, 2F, 6F, 2F)
                        .texOffs(248, 148).addBox(-16F, 8F, -24F, 2F, 5F, 2F)
                        .texOffs(0, 160).addBox(-16F, 8F, -19F, 2F, 5F, 2F)
                        .texOffs(8, 160).addBox(-16F, 8F, -14F, 2F, 5F, 2F)
                        .texOffs(16, 160).addBox(14F, 8F, -24F, 2F, 5F, 2F)
                        .texOffs(24, 160).addBox(14F, 8F, -19F, 2F, 5F, 2F)
                        .texOffs(32, 160).addBox(14F, 8F, -14F, 2F, 5F, 2F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition jaw = body.addOrReplaceChild("jaw", CubeListBuilder.create()
                        .texOffs(0, 54).addBox(-17F, 0F, -32F, 34F, 6F, 32F)
                        .texOffs(0, 92).addBox(-15F, -1F, -30F, 30F, 1F, 28F)
                        .texOffs(80, 148).addBox(-13F, -7F, -30F, 2F, 7F, 2F)
                        .texOffs(88, 148).addBox(-9F, -7F, -30F, 2F, 7F, 2F)
                        .texOffs(96, 148).addBox(-5F, -7F, -30F, 2F, 7F, 2F)
                        .texOffs(104, 148).addBox(-1F, -7F, -30F, 2F, 7F, 2F)
                        .texOffs(112, 148).addBox(3F, -7F, -30F, 2F, 7F, 2F)
                        .texOffs(120, 148).addBox(7F, -7F, -30F, 2F, 7F, 2F)
                        .texOffs(128, 148).addBox(11F, -7F, -30F, 2F, 7F, 2F)
                        .texOffs(200, 148).addBox(-16F, -6F, -26F, 2F, 6F, 2F)
                        .texOffs(208, 148).addBox(-16F, -6F, -21F, 2F, 6F, 2F)
                        .texOffs(216, 148).addBox(-16F, -6F, -16F, 2F, 6F, 2F)
                        .texOffs(224, 148).addBox(14F, -6F, -26F, 2F, 6F, 2F)
                        .texOffs(232, 148).addBox(14F, -6F, -21F, 2F, 6F, 2F)
                        .texOffs(240, 148).addBox(14F, -6F, -16F, 2F, 6F, 2F),
                PartPose.offset(0F, 8F, 2F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(116, 92).addBox(-11F, -8F, 0F, 22F, 15F, 14F),
                PartPose.offset(0F, 0F, 8F));
        PartDefinition tail_2 = tail.addOrReplaceChild("tail_2", CubeListBuilder.create()
                        .texOffs(112, 121).addBox(-6F, -5F, 0F, 12F, 10F, 10F),
                PartPose.offset(0F, 0F, 14F));
        PartDefinition tail_fin = tail_2.addOrReplaceChild("tail_fin", CubeListBuilder.create()
                        .texOffs(132, 54).addBox(-1F, -12F, 0F, 2F, 24F, 12F),
                PartPose.offset(0F, 0F, 10F));
        PartDefinition fin_left = body.addOrReplaceChild("fin_left", CubeListBuilder.create()
                        .texOffs(0, 148).addBox(0F, -1F, 0F, 10F, 2F, 10F),
                PartPose.offset(16F, 4F, -6F));
        PartDefinition fin_right = body.addOrReplaceChild("fin_right", CubeListBuilder.create()
                        .texOffs(40, 148).addBox(-10F, -1F, 0F, 10F, 2F, 10F),
                PartPose.offset(-16F, 4F, -6F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    /**
     * Poses the angler: the jaw drops open as it attacks, the tail and fins keep it hovering.
     *
     * Args:
     *     time: Ticks lived plus partial tick.
     *     reveal: 0 while lurking under the ship, 1 when it rears up to attack.
     */
    public void pose(float time, float reveal) {
        // Positive X rotation swings the lower jaw down and away from the head.
        jaw.xRot = 0.05F + reveal * 0.95F + Mth.sin(time * 0.25F) * 0.06F * reveal;
        tail.yRot = Mth.sin(time * 0.1F) * 0.2F;
        tail2.yRot = Mth.sin(time * 0.1F - 0.8F) * 0.3F;
        finLeft.zRot = Mth.sin(time * 0.15F) * 0.25F;
        finRight.zRot = -finLeft.zRot;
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
