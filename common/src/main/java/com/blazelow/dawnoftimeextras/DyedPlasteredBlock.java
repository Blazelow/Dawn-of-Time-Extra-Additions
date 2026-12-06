package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.DyedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.dawnoftime.dawnoftime.block.templates.BlockDoT;

public class DyedPlasteredBlock extends BlockDoT implements EntityBlock {

    public DyedPlasteredBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }


    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DyedBlockEntity(pos, state);
    }
}
