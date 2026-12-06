package com.blazelow.dawnoftimeextras;

import net.minecraft.world.InteractionResult;
import java.util.List;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class FireplaceBlock
        extends org.dawnoftime.dawnoftime.block.templates.ConnectedVerticalSidedPlanFireplaceBlock {

    public FireplaceBlock(BlockBehaviour.Properties properties) {
        this(properties, FenceMaterial.STONE);
    }

    public FireplaceBlock(BlockBehaviour.Properties properties, FenceMaterial material) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(StoneFancyFenceBlock.MATERIAL, material));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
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
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockState result = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (direction == Direction.DOWN
                && neighborState.getBlock() instanceof org.dawnoftime.dawnoftime.block.templates.ConnectedVerticalSidedPlanFireplaceBlock
                && result.getBlock() instanceof org.dawnoftime.dawnoftime.block.templates.ConnectedVerticalSidedPlanFireplaceBlock
                && neighborState.hasProperty(BlockStateProperties.LIT)
                && result.hasProperty(BlockStateProperties.LIT)
                && result.getValue(BlockStateProperties.LIT) != neighborState.getValue(BlockStateProperties.LIT)) {
            result = result.setValue(BlockStateProperties.LIT, neighborState.getValue(BlockStateProperties.LIT));
        }
        return result;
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
