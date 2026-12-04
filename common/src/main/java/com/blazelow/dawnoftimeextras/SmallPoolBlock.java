package com.blazelow.dawnoftimeextras;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SmallPoolBlock extends PoolBlock {
    public static final MapCodec<SmallPoolBlock> CODEC = simpleCodec(SmallPoolBlock::new);
    public static final BooleanProperty BOTTOM = BlockStateProperties.BOTTOM;

    private static final VoxelShape FLOOR = Block.box(0, 8, 0, 16, 10, 16);
    private static final VoxelShape BASE = Block.box(4, 0, 4, 12, 8, 12);
    private static final VoxelShape PILLAR = Block.box(4, 10, 4, 12, 16, 12);
    private static final VoxelShape RIM_NORTH = Block.box(0, 10, 0, 16, 16, 2);
    private static final VoxelShape RIM_SOUTH = Block.box(0, 10, 14, 16, 16, 16);
    private static final VoxelShape RIM_EAST = Block.box(14, 10, 0, 16, 16, 16);
    private static final VoxelShape RIM_WEST = Block.box(0, 10, 0, 2, 16, 16);

    public SmallPoolBlock(BlockBehaviour.Properties properties) {
        super(properties, 6, 4);
        this.registerDefaultState(this.defaultBlockState().setValue(BOTTOM, true));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BOTTOM);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        BlockPos belowPos = context.getClickedPos().below();
        BlockState below = context.getLevel().getBlockState(belowPos);
        if (below.getBlock() instanceof PoolBlock) {
            context.getLevel().setBlock(belowPos, below.setValue(HAS_PILLAR, true), 2);
            return state;
        }
        if (!Block.canSupportCenter(context.getLevel(), belowPos, Direction.UP)) {
            return state.setValue(BOTTOM, false);
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        state = super.updateShape(state, direction, neighbourState, level, pos, neighbourPos);
        if (direction == Direction.DOWN) {
            state = state.setValue(BOTTOM, Block.canSupportCenter(level, neighbourPos, Direction.UP));
        }
        return state;
    }

    @Override
    protected double seatFloor() {
        return 0.25;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = state.getValue(BOTTOM) ? Shapes.or(FLOOR, BASE) : FLOOR;
        if (state.getValue(HAS_PILLAR)) {
            shape = Shapes.or(shape, PILLAR);
        }
        if (!connected(level, pos, Direction.NORTH)) {
            shape = Shapes.or(shape, RIM_NORTH);
        }
        if (!connected(level, pos, Direction.SOUTH)) {
            shape = Shapes.or(shape, RIM_SOUTH);
        }
        if (!connected(level, pos, Direction.EAST)) {
            shape = Shapes.or(shape, RIM_EAST);
        }
        if (!connected(level, pos, Direction.WEST)) {
            shape = Shapes.or(shape, RIM_WEST);
        }
        return shape;
    }
}
