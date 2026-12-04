package com.blazelow.dawnoftimeextras.client;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

public final class Quads {
    private static Factory factory = (source, vertices, tint, direction, sprite) ->
            new BakedQuad(vertices, tint, direction, sprite, source.isShade());

    private Quads() {
    }

    @FunctionalInterface
    public interface Factory {
        BakedQuad create(BakedQuad source, int[] vertices, int tint, Direction direction, TextureAtlasSprite sprite);
    }

    public static void setFactory(Factory replacement) {
        factory = replacement;
    }

    public static BakedQuad copy(BakedQuad source, int[] vertices, int tint, Direction direction, TextureAtlasSprite sprite) {
        return factory.create(source, vertices, tint, direction, sprite);
    }
}
