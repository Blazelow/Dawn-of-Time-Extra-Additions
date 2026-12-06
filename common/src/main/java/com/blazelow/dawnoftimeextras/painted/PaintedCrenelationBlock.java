package com.blazelow.dawnoftimeextras.painted;

import com.blazelow.dawnoftimeextras.CrenelationBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class PaintedCrenelationBlock extends CrenelationBlock implements EntityBlock {

    public PaintedCrenelationBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }


    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DyedBlockEntity(pos, state);
    }
}
