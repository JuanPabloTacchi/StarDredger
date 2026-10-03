package com.hhunter.stardredger.powers;

import com.hhunter.stardredger.registry.ModBlockEntityTypes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Warding lantern: right-click when charged to banish sea threats around it for a while. Works on
 * ships and on land; recharges on its own after burning out.
 *
 * Atributes:
 *     LIT: Whether the lantern is burning.
 *     CHARGED: Whether the lantern is ready to be lit.
 */
public class WardingLanternBlock extends BaseEntityBlock {
    public static final MapCodec<WardingLanternBlock> CODEC = simpleCodec(WardingLanternBlock::new);
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    public static final BooleanProperty CHARGED = BooleanProperty.create("charged");

    /**
     * Creates the block.
     *
     * Args:
     *     properties: Block behaviour properties.
     */
    public WardingLanternBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false).setValue(CHARGED, true));
    }

    /**
     * Light level of the lantern in each phase.
     *
     * Args:
     *     state: Block state of the lantern.
     *
     * Returns:
     *     15 while burning, 7 when charged, 0 while recharging.
     */
    public static int lightLevel(BlockState state) {
        if (state.getValue(LIT)) return 15;
        return state.getValue(CHARGED) ? 7 : 0;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, CHARGED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WardingLanternBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntityTypes.WARDING_LANTERN.get(), WardingLanternBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof WardingLanternBlockEntity lantern) lantern.tryLight(player);
        return InteractionResult.CONSUME;
    }
}
