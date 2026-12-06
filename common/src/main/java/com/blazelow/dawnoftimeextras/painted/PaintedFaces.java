package com.blazelow.dawnoftimeextras.painted;

import com.blazelow.dawnoftimeextras.ItemInteractionResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;
import java.util.Optional;

public final class PaintedFaces {
    private PaintedFaces() {
    }

    public static ItemInteractionResult use(ItemStack stack, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Optional<DecorationCatalog.Entry> entry = DecorationCatalog.byStack(stack);
        if (entry.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof PaintedStoneBlockEntity stone)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        Direction face = hit.getDirection();
        ResourceLocation template = entry.get().item();
        if (template.equals(stone.get(face).orElse(null))) {
            return ItemInteractionResult.SUCCESS;
        }
        Optional<ResourceLocation> previous = stone.get(face);
        stone.apply(face, template);
        if (!player.getAbilities().instabuild) {
            previous.ifPresent(old -> giveBack(player, old));
            stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }

    public static InteractionResult remove(Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof PaintedStoneBlockEntity stone)
                || stone.get(hit.getDirection()).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        Optional<ResourceLocation> removed = stone.take(hit.getDirection());
        if (!player.getAbilities().instabuild) {
            removed.ifPresent(old -> giveBack(player, old));
        }
        return InteractionResult.SUCCESS;
    }

    public static void addDrops(List<ItemStack> drops, LootParams.Builder builder) {
        if (builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof PaintedStoneBlockEntity stone) {
            for (Direction face : Direction.values()) {
                stone.get(face).flatMap(DecorationCatalog::stackFor).ifPresent(drops::add);
            }
        }
    }

    private static void giveBack(Player player, ResourceLocation template) {
        DecorationCatalog.stackFor(template).ifPresent(stack -> {
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        });
    }
}
