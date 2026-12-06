package com.blazelow.dawnoftimeextras.client;

import com.blazelow.dawnoftimeextras.painted.DecorationCatalog;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class PaintedQuads {
    private static final boolean SHADOW = !"false".equals(System.getProperty("dotea.paintedShadow"));
    private static final float PATTERN_OFFSET = 0.1F;
    private static final float PATTERN_CENTRE = 9.0F / 16.0F;
    private static final float SHADOW_OFFSET = 0.05F;
    private static final float RELIEF_OFFSET = 0.15F;
    public static final String[] BLOCK_IDS = {"pre_columbian_painted_stone", "pre_columbian_painted_rimmed_stone"};
    public static final String[] SHAPED_BLOCK_IDS = {"pre_columbian_painted_stone_edge", "pre_columbian_plastered_stone_edge"};

    private PaintedQuads() {
    }

    public record Decoration(Map<Direction, BakedQuad> pattern, Map<Direction, BakedQuad> shadow, Map<Direction, BakedQuad> relief,
                             TextureAtlasSprite patternSprite, TextureAtlasSprite shadowSprite, TextureAtlasSprite reliefSprite,
                             boolean centred, int shadowTint) {
    }

    public static Map<ResourceLocation, Decoration> bake(Function<ResourceLocation, TextureAtlasSprite> sprites) {
        Map<ResourceLocation, Decoration> baked = new HashMap<>();
        for (DecorationCatalog.Entry entry : DecorationCatalog.entries()) {
            TextureAtlasSprite pattern = sprites.apply(entry.texture());
            TextureAtlasSprite shadowSprite = sprites.apply(entry.shadow());
            TextureAtlasSprite reliefSprite = sprites.apply(entry.relief());
            int shadowTint = entry.kind().dyeable() || (entry.shadow().getPath().contains("painted_shadow/dot_") || entry.shadow().getPath().endsWith("_round")) ? 0 : 1;
            Map<Direction, BakedQuad> shadow = SHADOW ? bakeFaces(shadowSprite, SHADOW_OFFSET, shadowTint) : Map.of();
            Map<Direction, BakedQuad> relief = bakeFaces(reliefSprite, RELIEF_OFFSET, -1);
            baked.put(entry.item(), new Decoration(bakeFaces(pattern, PATTERN_OFFSET, -1), shadow, relief,
                    pattern, shadowSprite, reliefSprite, entry.kind().dyeable(), shadowTint));
        }
        return Map.copyOf(baked);
    }

    public static void addCubeFace(List<BakedQuad> quads, Decoration decoration, Direction side) {
        BakedQuad shadow = decoration.shadow().get(side);
        if (shadow != null) {
            quads.add(shadow);
        }
        quads.add(decoration.pattern().get(side));
        quads.add(decoration.relief().get(side));
    }

    private static Map<Direction, BakedQuad> bakeFaces(TextureAtlasSprite sprite, float offset, int tint) {
        FaceBakery bakery = new FaceBakery();
        Map<Direction, BakedQuad> faces = new EnumMap<>(Direction.class);
        BlockElementFace northFace = new BlockElementFace(null, tint, "#all", new BlockFaceUV(new float[]{0, 0, 16, 16}, 0));
        faces.put(Direction.NORTH, bakery.bakeQuad(new Vector3f(0, 0, -offset), new Vector3f(16, 16, -offset),
                northFace, sprite, Direction.NORTH, BlockModelRotation.X0_Y0, null, true, new net.minecraft.resources.ResourceLocation("dotea", "painted")));
        faces.put(Direction.EAST, bakery.bakeQuad(new Vector3f(0, 0, -offset), new Vector3f(16, 16, -offset),
                northFace, sprite, Direction.NORTH, BlockModelRotation.X0_Y90, null, true, new net.minecraft.resources.ResourceLocation("dotea", "painted")));
        faces.put(Direction.SOUTH, bakery.bakeQuad(new Vector3f(0, 0, -offset), new Vector3f(16, 16, -offset),
                northFace, sprite, Direction.NORTH, BlockModelRotation.X0_Y180, null, true, new net.minecraft.resources.ResourceLocation("dotea", "painted")));
        faces.put(Direction.WEST, bakery.bakeQuad(new Vector3f(0, 0, -offset), new Vector3f(16, 16, -offset),
                northFace, sprite, Direction.NORTH, BlockModelRotation.X0_Y270, null, true, new net.minecraft.resources.ResourceLocation("dotea", "painted")));
        BlockElementFace upFace = new BlockElementFace(null, tint, "#all", new BlockFaceUV(new float[]{0, 0, 16, 16}, 0));
        faces.put(Direction.UP, bakery.bakeQuad(new Vector3f(0, 16 + offset, 0), new Vector3f(16, 16 + offset, 16),
                upFace, sprite, Direction.UP, BlockModelRotation.X0_Y0, null, true, new net.minecraft.resources.ResourceLocation("dotea", "painted")));
        faces.put(Direction.DOWN, bakery.bakeQuad(new Vector3f(0, -offset, 0), new Vector3f(16, -offset, 16),
                upFace, sprite, Direction.DOWN, BlockModelRotation.X0_Y0, null, true, new net.minecraft.resources.ResourceLocation("dotea", "painted")));
        return Map.copyOf(faces);
    }

    public static List<BakedQuad> shaped(Map<ResourceLocation, Decoration> decorations, List<BakedQuad> base,
                                         Map<Direction, ResourceLocation> faces) {
        if (base.isEmpty() || faces.isEmpty()) {
            return base;
        }
        List<BakedQuad> quads = null;
        for (BakedQuad quad : base) {
            ResourceLocation template = faces.get(quad.getDirection());
            Decoration decoration = template == null ? null : decorations.get(template);
            if (decoration == null) {
                continue;
            }
            if (quads == null) {
                quads = new ArrayList<>(base);
            }
            if (SHADOW) {
                quads.add(overlay(quad, decoration.shadowSprite(), SHADOW_OFFSET, decoration.shadowTint(), decoration.centred()));
            }
            quads.add(overlay(quad, decoration.patternSprite(), PATTERN_OFFSET, -1, decoration.centred()));
            quads.add(overlay(quad, decoration.reliefSprite(), RELIEF_OFFSET, -1, decoration.centred()));
        }
        return quads == null ? base : quads;
    }

    private static BakedQuad overlay(BakedQuad quad, TextureAtlasSprite sprite, float offset, int tint, boolean centred) {
        int[] vertices = quad.getVertices().clone();
        Direction direction = quad.getDirection();
        float shift = offset / 16.0F;
        float lowest = Float.MAX_VALUE;
        float highest = -Float.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            float vy = Float.intBitsToFloat(vertices[i * 8 + 1]);
            lowest = Math.min(lowest, vy);
            highest = Math.max(highest, vy);
        }
        float middle = (lowest + highest) / 2.0F;
        boolean sideFace = direction.getAxis().isHorizontal();
        for (int i = 0; i < 4; i++) {
            float x = Float.intBitsToFloat(vertices[i * 8]);
            float y = Float.intBitsToFloat(vertices[i * 8 + 1]);
            float z = Float.intBitsToFloat(vertices[i * 8 + 2]);
            float u;
            float v;
            switch (direction) {
                case NORTH -> {
                    u = 1.0F - x;
                    v = 1.0F - y;
                }
                case SOUTH -> {
                    u = x;
                    v = 1.0F - y;
                }
                case EAST -> {
                    u = 1.0F - z;
                    v = 1.0F - y;
                }
                case WEST -> {
                    u = z;
                    v = 1.0F - y;
                }
                case UP -> {
                    u = x;
                    v = z;
                }
                default -> {
                    u = x;
                    v = 1.0F - z;
                }
            }
            if (centred && sideFace) {
                v = PATTERN_CENTRE + middle - y;
            }
            vertices[i * 8] = Float.floatToRawIntBits(x + direction.getStepX() * shift);
            vertices[i * 8 + 1] = Float.floatToRawIntBits(y + direction.getStepY() * shift);
            vertices[i * 8 + 2] = Float.floatToRawIntBits(z + direction.getStepZ() * shift);
            vertices[i * 8 + 4] = Float.floatToRawIntBits(sprite.getU0() + (sprite.getU1() - sprite.getU0()) * u);
            vertices[i * 8 + 5] = Float.floatToRawIntBits(sprite.getV0() + (sprite.getV1() - sprite.getV0()) * v);
        }
        return new BakedQuad(vertices, tint, direction, sprite, true);
    }
}
