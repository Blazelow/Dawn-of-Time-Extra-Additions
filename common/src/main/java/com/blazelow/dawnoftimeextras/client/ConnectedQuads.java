package com.blazelow.dawnoftimeextras.client;

import com.blazelow.dawnoftimeextras.ConnectedLayout;
import com.blazelow.dawnoftimeextras.DawnOfTimeExtras;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;

public final class ConnectedQuads {
    private static final Map<String, List<String>> GROUPS = buildGroups();
    private static final int COLUMNS = 8;
    private static final int ROWS = 6;
    private static final int[][] OFFSETS = buildOffsets();

    private static final Map<String, Set<Block>> MEMBERS = new ConcurrentHashMap<>();
    private static final Map<String, TextureAtlasSprite[]> TILES = new ConcurrentHashMap<>();

    private final Map<BakedQuad, Prepared> prepared = new ConcurrentHashMap<>();
    private final String group;

    public ConnectedQuads(String group) {
        this.group = group;
    }

    public static boolean connects(String path) {
        return GROUPS.containsKey(path);
    }

    public static void clearTiles() {
        TILES.clear();
    }

    private static Map<String, List<String>> buildGroups() {
        Map<String, List<String>> groups = new java.util.LinkedHashMap<>();
        List<String> masonry = List.of("german_masonry", "german_masonry_stairs", "german_masonry_slab", "german_masonry_wall",
                "german_masonry_plate", "german_masonry_edge");
        for (String id : masonry) {
            groups.put(id, masonry);
        }
        for (String id : List.of("japanese_timber_frame", "japanese_paper_wall_flat", "roman_red_fresco", "roman_black_fresco")) {
            groups.put(id, List.of(id));
        }
        return groups;
    }

    private static Set<Block> membersOf(String group) {
        return MEMBERS.computeIfAbsent(group, key -> {
            Set<Block> set = new HashSet<>();
            for (String id : GROUPS.get(key)) {
                set.add(BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, id)));
            }
            return set;
        });
    }

    private static int[][] buildOffsets() {
        List<int[]> list = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    int nonZero = (x != 0 ? 1 : 0) + (y != 0 ? 1 : 0) + (z != 0 ? 1 : 0);
                    if (nonZero == 1 || nonZero == 2) {
                        list.add(new int[]{x, y, z});
                    }
                }
            }
        }
        return list.toArray(new int[0][]);
    }

    private static int bit(int x, int y, int z) {
        return 1 << ((x + 1) * 9 + (y + 1) * 3 + (z + 1));
    }

    public int mask(BlockAndTintGetter level, BlockPos pos) {
        int mask = 0;
        Set<Block> set = membersOf(group);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int[] o : OFFSETS) {
            cursor.set(pos.getX() + o[0], pos.getY() + o[1], pos.getZ() + o[2]);
            if (set.contains(level.getBlockState(cursor).getBlock())) {
                mask |= bit(o[0], o[1], o[2]);
            }
        }
        return mask;
    }

    public List<BakedQuad> apply(List<BakedQuad> quads, int mask) {
        if (quads.isEmpty()) {
            return quads;
        }
        List<BakedQuad> out = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            Prepared p = prepared.computeIfAbsent(quad, Prepared::new);
            out.add(p.valid ? p.convert(quad, mask) : quad);
        }
        return out;
    }

    private static final class Prepared {
        final boolean valid;
        String base;
        Direction right;
        Direction up;
        float[] fracU = new float[4];
        float[] fracV = new float[4];
        final AtomicReferenceArray<BakedQuad> converted = new AtomicReferenceArray<>(COLUMNS * ROWS);

        Prepared(BakedQuad quad) {
            TextureAtlasSprite sprite = quad.getSprite();
            ResourceLocation name = sprite.contents().name();
            boolean ok = name.getNamespace().equals(DawnOfTimeExtras.MOD_ID) && name.getPath().startsWith("block/")
                    && !name.getPath().startsWith("block/ctm/");
            if (ok) {
                base = name.getPath().substring("block/".length());
                ok = tileSprite(base, 0, 0) != null;
            }
            if (ok) {
                int[] v = quad.getVertices();
                float u0 = sprite.getU0();
                float u1 = sprite.getU1();
                float v0 = sprite.getV0();
                float v1 = sprite.getV1();
                float[][] pos = new float[4][3];
                for (int i = 0; i < 4; i++) {
                    pos[i][0] = Float.intBitsToFloat(v[i * 8]);
                    pos[i][1] = Float.intBitsToFloat(v[i * 8 + 1]);
                    pos[i][2] = Float.intBitsToFloat(v[i * 8 + 2]);
                    fracU[i] = (Float.intBitsToFloat(v[i * 8 + 4]) - u0) / (u1 - u0);
                    fracV[i] = (Float.intBitsToFloat(v[i * 8 + 5]) - v0) / (v1 - v0);
                }
                float[] gradU = null;
                float[] gradV = null;
                for (int j = 1; j < 4 && gradU == null; j++) {
                    for (int k = j + 1; k < 4 && gradU == null; k++) {
                        float duj = fracU[j] - fracU[0];
                        float dvj = fracV[j] - fracV[0];
                        float duk = fracU[k] - fracU[0];
                        float dvk = fracV[k] - fracV[0];
                        float det = duj * dvk - duk * dvj;
                        if (Math.abs(det) > 1.0E-6F) {
                            gradU = new float[3];
                            gradV = new float[3];
                            for (int c = 0; c < 3; c++) {
                                float dpj = pos[j][c] - pos[0][c];
                                float dpk = pos[k][c] - pos[0][c];
                                gradU[c] = (dvk * dpj - dvj * dpk) / det;
                                gradV[c] = (-duk * dpj + duj * dpk) / det;
                            }
                        }
                    }
                }
                if (gradU == null) {
                    ok = false;
                } else {
                    right = nearest(gradU[0], gradU[1], gradU[2]);
                    up = nearest(-gradV[0], -gradV[1], -gradV[2]);
                    ok = right.getAxis() != up.getAxis();
                }
            }
            this.valid = ok;
        }

        private static Direction nearest(float x, float y, float z) {
            float ax = Math.abs(x);
            float ay = Math.abs(y);
            float az = Math.abs(z);
            if (ax >= ay && ax >= az) {
                return x >= 0 ? Direction.EAST : Direction.WEST;
            }
            if (ay >= az) {
                return y >= 0 ? Direction.UP : Direction.DOWN;
            }
            return z >= 0 ? Direction.SOUTH : Direction.NORTH;
        }

        private boolean has(int mask, Direction a, int sa, Direction b, int sb) {
            int x = a.getStepX() * sa + b.getStepX() * sb;
            int y = a.getStepY() * sa + b.getStepY() * sb;
            int z = a.getStepZ() * sa + b.getStepZ() * sb;
            return (mask & bit(x, y, z)) != 0;
        }

        private boolean has(int mask, Direction a, int sa) {
            return (mask & bit(a.getStepX() * sa, a.getStepY() * sa, a.getStepZ() * sa)) != 0;
        }

        BakedQuad convert(BakedQuad quad, int mask) {
            boolean top = has(mask, up, 1);
            boolean bottom = has(mask, up, -1);
            boolean rightHas = has(mask, right, 1);
            boolean left = has(mask, right, -1);
            boolean topRight = has(mask, up, 1, right, 1);
            boolean topLeft = has(mask, up, 1, right, -1);
            boolean bottomRight = has(mask, up, -1, right, 1);
            boolean bottomLeft = has(mask, up, -1, right, -1);
            int[] tile = ConnectedLayout.tile(top, topRight, rightHas, bottomRight, bottom, bottomLeft, left, topLeft);
            int index = tile[1] * COLUMNS + tile[0];
            BakedQuad cached = converted.get(index);
            if (cached != null) {
                return cached;
            }
            TextureAtlasSprite sprite = tileSprite(base, tile[0], tile[1]);
            if (sprite == null) {
                return quad;
            }
            int[] v = quad.getVertices().clone();
            for (int i = 0; i < 4; i++) {
                float u = sprite.getU0() + fracU[i] * (sprite.getU1() - sprite.getU0());
                float w = sprite.getV0() + fracV[i] * (sprite.getV1() - sprite.getV0());
                v[i * 8 + 4] = Float.floatToRawIntBits(u);
                v[i * 8 + 5] = Float.floatToRawIntBits(w);
            }
            BakedQuad result = Quads.copy(quad, v, quad.getTintIndex(), quad.getDirection(), sprite);
            converted.set(index, result);
            return result;
        }
    }

    private static TextureAtlasSprite tileSprite(String base, int x, int y) {
        TextureAtlasSprite[] array = TILES.computeIfAbsent(base, key -> new TextureAtlasSprite[COLUMNS * ROWS]);
        int index = y * COLUMNS + x;
        TextureAtlasSprite sprite = array[index];
        if (sprite == null) {
            sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(
                    ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, "block/ctm/" + base + "_" + x + "_" + y));
            if (sprite.contents().name().getPath().equals("missingno")) {
                return null;
            }
            array[index] = sprite;
        }
        return sprite;
    }
}
