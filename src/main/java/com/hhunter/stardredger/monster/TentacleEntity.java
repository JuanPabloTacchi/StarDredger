package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.registry.ModEntityTypes;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

import java.util.UUID;

/**
 * Tentacle rising from the sea around a maddened player's ship. While out it grips the ship,
 * draining its speed; it sways, then slams down onto the deck breaking blocks, and sinks.
 * Hitting it three times, or a warding lantern, drives it back early.
 */
public class TentacleEntity extends Entity implements Banishable {
    /**
     * Phases of a tentacle, synced to clients for its animation.
     */
    public enum Phase { RISING, SWAYING, SLAMMING, SINKING }

    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.INT);

    private static final int RISE_TICKS = 40;
    private static final int MIN_SWAY_TICKS = 60;
    private static final int MAX_SWAY_TICKS = 120;
    private static final int SLAM_TICKS = 15;
    private static final int SINK_TICKS = 40;
    private static final int HITS_TO_REPEL = 3;
    // Ships farther than this from the tentacle slip out of its grip.
    private static final double GRIP_RANGE = 16.0;
    private static final int SLAM_REACH = 2;

    private UUID target;
    private int phaseTicks;
    private int swayTicks = MAX_SWAY_TICKS;
    private int hitsTaken;

    // Client-side bookkeeping to time the animation of the current phase.
    private Phase clientPhase;
    private int clientPhaseStart;

    /**
     * Creates the tentacle; used by the entity type on both sides.
     *
     * Args:
     *     entityType: Registered type of the tentacle.
     *     level: Level the tentacle is in.
     */
    public TentacleEntity(EntityType<? extends TentacleEntity> entityType, Level level) {
        super(entityType, level);
        noPhysics = true;
    }

    /**
     * Creates a tentacle rising next to a player's ship and facing it.
     *
     * Args:
     *     level: Level of the ship.
     *     target: Player whose ship is ambushed.
     *     pos: Base of the tentacle, at the water surface.
     *     facing: Point the tentacle leans towards and slams onto.
     *
     * Returns:
     *     The tentacle, not yet added to the level.
     */
    public static TentacleEntity create(ServerLevel level, ServerPlayer target, Vec3 pos, Vec3 facing) {
        TentacleEntity tentacle = new TentacleEntity(ModEntityTypes.TENTACLE.get(), level);
        tentacle.target = target.getUUID();
        tentacle.swayTicks = Mth.randomBetweenInclusive(level.random, MIN_SWAY_TICKS, MAX_SWAY_TICKS);
        float yaw = (float) (Mth.atan2(facing.z - pos.z, facing.x - pos.x) * Mth.RAD_TO_DEG) - 90.0F;
        tentacle.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
        return tentacle;
    }

    /**
     * Returns:
     *     Current phase of the tentacle.
     */
    public Phase phase() {
        return Phase.values()[entityData.get(PHASE)];
    }

    /**
     * Progress through the current phase, for rendering.
     *
     * Args:
     *     partialTick: Fraction of the current tick.
     *
     * Returns:
     *     0 at the start of the phase up to 1 at its end; swaying never ends on the client.
     */
    public float phaseProgress(float partialTick) {
        float elapsed = tickCount - clientPhaseStart + partialTick;
        return switch (phase()) {
            case RISING -> Mth.clamp(elapsed / RISE_TICKS, 0.0F, 1.0F);
            case SLAMMING -> Mth.clamp(elapsed / SLAM_TICKS, 0.0F, 1.0F);
            case SINKING -> Mth.clamp(elapsed / SINK_TICKS, 0.0F, 1.0F);
            case SWAYING -> 0.0F;
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            Phase current = phase();
            if (current != clientPhase) {
                clientPhase = current;
                clientPhaseStart = tickCount;
            }
            if (current == Phase.RISING && random.nextInt(2) == 0) {
                level().addParticle(ParticleTypes.BUBBLE_POP, getX() + random.nextGaussian() * 0.6, getY() + 0.2,
                        getZ() + random.nextGaussian() * 0.6, 0, 0.1, 0);
            }
            return;
        }
        serverTick((ServerLevel) level());
    }

    private void serverTick(ServerLevel level) {
        Player player = target == null ? null : level.getPlayerByUUID(target);
        SubLevel ship = player == null ? null : ShipTargets.huntableShipOf(player);
        if (ship == null && phase() != Phase.SINKING) startPhase(Phase.SINKING);

        phaseTicks++;
        switch (phase()) {
            case RISING -> {
                if (phaseTicks == 1) level.playSound(null, blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 2.0F, 0.6F);
                grip(ship);
                if (phaseTicks >= RISE_TICKS) startPhase(Phase.SWAYING);
            }
            case SWAYING -> {
                grip(ship);
                if (phaseTicks >= swayTicks) {
                    level.playSound(null, blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.5F, 1.4F);
                    startPhase(Phase.SLAMMING);
                }
            }
            case SLAMMING -> {
                grip(ship);
                if (phaseTicks >= SLAM_TICKS) {
                    slam(level, ship);
                    startPhase(Phase.SINKING);
                }
            }
            case SINKING -> {
                if (phaseTicks >= SINK_TICKS) discard();
            }
        }
    }

    // Holds the ship back by taking away part of its velocity.
    private void grip(SubLevel ship) {
        if (!(ship instanceof ServerSubLevel serverShip)) return;
        Vector3d center = ship.boundingBox().center();
        if (center.distanceSquared(getX(), getY(), getZ()) > GRIP_RANGE * GRIP_RANGE) return;

        RigidBodyHandle body = RigidBodyHandle.of(serverShip);
        if (body == null) return;
        double grip = StarDredgerConfig.TENTACLE_GRIP.get();
        Vector3d drag = body.getLinearVelocity(new Vector3d()).mul(-grip);
        Vector3d spinDrag = body.getAngularVelocity(new Vector3d()).mul(-grip);
        body.addLinearAndAngularVelocity(drag, spinDrag);
    }

    // Crashes onto the deck at the edge of the ship closest to the tentacle.
    private void slam(ServerLevel level, SubLevel ship) {
        if (ship == null) return;
        BoundingBox3dc bounds = ship.boundingBox();
        Vec3 impact = new Vec3(
                Mth.clamp(getX(), bounds.minX(), bounds.maxX()),
                bounds.maxY() - 0.5,
                Mth.clamp(getZ(), bounds.minZ(), bounds.maxZ()));
        int broken = ShipDamage.breakBlocksNear(ship, impact, SLAM_REACH, StarDredgerConfig.TENTACLE_BLOCKS_PER_SLAM.get(),
                StarDredgerConfig.MONSTER_DROP_BROKEN_BLOCKS.get(), this);
        level.sendParticles(ParticleTypes.SPLASH, impact.x, impact.y, impact.z, 40, 1.0, 0.3, 1.0, 0.2);
        if (broken > 0) level.playSound(null, impact.x, impact.y, impact.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.5F, 0.5F);
    }

    private void startPhase(Phase next) {
        entityData.set(PHASE, next.ordinal());
        phaseTicks = 0;
    }

    @Override
    public void banish() {
        if (phase() != Phase.SINKING) startPhase(Phase.SINKING);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || phase() == Phase.SINKING || isInvulnerableTo(source)) return false;
        hitsTaken++;
        level().playSound(null, blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.0F, 0.5F);
        if (hitsTaken >= HITS_TO_REPEL) banish();
        return true;
    }

    @Override
    public boolean isPickable() {
        return phase() != Phase.SINKING;
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        // The tentacle bends far outside its upright hitbox when it slams.
        return getBoundingBox().inflate(getBbHeight());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PHASE, Phase.RISING.ordinal());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
