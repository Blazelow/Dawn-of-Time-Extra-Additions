package com.blazelow.dawnoftimeextras;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class DyeableWallBlock extends WallBlock {
    public static final MapCodec<DyeableWallBlock> DYEABLE_CODEC = simpleCodec(DyeableWallBlock::new);

    public DyeableWallBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(DyeableBlocks.COLOUR, DyeColor.WHITE)
                .setValue(DyeableBlocks.PAINTED_WHITE, false));
    }

    @Override
    public MapCodec<WallBlock> codec() {
        return (MapCodec<WallBlock>) (MapCodec<?>) DYEABLE_CODEC;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = DyeableBlocks.dye(stack, level, player, pos);
        return result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                ? super.useItemOn(stack, state, level, pos, player, hand, hit) : result;
    }

    private BlockState shapeKey(BlockState state) {
        BlockState base = this.stateDefinition.any();
        return state.setValue(DyeableBlocks.COLOUR, base.getValue(DyeableBlocks.COLOUR))
                .setValue(DyeableBlocks.PAINTED_WHITE, base.getValue(DyeableBlocks.PAINTED_WHITE));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return super.getShape(shapeKey(state), level, pos, context);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return super.getCollisionShape(shapeKey(state), level, pos, context);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DyeableBlocks.COLOUR, DyeableBlocks.PAINTED_WHITE);
    }
}
