package com.hhunter.stardredger.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import net.minecraft.Util;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Animated 3D model of an aberrant fish, read from a JSON model description.
 *
 * The JSON holds the texture size and a list of parts, parents before children. Each part has a name, an optional
 * parent, a pivot, a rotation in radians, box cubes (uv, origin, size, optional inflate and mirror) and optional
 * sways. A sway moves one property of the part along a sine wave: xRot, yRot, zRot, y, xScale, yScale or zScale.
 * Sways are driven by the clock, because aquariums and plaques draw fish models without calling setupAnim.
 */
public class AberrantFishModel extends EntityModel<FishEntity> {
    private final ModelPart root;
    private final List<Animated> animated;
    private final float phase;

    private AberrantFishModel(ModelPart root, List<Animated> animated, float phase) {
        this.root = root;
        this.animated = animated;
        this.phase = phase;
    }

    /**
     * Builds a model from its JSON description.
     *
     * Args:
     *     json: The model description, as described on the class.
     *     phase: Offset added to every sway, so fish side by side do not move in step.
     *
     * Returns:
     *     The baked model.
     */
    public static AberrantFishModel fromJson(JsonObject json, float phase) {
        JsonArray texture = GsonHelper.getAsJsonArray(json, "texture");
        MeshDefinition mesh = new MeshDefinition();
        Map<String, PartDefinition> definitions = new HashMap<>();
        Map<String, List<String>> paths = new HashMap<>();
        Map<String, List<Sway>> sways = new HashMap<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, "parts")) {
            JsonObject part = element.getAsJsonObject();
            String name = GsonHelper.getAsString(part, "name");
            String parentName = GsonHelper.getAsString(part, "parent", null);
            PartDefinition parent = parentName == null ? mesh.getRoot() : definitions.get(parentName);
            if (parent == null) {
                throw new IllegalArgumentException("Part " + name + " comes before its parent " + parentName);
            }
            CubeListBuilder cubes = CubeListBuilder.create();
            for (JsonElement cubeElement : GsonHelper.getAsJsonArray(part, "cubes")) {
                JsonObject cube = cubeElement.getAsJsonObject();
                float[] uv = floats(cube, "uv");
                float[] origin = floats(cube, "origin");
                float[] size = floats(cube, "size");
                cubes.texOffs((int) uv[0], (int) uv[1])
                        .mirror(GsonHelper.getAsBoolean(cube, "mirror", false))
                        .addBox(origin[0], origin[1], origin[2], size[0], size[1], size[2],
                                new CubeDeformation(GsonHelper.getAsFloat(cube, "inflate", 0.0F)));
            }
            float[] pivot = floats(part, "pivot");
            float[] rotation = floats(part, "rot");
            definitions.put(name, parent.addOrReplaceChild(name, cubes,
                    PartPose.offsetAndRotation(pivot[0], pivot[1], pivot[2], rotation[0], rotation[1], rotation[2])));
            List<String> path = new ArrayList<>(parentName == null ? List.of() : paths.get(parentName));
            path.add(name);
            paths.put(name, path);
            if (part.has("anim")) {
                List<Sway> list = new ArrayList<>();
                for (JsonElement swayElement : GsonHelper.getAsJsonArray(part, "anim")) {
                    JsonObject sway = swayElement.getAsJsonObject();
                    list.add(new Sway(Property.of(GsonHelper.getAsString(sway, "prop")), GsonHelper.getAsFloat(sway, "amp"),
                            GsonHelper.getAsFloat(sway, "speed"), GsonHelper.getAsFloat(sway, "phase")));
                }
                sways.put(name, list);
            }
        }
        ModelPart root = LayerDefinition.create(mesh, texture.get(0).getAsInt(), texture.get(1).getAsInt()).bakeRoot();
        List<Animated> animated = new ArrayList<>();
        sways.forEach((name, list) -> {
            ModelPart part = root;
            for (String step : paths.get(name)) {
                part = part.getChild(step);
            }
            animated.add(new Animated(part, list));
        });
        return new AberrantFishModel(root, animated, phase);
    }

    private static float[] floats(JsonObject json, String key) {
        JsonArray array = GsonHelper.getAsJsonArray(json, key);
        float[] values = new float[array.size()];
        for (int i = 0; i < values.length; i++) {
            values[i] = array.get(i).getAsFloat();
        }
        return values;
    }

    @Override
    public void setupAnim(FishEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        float time = (Util.getMillis() % 3_600_000L) / 1000.0F;
        for (Animated entry : this.animated) {
            ModelPart part = entry.part();
            part.resetPose();
            part.xScale = 1.0F;
            part.yScale = 1.0F;
            part.zScale = 1.0F;
            for (Sway sway : entry.sways()) {
                sway.property().add(part, sway.amp() * Mth.sin(time * sway.speed() + sway.phase() + this.phase));
            }
        }
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    private record Animated(ModelPart part, List<Sway> sways) {
    }

    private record Sway(Property property, float amp, float speed, float phase) {
    }

    /**
     * A property of a model part that a sway can move.
     */
    private enum Property {
        X_ROT, Y_ROT, Z_ROT, Y, X_SCALE, Y_SCALE, Z_SCALE;

        static Property of(String name) {
            return switch (name) {
                case "xRot" -> X_ROT;
                case "yRot" -> Y_ROT;
                case "zRot" -> Z_ROT;
                case "y" -> Y;
                case "xScale" -> X_SCALE;
                case "yScale" -> Y_SCALE;
                case "zScale" -> Z_SCALE;
                default -> throw new IllegalArgumentException("Unknown sway property " + name);
            };
        }

        void add(ModelPart part, float value) {
            switch (this) {
                case X_ROT -> part.xRot += value;
                case Y_ROT -> part.yRot += value;
                case Z_ROT -> part.zRot += value;
                case Y -> part.y += value;
                case X_SCALE -> part.xScale += value;
                case Y_SCALE -> part.yScale += value;
                case Z_SCALE -> part.zScale += value;
            }
        }
    }
}
