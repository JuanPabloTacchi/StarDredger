package com.hhunter.stardredger.powers;

import com.hhunter.stardredger.StarDredgerConfig;
import com.hhunter.stardredger.monster.Banishable;
import com.hhunter.stardredger.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Block entity of a warding lantern: burns for a while, banishing sea threats around it, then recharges.
 */
public class WardingLanternBlockEntity extends BlockEntity {
    private static final String LIT_TICKS_KEY = "lit_ticks";
    private static final String RECHARGE_TICKS_KEY = "recharge_ticks";
    private static final int BANISH_INTERVAL_TICKS = 10;

    private int litTicks;
    private int rechargeTicks;

    /**
     * Creates the block entity.
     *
     * Args:
     *     pos: Position of the lantern.
     *     state: Block state of the lantern.
     */
    public WardingLanternBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.WARDING_LANTERN.get(), pos, state);
    }

    /**
     * Lights the lantern if it is charged, or tells the player how long it still needs.
     *
     * Args:
     *     player: Player lighting the lantern.
     */
    public void tryLight(Player player) {
        if (litTicks > 0) {
            player.displayClientMessage(Component.translatable("message.stardredger.ward.already_lit"), true);
            return;
        }
        if (rechargeTicks > 0) {
            player.displayClientMessage(Component.translatable("message.stardredger.ward.recharging", (rechargeTicks + 19) / 20), true);
            return;
        }
        litTicks = StarDredgerConfig.WARD_DURATION.get();
        level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5F, 0.7F);
        syncState();
    }

    /**
     * Burns, banishes and recharges; runs every server tick.
     *
     * Args:
     *     level: Level of the lantern.
     *     pos: Position of the lantern.
     *     state: Block state of the lantern.
     *     lantern: The lantern itself.
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, WardingLanternBlockEntity lantern) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        if (lantern.litTicks > 0) {
            lantern.litTicks--;
            if (lantern.litTicks % BANISH_INTERVAL_TICKS == 0) lantern.banishAround(serverLevel);
            if (lantern.litTicks == 0) {
                lantern.rechargeTicks = StarDredgerConfig.WARD_RECHARGE.get();
                level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.5F, 0.7F);
                lantern.syncState();
            }
            lantern.setChanged();
        } else if (lantern.rechargeTicks > 0) {
            lantern.rechargeTicks--;
            if (lantern.rechargeTicks == 0) lantern.syncState();
            lantern.setChanged();
        }
    }

    private void banishAround(ServerLevel level) {
        Vec3 center = Wards.centerOf(level, this);
        double radius = StarDredgerConfig.WARD_RADIUS.get();
        AABB area = new AABB(center, center).inflate(radius);
        for (Entity entity : level.getEntitiesOfClass(Entity.class, area, e -> e instanceof Banishable)) {
            if (entity.distanceToSqr(center) <= radius * radius) ((Banishable) entity).banish();
        }
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 0.6, center.z, 3, 0.2, 0.3, 0.2, 0.02);
    }

    // Mirrors the lantern's phase in its block state, for its look and light, and in the ward registry.
    private void syncState() {
        if (level == null) return;
        BlockState state = getBlockState()
                .setValue(WardingLanternBlock.LIT, litTicks > 0)
                .setValue(WardingLanternBlock.CHARGED, litTicks == 0 && rechargeTicks == 0);
        level.setBlock(worldPosition, state, Block.UPDATE_ALL);
        Wards.update(this, litTicks > 0);
        setChanged();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) Wards.update(this, litTicks > 0);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        Wards.update(this, false);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        Wards.update(this, false);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(LIT_TICKS_KEY, litTicks);
        tag.putInt(RECHARGE_TICKS_KEY, rechargeTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        litTicks = tag.getInt(LIT_TICKS_KEY);
        rechargeTicks = tag.getInt(RECHARGE_TICKS_KEY);
    }
}
