package com.blazelow.dawnoftimeextras.painted;

import com.blazelow.dawnoftimeextras.CrenelationBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class PaintedFriezeBlock extends CrenelationBlock implements EntityBlock {
    public static final MapCodec<PaintedFriezeBlock> CODEC = simpleCodec(PaintedFriezeBlock::new);

    public PaintedFriezeBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DyedBlockEntity(pos, state);
    }
}
