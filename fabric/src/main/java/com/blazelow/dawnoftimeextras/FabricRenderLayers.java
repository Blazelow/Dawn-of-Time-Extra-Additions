package com.blazelow.dawnoftimeextras;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class FabricRenderLayers {
    private static final Map<String, Boolean> MODELS = new HashMap<>();

    private FabricRenderLayers() {
    }

    static void register() {
        Set<Block> cutout = new HashSet<>(DawnOfTimeExtras.CUTOUT);
        cutout.addAll(DawnOfTimeExtras.DYEABLE_BLOCKS);
        cutout.addAll(DawnOfTimeExtras.DYED_BLOCKS);
        cutout.addAll(DawnOfTimeExtras.WATER_TINTED);
        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (id.getNamespace().equals(DawnOfTimeExtras.MOD_ID) && !cutout.contains(block) && declaresCutout(id)) {
                cutout.add(block);
            }
        }
        cutout.forEach(block -> BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout()));
        MODELS.clear();
    }

    private static boolean declaresCutout(ResourceLocation block) {
        Set<String> models = new HashSet<>();
        collect(read("/assets/" + block.getNamespace() + "/blockstates/" + block.getPath() + ".json"), models);
        return models.stream().anyMatch(model -> modelIsCutout(model, 0));
    }

    private static void collect(JsonElement element, Set<String> models) {
        if (element instanceof JsonObject object) {
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                if (entry.getKey().equals("model") && entry.getValue().isJsonPrimitive()) {
                    models.add(entry.getValue().getAsString());
                } else {
                    collect(entry.getValue(), models);
                }
            }
        } else if (element instanceof JsonArray array) {
            array.forEach(child -> collect(child, models));
        }
    }

    private static boolean modelIsCutout(String name, int depth) {
        Boolean known = MODELS.get(name);
        if (known != null) {
            return known;
        }
        ResourceLocation id = ResourceLocation.parse(name);
        boolean result = false;
        if (read("/assets/" + id.getNamespace() + "/models/" + id.getPath() + ".json") instanceof JsonObject model) {
            if (model.has("render_type")) {
                String type = model.get("render_type").getAsString();
                result = type.endsWith("cutout") || type.endsWith("translucent") || type.endsWith("cutout_mipped");
            } else if (model.has("parent") && depth < 20) {
                result = modelIsCutout(model.get("parent").getAsString(), depth + 1);
            }
        }
        MODELS.put(name, result);
        return result;
    }

    private static JsonElement read(String path) {
        try (InputStream stream = FabricRenderLayers.class.getResourceAsStream(path)) {
            if (stream == null) {
                return null;
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader);
            }
        } catch (IOException | RuntimeException ignored) {
            return null;
        }
    }
}
