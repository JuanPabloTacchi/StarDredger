package com.hhunter.stardredger.hallucination;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.monster.Banishable;
import com.hhunter.stardredger.monster.ShipDamage;
import com.hhunter.stardredger.monster.ShipTargets;
import com.hhunter.stardredger.registry.ModEntityTypes;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Hallucinated rock rising from the sea ahead of a maddened player's ship.
 *
 * Exists on the server so it can damage the ship, but is only sent to the hallucinating player:
 * nobody else sees it. Breaks ship blocks when that player's ship runs into it, then shatters.
 * Never saved; fades after a while or when the player is gone.
 *
 * Atributes:
 *     target: UUID of the only player who sees the rock and whose ship it can damage.
 */
public class PhantomRockEntity extends Entity implements Banishable {
    private static final int LIFETIME_TICKS = 600;
    private static final double MAX_TARGET_DISTANCE = 96.0;

    private UUID target;

    /**
     * Creates the rock; used by the entity type on both sides.
     *
     * Args:
     *     entityType: Registered type of the rock.
     *     level: Level the rock is in.
     */
    public PhantomRockEntity(EntityType<? extends PhantomRockEntity> entityType, Level level) {
        super(entityType, level);
        noPhysics = true;
    }

    /**
     * Creates a rock that only one player sees.
     *
     * Args:
     *     level: Level to place the rock in.
     *     target: Hallucinating player.
     *     pos: Bottom center of the rock.
     *
     * Returns:
     *     The rock, not yet added to the level.
     */
    public static PhantomRockEntity create(ServerLevel level, ServerPlayer target, Vec3 pos) {
        PhantomRockEntity rock = new PhantomRockEntity(ModEntityTypes.PHANTOM_ROCK.get(), level);
        rock.target = target.getUUID();
        rock.moveTo(pos.x, pos.y, pos.z, level.random.nextFloat() * 360.0F, 0.0F);
        return rock;
    }

    /**
     * Args:
     *     player: Player to check.
     *
     * Returns:
     *     True if the rock belongs to that player's hallucinations.
     */
    public boolean isTarget(Player player) {
        return player.getUUID().equals(target);
    }

    @Override
    public boolean broadcastToPlayer(ServerPlayer player) {
        return isTarget(player);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;

        Player player = target == null ? null : level.getPlayerByUUID(target);
        boolean expired = tickCount > LIFETIME_TICKS || player == null || !player.isAlive()
                || player.distanceToSqr(this) > MAX_TARGET_DISTANCE * MAX_TARGET_DISTANCE;
        if (expired) {
            discard();
            return;
        }

        SubLevel ship = ShipTargets.huntableShipOf(player);
        if (ship == null || !ship.boundingBox().intersects(getBoundingBox())) return;

        int reach = (int) Math.ceil(getBbWidth() / 2.0) + 1;
        int broken = ShipDamage.breakBlocksNear(ship, getBoundingBox().getCenter(), reach,
                StarDredgerConfig.ROCK_BLOCKS_PER_HIT.get(), StarDredgerConfig.MONSTER_DROP_BROKEN_BLOCKS.get(), this);
        if (broken > 0 && player instanceof ServerPlayer serverPlayer) shatter(level, serverPlayer);
    }

    // The rock bursts apart; only its player sees and hears it.
    private void shatter(ServerLevel level, ServerPlayer player) {
        Vec3 center = getBoundingBox().getCenter();
        level.sendParticles(player, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), true,
                center.x, center.y, center.z, 60, getBbWidth() / 2, getBbHeight() / 2, getBbWidth() / 2, 0.2);
        player.playNotifySound(SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.5F, 0.6F);
        discard();
    }

    // Crumbles into dust; only its player sees it.
    @Override
    public void banish() {
        if (level() instanceof ServerLevel level && target != null && level.getPlayerByUUID(target) instanceof ServerPlayer player) {
            Vec3 center = getBoundingBox().getCenter();
            level.sendParticles(player, ParticleTypes.CLOUD, true, center.x, center.y, center.z, 30,
                    getBbWidth() / 2, getBbHeight() / 2, getBbWidth() / 2, 0.02);
        }
        discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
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
