package com.blazelow.dawnoftimeextras;

import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.dawnoftime.dawnoftime.block.roman.BirchCouchBlock;

import java.util.List;

public class WoodCouchBlock extends BirchCouchBlock {
    public static final EnumProperty<CouchWood> WOOD = EnumProperty.create("wood", CouchWood.class);

    public WoodCouchBlock(BlockBehaviour.Properties properties, float pixelsYOffset, VoxelShape[] shapes) {
        super(properties, pixelsYOffset, shapes);
        this.registerDefaultState(this.defaultBlockState().setValue(WOOD, CouchWood.BIRCH));
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WOOD);
    }

    public ItemStack stackOf(CouchWood wood) {
        ItemStack stack = new ItemStack(this);
        ItemData.setState(stack, WOOD, wood);
        ItemData.setModel(stack, wood.ordinal() + 1);
        return stack;
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockState state) {
        return stackOf(state.getValue(WOOD));
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(stackOf(state.getValue(WOOD)));
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        CouchWood wood = CouchWood.of(stack);
        if (wood == null || wood == state.getValue(WOOD)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        level.setBlock(pos, state.setValue(WOOD, wood), 3);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos other = pos.relative(side);
            BlockState neighbour = level.getBlockState(other);
            if (neighbour.is(this) && neighbour.getValue(FACING) == state.getValue(FACING)) {
                level.setBlock(other, neighbour.setValue(WOOD, wood), 3);
            }
        }
        level.playSound(null, pos, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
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
