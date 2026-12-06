package com.blazelow.dawnoftimeextras;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PoolBlock extends Block implements Basin {
    public static final BooleanProperty HAS_PILLAR = BooleanProperty.create("has_pillar");
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 16);

    private static final VoxelShape FLOOR = Block.box(0, 0, 0, 16, 2, 16);
    private static final VoxelShape PILLAR = Block.box(4, 2, 4, 12, 16, 12);
    private static final VoxelShape RIM_NORTH = Block.box(0, 2, 0, 16, 16, 2);
    private static final VoxelShape RIM_SOUTH = Block.box(0, 2, 14, 16, 16, 16);
    private static final VoxelShape RIM_EAST = Block.box(14, 2, 0, 16, 16, 16);
    private static final VoxelShape RIM_WEST = Block.box(0, 2, 0, 2, 16, 16);

    private final int maxLevel;
    private final int faucetLevel;

    public PoolBlock(BlockBehaviour.Properties properties) {
        this(properties, 16, 14);
    }

    protected PoolBlock(BlockBehaviour.Properties properties, int maxLevel, int faucetLevel) {
        super(properties.lightLevel(state -> 1).dynamicShape());
        this.maxLevel = maxLevel;
        this.faucetLevel = faucetLevel;
        this.registerDefaultState(this.stateDefinition.any().setValue(HAS_PILLAR, false).setValue(LEVEL, 0)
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


    @Override
    public IntegerProperty levelProperty() {
        return LEVEL;
    }

    @Override
    public int maxLevel() {
        return maxLevel;
    }

    @Override
    public int faucetLevel() {
        return faucetLevel;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HAS_PILLAR, LEVEL, StoneFancyFenceBlock.MATERIAL);
    }

    protected final boolean connected(BlockGetter level, BlockPos pos, Direction direction) {
        return level.getBlockState(pos.relative(direction)).getBlock() == this;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState();
        int level = levelAround(context.getLevel(), context.getClickedPos());
        if (level <= 0 && activatorAround(context.getLevel(), context.getClickedPos())) {
            level = 1;
            if (!context.getLevel().isClientSide()) {
                context.getLevel().scheduleTick(context.getClickedPos(), this, 5);
            }
        }
        return state.setValue(LEVEL, level);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (placer instanceof Player && !placer.isShiftKeyDown()) {
            super.setPlacedBy(level, pos, state, placer, stack);
            BlockPos below = pos.below();
            BlockState belowState = level.getBlockState(below);
            if (belowState.getBlock() == this) {
                level.setBlock(below, belowState.setValue(HAS_PILLAR, true), 10);
            }
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        if (direction.getAxis().isHorizontal()) {
            if (neighbourState.getBlock() == this) {
                state = state.setValue(LEVEL, neighbourState.getValue(LEVEL));
            }
        }
        int current = state.getValue(LEVEL);
        if (neighbourPos.getY() == pos.getY() + 1) {
            int last = current;
            if (activatorAround(level, pos) && current < maxLevel) {
                current++;
            }
            state = state.setValue(LEVEL, current);
            if (!level.isClientSide() && last != current && level instanceof Level real) {
                real.scheduleTick(pos, this, 5);
            }
        }
        return state;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        int current = state.getValue(LEVEL);
        if (activatorAround(level, pos)) {
            if (current < maxLevel) {
                level.setBlock(pos, state.setValue(LEVEL, current + 1), 10);
                if (current + 1 < maxLevel) {
                    level.scheduleTick(pos, this, 5);
                }
            }
        } else if (current - 1 >= 0) {
            level.setBlock(pos, state.setValue(LEVEL, current - 1), 10);
            if (current - 1 >= 0) {
                level.scheduleTick(pos, this, 5);
            }
        }
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult swapped = StoneSwap.use(stack, state, level, pos, player, true);
        if (swapped != null) {
            return swapped;
        }
        if (player.isCrouching()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int last = state.getValue(LEVEL);
        int next = last;
        ItemStack replacement = null;
        boolean handled = false;
        if (stack.getItem() instanceof BucketItem bucket) {
            if (stack.is(Items.WATER_BUCKET)) {
                next = maxLevel;
                if (!player.isCreative()) {
                    replacement = new ItemStack(Items.BUCKET);
                }
                handled = true;
            } else if (stack.is(Items.BUCKET)) {
                next = 0;
                if (!player.isCreative()) {
                    replacement = new ItemStack(Items.WATER_BUCKET);
                }
                handled = true;
            }
        } else if (stack.is(Items.POTION)) {
            if (PotionUtils.getPotion(stack) == Potions.WATER && last + 1 < maxLevel) {
                next = last + 1;
                if (!player.isCreative()) {
                    replacement = new ItemStack(Items.GLASS_BOTTLE);
                }
            }
            handled = true;
        } else if (stack.is(Items.GLASS_BOTTLE)) {
            if (last - 1 >= 0) {
                next = last - 1;
                if (!player.isCreative()) {
                    replacement = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
                }
            }
            handled = true;
        }
        if (!handled) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (next == last) {
            return ItemInteractionResult.CONSUME;
        }
        if (replacement != null) {
            stack.shrink(1);
            player.getInventory().add(replacement);
        }
        state = state.setValue(LEVEL, next);
        level.setBlock(pos, state, 10);
        if (next == 0) {
            removeWaterAround(state, pos, level);
        }
        return ItemInteractionResult.SUCCESS;
    }

    protected double seatFloor() {
        return -0.25;
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCrouching() && player.getMainHandItem().isEmpty() && !state.getValue(HAS_PILLAR) && !player.isPassenger()) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            if (!level.getEntitiesOfClass(SeatEntity.class, new net.minecraft.world.phys.AABB(pos)).isEmpty()) {
                return InteractionResult.CONSUME;
            }
            SeatEntity seat = new SeatEntity(DawnOfTimeExtras.SEAT, level);
            double towardX = pos.getX() + 0.5 - player.getX();
            double towardZ = pos.getZ() + 0.5 - player.getZ();
            Direction facing = Math.abs(towardX) < 0.3 && Math.abs(towardZ) < 0.3
                    ? player.getDirection() : Direction.getNearest(towardX, 0.0, towardZ);
            seat.setPos(pos.getX() + 0.5 - facing.getStepX() * 0.34, pos.getY() + seatFloor() + 0.5,
                    pos.getZ() + 0.5 - facing.getStepZ() * 0.34);
            seat.setYRot(facing.toYRot());
            seat.setHome(pos);
            level.addFreshEntity(seat);
            player.startRiding(seat, true);
            return InteractionResult.SUCCESS;
        }
        if (player.isCrouching() && player.getMainHandItem().isEmpty()) {
            level.setBlock(pos, state.setValue(HAS_PILLAR, !state.getValue(HAS_PILLAR)), 10);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = state.getValue(HAS_PILLAR) ? Shapes.or(FLOOR, PILLAR) : FLOOR;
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

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    protected static int levelAround(LevelAccessor level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        int best = 0;
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = pos.relative(direction);
                if (seen.add(next)) {
                    BlockState state = level.getBlockState(next);
                    if (state.getBlock() instanceof PoolBlock) {
                        best = Math.max(best, state.getValue(LEVEL));
                        queue.add(next);
                    }
                }
            }
        }
        return best;
    }

    protected static boolean activatorAround(LevelAccessor level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            BlockState above = level.getBlockState(pos.above());
            if (above.getBlock() instanceof WaterTrickleBase
                    && (!(above.getBlock() instanceof FaucetBlock) || above.getValue(FaucetBlock.ACTIVATED))) {
                return true;
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = pos.relative(direction);
                if (seen.add(next) && level.getBlockState(next).getBlock() instanceof PoolBlock) {
                    queue.add(next);
                }
            }
        }
        return false;
    }

    protected static void removeWaterAround(BlockState state, BlockPos start, Level level) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            BlockState current = level.getBlockState(pos);
            if (current.getBlock() instanceof PoolBlock) {
                level.setBlock(pos, current.setValue(LEVEL, 0), 10);
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = pos.relative(direction);
                if (!seen.add(next)) {
                    continue;
                }
                BlockState nextState = level.getBlockState(next);
                if (nextState.getBlock() instanceof PoolBlock) {
                    queue.add(next);
                } else if (nextState.getBlock() instanceof FaucetBlock) {
                    level.setBlock(next, nextState.setValue(FaucetBlock.ACTIVATED, false), 10);
                }
            }
        }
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
