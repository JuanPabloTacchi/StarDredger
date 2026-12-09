package com.hhunter.stardredger.client.model;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import net.minecraft.Util;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * Voxel model of an aberrant fish built from its 16x16 sprite, with a simple swimming animation.
 *
 * Every opaque pixel of the sprite becomes a small cube, thicker towards the middle of the body. Sprites drawn
 * diagonally are turned so the fish lies flat, head towards -Z like Starcatcher's own fish models. The body is
 * split in three segments along its length; the back two sway to make the fish swim.
 *
 * The entity texture holds one 8x4 cell per opaque pixel, in row-major order, 16 cells per row, followed by the
 * sprite itself at (0, 64), so the cubes and their colours always come from the same image.
 *
 * Atributes:
 *     TEXTURE_WIDTH: Width of the entity texture.
 *     TEXTURE_HEIGHT: Height of the entity texture.
 */
public class AberrantFishModel extends EntityModel<FishEntity> {
    public static final int TEXTURE_WIDTH = 128;
    public static final int TEXTURE_HEIGHT = 80;

    private static final int SPRITE_SIZE = 16;
    private static final int SPRITE_Y = 64;
    private static final int CELLS_PER_ROW = 16;
    private static final int CELL_WIDTH = 8;
    private static final int CELL_HEIGHT = 4;
    // Size of one sprite pixel in model units, so a sprite-long fish is about as long as Starcatcher's fish.
    private static final float PIXEL = 0.6F;
    // Height of the fish centre in entity model space, where 24 is the ground.
    private static final float CENTRE_Y = 19.0F;
    private static final float MIN_DIAGONAL = (float) Math.toRadians(20.0);
    private static final float MAX_DIAGONAL = (float) Math.toRadians(70.0);
    private static final float MID_START = 0.45F;
    private static final float TAIL_START = 0.72F;
    private static final float SWIM_SPEED = 5.0F;
    private static final float MID_SWAY = 0.15F;
    private static final float TAIL_SWAY = 0.3F;

    private final ModelPart fish;
    private final ModelPart mid;
    private final ModelPart tail;
    private final float phase;

    private AberrantFishModel(ModelPart root, float phase) {
        this.fish = root.getChild("fish");
        this.mid = this.fish.getChild("mid");
        this.tail = this.mid.getChild("tail");
        this.phase = phase;
    }

    /**
     * Builds the model of a fish from its entity texture.
     *
     * Args:
     *     texture: Entity texture of the fish, laid out as described on the class.
     *     phase: Offset of the swimming animation, so fish side by side do not sway in step.
     *
     * Returns:
     *     The model, or null when the sprite has no opaque pixel or more than the texture has cells for.
     */
    public static AberrantFishModel fromTexture(NativeImage texture, float phase) {
        boolean[][] opaque = new boolean[SPRITE_SIZE][SPRITE_SIZE];
        List<int[]> pixels = new ArrayList<>();
        for (int y = 0; y < SPRITE_SIZE; y++) {
            for (int x = 0; x < SPRITE_SIZE; x++) {
                // NativeImage pixels are ABGR; alpha is the top byte either way.
                if ((texture.getPixelRGBA(x, SPRITE_Y + y) >>> 24) != 0) {
                    opaque[y][x] = true;
                    pixels.add(new int[] {x, y});
                }
            }
        }
        int maxCells = CELLS_PER_ROW * (SPRITE_Y / CELL_HEIGHT);
        if (pixels.isEmpty() || pixels.size() > maxCells) {
            return null;
        }
        int[][] depth = edgeDistance(opaque);

        int count = pixels.size();
        float[] zs = new float[count];
        float[] ys = new float[count];
        float centreZ = 0.0F;
        float centreY = 0.0F;
        for (int i = 0; i < count; i++) {
            zs[i] = (pixels.get(i)[0] + 0.5F - SPRITE_SIZE / 2.0F) * PIXEL;
            ys[i] = (pixels.get(i)[1] + 0.5F - SPRITE_SIZE / 2.0F) * PIXEL;
            centreZ += zs[i] / count;
            centreY += ys[i] / count;
        }
        float czz = 0.0F;
        float cyy = 0.0F;
        float czy = 0.0F;
        for (int i = 0; i < count; i++) {
            float dz = zs[i] - centreZ;
            float dy = ys[i] - centreY;
            czz += dz * dz;
            cyy += dy * dy;
            czy += dz * dy;
        }
        // Main axis of the sprite; only diagonal sprites are turned, upright ones (jellies, squids) stay as drawn.
        float axis = 0.5F * (float) Math.atan2(2.0F * czy, czz - cyy);
        float angle = Math.abs(axis) > MIN_DIAGONAL && Math.abs(axis) < MAX_DIAGONAL ? axis : 0.0F;
        float cos = Mth.cos(angle);
        float sin = Mth.sin(angle);

        float[] rz = new float[count];
        float[] ry = new float[count];
        float minZ = Float.MAX_VALUE;
        float maxZ = -Float.MAX_VALUE;
        for (int i = 0; i < count; i++) {
            float dz = zs[i] - centreZ;
            float dy = ys[i] - centreY;
            // Same rotation a ModelPart applies for xRot = angle.
            ry[i] = dy * cos - dz * sin;
            rz[i] = dy * sin + dz * cos;
            minZ = Math.min(minZ, rz[i]);
            maxZ = Math.max(maxZ, rz[i]);
        }
        float midPivot = minZ + (maxZ - minZ) * MID_START;
        float tailPivot = minZ + (maxZ - minZ) * TAIL_START;

        MeshDefinition mesh = new MeshDefinition();
        PartDefinition fishPart = mesh.getRoot().addOrReplaceChild("fish", CubeListBuilder.create(), PartPose.offset(0.0F, CENTRE_Y, 0.0F));
        PartDefinition midPart = fishPart.addOrReplaceChild("mid", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, midPivot));
        PartDefinition tailPart = midPart.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, tailPivot - midPivot));
        for (int i = 0; i < count; i++) {
            int[] pixel = pixels.get(i);
            float thickness = PIXEL * (1.0F + 0.75F * (Math.min(depth[pixel[1]][pixel[0]], 3) - 1));
            PartDefinition parent;
            float pivot;
            if (rz[i] >= tailPivot) {
                parent = tailPart;
                pivot = tailPivot;
            } else if (rz[i] >= midPivot) {
                parent = midPart;
                pivot = midPivot;
            } else {
                parent = fishPart;
                pivot = 0.0F;
            }
            CubeListBuilder cube = CubeListBuilder.create()
                    .texOffs((i % CELLS_PER_ROW) * CELL_WIDTH, (i / CELLS_PER_ROW) * CELL_HEIGHT)
                    .addBox(-thickness / 2.0F, -PIXEL / 2.0F, -PIXEL / 2.0F, thickness, PIXEL, PIXEL);
            parent.addOrReplaceChild("v" + i, cube, PartPose.offsetAndRotation(0.0F, ry[i], rz[i] - pivot, angle, 0.0F, 0.0F));
        }
        return new AberrantFishModel(LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT).bakeRoot(), phase);
    }

    /**
     * Counts how far each opaque pixel is from the sprite's outline.
     *
     * Args:
     *     opaque: Which pixels of the sprite are opaque, indexed [y][x].
     *
     * Returns:
     *     Distance of each pixel to the nearest transparent pixel or sprite border, 1 on the outline, 0 if transparent.
     */
    private static int[][] edgeDistance(boolean[][] opaque) {
        int[][] distance = new int[SPRITE_SIZE][SPRITE_SIZE];
        for (int y = 0; y < SPRITE_SIZE; y++) {
            for (int x = 0; x < SPRITE_SIZE; x++) {
                distance[y][x] = opaque[y][x] ? Integer.MAX_VALUE : 0;
            }
        }
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int y = 0; y < SPRITE_SIZE; y++) {
                for (int x = 0; x < SPRITE_SIZE; x++) {
                    if (!opaque[y][x]) {
                        continue;
                    }
                    int nearest = Math.min(Math.min(at(distance, x + 1, y), at(distance, x - 1, y)),
                            Math.min(at(distance, x, y + 1), at(distance, x, y - 1))) + 1;
                    if (nearest < distance[y][x]) {
                        distance[y][x] = nearest;
                        changed = true;
                    }
                }
            }
        }
        return distance;
    }

    private static int at(int[][] distance, int x, int y) {
        return x < 0 || y < 0 || x >= SPRITE_SIZE || y >= SPRITE_SIZE ? 0 : distance[y][x];
    }

    @Override
    public void setupAnim(FishEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        // Animated from the clock, since aquariums and plaques draw the model without ever calling setupAnim.
        float time = (Util.getMillis() % 1_000_000L) / 1000.0F * SWIM_SPEED + this.phase;
        this.mid.yRot = MID_SWAY * Mth.sin(time);
        this.tail.yRot = TAIL_SWAY * Mth.sin(time - 1.0F);
        this.fish.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
