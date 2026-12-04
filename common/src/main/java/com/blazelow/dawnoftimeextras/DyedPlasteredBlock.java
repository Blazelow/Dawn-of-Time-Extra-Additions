package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.DyedBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.dawnoftime.dawnoftime.block.templates.BlockDoT;

public class DyedPlasteredBlock extends BlockDoT implements EntityBlock {
    public static final MapCodec<DyedPlasteredBlock> CODEC = simpleCodec(DyedPlasteredBlock::new);

    public DyedPlasteredBlock(BlockBehaviour.Properties properties) {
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
