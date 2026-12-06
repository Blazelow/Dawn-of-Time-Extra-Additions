package com.blazelow.dawnoftimeextras;

import com.blazelow.dawnoftimeextras.client.ConnectedQuads;
import com.blazelow.dawnoftimeextras.client.DyeableQuads;
import com.blazelow.dawnoftimeextras.client.JetQuads;
import com.blazelow.dawnoftimeextras.client.PaintedQuads;
import com.blazelow.dawnoftimeextras.client.PoolQuads;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

final class FabricModels {
    private PoolQuads.Rims rims;
    private Map<ResourceLocation, PaintedQuads.Decoration> decorations;

    private FabricModels() {
    }

    static void onLoad(ModelLoadingPlugin.Context plugin) {
        FabricModels models = new FabricModels();
        plugin.addModels(PoolQuads.rimModels());
        plugin.modifyModelAfterBake().register(models::modify);
    }

    private static TextureAtlasSprite sprite(Function<Material, TextureAtlasSprite> textures, ResourceLocation texture) {
        return textures.apply(new Material(TextureAtlas.LOCATION_BLOCKS, texture));
    }

    private BakedModel modify(BakedModel model, ModelModifier.AfterBake.Context context) {
        ResourceLocation id = context.id();
        if (model == null || id == null || !id.getNamespace().equals(DawnOfTimeExtras.MOD_ID)) {
            return model;
        }
        String path = id.getPath();
        boolean inventory = id instanceof ModelResourceLocation mrl && mrl.getVariant().equals("inventory");
        Function<Material, TextureAtlasSprite> textures = context.textureGetter();

        if (!inventory && isOneOf(path, PaintedQuads.SHAPED_BLOCK_IDS)) {
            return paintedShaped(model, path, textures);
        }
        if (!inventory && isOneOf(path, PaintedQuads.BLOCK_IDS)) {
            return paintedCube(model, textures);
        }

        UnaryOperator<List<BakedQuad>> transform = transform(path, textures);
        BakedModel result = transform == null ? model : new TransformedModel(model, transform);
        if (inventory) {
            return result;
        }
        if (ConnectedQuads.connects(path)) {
            ConnectedQuads connected = new ConnectedQuads(path);
            return new WorldModel(result, false, (view, state, pos) -> {
                int mask = connected.mask(view, pos);
                return (quads, side) -> connected.apply(quads, mask);
            });
        }
        if (path.equals("german_pool") || path.equals("german_small_pool")) {
            PoolQuads.Rims all = rims(context);
            var own = path.equals("german_pool") ? all.pool() : all.small();
            return new WorldModel(result, true, (view, state, pos) -> {
                int mask = PoolQuads.openSides(view, pos, state);
                return (quads, side) -> side == null ? PoolQuads.append(quads, own, state, mask) : quads;
            });
        }
        if (path.equals("german_water_jet")) {
            TextureAtlasSprite water = sprite(textures, new ResourceLocation("block/water_still"));
            return new WorldModel(result, true, (view, state, pos) -> (quads, side) -> JetQuads.apply(quads, water));
        }
        Block block = BuiltInRegistries.BLOCK.get(new ResourceLocation(id.getNamespace(), id.getPath()));
        if (DawnOfTimeExtras.WATER_TINTED.contains(block)) {
            return new WorldModel(result, true, (view, state, pos) -> (quads, side) -> quads);
        }
        return result;
    }

    private static boolean isOneOf(String path, String[] ids) {
        for (String id : ids) {
            if (id.equals(path)) {
                return true;
            }
        }
        return false;
    }

    private static UnaryOperator<List<BakedQuad>> transform(String path, Function<Material, TextureAtlasSprite> textures) {
        UnaryOperator<List<BakedQuad>> tint = DawnOfTimeExtras.TINTED_MODEL_IDS.contains(path) ? DyeableQuads::tint : null;
        String texture = DawnOfTimeExtras.LAYERED_MODEL_IDS.get(path);
        if (texture == null) {
            return tint;
        }
        ResourceLocation base = new ResourceLocation(DawnOfTimeExtras.MOD_ID, "block/" + texture);
        TextureAtlasSprite fabric = sprite(textures, base.withSuffix("_fabric"));
        TextureAtlasSprite frame = sprite(textures, base.withSuffix("_frame"));
        TextureAtlasSprite gold = DyeableQuads.optional(sprite(textures, base.withSuffix("_gold")));
        return quads -> DyeableQuads.layer(tint == null ? quads : tint.apply(quads), base, fabric, frame, gold);
    }

    private Map<ResourceLocation, PaintedQuads.Decoration> decorations(Function<Material, TextureAtlasSprite> textures) {
        if (decorations == null) {
            decorations = PaintedQuads.bake(texture -> sprite(textures, texture));
        }
        return decorations;
    }

    @SuppressWarnings("unchecked")
    private static Map<Direction, ResourceLocation> faces(Object data) {
        return data instanceof Map<?, ?> map ? (Map<Direction, ResourceLocation>) map : Map.of();
    }

    private BakedModel paintedShaped(BakedModel model, String path, Function<Material, TextureAtlasSprite> textures) {
        Map<ResourceLocation, PaintedQuads.Decoration> shared = decorations(textures);
        UnaryOperator<List<BakedQuad>> tint = transform(path, textures);
        WorldModel painted = new WorldModel(model, false, (view, state, pos) -> {
            Map<Direction, ResourceLocation> faces = faces(view.getBlockEntityRenderData(pos));
            return (quads, side) -> {
                List<BakedQuad> out = PaintedQuads.shaped(shared, quads, faces);
                return tint == null ? out : tint.apply(out);
            };
        });
        return painted;
    }

    private BakedModel paintedCube(BakedModel model, Function<Material, TextureAtlasSprite> textures) {
        Map<ResourceLocation, PaintedQuads.Decoration> shared = decorations(textures);
        return new WorldModel(model, false, (view, state, pos) -> {
            Map<Direction, ResourceLocation> faces = faces(view.getBlockEntityRenderData(pos));
            return (quads, side) -> {
                ResourceLocation template = side == null ? null : faces.get(side);
                PaintedQuads.Decoration decoration = template == null ? null : shared.get(template);
                if (decoration == null) {
                    return quads;
                }
                List<BakedQuad> out = new ArrayList<>(quads);
                PaintedQuads.addCubeFace(out, decoration, side);
                return out;
            };
        });
    }

    private PoolQuads.Rims rims(ModelModifier.AfterBake.Context context) {
        if (rims == null) {
            rims = PoolQuads.rims(model -> context.baker().bake(model, BlockModelRotation.X0_Y0));
        }
        return rims;
    }
}
