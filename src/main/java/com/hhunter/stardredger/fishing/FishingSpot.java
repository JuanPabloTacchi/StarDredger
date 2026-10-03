package com.hhunter.stardredger.fishing;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * A glowing ocean location where a fishing station can fish without a rod in hand.
 *
 * Atributes:
 *     CODEC: Codec used to persist the spot in the level's saved data.
 *     STREAM_CODEC: Codec used to sync the spot to clients.
 *     id: Unique identifier of the spot.
 *     pos: Topmost water block at the spot's center.
 *     remainingCatches: Catches left before the spot depletes.
 */
public final class FishingSpot {
    public static final Codec<FishingSpot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(FishingSpot::id),
            BlockPos.CODEC.fieldOf("pos").forGetter(FishingSpot::pos),
            Codec.INT.fieldOf("remaining_catches").forGetter(FishingSpot::remainingCatches)
    ).apply(instance, FishingSpot::new));

    public static final StreamCodec<ByteBuf, FishingSpot> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, FishingSpot::id,
            BlockPos.STREAM_CODEC, FishingSpot::pos,
            ByteBufCodecs.VAR_INT, FishingSpot::remainingCatches,
            FishingSpot::new
    );

    private final UUID id;
    private final BlockPos pos;
    private int remainingCatches;

    /**
     * Creates a spot.
     *
     * Args:
     *     id: Unique identifier of the spot.
     *     pos: Topmost water block at the spot's center.
     *     remainingCatches: Catches left before the spot depletes.
     */
    public FishingSpot(UUID id, BlockPos pos, int remainingCatches) {
        this.id = id;
        this.pos = pos;
        this.remainingCatches = remainingCatches;
    }

    /**
     * Returns:
     *     Unique identifier of the spot.
     */
    public UUID id() {
        return id;
    }

    /**
     * Returns:
     *     Topmost water block at the spot's center.
     */
    public BlockPos pos() {
        return pos;
    }

    /**
     * Returns:
     *     Catches left before the spot depletes.
     */
    public int remainingCatches() {
        return remainingCatches;
    }

    /**
     * Removes one catch from the spot.
     *
     * Returns:
     *     True if the spot is depleted after this catch.
     */
    public boolean consumeCatch() {
        remainingCatches = Math.max(0, remainingCatches - 1);
        return remainingCatches == 0;
    }

    /**
     * Returns:
     *     Center of the spot's water surface.
     */
    public Vec3 surfaceCenter() {
        return new Vec3(pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5);
    }

    /**
     * Squared horizontal distance from the spot's center to a point.
     *
     * Args:
     *     x: World X of the point.
     *     z: World Z of the point.
     *
     * Returns:
     *     Squared distance on the XZ plane.
     */
    public double horizontalDistanceSqr(double x, double z) {
        double dx = pos.getX() + 0.5 - x;
        double dz = pos.getZ() + 0.5 - z;
        return dx * dx + dz * dz;
    }
}
