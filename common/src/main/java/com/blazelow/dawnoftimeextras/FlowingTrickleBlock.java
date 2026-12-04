package com.blazelow.dawnoftimeextras;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FlowingTrickleBlock extends WaterTrickleBase {
    public static final MapCodec<FlowingTrickleBlock> CODEC = simpleCodec(FlowingTrickleBlock::new);
    public static final BooleanProperty NORTH = BooleanProperty.create("north_trickle");
    public static final BooleanProperty EAST = BooleanProperty.create("east_trickle");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south_trickle");
    public static final BooleanProperty WEST = BooleanProperty.create("west_trickle");
    public static final BooleanProperty CENTER = BooleanProperty.create("center_trickle");
    private static final BooleanProperty[] FLAGS = {NORTH, EAST, SOUTH, WEST, CENTER};

    public FlowingTrickleBlock(BlockBehaviour.Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any().setValue(UNSTABLE, true).setValue(END, WaterEnd.FADE);
        for (BooleanProperty flag : FLAGS) {
            state = state.setValue(flag, false);
        }
        this.registerDefaultState(state);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, CENTER, UNSTABLE, END);
    }

    @Override
    public boolean[] output(BlockState state) {
        return new boolean[]{state.getValue(NORTH), state.getValue(EAST), state.getValue(SOUTH), state.getValue(WEST),
                state.getValue(CENTER)};
    }

    @Override
    protected BlockState inherit(BlockState current, BlockState above) {
        boolean[] trickles = ((WaterTrickleBase) above.getBlock()).output(above);
        BlockState updated = current;
        for (int i = 0; i < FLAGS.length; i++) {
            if (current.getValue(FLAGS[i]) != trickles[i]) {
                updated = updated.setValue(FLAGS[i], trickles[i]).setValue(UNSTABLE, true);
            }
        }
        return updated;
    }

    @Override
    protected BlockState flowing(boolean[] trickles) {
        BlockState state = this.defaultBlockState();
        for (int i = 0; i < FLAGS.length; i++) {
            state = state.setValue(FLAGS[i], trickles[i]);
        }
        return state;
    }

    @Override
    protected BlockState updateTrickle(Level level, BlockState current, BlockPos bottomPos, BlockState bottomState, BlockState aboveState) {
        current = super.updateTrickle(level, current, bottomPos, bottomState, aboveState);
        boolean any = false;
        for (BooleanProperty flag : FLAGS) {
            if (current.getValue(flag)) {
                any = true;
                break;
            }
        }
        if (!any) {
            return Blocks.AIR.defaultBlockState();
        }
        return Block.isFaceFull(bottomState.getCollisionShape(level, bottomPos), Direction.UP)
                ? Blocks.WATER.defaultBlockState() : current;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        if (direction == Direction.UP && !(neighbourState.getBlock() instanceof WaterTrickleBase)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbourState, level, pos, neighbourPos);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return true;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }
}
