package com.hhunter.stardredger.economy;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Ship block that survives several hits from monsters, ghost ships and rocks before breaking.
 * Only sold by the Deep Angler. Drops itself only while undamaged.
 *
 * Atributes:
 *     INTEGRITY: Hits left before the block breaks; shared range, each block uses up to its own maximum.
 *     MAX_SUPPORTED_INTEGRITY: Highest integrity any reinforced block can have.
 */
public class ReinforcedBlock extends Block {
    public static final int MAX_SUPPORTED_INTEGRITY = 6;
    public static final IntegerProperty INTEGRITY = IntegerProperty.create("integrity", 1, MAX_SUPPORTED_INTEGRITY);

    private final int maxIntegrity;

    /**
     * Creates the block.
     *
     * Args:
     *     properties: Block behaviour properties.
     *     maxIntegrity: Hits the block takes before breaking, up to MAX_SUPPORTED_INTEGRITY.
     */
    public ReinforcedBlock(Properties properties, int maxIntegrity) {
        super(properties);
        this.maxIntegrity = maxIntegrity;
        registerDefaultState(stateDefinition.any().setValue(INTEGRITY, maxIntegrity));
    }

    /**
     * Returns:
     *     Hits the block takes when undamaged.
     */
    public int maxIntegrity() {
        return maxIntegrity;
    }

    /**
     * Takes a hit: loses one integrity, or tells the caller to break it on the last one.
     *
     * Args:
     *     level: Level of the block.
     *     pos: Position of the block.
     *     state: Current state of the block.
     *
     * Returns:
     *     True if the block absorbed the hit and still stands, false if the hit should break it.
     */
    public boolean absorbHit(Level level, BlockPos pos, BlockState state) {
        int integrity = state.getValue(INTEGRITY);
        if (integrity <= 1) return false;
        level.setBlock(pos, state.setValue(INTEGRITY, integrity - 1), Block.UPDATE_ALL);
        // Break particles and sound, without breaking it.
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
        return true;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(INTEGRITY);
    }
}
