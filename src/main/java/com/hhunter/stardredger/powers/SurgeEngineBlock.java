package com.hhunter.stardredger.powers;

import com.hhunter.stardredger.registry.ModBlockEntityTypes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Surge engine: right-click, or use the surge key from anywhere on the ship, to push the ship
 * forward for a few seconds at the cost of madness.
 */
public class SurgeEngineBlock extends BaseEntityBlock {
    public static final MapCodec<SurgeEngineBlock> CODEC = simpleCodec(SurgeEngineBlock::new);

    /**
     * Creates the block.
     *
     * Args:
     *     properties: Block behaviour properties.
     */
    public SurgeEngineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SurgeEngineBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntityTypes.SURGE_ENGINE.get(), SurgeEngineBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof SurgeEngineBlockEntity engine && player instanceof ServerPlayer serverPlayer) {
            engine.tryFire(serverPlayer);
        }
        return InteractionResult.CONSUME;
    }
}
