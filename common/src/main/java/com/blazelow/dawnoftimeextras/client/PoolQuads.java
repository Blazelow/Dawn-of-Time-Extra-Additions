package com.blazelow.dawnoftimeextras.client;

import com.blazelow.dawnoftimeextras.DawnOfTimeExtras;
import com.blazelow.dawnoftimeextras.FenceMaterial;
import com.blazelow.dawnoftimeextras.StoneFancyFenceBlock;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class PoolQuads {
    private static final String[] MATERIALS = {"stone", "andesite", "basalt", "blackstone", "calcite", "dark_prismarine",
            "deepslate", "diorite", "dripstone", "end_stone", "granite", "limestone", "netherrack", "prismarine", "purpur",
            "quartz", "red_sandstone", "sandstone", "tuff"};

    private PoolQuads() {
    }

    public record Rims(Map<FenceMaterial, Map<Direction, List<BakedQuad>>> pool,
                       Map<FenceMaterial, Map<Direction, List<BakedQuad>>> small) {
    }

    public static List<ResourceLocation> rimModels() {
        List<ResourceLocation> models = new ArrayList<>();
        for (String material : MATERIALS) {
            for (String kind : new String[]{"pool_side", "pool_side_small", "small_pool_side"}) {
                models.add(id(material, kind));
            }
        }
        return models;
    }

    private static ResourceLocation id(String material, String kind) {
        if (material.equals("stone")) {
            return ResourceLocation.fromNamespaceAndPath("dawnoftimebuilder", "block/german/stone_bricks_" + kind);
        }
        return ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, "block/" + material + "_" + kind);
    }

    public static Rims rims(Function<ResourceLocation, BakedModel> lookup) {
        Map<FenceMaterial, Map<Direction, List<BakedQuad>>> pool = new EnumMap<>(FenceMaterial.class);
        Map<FenceMaterial, Map<Direction, List<BakedQuad>>> small = new EnumMap<>(FenceMaterial.class);
        for (String material : MATERIALS) {
            FenceMaterial key = null;
            for (FenceMaterial candidate : FenceMaterial.values()) {
                if (candidate.getSerializedName().equals(material)) {
                    key = candidate;
                    break;
                }
            }
            if (key == null) {
                continue;
            }
            Map<Direction, List<BakedQuad>> full = rotate(quadsOf(lookup.apply(id(material, "pool_side"))));
            Map<Direction, List<BakedQuad>> inset = rotate(quadsOf(lookup.apply(id(material, "pool_side_small"))));
            Map<Direction, List<BakedQuad>> rims = new EnumMap<>(Direction.class);
            rims.put(Direction.EAST, full.get(Direction.EAST));
            rims.put(Direction.WEST, full.get(Direction.WEST));
            rims.put(Direction.NORTH, inset.get(Direction.NORTH));
            rims.put(Direction.SOUTH, inset.get(Direction.SOUTH));
            pool.put(key, rims);
            small.put(key, rotate(quadsOf(lookup.apply(id(material, "small_pool_side")))));
        }
        return new Rims(pool, small);
    }

    private static List<BakedQuad> quadsOf(BakedModel baked) {
        List<BakedQuad> quads = new ArrayList<>();
        if (baked == null) {
            return quads;
        }
        RandomSource random = RandomSource.create();
        quads.addAll(baked.getQuads(null, null, random));
        for (Direction direction : Direction.values()) {
            quads.addAll(baked.getQuads(null, direction, random));
        }
        return quads;
    }

    public static int openSides(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        int mask = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(direction)).getBlock() != state.getBlock()) {
                mask |= 1 << direction.get2DDataValue();
            }
        }
        return mask;
    }

    public static List<BakedQuad> append(List<BakedQuad> base, Map<FenceMaterial, Map<Direction, List<BakedQuad>>> rims,
                                         BlockState state, int mask) {
        Map<Direction, List<BakedQuad>> own = rims.get(state.getValue(StoneFancyFenceBlock.MATERIAL));
        if (own == null) {
            return base;
        }
        List<BakedQuad> quads = new ArrayList<>(base);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if ((mask & (1 << direction.get2DDataValue())) != 0) {
                quads.addAll(own.get(direction));
            }
        }
        return quads;
    }

    public static Map<Direction, List<BakedQuad>> rotate(List<BakedQuad> southWall) {
        Map<Direction, List<BakedQuad>> result = new EnumMap<>(Direction.class);
        int steps = 0;
        for (Direction target : new Direction[]{Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST}) {
            List<BakedQuad> quads = new ArrayList<>();
            for (BakedQuad quad : southWall) {
                quads.add(turn(quad, steps));
            }
            result.put(target, quads);
            steps++;
        }
        return result;
    }

    private static BakedQuad turn(BakedQuad quad, int steps) {
        if (steps == 0) {
            return quad;
        }
        int[] vertices = quad.getVertices().clone();
        Direction direction = quad.getDirection();
        for (int step = 0; step < steps; step++) {
            for (int i = 0; i < 4; i++) {
                float x = Float.intBitsToFloat(vertices[i * 8]);
                float z = Float.intBitsToFloat(vertices[i * 8 + 2]);
                vertices[i * 8] = Float.floatToRawIntBits(1.0F - z);
                vertices[i * 8 + 2] = Float.floatToRawIntBits(x);
                int normal = vertices[i * 8 + 7];
                byte nx = (byte) (normal & 0xFF);
                byte nz = (byte) ((normal >> 16) & 0xFF);
                int rotatedX = (-nz) & 0xFF;
                int rotatedZ = nx & 0xFF;
                vertices[i * 8 + 7] = (normal & 0xFF00) | rotatedX | (rotatedZ << 16);
            }
            if (direction.getAxis().isHorizontal()) {
                direction = direction.getClockWise();
            }
        }
        return Quads.copy(quad, vertices, quad.getTintIndex(), direction, quad.getSprite());
    }
}
