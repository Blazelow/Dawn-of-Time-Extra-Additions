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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.dawnoftime.dawnoftime.block.templates.ConnectedVerticalSidedBlock;

import java.util.ArrayList;
import java.util.List;

public class DyeableSerpentColumnBlock extends ConnectedVerticalSidedBlock {
    public DyeableSerpentColumnBlock(BlockBehaviour.Properties properties, VoxelShape[] shapes) {
        super(properties, shapes);
        this.registerDefaultState(this.defaultBlockState().setValue(DyeableBlocks.COLOUR, DyeColor.WHITE));
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        List<BlockPos> stack_ = new ArrayList<>();
        stack_.add(pos);
        for (BlockPos p = pos.above(); level.getBlockState(p).is(this); p = p.above()) {
            stack_.add(p);
        }
        for (BlockPos p = pos.below(); level.getBlockState(p).is(this); p = p.below()) {
            stack_.add(p);
        }
        ItemInteractionResult result = DyeableBlocks.dye(stack, level, player, stack_.toArray(new BlockPos[0]));
        return result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : result;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DyeableBlocks.COLOUR);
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
