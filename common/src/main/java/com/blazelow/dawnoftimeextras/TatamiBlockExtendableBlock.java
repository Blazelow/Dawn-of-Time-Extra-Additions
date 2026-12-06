package com.blazelow.dawnoftimeextras;

import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

public class TatamiBlockExtendableBlock extends Block {

    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public TatamiBlockExtendableBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(NORTH, false).setValue(SOUTH, false)
                .setValue(EAST, false).setValue(WEST, false)
                .setValue(FACING, Direction.NORTH)
                .setValue(TatamiSwap.PALE_GREEN, false));
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, SOUTH, EAST, WEST, FACING, TatamiSwap.PALE_GREEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState base = this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        return connectionsAt(base, context.getLevel(), context.getClickedPos());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);

        BlockState placed = level.getBlockState(pos);
        if (!placed.is(this)) {
            return;
        }
        for (BlockPos p : positionsWithinTwo(pos)) {
            BlockState there = level.getBlockState(p);
            if (there.is(this)) {
                refresh(level, p, there);
            }
        }
    }

    private java.util.List<BlockPos> positionsWithinTwo(BlockPos pos) {
        java.util.List<BlockPos> positions = new java.util.ArrayList<>();
        positions.add(pos);
        for (Direction d1 : Direction.Plane.HORIZONTAL) {
            BlockPos one = pos.relative(d1);
            positions.add(one);
            for (Direction d2 : Direction.Plane.HORIZONTAL) {
                positions.add(one.relative(d2));
            }
        }
        return positions;
    }

    private void refresh(LevelAccessor level, BlockPos pos, BlockState state) {
        BlockState recomputed = connectionsAt(state, level, pos);
        if (recomputed != state) {
            level.setBlock(pos, recomputed, 3);
        }
    }

    private BlockState connectionsAt(BlockState state, LevelAccessor level, BlockPos pos) {
        return state
                .setValue(NORTH, joins(state, level, pos, Direction.NORTH))
                .setValue(SOUTH, joins(state, level, pos, Direction.SOUTH))
                .setValue(EAST, joins(state, level, pos, Direction.EAST))
                .setValue(WEST, joins(state, level, pos, Direction.WEST));
    }

    private boolean joins(BlockState state, LevelAccessor level, BlockPos pos, Direction direction) {
        BlockState other = level.getBlockState(pos.relative(direction));
        return other.is(this) && other.getValue(TatamiSwap.PALE_GREEN) == state.getValue(TatamiSwap.PALE_GREEN);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        state = super.updateShape(state, direction, neighbourState, level, pos, neighbourPos);
        if (state.is(this) && direction.getAxis().isHorizontal()) {
            state = connectionsAt(state, level, pos);
        }
        return state;
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockState state) {
        return TatamiSwap.stack(this, state.getValue(TatamiSwap.PALE_GREEN));
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(TatamiSwap.stack(this, state.getValue(TatamiSwap.PALE_GREEN)));
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = TatamiSwap.use(stack, state, level, pos, player);
        return result != null ? result : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult itemResult = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (!itemResult.passes()) {
            return itemResult.result();
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}
