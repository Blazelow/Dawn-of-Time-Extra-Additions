package com.blazelow.dawnoftimeextras.painted;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class DecorationCatalog {
    public static final String MOD_ID = "dotea";

    private static final String[] COLOURS = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
            "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};

    private static final Map<ResourceLocation, Entry> ENTRIES = build();

    private DecorationCatalog() {
    }

    public enum Kind {
        WAVE, ROUND, SPIRAL, FRIEZE, LATTICE, SMALL_FRIEZE_RED, SMALL_FRIEZE_GREEN;

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public boolean dyeable() {
            return this == SMALL_FRIEZE_RED || this == SMALL_FRIEZE_GREEN;
        }
    }

    public record Entry(ResourceLocation item, ResourceLocation texture, ResourceLocation shadow, ResourceLocation relief, Kind kind,
                        String colour, ResourceLocation base) {
    }

    private static Map<ResourceLocation, Entry> build() {
        Map<ResourceLocation, Entry> entries = new LinkedHashMap<>();
        for (Kind kind : Kind.values()) {
            if (kind == Kind.LATTICE) {
                continue;
            }
            for (String colour : COLOURS) {
                if (excluded(kind, colour)) {
                    continue;
                }
                if (kind.dyeable()) {
                    String baseName = kind == Kind.SMALL_FRIEZE_RED ? "pre_columbian_meander_small_frieze_template"
                            : "pre_columbian_square_wave_small_frieze_template";
                    ResourceLocation base = ResourceLocation.fromNamespaceAndPath(MOD_ID, baseName);
                    ResourceLocation key = ResourceLocation.fromNamespaceAndPath(MOD_ID, baseName + "/" + colour);
                    entries.put(key, new Entry(key,
                            ResourceLocation.fromNamespaceAndPath(MOD_ID, "block/painted_pattern/" + colour + "_" + kind.id()),
                            ResourceLocation.fromNamespaceAndPath(MOD_ID, "block/painted_shadow/" + colour + "_" + kind.id()),
                            ResourceLocation.fromNamespaceAndPath(MOD_ID, "block/painted_relief/red_round"),
                            kind, colour, base));
                    continue;
                }
                String name = colour + "_" + kind.id() + "_template";
                String itemName = "pre_columbian_" + colour + "_" + (kind == Kind.FRIEZE ? "double_ring" : kind.id()) + "_template";
                ResourceLocation item = ResourceLocation.fromNamespaceAndPath(MOD_ID, itemName);
                entries.put(item, new Entry(item,
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "block/" + name),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "block/painted_shadow/" + colour + "_" + kind.id()),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "block/painted_relief/" + colour + "_" + kind.id()),
                        kind, colour, item));
            }
        }
        for (String colour : COLOURS) {
            String namespace = colour.equals("white") || colour.equals("red") || colour.equals("blue") ? "dawnoftimebuilder" : MOD_ID;
            String name = colour + "_painted_lattice";
            ResourceLocation item = ResourceLocation.fromNamespaceAndPath(namespace,
                    namespace.equals(MOD_ID) ? "pre_columbian_" + name : name);
            entries.put(item, new Entry(item,
                    ResourceLocation.fromNamespaceAndPath(namespace, "block/" + name),
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, "block/painted_shadow/" + colour + "_lattice"),
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, "block/painted_relief/" + colour + "_lattice"),
                    Kind.LATTICE, colour, item));
        }
        String[][] original = {{"blue_wave_template", "WAVE", "blue"}, {"blue_round_template", "ROUND", "blue"},
                {"white_spiral_template", "SPIRAL", "white"}, {"stone_wave_template", "WAVE", "gray"},
                {"stone_round_template", "ROUND", "gray"}, {"stone_spiral_template", "SPIRAL", "gray"}};
        for (String[] template : original) {
            Kind kind = Kind.valueOf(template[1]);
            ResourceLocation item = ResourceLocation.fromNamespaceAndPath("dawnoftimebuilder", template[0]);
            entries.put(item, new Entry(item,
                    ResourceLocation.fromNamespaceAndPath("dawnoftimebuilder", "block/" + template[0]),
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, "block/painted_shadow/dot_" + template[0]),
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, "block/painted_relief/dot_" + template[0]),
                    kind, template[2], item));
        }
        return Collections.unmodifiableMap(entries);
    }

    private static boolean excluded(Kind kind, String colour) {
        return switch (kind) {
            case WAVE, ROUND -> colour.equals("blue");
            case SPIRAL -> colour.equals("white");
            case FRIEZE, LATTICE, SMALL_FRIEZE_RED, SMALL_FRIEZE_GREEN -> false;
        };
    }

    public static Collection<Entry> entries() {
        return ENTRIES.values();
    }

    public static Optional<Entry> byId(ResourceLocation id) {
        Entry entry = ENTRIES.get(id);
        return entry != null && BuiltInRegistries.ITEM.containsKey(entry.base()) ? Optional.of(entry) : Optional.empty();
    }

    public static Optional<Entry> byStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id.getNamespace().equals(MOD_ID) && id.getPath().endsWith("_template") && stack.has(DataComponents.DYED_COLOR)
                && id.getPath().contains("small_frieze")) {
            DyeColor colour = nearest(stack.get(DataComponents.DYED_COLOR).rgb());
            return byId(ResourceLocation.fromNamespaceAndPath(MOD_ID, id.getPath() + "/" + colour.getName()));
        }
        if (id.getNamespace().equals(MOD_ID) && id.getPath().contains("small_frieze") && id.getPath().endsWith("_template")) {
            return byId(ResourceLocation.fromNamespaceAndPath(MOD_ID, id.getPath() + "/"
                    + (id.getPath().contains("meander") ? "red" : "green")));
        }
        return byId(id);
    }

    public static Optional<ItemStack> stackFor(ResourceLocation stored) {
        Entry entry = ENTRIES.get(stored);
        if (entry == null) {
            return Optional.empty();
        }
        Optional<Item> item = BuiltInRegistries.ITEM.getOptional(entry.base());
        if (item.isEmpty()) {
            return Optional.empty();
        }
        ItemStack stack = new ItemStack(item.get());
        if (entry.kind().dyeable()) {
            DyeColor colour = DyeColor.byName(entry.colour(), DyeColor.WHITE);
            stack.set(DataComponents.DYED_COLOR, new DyedItemColor(colour.getTextureDiffuseColor() & 0xFFFFFF, false));
        }
        return Optional.of(stack);
    }

    public static DyeColor nearest(int rgb) {
        DyeColor best = DyeColor.WHITE;
        long bestDistance = Long.MAX_VALUE;
        int r = rgb >> 16 & 255;
        int g = rgb >> 8 & 255;
        int b = rgb & 255;
        for (DyeColor colour : DyeColor.values()) {
            int c = colour.getTextureDiffuseColor();
            long dr = (c >> 16 & 255) - r;
            long dg = (c >> 8 & 255) - g;
            long db = (c & 255) - b;
            long distance = dr * dr + dg * dg + db * db;
            if (distance < bestDistance) {
                bestDistance = distance;
                best = colour;
            }
        }
        return best;
    }
}
