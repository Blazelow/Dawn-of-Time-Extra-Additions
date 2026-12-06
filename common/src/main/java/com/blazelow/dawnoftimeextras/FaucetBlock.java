package com.blazelow.dawnoftimeextras;

import java.util.List;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FaucetBlock extends WaterTrickleBase {
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty ACTIVATED = BooleanProperty.create("activated");

    private static final VoxelShape TAP_NORTH = Block.box(5.5, 12, 0, 10.5, 15, 3);
    private static final VoxelShape TAP_EAST = Block.box(13, 12, 5.5, 16, 15, 10.5);
    private static final VoxelShape TAP_SOUTH = Block.box(5.5, 12, 13, 10.5, 15, 16);
    private static final VoxelShape TAP_WEST = Block.box(0, 12, 5.5, 3, 15, 10.5);

    public FaucetBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false)
                .setValue(WEST, false).setValue(ACTIVATED, false).setValue(UNSTABLE, true).setValue(END, WaterEnd.FADE)
                .setValue(StoneFancyFenceBlock.MATERIAL, FenceMaterial.STONE));
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockState state) {
        return StoneSwap.stack(this, state, 1);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(StoneSwap.stack(this, state, 1));
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = StoneSwap.use(stack, state, level, pos, player, true);
        return result != null ? result : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, ACTIVATED, UNSTABLE, END, StoneFancyFenceBlock.MATERIAL);
    }

    private static BooleanProperty side(Direction direction) {
        return switch (direction) {
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> NORTH;
        };
    }

    @Override
    public boolean[] output(BlockState state) {
        if (!state.getValue(ACTIVATED)) {
            return new boolean[5];
        }
        return new boolean[]{state.getValue(NORTH), state.getValue(EAST), state.getValue(SOUTH), state.getValue(WEST), false};
    }

    @Override
    protected BlockState inherit(BlockState current, BlockState above) {
        return current;
    }

    @Override
    protected BlockState flowing(boolean[] trickles) {
        return DawnOfTimeExtras.TRICKLE.defaultBlockState()
                .setValue(FlowingTrickleBlock.NORTH, trickles[0]).setValue(FlowingTrickleBlock.EAST, trickles[1])
                .setValue(FlowingTrickleBlock.SOUTH, trickles[2]).setValue(FlowingTrickleBlock.WEST, trickles[3])
                .setValue(FlowingTrickleBlock.CENTER, trickles[4]);
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return !context.isSecondaryUseActive() && context.getItemInHand().is(this.asItem());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState current = context.getLevel().getBlockState(context.getClickedPos());
        BlockState state = current.is(this) ? current : this.defaultBlockState();
        Vec3 hit = context.getClickLocation();
        double x = hit.x - context.getClickedPos().getX() - 0.5;
        double z = hit.z - context.getClickedPos().getZ() - 0.5;
        Direction target = Math.abs(x) > Math.abs(z) ? (x > 0 ? Direction.EAST : Direction.WEST)
                : (z > 0 ? Direction.SOUTH : Direction.NORTH);
        return state.setValue(side(target), true);
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            level.playSound(player, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, 0.6F);
            level.playSound(player, pos, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.3F, 1.0F);
        }
        boolean activated = !state.getValue(ACTIVATED);
        state = state.setValue(ACTIVATED, activated);
        if (activated) {
            state = state.setValue(UNSTABLE, true);
        }
        level.setBlock(pos, state, 10);
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        BlockState result = super.updateShape(state, direction, neighbourState, level, pos, neighbourPos);
        boolean last = result.getValue(ACTIVATED);
        if (direction.getAxis().isHorizontal() && result.getValue(side(direction)) && neighbourState.getBlock() instanceof PoolBlock pool) {
            result = result.setValue(ACTIVATED, neighbourState.getValue(PoolBlock.LEVEL) >= pool.faucetLevel());
        } else if (direction == Direction.DOWN && result.getValue(ACTIVATED)) {
            result = result.setValue(UNSTABLE, !(neighbourState.getBlock() instanceof WaterTrickleBase));
        }
        if (level.isClientSide() && result.getValue(ACTIVATED) && !last) {
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, 0.6F);
            level.playSound(null, pos, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.3F, 1.0F);
        }
        if (!result.getValue(NORTH) && !result.getValue(EAST) && !result.getValue(SOUTH) && !result.getValue(WEST)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (!level.isClientSide() && result.getValue(ACTIVATED) != last) {
            level.scheduleTick(pos, this, 5);
        }
        return result;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean n = state.getValue(NORTH);
        boolean e = state.getValue(EAST);
        boolean s = state.getValue(SOUTH);
        boolean w = state.getValue(WEST);
        if (!n && !e && !s && !w) {
            return Shapes.block();
        }
        VoxelShape shape = Shapes.empty();
        if (n) {
            shape = Shapes.or(shape, TAP_NORTH);
        }
        if (e) {
            shape = Shapes.or(shape, TAP_EAST);
        }
        if (s) {
            shape = Shapes.or(shape, TAP_SOUTH);
        }
        if (w) {
            shape = Shapes.or(shape, TAP_WEST);
        }
        return shape;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState result = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            result = result.setValue(side(rotation.rotate(direction)), state.getValue(side(direction)));
        }
        return result;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState result = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            result = result.setValue(side(mirror.mirror(direction)), state.getValue(side(direction)));
        }
        return result;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult itemResult = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (!itemResult.passes()) {
            return itemResult.result();
        }
        InteractionResult plain = useWithoutItem(state, level, pos, player, hit);
        if (plain != InteractionResult.PASS) {
            return plain;
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}
