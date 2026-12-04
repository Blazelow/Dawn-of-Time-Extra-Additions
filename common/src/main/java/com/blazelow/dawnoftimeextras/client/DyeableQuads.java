package com.blazelow.dawnoftimeextras.client;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public final class DyeableQuads {
    private DyeableQuads() {
    }

    public static List<BakedQuad> tint(List<BakedQuad> quads) {
        List<BakedQuad> tinted = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            tinted.add(quad.getTintIndex() == 0 ? quad
                    : Quads.copy(quad, quad.getVertices(), 0, quad.getDirection(), quad.getSprite()));
        }
        return tinted;
    }

    public static List<BakedQuad> layer(List<BakedQuad> quads, ResourceLocation source, TextureAtlasSprite fabric,
                                        TextureAtlasSprite frame, TextureAtlasSprite gold) {
        List<BakedQuad> out = new ArrayList<>(quads.size() + 4);
        for (BakedQuad quad : quads) {
            if (quad.getSprite().contents().name().equals(source)) {
                out.add(remap(quad, fabric, 0, 0));
                out.add(remap(quad, frame, 2, 0));
                if (gold != null) {
                    out.add(remap(quad, gold, -1, 0));
                }
            } else {
                out.add(quad.getTintIndex() >= 0 || gold != null && quad.getSprite().contents().name().equals(gold.contents().name()) ? quad
                        : Quads.copy(quad, quad.getVertices(), 2, quad.getDirection(), quad.getSprite()));
            }
        }
        return out;
    }

    public static TextureAtlasSprite optional(TextureAtlasSprite sprite) {
        return sprite.contents().name().getPath().equals("missingno") ? null : sprite;
    }

    private static BakedQuad remap(BakedQuad quad, TextureAtlasSprite target, int tint, float offset) {
        int[] vertices = quad.getVertices().clone();
        TextureAtlasSprite source = quad.getSprite();
        Vec3i normal = quad.getDirection().getNormal();
        for (int i = 0; i < 4; i++) {
            int o = i * 8;
            vertices[o] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[o]) + normal.getX() * offset);
            vertices[o + 1] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[o + 1]) + normal.getY() * offset);
            vertices[o + 2] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[o + 2]) + normal.getZ() * offset);
            float u = (Float.intBitsToFloat(vertices[o + 4]) - source.getU0()) / (source.getU1() - source.getU0());
            float v = (Float.intBitsToFloat(vertices[o + 5]) - source.getV0()) / (source.getV1() - source.getV0());
            vertices[o + 4] = Float.floatToRawIntBits(target.getU0() + u * (target.getU1() - target.getU0()));
            vertices[o + 5] = Float.floatToRawIntBits(target.getV0() + v * (target.getV1() - target.getV0()));
        }
        return new BakedQuad(vertices, tint, quad.getDirection(), target, quad.isShade());
    }
}
