package com.blazelow.dawnoftimeextras;

import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.BlockHitResult;


public class DyeablePlasteredStairs extends StairBlock {
    public DyeablePlasteredStairs(BlockState base, BlockBehaviour.Properties properties) {
        super(base, properties);
        this.registerDefaultState(this.defaultBlockState().setValue(DyeableBlocks.COLOUR, DyeColor.WHITE)
                .setValue(DyeableBlocks.PAINTED_WHITE, false));
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = DyeableBlocks.dye(stack, level, player, pos);
        return result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : result;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DyeableBlocks.COLOUR, DyeableBlocks.PAINTED_WHITE);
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
