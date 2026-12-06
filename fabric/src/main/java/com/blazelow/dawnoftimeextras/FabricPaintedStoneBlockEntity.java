package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.PaintedStoneBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

public class FabricPaintedStoneBlockEntity extends PaintedStoneBlockEntity {
    public FabricPaintedStoneBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public Object getRenderData() {
        return Map.copyOf(decorations());
    }
}
