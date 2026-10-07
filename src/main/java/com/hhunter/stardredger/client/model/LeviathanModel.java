package com.hhunter.stardredger.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * Model shared by the leviathan and the sea monster: an armoured head with a hanging jaw and five
 * eyes, a segmented body with fins and spines, and a tail fluke. Swims with a wave running down the
 * body. Generated from the stand-in Blockbench model art/blockbench/leviathan_ai.bbmodel.
 *
 * Atributes:
 *     T: Creature drawn with the model.
 */
public class LeviathanModel<T extends LivingEntity> extends HierarchicalModel<T> {
    private final ModelPart root;
    private final ModelPart body0;
    private final ModelPart jaw;
    private final ModelPart finLeft;
    private final ModelPart finRight;
    private final ModelPart[] wave;

    /**
     * Creates the model from its baked layer.
     *
     * Args:
     *     root: Baked root part of the leviathan layer.
     */
    public LeviathanModel(ModelPart root) {
        this.root = root;
        body0 = root.getChild("body_0");
        jaw = body0.getChild("head").getChild("jaw");
        finLeft = body0.getChild("fin_left");
        finRight = body0.getChild("fin_right");
        ModelPart body1 = body0.getChild("body_1");
        ModelPart body2 = body1.getChild("body_2");
        ModelPart body3 = body2.getChild("body_3");
        ModelPart body4 = body3.getChild("body_4");
        ModelPart tail = body4.getChild("tail");
        wave = new ModelPart[]{body1, body2, body3, body4, tail, tail.getChild("fluke")};
    }

    /**
     * Returns:
     *     Layer definition of the leviathan.
     */
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body_0 = root.addOrReplaceChild("body_0", CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-9F, -8F, 0F, 18F, 16F, 16F)
                        .texOffs(184, 33).addBox(-1F, -24F, 2F, 2F, 16F, 5F)
                        .texOffs(0, 0).addBox(-1F, -32F, 7F, 2F, 24F, 9F),
                PartPose.offset(0F, 12F, -8F));
        PartDefinition head = body_0.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(164, 0).addBox(-8F, -7F, -14F, 16F, 12F, 14F)
                        .texOffs(160, 59).addBox(-6F, -9F, -12F, 12F, 2F, 8F)
                        .texOffs(152, 75).addBox(-8.5F, -5F, -11F, 1F, 3F, 3F)
                        .texOffs(160, 75).addBox(7.5F, -5F, -11F, 1F, 3F, 3F)
                        .texOffs(168, 75).addBox(-8.5F, -1F, -6F, 1F, 2F, 2F)
                        .texOffs(174, 75).addBox(7.5F, -1F, -6F, 1F, 2F, 2F)
                        .texOffs(180, 75).addBox(-1.5F, -7.5F, -9F, 3F, 1F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                        .texOffs(0, 59).addBox(-7F, 0F, -12F, 14F, 4F, 12F)
                        .texOffs(116, 59).addBox(-6F, -1F, -11F, 12F, 1F, 10F)
                        .texOffs(200, 59).addBox(-6F, -2F, -11F, 1F, 1F, 9F)
                        .texOffs(220, 59).addBox(5F, -2F, -11F, 1F, 1F, 9F)
                        .texOffs(192, 75).addBox(-5F, -2F, -11F, 10F, 1F, 1F),
                PartPose.offset(0F, 5F, -1F));
        PartDefinition fin_left = body_0.addOrReplaceChild("fin_left", CubeListBuilder.create()
                        .texOffs(0, 75).addBox(0F, -1F, 0F, 12F, 2F, 8F),
                PartPose.offset(9F, 4F, 4F));
        PartDefinition fin_right = body_0.addOrReplaceChild("fin_right", CubeListBuilder.create()
                        .texOffs(40, 75).addBox(-12F, -1F, 0F, 12F, 2F, 8F),
                PartPose.offset(-9F, 4F, 4F));
        PartDefinition body_1 = body_0.addOrReplaceChild("body_1", CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-7F, -7F, 0F, 14F, 13F, 14F)
                        .texOffs(146, 0).addBox(-1F, -27F, 0F, 2F, 20F, 7F)
                        .texOffs(56, 33).addBox(-1F, -25F, 7F, 2F, 18F, 7F),
                PartPose.offset(0F, 0F, 16F));
        PartDefinition body_2 = body_1.addOrReplaceChild("body_2", CubeListBuilder.create()
                        .texOffs(0, 33).addBox(-7F, -7F, 0F, 14F, 12F, 14F)
                        .texOffs(74, 33).addBox(-1F, -23F, 0F, 2F, 16F, 7F)
                        .texOffs(198, 33).addBox(-1F, -20F, 7F, 2F, 13F, 7F),
                PartPose.offset(0F, 0F, 14F));
        PartDefinition body_3 = body_2.addOrReplaceChild("body_3", CubeListBuilder.create()
                        .texOffs(92, 33).addBox(-6F, -6F, 0F, 12F, 11F, 12F)
                        .texOffs(216, 33).addBox(-1F, -17F, 0F, 2F, 11F, 6F)
                        .texOffs(84, 59).addBox(-1F, -14F, 6F, 2F, 8F, 6F),
                PartPose.offset(0F, 0F, 14F));
        PartDefinition body_4 = body_3.addOrReplaceChild("body_4", CubeListBuilder.create()
                        .texOffs(140, 33).addBox(-5F, -5F, 0F, 10F, 10F, 12F)
                        .texOffs(100, 59).addBox(-1F, -11F, 0F, 2F, 6F, 6F)
                        .texOffs(136, 75).addBox(-1F, -8F, 6F, 2F, 3F, 6F),
                PartPose.offset(0F, 0F, 12F));
        PartDefinition tail = body_4.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(52, 59).addBox(-3F, -3F, 0F, 6F, 6F, 10F),
                PartPose.offset(0F, 0F, 12F));
        PartDefinition fluke = tail.addOrReplaceChild("fluke", CubeListBuilder.create()
                        .texOffs(80, 75).addBox(-10F, -1F, 0F, 20F, 2F, 8F),
                PartPose.offset(0F, 0F, 10F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T creature, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        body0.xRot = headPitch * Mth.DEG_TO_RAD;
        for (int i = 0; i < wave.length; i++) {
            wave[i].yRot = Mth.sin(ageInTicks * 0.1F - i * 0.7F) * (0.14F + i * 0.04F);
        }
        jaw.xRot = 0.15F + Mth.sin(ageInTicks * 0.05F) * 0.12F;
        finLeft.zRot = Mth.sin(ageInTicks * 0.15F) * 0.3F;
        finRight.zRot = -finLeft.zRot;
    }
}
