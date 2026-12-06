package com.blazelow.dawnoftimeextras.painted.jade;

import com.blazelow.dawnoftimeextras.CouchWood;
import com.blazelow.dawnoftimeextras.DawnOfTimeExtras;
import com.blazelow.dawnoftimeextras.DyeableBlocks;
import com.blazelow.dawnoftimeextras.FenceMaterial;
import com.blazelow.dawnoftimeextras.IronMetal;
import com.blazelow.dawnoftimeextras.StoneKind;
import com.blazelow.dawnoftimeextras.painted.CrenelationColours;
import com.blazelow.dawnoftimeextras.painted.DyedBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.Identifiers;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

public enum MaterialContents implements IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID = new ResourceLocation(DawnOfTimeExtras.MOD_ID, "material");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockState state = accessor.getBlockState();
        String name = state.getBlock().getName().getString();
        String title = title(state, accessor.getBlockEntity(), name);
        if (!title.equals(name)) {
            tooltip.remove(Identifiers.CORE_OBJECT_NAME);
            tooltip.add(0, IThemeHelper.get().title(title), Identifiers.CORE_OBJECT_NAME);
        }
    }

    public static String title(BlockState state, BlockEntity entity, String name) {
        String title = dyedName(state, entity, name);
        for (Property<?> property : state.getProperties()) {
            Object value = state.getValue(property);
            Object original = state.getBlock().defaultBlockState().getValue(property);
            if (isMaterial(value) && namedByMaterial(state)) {
                title = insert(title, word(value));
            } else if (value != original && isMaterial(value)) {
                title = rename(title, original, value);
            }
        }
        return title;
    }

    private static String dyedName(BlockState state, BlockEntity entity, String name) {
        if (state.hasProperty(DyeableBlocks.COLOUR)) {
            DyeColor colour = state.getValue(DyeableBlocks.COLOUR);
            boolean hidden = state.hasProperty(StoneKind.MATERIAL) && state.getValue(StoneKind.MATERIAL) != StoneKind.PLASTERED
                    || colour == DyeColor.WHITE && !DyeableBlocks.paintedWhite(state)
                    && DawnOfTimeExtras.ORIGINAL_TINTS.containsKey(state.getBlock());
            return hidden ? name : colourName(name, colour);
        }
        if (entity instanceof DyedBlockEntity dyed && dyed.colour(0) != CrenelationColours.forBlock(state.getBlock()).body()) {
            for (DyeColor colour : DyeColor.values()) {
                if (DyeableBlocks.rgb(colour) == dyed.colour(0)) {
                    return colourName(name, colour);
                }
            }
        }
        return name;
    }

    private static String colourName(String name, DyeColor colour) {
        List<String> words = new ArrayList<>();
        for (DyeColor other : DyeColor.values()) {
            words.add(dyeWord(other));
        }
        words.sort(Comparator.comparingInt(String::length).reversed());
        for (String word : words) {
            Matcher matcher = wholeWord(word).matcher(name);
            if (matcher.find()) {
                return matcher.replaceFirst(Matcher.quoteReplacement(dyeWord(colour)));
            }
        }
        return insert(name, dyeWord(colour));
    }

    private static String dyeWord(DyeColor colour) {
        return Component.translatable("color.minecraft." + colour.getName()).getString();
    }

    private static String insert(String name, String word) {
        for (String style : STYLES) {
            if (name.startsWith(style + " ")) {
                return style + " " + word + name.substring(style.length());
            }
        }
        return word + " " + name;
    }

    private static final List<String> STYLES = List.of("German", "French", "Roman", "Persian", "Japanese", "Pre-Columbian");

    private static final List<String> NAMED_BY_MATERIAL = List.of("roman_coffer", "roman_coffer_slab", "roman_column",
            "roman_sided_column", "roman_pillar", "roman_stone_fancy_fence");

    private static boolean namedByMaterial(BlockState state) {
        return NAMED_BY_MATERIAL.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath());
    }

    private static boolean isMaterial(Object value) {
        return value instanceof FenceMaterial || value instanceof StoneKind
                || value instanceof CouchWood || value instanceof IronMetal;
    }

    private static String word(Object value) {
        return Component.translatable("dotea.material_name." + ((StringRepresentable) value).getSerializedName())
                .getString();
    }

    private static String rename(String name, Object original, Object value) {
        List<String> old = new ArrayList<>();
        if (original == StoneKind.PLASTERED) {
            old.add(word(original) + " " + word(FenceMaterial.STONE));
        } else {
            old.add(word(original));
            if (original instanceof FenceMaterial) {
                old.add(word(FenceMaterial.STONE));
            }
        }
        for (String candidate : old) {
            Matcher matcher = wholeWord(candidate).matcher(name);
            if (matcher.find()) {
                return matcher.replaceFirst(Matcher.quoteReplacement(word(value)));
            }
        }
        return insert(name, word(value));
    }

    private static Pattern wholeWord(String candidate) {
        return Pattern.compile("(?<![\\p{L}])" + Pattern.quote(candidate) + "(?![\\p{L}])");
    }
}
