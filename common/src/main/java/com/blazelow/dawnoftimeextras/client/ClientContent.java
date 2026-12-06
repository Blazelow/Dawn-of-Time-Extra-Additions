package com.blazelow.dawnoftimeextras.client;

import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import com.blazelow.dawnoftimeextras.DawnOfTimeExtras;
import com.blazelow.dawnoftimeextras.DyeableBlocks;
import com.blazelow.dawnoftimeextras.StoneFancyFenceBlock;
import com.blazelow.dawnoftimeextras.WoodCouchBlock;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public final class ClientContent {
    private static final int STILL_WATER = 0x3F76E4;
    private static final float SHADOW_SHADE = 0.76F;

    private ClientContent() {
    }

    public static void registerBlockColours(BiConsumer<BlockColor, Block[]> registrar) {
        registrar.accept((state, view, pos, tint) -> view == null || pos == null
                        ? STILL_WATER : BiomeColors.getAverageWaterColor(view, pos),
                DawnOfTimeExtras.WATER_TINTED.toArray(new Block[0]));
        registrar.accept((state, view, pos, tint) -> view != null && pos != null
                        && view.getBlockEntity(pos) instanceof com.blazelow.dawnoftimeextras.painted.DyedBlockEntity dyed
                        ? dyed.colour(tint) : com.blazelow.dawnoftimeextras.painted.CrenelationColours.forBlock(state.getBlock()).get(tint),
                DawnOfTimeExtras.DYED_BLOCKS.toArray(new Block[0]));
        registrar.accept((state, view, pos, tint) -> {
            if (tint == 2) {
                return DyeableBlocks.altRgb(state.getBlock(), state.getValue(DyeableBlocks.COLOUR));
            }
            int colour = DyeableBlocks.rgb(state);
            if (tint != 1) {
                return colour;
            }
            int r = (int) (((colour >> 16) & 255) * SHADOW_SHADE);
            int g = (int) (((colour >> 8) & 255) * SHADOW_SHADE);
            int b = (int) ((colour & 255) * SHADOW_SHADE);
            return (r << 16) | (g << 8) | b;
        }, DawnOfTimeExtras.DYEABLE_BLOCKS.toArray(new Block[0]));
    }

    public static void registerItemProperties(BiConsumer<Item, ClampedItemPropertyFunction> registrar) {
        for (Block block : DawnOfTimeExtras.DYEABLE_BLOCKS) {
            if (BuiltInRegistries.BLOCK.getKey(block).getPath().contains("puuc_limestone")) {
                registrar.accept(block.asItem(), (stack, level, entity, seed) -> unpainted(stack) ? 1.0F : 0.0F);
            }
        }
    }

    private static boolean unpainted(ItemStack stack) {
        BlockItemStateProperties properties = stack.get(DataComponents.BLOCK_STATE);
        return DyeableBlocks.of(stack) == DyeColor.WHITE
                && (properties == null || !Boolean.TRUE.equals(properties.get(DyeableBlocks.PAINTED_WHITE)));
    }

    public static void registerItemColours(BiConsumer<ItemColor, ItemLike[]> registrar) {
        registrar.accept((stack, tint) -> STILL_WATER,
                DawnOfTimeExtras.WATER_TINTED_ICONS.toArray(new ItemLike[0]));
        registrar.accept((stack, tint) -> 0xFF000000 | stack.getOrDefault(
                        com.blazelow.dawnoftimeextras.painted.CrenelationColours.type(),
                        com.blazelow.dawnoftimeextras.painted.CrenelationColours.forBlock(
                                net.minecraft.world.level.block.Block.byItem(stack.getItem()))).get(tint),
                DawnOfTimeExtras.DYED_BLOCKS.stream().map(net.minecraft.world.level.block.Block::asItem)
                        .toArray(ItemLike[]::new));
        registrar.accept((stack, tint) -> tint == 0 ? 0xFF000000 | stack.getOrDefault(
                        net.minecraft.core.component.DataComponents.DYED_COLOR,
                        new net.minecraft.world.item.component.DyedItemColor(0xFFFFFF, false)).rgb() : 0xFFFFFFFF,
                DawnOfTimeExtras.DYEABLE_TEMPLATE_ITEMS.toArray(new ItemLike[0]));
        registrar.accept((stack, tint) -> tint == 0 ? 0xFF000000 | DyeableBlocks.rgb(stack)
                        : tint == 2 ? 0xFF000000 | DyeableBlocks.altRgb(stack) : 0xFFFFFFFF,
                DawnOfTimeExtras.DYEABLE_BLOCKS.stream().map(net.minecraft.world.level.block.Block::asItem)
                        .toArray(ItemLike[]::new));
    }

    public static void tooltip(ItemStack stack, List<Component> lines) {
        if (stack.getItem() instanceof net.minecraft.world.item.BlockItem swapItem) {
            java.util.Collection<net.minecraft.world.level.block.state.properties.Property<?>> props =
                    swapItem.getBlock().getStateDefinition().getProperties();
            String swapKey = props.contains(WoodCouchBlock.WOOD) ? "tooltip.dotea.swap_wood"
                    : props.contains(StoneFancyFenceBlock.MATERIAL) ? "tooltip.dotea.swap_stone"
                    : props.contains(com.blazelow.dawnoftimeextras.MetalSwap.METAL) ? (swapItem.getBlock() instanceof com.blazelow.dawnoftimeextras.MetalPortcullisBlock
                            ? "tooltip.dotea.swap_metal_portcullis" : "tooltip.dotea.swap_metal") : null;
            for (com.blazelow.dawnoftimeextras.SignSet set : com.blazelow.dawnoftimeextras.SignSet.ALL) {
                if (set.isPrimary() && (swapItem.getBlock() == set.sign || swapItem.getBlock() == set.hangingSign)) {
                    swapKey = "tooltip.dotea.swap_wood";
                }
            }
            if (swapKey != null) {
                List<Component> tip = lines;
                tip.add(Math.min(1, tip.size()), Component.translatable(swapKey));
                tip.add(Math.min(1, tip.size()), Component.translatable("tooltip.dotea.swap_label"));
            }
        }
        if (stack.getItem() instanceof net.minecraft.world.item.BlockItem dyeItem
                && DawnOfTimeExtras.DYEABLE_BLOCKS.contains(dyeItem.getBlock())) {
            List<Component> tip = lines;
            tip.add(Math.min(1, tip.size()), Component.translatable("tooltip.dotea.dyeable"));
            tip.add(Math.min(1, tip.size()), Component.translatable("tooltip.dotea.paint_label"));
        }
        for (Map.Entry<Block, String[]> note : DawnOfTimeExtras.TOOLTIPS.entrySet()) {
            if (stack.is(note.getKey().asItem())) {
                for (String key : note.getValue()) {
                    lines.add(Component.translatable(key));
                }
                return;
            }
        }
        java.util.Optional<com.blazelow.dawnoftimeextras.painted.DecorationCatalog.Entry> template =
                com.blazelow.dawnoftimeextras.painted.DecorationCatalog.byStack(stack);
        if (template.isPresent()) {
            com.blazelow.dawnoftimeextras.painted.DecorationCatalog.Kind kind = template.get().kind();
            boolean large = kind == com.blazelow.dawnoftimeextras.painted.DecorationCatalog.Kind.WAVE
                    || kind == com.blazelow.dawnoftimeextras.painted.DecorationCatalog.Kind.ROUND
                    || kind == com.blazelow.dawnoftimeextras.painted.DecorationCatalog.Kind.SPIRAL;
            List<Component> tip = lines;
            tip.add(Math.min(1, tip.size()), Component.translatable(large
                    ? "tooltip.dotea.template_large" : "tooltip.dotea.template_small"));
            return;
        }
        if (stack.getItem() instanceof net.minecraft.world.item.BlockItem blockItem) {
            java.util.List<Component> extra = DotTooltips.linesFor(blockItem.getBlock());
            if (!extra.isEmpty()) {
                List<Component> tip = lines;
                tip.addAll(Math.min(1, tip.size()), extra);
            }
        }
    }
}
