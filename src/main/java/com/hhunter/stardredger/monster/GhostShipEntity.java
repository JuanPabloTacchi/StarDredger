package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Ghost ship: a rare night sighting of an old sailing ship drifting in the distance. It never
 * attacks; when anyone comes close it fades away, and it is gone by morning anyway.
 * Cannot be harmed by normal means.
 */
public class GhostShipEntity extends Monster implements Banishable {
    // Blocks per tick.
    private static final double DRIFT_SPEED = 0.06;
    // How deep the hull sits in the water.
    private static final double DRAFT = 0.3;
    private static final int LIFETIME_TICKS = 6000;

    /**
     * Creates the ghost ship.
     *
     * Args:
     *     entityType: Registered type of the ghost ship.
     *     level: Level the ghost ship is in.
     */
    public GhostShipEntity(EntityType<? extends GhostShipEntity> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
        noPhysics = true;
    }

    /**
     * Creates a ghost ship drifting along a heading.
     *
     * Args:
     *     level: Level of the sighting.
     *     pos: Position on the water surface.
     *     yaw: Heading it drifts towards, in degrees.
     *
     * Returns:
     *     The ghost ship, not yet added to the level.
     */
    public static GhostShipEntity create(ServerLevel level, Vec3 pos, float yaw) {
        GhostShipEntity ship = new GhostShipEntity(ModEntityTypes.GHOST_SHIP.get(), level);
        ship.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
        ship.yBodyRot = yaw;
        ship.yHeadRot = yaw;
        return ship;
    }

    /**
     * Returns:
     *     Attributes of the ghost ship.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0);
    }

    @Override
    protected void registerGoals() {
        // No goals: it only drifts, and vanishes when approached.
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            spawnGhostlyParticles();
            return;
        }
        drift();
    }

    private void drift() {
        double radians = Math.toRadians(getYRot());
        double x = getX() - Math.sin(radians) * DRIFT_SPEED;
        double z = getZ() + Math.cos(radians) * DRIFT_SPEED;
        setPos(x, surfaceY(x, z), z);
        yBodyRot = getYRot();
        yHeadRot = getYRot();
    }

    // Rides the water surface; keeps its height over land or unloaded chunks.
    private double surfaceY(double x, double z) {
        int blockX = Mth.floor(x);
        int blockZ = Mth.floor(z);
        if (!level().hasChunkAt(new BlockPos(blockX, 0, blockZ))) return getY();
        BlockPos surface = new BlockPos(blockX, level().getHeight(Heightmap.Types.WORLD_SURFACE, blockX, blockZ) - 1, blockZ);
        if (!level().getFluidState(surface).is(FluidTags.WATER)) return getY();
        return surface.getY() + 1 - DRAFT;
    }

    private void spawnGhostlyParticles() {
        if (random.nextInt(4) != 0) return;
        double x = getX() + (random.nextDouble() - 0.5) * getBbWidth();
        double z = getZ() + (random.nextDouble() - 0.5) * getBbWidth();
        level().addParticle(ParticleTypes.SOUL, x, getY() + random.nextDouble() * getBbHeight(), z, 0, 0.03, 0);
    }

    @Override
    protected void customServerAiStep() {
        if (tickCount % 10 != 0) return;
        double vanishDistance = StarDredgerConfig.GHOST_SHIP_VANISH_DISTANCE.get();
        Player near = level().getNearestPlayer(this, vanishDistance);
        boolean approached = near != null && !near.isSpectator();
        if (approached || level().isDay() || tickCount > LIFETIME_TICKS) banish();
    }

    // Dissolves into wandering souls, then the ghost ship is gone.
    @Override
    public void banish() {
        if (level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SOUL, getX(), getY() + getBbHeight() / 2, getZ(), 50,
                    getBbWidth() / 2, getBbHeight() / 2, getBbWidth() / 2, 0.05);
            level.playSound(null, blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.HOSTILE, 2.0F, 0.5F);
        }
        discard();
    }

    @Override
    public void travel(Vec3 travelVector) {
        // Movement is driven by drift(); vanilla physics would sink or push it.
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BELL_RESONATE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected float getSoundVolume() {
        return 2.0F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SOUL_ESCAPE.value();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SOUL_ESCAPE.value();
    }
}
