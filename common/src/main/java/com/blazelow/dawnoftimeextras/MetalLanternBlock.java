package com.blazelow.dawnoftimeextras;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import org.dawnoftime.dawnoftime.util.VoxelShapes;

public class MetalLanternBlock extends org.dawnoftime.dawnoftime.block.templates.LanternBlock {
    public static final MapCodec<MetalLanternBlock> CODEC = simpleCodec(MetalLanternBlock::new);
    private static final Set<IronMetal> ALLOWED = Set.of(IronMetal.GOLD, IronMetal.DIAMOND);

    public MetalLanternBlock(BlockBehaviour.Properties properties) {
        super(properties, VoxelShapes.IRON_FANCY_LANTERN_SHAPES);
        this.registerDefaultState(this.defaultBlockState().setValue(MetalSwap.METAL, IronMetal.IRON));
    }

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MetalSwap.METAL);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return MetalSwap.stack(this, state, 1);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(MetalSwap.stack(this, state, 1));
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = MetalSwap.use(stack, state, level, pos, player, ALLOWED);
        return result != null ? result : super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
}
