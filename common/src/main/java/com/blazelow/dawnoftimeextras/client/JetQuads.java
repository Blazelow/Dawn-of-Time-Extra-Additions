package com.blazelow.dawnoftimeextras.client;

import com.blazelow.dawnoftimeextras.IrisBridge;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;

public final class JetQuads {
    private static final float OFFSET = 0.003F;

    private static boolean logged;

    private JetQuads() {
    }

    public static List<BakedQuad> apply(List<BakedQuad> base, TextureAtlasSprite water) {
        if (base.isEmpty() || !IrisBridge.shadersActive() || IrisBridge.packUsesWholeBlock()) {
            return base;
        }
        List<BakedQuad> out = null;
        for (BakedQuad quad : base) {
            ResourceLocation name = quad.getSprite().contents().name();
            if (name.getNamespace().equals("dawnoftimebuilder") && name.getPath().startsWith("block/water_jet")) {
                if (out == null) {
                    out = new ArrayList<>(base);
                }
                out.add(0, overlay(quad, water));
            }
        }
        if (out != null && !logged) {
            logged = true;
            IrisBridge.trace("jet overlay quads added, total quads " + out.size());
        }
        return out == null ? base : out;
    }

    private static BakedQuad overlay(BakedQuad quad, TextureAtlasSprite water) {
        int[] vertices = quad.getVertices().clone();
        TextureAtlasSprite source = quad.getSprite();
        Vec3i normal = quad.getDirection().getNormal();
        for (int i = 0; i < 4; i++) {
            int o = i * 8;
            vertices[o] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[o]) - normal.getX() * OFFSET);
            vertices[o + 1] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[o + 1]) - normal.getY() * OFFSET);
            vertices[o + 2] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[o + 2]) - normal.getZ() * OFFSET);
            float u = (Float.intBitsToFloat(vertices[o + 4]) - source.getU0()) / (source.getU1() - source.getU0());
            float v = (Float.intBitsToFloat(vertices[o + 5]) - source.getV0()) / (source.getV1() - source.getV0());
            vertices[o + 4] = Float.floatToRawIntBits(water.getU0() + u * (water.getU1() - water.getU0()));
            vertices[o + 5] = Float.floatToRawIntBits(water.getV0() + v * (water.getV1() - water.getV0()));
        }
        return Quads.copy(quad, vertices, 0, quad.getDirection(), water);
    }
}
