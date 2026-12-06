package com.blazelow.dawnoftimeextras.painted;

import com.blazelow.dawnoftimeextras.ItemInteractionResult;

import com.blazelow.dawnoftimeextras.DyeableBlocks;
import com.blazelow.dawnoftimeextras.DyeablePlasteredEdge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

public class PaintedEdgeBlock extends DyeablePlasteredEdge implements EntityBlock {
    public PaintedEdgeBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return PaintedStoneBlockEntity.create(pos, state);
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        boolean blocked = DecorationCatalog.byStack(stack)
                .filter(entry -> entry.kind() == DecorationCatalog.Kind.ROUND || entry.kind() == DecorationCatalog.Kind.WAVE
                        || entry.kind() == DecorationCatalog.Kind.SPIRAL).isPresent();
        ItemInteractionResult result = blocked ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : PaintedFaces.use(stack, level, pos, player, hit);
        return result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                ? super.useItemOn(stack, state, level, pos, player, hand, hit) : result;
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        InteractionResult result = PaintedFaces.remove(level, pos, player, hit);
        return result == InteractionResult.PASS ? super.use(state, level, pos, player, InteractionHand.MAIN_HAND, hit) : result;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = new ArrayList<>(super.getDrops(state, builder));
        PaintedFaces.addDrops(drops, builder);
        return drops;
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
