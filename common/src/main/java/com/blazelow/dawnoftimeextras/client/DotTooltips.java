package com.blazelow.dawnoftimeextras.client;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

public final class DotTooltips {
    private static final String SOURCE = "org.dawnoftime.dawnoftime.client.tooltip.ITooltipSource";
    private static final String LABEL = "org.dawnoftime.dawnoftime.client.tooltip.TooltipLabel";
    private static final String TEXT = "org.dawnoftime.dawnoftime.client.tooltip.TooltipText";
    private static final String KEY_PREFIX = "tooltip.dawnoftimebuilder.";

    private static boolean loaded;
    private static Class<?> sourceClass;
    private static Method labels;
    private static Method texts;
    private static Method labelOf;
    private static Method labelDescription;
    private static Method textOf;

    private DotTooltips() {
    }

    private static boolean load() {
        if (!loaded) {
            loaded = true;
            try {
                sourceClass = Class.forName(SOURCE);
                Class<?> label = Class.forName(LABEL);
                Class<?> text = Class.forName(TEXT);
                labels = sourceClass.getMethod("getTooltipLabels");
                texts = sourceClass.getMethod("getTooltipTexts");
                labelOf = label.getMethod("getLabel");
                labelDescription = label.getMethod("getDescription", Object[].class);
                textOf = text.getMethod("of", String.class, Object[].class);
            } catch (ReflectiveOperationException | LinkageError missing) {
                sourceClass = null;
            }
        }
        return sourceClass != null;
    }

    public static List<Component> linesFor(Block block) {
        List<Component> lines = new ArrayList<>();
        if (!load() || !sourceClass.isInstance(block)) {
            return lines;
        }
        try {
            for (Object label : (List<?>) labels.invoke(block)) {
                lines.add((Component) labelOf.invoke(label));
                lines.add((Component) labelDescription.invoke(label, (Object) new Object[0]));
            }
            for (Object text : (List<?>) texts.invoke(block)) {
                lines.add((Component) textOf.invoke(null, KEY_PREFIX + text, (Object) new Object[0]));
            }
        } catch (ReflectiveOperationException | RuntimeException failed) {
            return new ArrayList<>();
        }
        return lines;
    }
}
