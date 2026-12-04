package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.painted.CrenelationColours;
import com.blazelow.dawnoftimeextras.painted.CrenelationPaintingRecipe;
import com.blazelow.dawnoftimeextras.painted.DyedBlockEntity;
import com.blazelow.dawnoftimeextras.painted.PaintedCrenelationBlock;
import com.blazelow.dawnoftimeextras.painted.PaintedFriezeBlock;
import com.blazelow.dawnoftimeextras.painted.DyeablePaintedStoneBlock;
import com.blazelow.dawnoftimeextras.painted.PaintedEdgeBlock;
import com.blazelow.dawnoftimeextras.painted.PaintedStoneBlock;
import com.blazelow.dawnoftimeextras.painted.PaintedStoneBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import org.dawnoftime.dawnoftime.block.french.StoneBricksArrowslitBlock;
import org.dawnoftime.dawnoftime.block.japanese.CharredSpruceRailingBlock;
import org.dawnoftime.dawnoftime.block.japanese.LittleFlagBlock;
import org.dawnoftime.dawnoftime.block.templates.SidedWindowBlock;
import org.dawnoftime.dawnoftime.block.templates.LanternBlock;
import org.dawnoftime.dawnoftime.block.templates.PortcullisBlock;
import org.dawnoftime.dawnoftime.block.general.IronColumnBlock;
import org.dawnoftime.dawnoftime.block.templates.LatticeBlock;
import org.dawnoftime.dawnoftime.block.templates.BlockDoT;
import org.dawnoftime.dawnoftime.block.templates.ConnectedVerticalBlock;
import org.dawnoftime.dawnoftime.block.templates.SlabBlockDoT;
import org.dawnoftime.dawnoftime.block.french.ReinforcedIronFenceBlock;
import org.dawnoftime.dawnoftime.block.general.IronFenceBlock;
import org.dawnoftime.dawnoftime.block.templates.CappedWallBlock;
import org.dawnoftime.dawnoftime.block.templates.WaterloggedBlock;
import org.dawnoftime.dawnoftime.block.templates.WaterloggedHorizontalAxisBlock;
import org.dawnoftime.dawnoftime.block.templates.WaterloggedHorizontalBlock;
import org.dawnoftime.dawnoftime.block.templates.ConnectedVerticalSidedBlock;
import org.dawnoftime.dawnoftime.block.roman.SandstoneColumnBlock;
import org.dawnoftime.dawnoftime.block.roman.BirchCouchBlock;
import org.dawnoftime.dawnoftime.block.roman.BirchFootstoolBlock;
import net.minecraft.world.item.DyeColor;
import org.dawnoftime.dawnoftime.block.french.StoneBricksMachicolationBlock;
import org.dawnoftime.dawnoftime.util.VoxelShapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class DawnOfTimeExtras {
    public static final String MOD_ID = "dotea";

    private static final List<Block> CREATIVE_ORDER = new ArrayList<>();

    public static final Map<ExtraAdditionsCategory, List<Block>> CATEGORY_BLOCKS = new LinkedHashMap<>();

    public static final Map<ExtraAdditionsCategory, List<Item>> CATEGORY_ITEMS = new LinkedHashMap<>();
    static {
        for (ExtraAdditionsCategory category : ExtraAdditionsCategory.values()) {
            CATEGORY_BLOCKS.put(category, new ArrayList<>());
            CATEGORY_ITEMS.put(category, new ArrayList<>());
        }
    }

    public static Block TRICKLE;
    public static net.minecraft.world.entity.EntityType<SeatEntity> SEAT;
    public static final List<Block> WATER_TINTED = new ArrayList<>();

    public static final List<Block> WATER_TINTED_ICONS = new ArrayList<>();

    public static final List<Block> CUTOUT = new ArrayList<>();

    private static final String[] CUTOUT_NAMES = {
            "tatami_block", "_fireplace",
            "_crenelation", "_little_flag", "_hanging_noren_flag", "_fancy_lantern", "french_fancy_lantern", "_portcullis", "german_portcullis", "french_wrought_iron_baluster", "_bricks_arrowslit", "_bricks_machicolation", "_wrought_iron_fence", "_irori_fireplace",
            "_wave_template", "_round_template", "_spiral_template", "_double_ring_template", "_painted_lattice", "_serpent_sculpted_column",
            "_fancy_fence", "_wrought_iron_baluster",

            "_glass_pane", "_window", "_fancy_railing", "japanese_glass_pane", "japanese_window", "japanese_fancy_railing", "irori_fireplace",

            "_paper_lantern", "_cushion"};

    public static final Map<Block, String[]> TOOLTIPS = new LinkedHashMap<>();

    public static final List<Block> PAINTED_STONES = new ArrayList<>();

    public static final Map<Block, Integer> ORIGINAL_TINTS = new java.util.HashMap<>();

    public static final Map<Block, Integer> ORIGINAL_ALT_TINTS = new java.util.HashMap<>();

    private static final Map<String, int[]> ORIGINALS = Map.ofEntries(
            Map.entry("pre_columbian_red_ornamented_plastered_stone_frieze", new int[]{0x6C1111}),
            Map.entry("pre_columbian_green_ornamented_plastered_stone_frieze", new int[]{0x2C3915}),
            Map.entry("pre_columbian_red_sculpted_plastered_stone_frieze", new int[]{0x610E0F}),
            Map.entry("pre_columbian_green_sculpted_plastered_stone_frieze", new int[]{0x2D3B15}),
            Map.entry("pre_columbian_red_plastered_stone_frieze", new int[]{0x631010}),
            Map.entry("pre_columbian_green_plastered_stone_frieze", new int[]{0x2D3915}),
            Map.entry("pre_columbian_red_chiseled_plastered_stone", new int[]{0x590F0F, 0xFFFFFF}),
            Map.entry("pre_columbian_green_chiseled_plastered_stone", new int[]{0x273213, 0xFFFFFF}),
            Map.entry("pre_columbian_red_ornamented_chiseled_plastered_stone", new int[]{0x671111, 0xFFFFFF}),
            Map.entry("pre_columbian_green_ornamented_chiseled_plastered_stone", new int[]{0x2F3B16, 0xFFFFFF}),
            Map.entry("pre_columbian_ornamented_chiseled_plastered_stone", new int[]{0xFFEA3C, 0xFFFFFF}),
            Map.entry("pre_columbian_ornamented_plastered_stone", new int[]{0x5F0F0F, 0xFFFFFF}),
            Map.entry("pre_columbian_feathered_serpent_sculpture", new int[]{0x293713, 0xFFFFFF}),
            Map.entry("pre_columbian_serpent_sculpted_column", new int[]{0x2A3814, 0xFFFFFF}));

    private static Block registerPool(String id, Block block) {
        TOOLTIPS.put(block, new String[]{"tooltip.dotea.add_column"});
        return register(ExtraAdditionsCategory.GERMAN, id, block);
    }

    private static void registerDyedCube(String id) {
        Block cube = register(ExtraAdditionsCategory.PRE_COLOMBIAN, id,
                new DyedPlasteredBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)));
        DYED_BLOCKS.add(cube);
        int[] originals = ORIGINALS.get(id);
        CrenelationColours.setDefault(cube, new CrenelationColours(originals[0], 0xFFFFFF, originals[1], 0xFFFFFF));
        TOOLTIPS.put(cube, TWO_PART_NOTE);
    }

    private static void original(String id) {
        int[] colours = ORIGINALS.get(id);
        Block block = DYEABLE_BLOCKS.get(DYEABLE_BLOCKS.size() - 1);
        ORIGINAL_TINTS.put(block, colours[0]);
        if (colours.length > 1) {
            ORIGINAL_ALT_TINTS.put(block, colours[1]);
        }
    }

    public static final List<Block> DYED_BLOCKS = new ArrayList<>();

    private static final String[] CONNECTING_NOTE = {
            "tooltip.dotea.connected_texture_label",
            "tooltip.dotea.connected_texture"};

    private static final String[] CROSS_NOTE = {
            "tooltip.dotea.cross_connected_label",
            "tooltip.dotea.cross_connected"};

    private static final String[] TWO_PART_NOTE = {
            "tooltip.dotea.paint_label",
            "tooltip.dotea.paint_two"};

    private static final String[] SCULPTED_NOTE = {
            "tooltip.dotea.paint_label",
            "tooltip.dotea.paint_sculpted"};

    private static final String[] CRENELATION_NOTE = {
            "tooltip.dotea.paint_label",
            "tooltip.dotea.paint_crenelation"};

    private static final String[] COLUMN_NOTE = {
            "tooltip.dotea.column_label",
            "tooltip.dotea.column"};

    public static final Block TATAMI_BLOCK = new TatamiBlock(tatami());

    private static final String[] EXTRA_STONES = {"deepslate", "tuff", "granite", "andesite", "diorite", "basalt", "calcite", "dripstone", "netherrack", "blackstone", "end_stone", "prismarine", "dark_prismarine", "sandstone", "purpur", "red_sandstone"};

    private static String[] stones(String... base) {
        String[] all = Arrays.copyOf(base, base.length + EXTRA_STONES.length);
        System.arraycopy(EXTRA_STONES, 0, all, base.length, EXTRA_STONES.length);
        return all;
    }

    private static final Map<String, MapColor> STONE_COLOURS = Map.ofEntries(
            Map.entry("quartz", MapColor.QUARTZ),
            Map.entry("limestone", MapColor.SAND),
            Map.entry("stone", MapColor.STONE),
            Map.entry("deepslate", MapColor.DEEPSLATE),
            Map.entry("tuff", MapColor.TERRACOTTA_GRAY),
            Map.entry("granite", MapColor.DIRT),
            Map.entry("andesite", MapColor.STONE),
            Map.entry("diorite", MapColor.QUARTZ),
            Map.entry("basalt", MapColor.COLOR_BLACK),
            Map.entry("calcite", MapColor.TERRACOTTA_WHITE),
            Map.entry("dripstone", MapColor.PODZOL),
            Map.entry("netherrack", MapColor.NETHER),
            Map.entry("blackstone", MapColor.COLOR_BLACK),
            Map.entry("end_stone", MapColor.SAND),
            Map.entry("prismarine", MapColor.COLOR_CYAN),
            Map.entry("obsidian", MapColor.COLOR_BLACK),
            Map.entry("dark_prismarine", MapColor.COLOR_CYAN),
            Map.entry("sandstone", MapColor.SAND),
            Map.entry("purpur", MapColor.COLOR_MAGENTA),
            Map.entry("red_sandstone", MapColor.COLOR_ORANGE));

    private static final String[] DYES = {
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "cyan", "purple", "blue", "brown", "green", "red", "black"};

    private static final String[] PAINTED_DYES = {
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};

    private static final String[] WOODS = {
            "oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
            "mangrove", "cherry", "bamboo", "crimson", "warped"};

    public static final List<Block> DYEABLE_BLOCKS = new ArrayList<>();

    public static final List<Item> DYEABLE_TEMPLATE_ITEMS = new ArrayList<>();

    private static Block PLASTERED_EDGE;

    public static final List<String> TINTED_MODEL_IDS = new ArrayList<>();

    public static final Map<String, String> LAYERED_MODEL_IDS = new LinkedHashMap<>();

    private static final Map<String, String> LEGACY_FRIEZE_TEXTURES = Map.of(
            "pre_columbian_green_ornamented_plastered_stone_frieze", "ornamented_plastered_stone_frieze_green",
            "pre_columbian_red_ornamented_plastered_stone_frieze", "ornamented_plastered_stone_frieze_red",
            "pre_columbian_green_plastered_stone_frieze", "plastered_stone_frieze_green",
            "pre_columbian_red_plastered_stone_frieze", "plastered_stone_frieze_red");

    private static BlockBehaviour.Properties tatami() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.SAND)
                .strength(0.8F)
                .sound(SoundType.WOOL);
    }

    private static BlockBehaviour.Properties futon() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOL)
                .strength(0.2F)
                .sound(SoundType.WOOL)
                .noOcclusion()
                .ignitedByLava();
    }

    private static BlockBehaviour.Properties wood(String name) {
        boolean nether = name.equals("crimson") || name.equals("warped");
        SoundType sound = switch (name) {
            case "bamboo" -> SoundType.BAMBOO_WOOD;
            case "cherry" -> SoundType.CHERRY_WOOD;
            case "crimson", "warped" -> SoundType.NETHER_WOOD;
            default -> SoundType.WOOD;
        };
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .mapColor(WOOD_COLOURS.getOrDefault(name, MapColor.WOOD))
                .strength(2.0F, 3.0F)
                .sound(sound)
                .noOcclusion();
        return nether ? properties : properties.ignitedByLava();
    }

    private static final java.util.Map<String, MapColor> WOOD_COLOURS = java.util.Map.of(
            "spruce", MapColor.PODZOL,
            "birch", MapColor.SAND,
            "jungle", MapColor.DIRT,
            "acacia", MapColor.COLOR_ORANGE,
            "dark_oak", MapColor.COLOR_BROWN,
            "mangrove", MapColor.COLOR_RED,
            "cherry", MapColor.COLOR_PINK,
            "bamboo", MapColor.COLOR_YELLOW,
            "crimson", MapColor.CRIMSON_STEM,
            "warped", MapColor.WARPED_STEM);

    private static BlockBehaviour.Properties hearth(BlockBehaviour.Properties properties) {
        return properties.lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 15 : 0);
    }

    private static void registerDyeable(Block block, String id) {
        DYEABLE_BLOCKS.add(block);
        TINTED_MODEL_IDS.add(id);
        Integer tint = defaultTint(id);
        if (tint != null) {
            ORIGINAL_TINTS.put(block, tint);
        }
    }

    private static Integer defaultTint(String id) {
        if (id.startsWith("roman_smooth_terracotta")) {
            return 0xFDFACD;
        }
        if (id.contains("puuc_limestone")) {
            return 0xFFFFFF;
        }
        if (id.startsWith("pre_columbian_plastered_stone")) {
            return id.endsWith("_column") || id.endsWith("_window") ? 0xFFFFFF : 0xF6F6F6;
        }
        if (id.startsWith("pre_columbian_painted_stone")) {
            return 0xFFFFFF;
        }
        return null;
    }

    private static BlockBehaviour.Properties solidStone(MapColor colour) {
        return BlockBehaviour.Properties.of()
                .mapColor(colour)
                .strength(1.5F, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties stone(MapColor colour) {
        return BlockBehaviour.Properties.of()
                .mapColor(colour)
                .strength(1.5F, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.STONE)
                .noOcclusion();
    }

    public static void init() {
        if (initialised) {
            return;
        }
        initialised = true;
        register(ExtraAdditionsCategory.JAPANESE, "tatami_block", TATAMI_BLOCK);

        register(ExtraAdditionsCategory.JAPANESE, "tatami_block_extendable",
                new TatamiBlockExtendableBlock(tatami()));

        for (String stone : stones("quartz", "stone")) {
            if (stone.equals("stone")) {
                register(ExtraAdditionsCategory.FRENCH, "french_stone_baluster", new BalusterBlock(stone(STONE_COLOURS.get(stone))));
            }
        }
        TOOLTIPS.put(register(ExtraAdditionsCategory.FRENCH, "french_sided_column",
                new SidedColumnBlock(stone(STONE_COLOURS.get("stone")))), COLUMN_NOTE);
        register(ExtraAdditionsCategory.ROMAN, "roman_window", new RomanWoodWindowBlock(
                BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1.5F, 1.5F).noOcclusion()));
        register(ExtraAdditionsCategory.ROMAN, "roman_sandstone_column", new StoneRomanColumnBlock(stone(MapColor.STONE)));
        register(ExtraAdditionsCategory.ROMAN, "roman_sandstone_sided_column",
                new StoneRomanSidedColumnBlock(stone(MapColor.STONE), VoxelShapes.SANDSTONE_SIDED_COLUMN_SHAPES, FenceMaterial.SANDSTONE));
        register(ExtraAdditionsCategory.ROMAN, "roman_column", new OrnateRomanColumnBlock(stone(MapColor.STONE)));
        register(ExtraAdditionsCategory.ROMAN, "roman_sided_column",
                new StoneRomanSidedColumnBlock(stone(MapColor.STONE), VoxelShapes.MARBLE_SIDED_COLUMN_SHAPES, FenceMaterial.MARBLE));
        register(ExtraAdditionsCategory.ROMAN, "roman_wood_fancy_fence",
                new WoodFancyFenceBlock(wood("oak"), VoxelShapes.THIN_PLATE_SHAPES));
        register(ExtraAdditionsCategory.ROMAN, "roman_stone_fancy_fence",
                new StoneFancyFenceBlock(stone(MapColor.STONE), VoxelShapes.THIN_PLATE_SHAPES));
        register(ExtraAdditionsCategory.ROMAN, "roman_couch",
                new WoodCouchBlock(wood("oak"), 13.0F, VoxelShapes.ROMAN_COUCH_SHAPES));
        register(ExtraAdditionsCategory.ROMAN, "roman_footstool", new WoodFootstoolBlock(wood("oak"), 9.0F));
        register(ExtraAdditionsCategory.ROMAN, "roman_coffer", new StoneCofferBlock(solidStone(MapColor.STONE)));
        register(ExtraAdditionsCategory.ROMAN, "roman_coffer_slab", new StoneCofferSlabBlock(solidStone(MapColor.STONE)));
        register(ExtraAdditionsCategory.ROMAN, "roman_pillar", new StonePillarBlock(solidStone(MapColor.STONE)));
        register(ExtraAdditionsCategory.ROMAN, "roman_stone_big_flower_pot",
                new StoneBigFlowerPotBlock(solidStone(MapColor.STONE), VoxelShapes.MARBLE_BIG_FLOWER_POT_SHAPES));
        Block dyeablePot = register(ExtraAdditionsCategory.ROMAN, "roman_big_flower_pot",
                new DyeableBigFlowerPotBlock(solidStone(MapColor.TERRACOTTA_ORANGE), VoxelShapes.MARBLE_BIG_FLOWER_POT_SHAPES));
        DYEABLE_BLOCKS.add(dyeablePot);
        ORIGINAL_TINTS.put(dyeablePot, 0x9D5F44);
        register(ExtraAdditionsCategory.FRENCH, "french_wrought_iron_fence",
                new MetalWroughtFenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)));
        for (String design : new String[]{"red", "black"}) {
            Block fresco = register(ExtraAdditionsCategory.ROMAN, "roman_" + design + "_fresco",
                    new DyeableFrescoBlock(solidStone(MapColor.SAND)));
            DYEABLE_BLOCKS.add(fresco);
            ORIGINAL_TINTS.put(fresco, design.equals("red") ? 0xA56649 : 0xC79570);
            ORIGINAL_ALT_TINTS.put(fresco, design.equals("red") ? 0xA56649 : 0xAA8061);
            TOOLTIPS.put(fresco, CONNECTING_NOTE);
        }
        {
            BlockBehaviour.Properties smooth = BlockBehaviour.Properties.ofFullCopy(Blocks.TERRACOTTA);
            Block smoothBase = register(ExtraAdditionsCategory.ROMAN, "roman_smooth_terracotta",
                    new DyeablePlasteredBlock(smooth));
            registerDyeable(smoothBase, "roman_smooth_terracotta");
            registerDyeable(register(ExtraAdditionsCategory.ROMAN, "roman_smooth_terracotta_slab",
                    new DyeablePlasteredSlab(smooth)), "roman_smooth_terracotta_slab");
            registerDyeable(register(ExtraAdditionsCategory.ROMAN, "roman_smooth_terracotta_stairs",
                    new DyeablePlasteredStairs(smoothBase.defaultBlockState(), smooth)), "roman_smooth_terracotta_stairs");
            registerDyeable(register(ExtraAdditionsCategory.ROMAN, "roman_smooth_terracotta_wall",
                    new DyeableWallBlock(smooth)), "roman_smooth_terracotta_wall");
            registerDyeable(register(ExtraAdditionsCategory.ROMAN, "roman_smooth_terracotta_plate",
                    new DyeablePlasteredPlate(smooth)), "roman_smooth_terracotta_plate");
            registerDyeable(register(ExtraAdditionsCategory.ROMAN, "roman_smooth_terracotta_edge",
                    new DyeablePlasteredEdge(smooth)), "roman_smooth_terracotta_edge");
        }
        register(ExtraAdditionsCategory.FRENCH, "french_wrought_iron_baluster",
                new MetalBalusterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)));
        register(ExtraAdditionsCategory.FRENCH, "french_diamond_reinforced_wrought_iron_fence",
                new ReinforcedDiamondFenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)));
        Block futonBlock = register(ExtraAdditionsCategory.JAPANESE, "futon", new DyeableFutonBlock(futon()));
        DYEABLE_BLOCKS.add(futonBlock);
        ORIGINAL_TINTS.put(futonBlock, DyeableBlocks.rgb(DyeColor.LIGHT_GRAY));
        for (String stone : stones("stone", "quartz", "limestone")) {

            if (stone.equals("sandstone")) {
                continue;
            }
            if (stone.equals("stone")) {
                register(ExtraAdditionsCategory.PERSIAN, "persian_crenelation",
                        new PersianCrenelationBlock(stone(STONE_COLOURS.get(stone))));
            }
        }

        register(ExtraAdditionsCategory.GERMAN, "german_stone_lattice_window",
                new StoneLatticeWindowBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)));
        register(ExtraAdditionsCategory.GERMAN, "german_wood_lattice_window",
                new WoodLatticeWindowBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)));

        register(ExtraAdditionsCategory.FRENCH, "french_fancy_lantern", new MetalLanternBlock(
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).noOcclusion().lightLevel(state -> 15)));
        TOOLTIPS.put(register(ExtraAdditionsCategory.FRENCH, "french_column", new MetalColumnBlock(
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS))), new String[]{"tooltip.dotea.iron_column"});
        Block portcullis = register(ExtraAdditionsCategory.GERMAN, "german_portcullis", new MetalPortcullisBlock(
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_DOOR)));
        TOOLTIPS.put(portcullis, new String[]{"tooltip.dotea.portcullis"});

        DYEABLE_BLOCKS.add(register(ExtraAdditionsCategory.JAPANESE, "noren_flag_extendable", new DyeableNorenFlagBlock(
                BlockBehaviour.Properties.of().mapColor(DyeColor.WHITE)
                        .strength(0.3F).sound(SoundType.WOOL).noOcclusion().noCollission())));

        DYEABLE_BLOCKS.add(register(ExtraAdditionsCategory.JAPANESE, "noren_flag", new DyeableLittleFlagBlock(
                BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(DyeColor.WHITE).noOcclusion())));

        for (String colour : new String[]{"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
                "gray", "light_gray", "cyan", "purple", "brown", "green", "red", "black"}) {
            register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_" + colour + "_wave_template",
                    new LatticeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).noOcclusion()).setBurnable());
            register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_" + colour + "_round_template",
                    new LatticeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).noOcclusion()).setBurnable());
        }

        for (String colour : PAINTED_DYES) {
            if (colour.equals("white")) {
                continue;
            }
            register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_" + colour + "_spiral_template",
                    new LatticeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).noOcclusion()).setBurnable());
        }

        for (String colour : PAINTED_DYES) {
            register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_" + colour + "_double_ring_template",
                    new LatticeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).noOcclusion()).setBurnable());
        }

        {
            BlockBehaviour.Properties puuc = BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS);
            Block puucBase = register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_white_painted_puuc_limestone",
                    new DyeablePlasteredBlock(puuc));
            registerDyeable(puucBase, "pre_columbian_white_painted_puuc_limestone");
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_white_painted_puuc_limestone_stairs",
                    new DyeablePlasteredStairs(puucBase.defaultBlockState(), puuc)), "pre_columbian_white_painted_puuc_limestone_stairs");
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_white_painted_puuc_limestone_slab",
                    new DyeablePlasteredSlab(puuc)), "pre_columbian_white_painted_puuc_limestone_slab");
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_white_painted_puuc_limestone_plate",
                    new DyeablePlasteredPlate(puuc)), "pre_columbian_white_painted_puuc_limestone_plate");
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_white_painted_puuc_limestone_edge",
                    new DyeablePlasteredEdge(puuc)), "pre_columbian_white_painted_puuc_limestone_edge");
            for (String piece : new String[]{"decorated", "tight_lattice", "crossed", "wave"}) {
                String id = "pre_columbian_puuc_limestone_" + piece;
                registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, id, new DyeablePlasteredBlock(puuc)), id);
            }
        }

        for (String colour : PAINTED_DYES) {
            if (colour.equals("white")) {
                continue;
            }
            if (colour.equals("red") || colour.equals("blue")) {
                continue;
            }
            register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_" + colour + "_painted_lattice",
                    new LatticeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).noOcclusion()).setBurnable());
        }

        for (String id : new String[]{"pre_columbian_green_ornamented_plastered_stone_frieze", "pre_columbian_red_ornamented_plastered_stone_frieze",
                "pre_columbian_green_sculpted_plastered_stone_frieze", "pre_columbian_red_sculpted_plastered_stone_frieze",
                "pre_columbian_green_plastered_stone_frieze", "pre_columbian_red_plastered_stone_frieze"}) {
            if (id.contains("_sculpted_")) {
                Block frieze = register(ExtraAdditionsCategory.PRE_COLOMBIAN, id,
                        new PaintedFriezeBlock(stone(MapColor.SNOW)));
                DYED_BLOCKS.add(frieze);
                int figure = ORIGINALS.get(id)[0];
                CrenelationColours.setDefault(frieze, new CrenelationColours(figure, 0x101010, 0xFFFFFF, 0xFFFFFF));
                TOOLTIPS.put(frieze, SCULPTED_NOTE);
                continue;
            }
            Block layered = register(ExtraAdditionsCategory.PRE_COLOMBIAN, id,
                    new PaintedFriezeBlock(stone(MapColor.SNOW)));
            DYED_BLOCKS.add(layered);
            CrenelationColours.setDefault(layered, new CrenelationColours(ORIGINALS.get(id)[0], 0xFFFFFF, 0xFFFFFF, 0xFFFFFF));
            TOOLTIPS.put(layered, TWO_PART_NOTE);
            LAYERED_MODEL_IDS.put(id, LEGACY_FRIEZE_TEXTURES.get(id));
        }
        for (String kind : new String[]{"pre_columbian_meander_small_frieze", "pre_columbian_square_wave_small_frieze"}) {
            int rgb = DyeableBlocks.rgb(kind.contains("meander") ? DyeColor.RED : DyeColor.GREEN);
            Item template = Registry.register(BuiltInRegistries.ITEM,
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, kind + "_template"),
                    new DyeableTemplateItem(new Item.Properties().component(net.minecraft.core.component.DataComponents.DYED_COLOR,
                            new net.minecraft.world.item.component.DyedItemColor(rgb, false))));
            CATEGORY_ITEMS.get(ExtraAdditionsCategory.PRE_COLOMBIAN).add(template);
            DYEABLE_TEMPLATE_ITEMS.add(template);
        }
        registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_chiseled_plastered_stone_frieze",
                new DyeableCrenelationBlock(stone(MapColor.SNOW))), "pre_columbian_chiseled_plastered_stone_frieze");

        DYEABLE_BLOCKS.add(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_feathered_serpent_sculpture",
                new DyeableSerpentSculptureBlock(
                        BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).noOcclusion(),
                        VoxelShapes.FEATHERED_SERPENT_SCULPTURE_SHAPES)));
        original("pre_columbian_feathered_serpent_sculpture");
        DYEABLE_BLOCKS.add(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_serpent_sculpted_column",
                new DyeableSerpentColumnBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS),
                        VoxelShapes.SERPENT_SCULPTED_COLUMN_SHAPES)));
        original("pre_columbian_serpent_sculpted_column");

        DYEABLE_BLOCKS.add(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_chiseled_plastered_stone",
                new DyeablePlasteredBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS))));
        registerDyedCube("pre_columbian_red_chiseled_plastered_stone");
        registerDyedCube("pre_columbian_green_chiseled_plastered_stone");
        registerDyedCube("pre_columbian_red_ornamented_chiseled_plastered_stone");
        registerDyedCube("pre_columbian_green_ornamented_chiseled_plastered_stone");
        registerDyedCube("pre_columbian_ornamented_chiseled_plastered_stone");
        DYEABLE_BLOCKS.add(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_ornamented_plastered_stone",
                new DyeablePlasteredBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS))));
        original("pre_columbian_ornamented_plastered_stone");

        {
            BlockBehaviour.Properties plaster = BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS);
            Block dyeableBase = register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_plastered_stone",
                    new DyeablePlasteredBlock(plaster));
            registerDyeable(dyeableBase, "pre_columbian_plastered_stone");
            Block paintColumn = register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_plastered_stone_column",
                    new PaintColumnBlock(plaster));
            registerDyeable(paintColumn, "pre_columbian_plastered_stone_column");
            TOOLTIPS.put(paintColumn, COLUMN_NOTE);
            PLASTERED_EDGE = register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_plastered_stone_edge",
                    new PaintedEdgeBlock(plaster));
            registerDyeable(PLASTERED_EDGE, "pre_columbian_plastered_stone_edge");
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_plastered_stone_plate",
                    new DyeablePlasteredPlate(plaster)), "pre_columbian_plastered_stone_plate");
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_plastered_stone_slab",
                    new DyeablePlasteredSlab(plaster)), "pre_columbian_plastered_stone_slab");
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_plastered_stone_stairs",
                    new DyeablePlasteredStairs(dyeableBase.defaultBlockState(), plaster)), "pre_columbian_plastered_stone_stairs");
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_plastered_stone_window",
                    new PaintWindowBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).noOcclusion(),
                            VoxelShapes.PLASTERED_STONE_WINDOW_SHAPES)), "pre_columbian_plastered_stone_window");
        }

        MapColor defenceColour = STONE_COLOURS.get("stone");
        register(ExtraAdditionsCategory.FRENCH, "french_arrowslit", new ArrowslitBlock(stone(defenceColour)));
        register(ExtraAdditionsCategory.FRENCH, "french_machicolation", new MachicolationBlock(stone(defenceColour)));

        {
            MapColor colour = STONE_COLOURS.get("stone");
            Block masonry = register(ExtraAdditionsCategory.GERMAN, "german_masonry", new MasonryBlock(solidStone(colour)));
            TOOLTIPS.put(masonry, CROSS_NOTE);
            register(ExtraAdditionsCategory.GERMAN, "german_masonry_stairs",
                    new MasonryStairsBlock(masonry.defaultBlockState(), solidStone(colour)));
            TOOLTIPS.put(register(ExtraAdditionsCategory.GERMAN, "german_masonry_slab", new MasonrySlabBlock(solidStone(colour))), CROSS_NOTE);
            TOOLTIPS.put(register(ExtraAdditionsCategory.GERMAN, "german_masonry_wall", new MasonryWallBlock(solidStone(colour))), CROSS_NOTE);
            TOOLTIPS.put(register(ExtraAdditionsCategory.GERMAN, "german_masonry_plate", new MasonryPlateBlock(solidStone(colour))), CROSS_NOTE);
            register(ExtraAdditionsCategory.GERMAN, "german_masonry_edge", new MasonryEdgeBlock(solidStone(colour)));
        }

        register(ExtraAdditionsCategory.GERMAN, "german_chimney",
                new ChimneyBlock(stone(STONE_COLOURS.get("stone"))));

        register(ExtraAdditionsCategory.GERMAN, "german_fireplace",
                new FireplaceBlock(hearth(stone(STONE_COLOURS.get("stone"))), FenceMaterial.STONE));
        register(ExtraAdditionsCategory.FRENCH, "french_fireplace",
                new FireplaceBlock(hearth(stone(STONE_COLOURS.get("limestone"))), FenceMaterial.LIMESTONE));
        TOOLTIPS.put(register(ExtraAdditionsCategory.FRENCH, "french_gargoyle", new GargoyleBlock(stone(STONE_COLOURS.get("limestone")))),
                new String[]{"tooltip.dotea.gargoyle.1", "tooltip.dotea.gargoyle.2"});

        MapColor basinColour = STONE_COLOURS.get("stone");
        for (Block basinPiece : new Block[]{
                registerPool("german_pool", new PoolBlock(stone(basinColour))),
                registerPool("german_small_pool", new SmallPoolBlock(stone(basinColour))),
                register(ExtraAdditionsCategory.GERMAN, "german_water_jet", new WaterJetBlock(stone(basinColour))),
                register(ExtraAdditionsCategory.GERMAN, "german_faucet", new FaucetBlock(stone(basinColour)))}) {
            WATER_TINTED.add(basinPiece);
            WATER_TINTED_ICONS.add(basinPiece);
        }
        TRICKLE = Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(MOD_ID, "water_flowing_trickle"),
                new FlowingTrickleBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion().replaceable()
                        .noLootTable().sound(SoundType.EMPTY)));
        WATER_TINTED.add(TRICKLE);
        SEAT = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(MOD_ID, "seat"),
                net.minecraft.world.entity.EntityType.Builder.<SeatEntity>of(SeatEntity::new, net.minecraft.world.entity.MobCategory.MISC)
                        .sized(0.01F, 0.01F).noSave().noSummon().fireImmune().clientTrackingRange(8).updateInterval(20)
                        .build("seat"));
        TOOLTIPS.put(register(ExtraAdditionsCategory.JAPANESE, "japanese_timber_frame", new WoodTimberFrameBlock(wood("oak"))), CONNECTING_NOTE);
        register(ExtraAdditionsCategory.JAPANESE, "japanese_timber_frame_pillar", new WoodTimberFramePillarBlock(wood("oak")));
        for (String wood : WOODS) {
            if (wood.equals("oak")) {
                register(ExtraAdditionsCategory.GERMAN, "german_wood_baluster", new WoodBalusterBlock(wood(wood)));
            }
            

                                                        }

        register(ExtraAdditionsCategory.JAPANESE, "irori_fireplace", new WoodIroriFireplaceBlock(hearth(wood("oak"))));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_glass_pane", new WoodGlassPaneBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_fancy_railing", new WoodFancyRailingBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                            .mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F).noOcclusion()));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_railing", new WoodRailingBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                            .mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F).noOcclusion()));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_window", new WoodWindowBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_shutters", new WoodShuttersBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                            .mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F).noOcclusion()));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_tall_shutters", new WoodTallShuttersBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                            .mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F).noOcclusion()));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_paper_wall", new WoodPaperWallBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(1.5F, 1.5F)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_paper_wall_squared", new WoodPaperWallSquaredBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(1.5F, 1.5F)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_paper_wall_window", new WoodPaperWallWindowBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(1.5F, 1.5F)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_decorated_paper_window", new WoodPaperDecoratedWindowBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(1.5F, 1.5F).noOcclusion()));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_paper_wall_grid", new WoodPaperWallGridBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(1.5F, 1.5F)));
        Block flowery = register(ExtraAdditionsCategory.JAPANESE, "japanese_paper_wall_flowery", new WoodPaperWallFloweryBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(1.5F, 1.5F)));
        TOOLTIPS.put(flowery, new String[]{"tooltip.dotea.paper_wall_flowery"});
        TOOLTIPS.put(register(ExtraAdditionsCategory.JAPANESE, "japanese_paper_wall_flat", new WoodPaperWallFlatBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(1.5F, 1.5F))), CONNECTING_NOTE);
        register(ExtraAdditionsCategory.JAPANESE, "japanese_sliding_paper_door", new WoodSlidingPaperDoorBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(1.5F, 1.5F)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_foundation_column", new WoodFoundationColumnBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                            .mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_foundation_column_slab", new WoodFoundationColumnSlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                            .mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_roof_support", new WoodRoofSupportBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).noOcclusion()));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_paper_door", new WoodPaperDoorBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL)
                            .strength(1.5F, 1.5F)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_foundation", new WoodFoundationBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                            .mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F)));
        Block boards = register(ExtraAdditionsCategory.JAPANESE, "japanese_boards", new WoodBoardsBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD).strength(3.0F, 5.0F)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_boards_edge", new WoodBoardsEdgeBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                            .mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_boards_slab", new WoodBoardsSlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                            .mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_boards_stairs", new WoodBoardsStairsBlock(() -> boards,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)));
        register(ExtraAdditionsCategory.JAPANESE, "japanese_boards_plate", new WoodBoardsPlateBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                            .mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F)));

        BlockBehaviour.Properties reinforcedProps = BlockBehaviour.Properties.of()
                .mapColor(STONE_COLOURS.get("stone")).strength(2.0F, 6.0F).requiresCorrectToolForDrops()
                .sound(SoundType.METAL).noOcclusion();
        register(ExtraAdditionsCategory.FRENCH, "french_black_reinforced_wrought_iron_fence", new ReinforcedBlackFenceBlock(reinforcedProps));
        register(ExtraAdditionsCategory.FRENCH, "french_golden_reinforced_wrought_iron_fence", new ReinforcedGoldenFenceBlock(reinforcedProps));

        {
            BlockBehaviour.Properties paintedProps = BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS);
            Block paintedBase = register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_painted_stone",
                    new DyeablePaintedStoneBlock(paintedProps));
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_painted_stone_stairs",
                    new DyeablePlasteredStairs(paintedBase.defaultBlockState(), paintedProps)), "pre_columbian_painted_stone_stairs");
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_painted_stone_slab",
                    new DyeablePlasteredSlab(paintedProps)), "pre_columbian_painted_stone_slab");
            registerDyeable(register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_painted_stone_plate",
                    new DyeablePlasteredPlate(paintedProps)), "pre_columbian_painted_stone_plate");
            Block paintedEdge = register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_painted_stone_edge",
                    new PaintedEdgeBlock(paintedProps));
            registerDyeable(paintedEdge, "pre_columbian_painted_stone_edge");
            Block paintedRimmed = register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_painted_rimmed_stone",
                    new DyeablePaintedStoneBlock(paintedProps));
            for (Block block : new Block[]{paintedBase, paintedRimmed}) {
                DYEABLE_BLOCKS.add(block);
                ORIGINAL_TINTS.put(block, 0xFFFFFF);
                PAINTED_STONES.add(block);
            }
            PaintedStoneBlockEntity.register(paintedBase, paintedRimmed, paintedEdge, PLASTERED_EDGE);
        }

        CrenelationColours.register();
        CrenelationPaintingRecipe.register();
        Block paintedCrenelation = register(ExtraAdditionsCategory.PRE_COLOMBIAN, "pre_columbian_painted_crenelation",
                new PaintedCrenelationBlock(stone(MapColor.SNOW)));
        DYED_BLOCKS.add(paintedCrenelation);
        TOOLTIPS.put(paintedCrenelation, CRENELATION_NOTE);
        DyedBlockEntity.register(DYED_BLOCKS.toArray(new Block[0]));

        Block lantern = register(ExtraAdditionsCategory.JAPANESE, "japanese_paper_lantern",
                new DyeablePaperLanternBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL)
                        .noOcclusion().noCollission().lightLevel(state -> 12)));
        DYEABLE_BLOCKS.add(lantern);
        ORIGINAL_TINTS.put(lantern, 0xD01616);

        DYEABLE_BLOCKS.add(register(ExtraAdditionsCategory.JAPANESE, "japanese_cushion", new DyeableCushionBlock(
                BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                        .mapColor(Blocks.WHITE_WOOL.defaultMapColor()).strength(2.0F, 6.0F).noOcclusion())));

        new SignSet("japanese_timber_frame", BlockSetType.SPRUCE, MapColor.TERRACOTTA_WHITE, "charred_spruce", true);
        new SignSet("red_painted_timber_frame", BlockSetType.ACACIA, MapColor.COLOR_RED, "red_painted", false);

        new SignSet("oak_timber_frame", BlockSetType.OAK, Blocks.OAK_PLANKS.defaultMapColor(), "oak", false);
        new SignSet("spruce_timber_frame", BlockSetType.SPRUCE, Blocks.SPRUCE_PLANKS.defaultMapColor(), "spruce", false);
        new SignSet("birch_timber_frame", BlockSetType.BIRCH, Blocks.BIRCH_PLANKS.defaultMapColor(), "birch", false);
        new SignSet("jungle_timber_frame", BlockSetType.JUNGLE, Blocks.JUNGLE_PLANKS.defaultMapColor(), "jungle", false);
        new SignSet("acacia_timber_frame", BlockSetType.ACACIA, Blocks.ACACIA_PLANKS.defaultMapColor(), "acacia", false);
        new SignSet("dark_oak_timber_frame", BlockSetType.DARK_OAK, Blocks.DARK_OAK_PLANKS.defaultMapColor(), "dark_oak", false);
        new SignSet("mangrove_timber_frame", BlockSetType.MANGROVE, Blocks.MANGROVE_PLANKS.defaultMapColor(), "mangrove", false);
        new SignSet("cherry_timber_frame", BlockSetType.CHERRY, Blocks.CHERRY_PLANKS.defaultMapColor(), "cherry", false);
        new SignSet("bamboo_timber_frame", BlockSetType.BAMBOO, Blocks.BAMBOO_PLANKS.defaultMapColor(), "bamboo", false);
        new SignSet("crimson_timber_frame", BlockSetType.CRIMSON, Blocks.CRIMSON_PLANKS.defaultMapColor(), "crimson", false);
        new SignSet("warped_timber_frame", BlockSetType.WARPED, Blocks.WARPED_PLANKS.defaultMapColor(), "warped", false);

        for (SignSet set : SignSet.ALL) {
            if (!set.isPrimary()) {
                continue;
            }
            CATEGORY_BLOCKS.get(ExtraAdditionsCategory.JAPANESE).add(set.sign);
            CATEGORY_BLOCKS.get(ExtraAdditionsCategory.JAPANESE).add(set.hangingSign);
        }

        TAB_ICON = Registry.register(BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "creative_tab_icon"), new Item(new Item.Properties()));
    }

    private static boolean initialised = false;

    public static Item TAB_ICON;

    public static List<ItemLike> tabItems() {
        List<ItemLike> allItems = new ArrayList<>();
        for (ExtraAdditionsCategory category : ExtraAdditionsCategory.values()) {
            allItems.addAll(CATEGORY_BLOCKS.get(category));
            allItems.addAll(CATEGORY_ITEMS.get(category));
        }
        return allItems;
    }

    public static CreativeModeTab EXTRA_ADDITIONS_TAB;

    private static Item registerItem(ExtraAdditionsCategory category, String name) {
        Item item = Registry.register(BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(MOD_ID, name), new Item(new Item.Properties()));
        CATEGORY_ITEMS.get(category).add(item);
        return item;
    }

    private static Block register(ExtraAdditionsCategory category, String name, Block block) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
        Registry.register(BuiltInRegistries.BLOCK, id, block);
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()));
        CREATIVE_ORDER.add(block);
        CATEGORY_BLOCKS.get(category).add(block);
        for (String cutout : CUTOUT_NAMES) {
            if (cutout.startsWith("_") ? name.endsWith(cutout) : name.equals(cutout)) {
                CUTOUT.add(block);
                break;
            }
        }
        return block;
    }
}
