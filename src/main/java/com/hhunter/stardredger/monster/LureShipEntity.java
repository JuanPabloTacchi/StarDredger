package com.hhunter.stardredger.monster;

import com.hhunter.stardredger.StarDredgerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
 * Fishing boat that is not a boat: the glowing lure of an abyssal angler lurking beneath it. Drawn
 * by madness, it idles far away looking like any trawler; when a player's ship comes close the
 * angler surfaces jaws first and rams the ship. Cannot be harmed by normal means.
 */
public class LureShipEntity extends Monster implements Banishable {
    private static final EntityDataAccessor<Boolean> REVEALED = SynchedEntityData.defineId(LureShipEntity.class, EntityDataSerializers.BOOLEAN);

    // Blocks per tick at full speed.
    private static final double GLIDE_SPEED = 0.35;
    private static final float MAX_TURN_PER_TICK = 6.0F;
    // How deep the hull sits in the water.
    private static final double DRAFT = 0.3;
    // Fraction of the angler's surfacing done per tick on the client.
    private static final float REVEAL_SPEED = 0.04F;

    private final ShipHunterRetreat retreat = new ShipHunterRetreat();
    private RamShipGoal ramGoal;
    private Vec3 glideTarget;
    private double glideSpeed;
    private float reveal;
    private float revealO;

    /**
     * Creates the lure ship.
     *
     * Args:
     *     entityType: Registered type of the lure ship.
     *     level: Level the lure ship is in.
     */
    public LureShipEntity(EntityType<? extends LureShipEntity> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
        noPhysics = true;
    }

    /**
     * Returns:
     *     Attributes of the lure ship.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.FOLLOW_RANGE, 96.0);
    }

    /**
     * Returns:
     *     True while the angler has surfaced to hunt a ship.
     */
    public boolean isRevealed() {
        return entityData.get(REVEALED);
    }

    /**
     * How far the angler has surfaced, eased towards the synced state on the client.
     *
     * Args:
     *     partialTick: Fraction of the current tick.
     *
     * Returns:
     *     0 while hidden deep below, 1 when fully surfaced.
     */
    public float revealProgress(float partialTick) {
        return Mth.lerp(partialTick, revealO, reveal);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(REVEALED, false);
    }

    @Override
    protected void registerGoals() {
        ShipHunterMovement glide = new ShipHunterMovement() {
            @Override
            public void moveTowards(Vec3 aim, double speed) {
                glideTarget = aim;
                glideSpeed = GLIDE_SPEED * speed;
            }

            @Override
            public void stop() {
                glideTarget = null;
            }
        };
        ramGoal = new RamShipGoal(this, glide, StarDredgerConfig.LURE_SHIP_ENGAGE_RANGE::get,
                StarDredgerConfig.MONSTER_BLOCKS_PER_HIT::get, 1.0);
        goalSelector.addGoal(1, ramGoal);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            revealO = reveal;
            reveal = Mth.approach(reveal, isRevealed() ? 1.0F : 0.0F, REVEAL_SPEED);
            return;
        }
        glide();

        boolean hunting = ramGoal != null && ramGoal.isHunting();
        if (hunting != isRevealed()) {
            entityData.set(REVEALED, hunting);
            if (hunting) {
                level().playSound(null, blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 3.0F, 0.5F);
            }
        }
    }

    // Turns towards the target and sails forward, riding the water surface.
    private void glide() {
        float yaw = getYRot();
        double step = 0.0;
        if (glideTarget != null) {
            double dx = glideTarget.x - getX();
            double dz = glideTarget.z - getZ();
            float targetYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            yaw = Mth.approachDegrees(yaw, targetYaw, MAX_TURN_PER_TICK);
            step = Math.min(glideSpeed, Math.sqrt(dx * dx + dz * dz));
        } else {
            Player watched = ShipTargets.closestPlayerOnShip(this, StarDredgerConfig.MONSTER_GIVE_UP_DISTANCE.get());
            if (watched != null) {
                float towardsPlayer = (float) (Mth.atan2(watched.getZ() - getZ(), watched.getX() - getX()) * Mth.RAD_TO_DEG) - 90.0F;
                yaw = Mth.approachDegrees(yaw, towardsPlayer, MAX_TURN_PER_TICK / 4);
            }
        }

        double radians = Math.toRadians(yaw);
        double x = getX() - Math.sin(radians) * step;
        double z = getZ() + Math.cos(radians) * step;
        setPos(x, surfaceY(x, z), z);
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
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

    @Override
    protected void customServerAiStep() {
        if (tickCount % ShipHunterRetreat.CHECK_INTERVAL_TICKS == 0 && retreat.shouldLeave(this)) banish();
    }

    // The angler drags its lure under: a churn of bubbles, then everything is gone.
    @Override
    public void banish() {
        if (level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, getX(), getY(), getZ(), 60,
                    getBbWidth() / 2, 0.5, getBbWidth() / 2, 0.1);
            level.playSound(null, blockPosition(), SoundEvents.ELDER_GUARDIAN_HURT, SoundSource.HOSTILE, 2.0F, 0.4F);
        }
        discard();
    }

    @Override
    public void travel(Vec3 travelVector) {
        // Movement is driven by glide(); vanilla physics would sink or push it.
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
    protected SoundEvent getAmbientSound() {
        // Disguised as a trawler: an idle ship's bell, until the angler shows itself.
        return isRevealed() ? SoundEvents.ELDER_GUARDIAN_AMBIENT : SoundEvents.BELL_BLOCK;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected float getSoundVolume() {
        return 2.0F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ELDER_GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ELDER_GUARDIAN_DEATH;
    }
}
