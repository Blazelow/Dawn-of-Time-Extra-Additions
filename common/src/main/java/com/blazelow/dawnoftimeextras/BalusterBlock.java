package com.blazelow.dawnoftimeextras;

import net.minecraft.world.InteractionResult;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Predicate;

public class BalusterBlock extends CorneringBlock {

    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        SHAPES.put(Direction.SOUTH, Block.box(0, 0, 8, 16, 16, 16));
        SHAPES.put(Direction.NORTH, Block.box(0, 0, 0, 16, 16, 8));
        SHAPES.put(Direction.EAST, Block.box(8, 0, 0, 16, 16, 16));
        SHAPES.put(Direction.WEST, Block.box(0, 0, 0, 8, 16, 16));
    }

    private static final Predicate<BlockState> KIN = state -> state.getBlock() instanceof BalusterBlock;

    public BalusterBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(StoneFancyFenceBlock.MATERIAL, FenceMaterial.STONE));
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(StoneFancyFenceBlock.MATERIAL);
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockState state) {
        return StoneSwap.stack(this, state, 1);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(StoneSwap.stack(this, state, 1));
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = StoneSwap.use(stack, state, level, pos, player, true);
        return result != null ? result : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }


    @Override
    protected VoxelShape sideShape(BlockState state, Direction side) {
        return SHAPES.get(side);
    }

    @Override
    protected Predicate<BlockState> kin() {
        return KIN;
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
