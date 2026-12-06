package com.blazelow.dawnoftimeextras;

import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Predicate;

public class ColumnBlock extends Block {

    public static final EnumProperty<VerticalConnection> VERTICAL_CONNECTION =
            EnumProperty.create("vertical_connection", VerticalConnection.class);

    private static final VoxelShape SHAFT = Block.box(3, 0, 3, 13, 16, 13);
    private static final VoxelShape FLARED = Block.box(1, 0, 1, 15, 16, 15);

    private final Predicate<BlockState> kin = state -> state.is(this);

    public ColumnBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(VERTICAL_CONNECTION, VerticalConnection.NONE));
    }


    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VERTICAL_CONNECTION);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(VERTICAL_CONNECTION) == VerticalConnection.BOTH ? SHAFT : FLARED;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(VERTICAL_CONNECTION, connectionAt(context.getLevel(), context.getClickedPos()));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        if (direction.getAxis().isVertical()) {
            return state.setValue(VERTICAL_CONNECTION, connectionAt(level, pos));
        }
        return super.updateShape(state, direction, neighbourState, level, pos, neighbourPos);
    }

    private VerticalConnection connectionAt(BlockGetter level, BlockPos pos) {
        return VerticalConnection.of(kin.test(level.getBlockState(pos.above())),
                                     kin.test(level.getBlockState(pos.below())));
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                            Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            return ColumnGrowth.shrink(level, pos, player,
                    state.getValue(VERTICAL_CONNECTION) != VerticalConnection.NONE, kin);
        }
        return ColumnGrowth.grow(this, level, pos, player, this.defaultBlockState(), kin);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult plain = useWithoutItem(state, level, pos, player, hit);
        if (plain != InteractionResult.PASS) {
            return plain;
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}
