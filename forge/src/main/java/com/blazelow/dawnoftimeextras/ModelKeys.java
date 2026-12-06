package com.blazelow.dawnoftimeextras;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

public final class ModelKeys {
    private ModelKeys() {
    }

    public static boolean inventory(ResourceLocation key) {
        return key instanceof ModelResourceLocation mrl && mrl.getVariant().equals("inventory");
    }

    public static TextureAtlasSprite sprite(ResourceLocation texture) {
        return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(texture);
    }
}
