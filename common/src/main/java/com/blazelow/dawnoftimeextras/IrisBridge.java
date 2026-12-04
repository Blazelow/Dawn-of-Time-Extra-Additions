package com.blazelow.dawnoftimeextras;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class IrisBridge {
    private static final String[] WATER_BLOCKS = {"german_pool", "german_small_pool", "german_faucet", "water_flowing_trickle"};
    private static final String[] OVERLAY_BLOCKS = {"german_water_jet"};

    private static boolean failed;
    private static int traced;
    private static int beginTraced;
    private static boolean activeLogged;
    private static Method irisInUse;
    private static Object irisApi;
    private static Set<Block> blocks;
    private static Set<Block> overlay;
    private static Method quadSprite;
    private static Method finderSource;
    private static Method overrideBlock;
    private static Method restoreBlock;
    private static Field settingsInstance;
    private static Method blockStateIds;
    private static Object lastMap;
    private static int lastId = -1;
    private static boolean lastWhole;

    private IrisBridge() {
    }

    public static void trace(String text) {
        if (traced < 80) {
            traced++;
            com.mojang.logging.LogUtils.getLogger().info("[dotextras-water] {}", text);
        }
    }

    public static boolean shadersActive() {
        try {
            if (irisInUse == null) {
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                irisApi = api.getMethod("getInstance").invoke(null);
                irisInUse = api.getMethod("isShaderPackInUse");
            }
            boolean active = (Boolean) irisInUse.invoke(irisApi);
            if (!activeLogged) {
                activeLogged = true;
                trace("shadersActive=" + active);
            }
            return active;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            trace("shadersActive failed: " + error);
            return false;
        }
    }

    public static int modeOf(BlockState state) {
        if (failed || state == null) {
            return 0;
        }
        if (overlay == null) {
            Set<Block> set = new HashSet<>();
            for (String name : OVERLAY_BLOCKS) {
                set.add(BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, name)));
            }
            overlay = set;
        }
        if (overlay.contains(state.getBlock())) {
            return packUsesWholeBlock() ? 0 : 2;
        }
        return isOurBlock(state) ? 1 : 0;
    }

    private static boolean isOurBlock(BlockState state) {
        if (failed || state == null) {
            return false;
        }
        Set<Block> set = blocks;
        if (set == null) {
            set = new HashSet<>();
            for (String name : WATER_BLOCKS) {
                set.add(BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, name)));
            }
            blocks = set;
        }
        return set.contains(state.getBlock());
    }

    private static boolean hookLogged;

    public static boolean begin(Object renderer, Object quad, int mode) {
        if (failed) {
            return false;
        }
        if (!hookLogged) {
            hookLogged = true;
            trace("processQuad hook reached, first mode=" + mode);
        }
        try {
            if (finderSource == null) {
                finderSource = Class.forName("net.caffeinemc.mods.sodium.client.render.texture.SpriteFinderCache").getMethod("forBlockAtlas");
            }
            Object finder = finderSource.invoke(null);
            if (quadSprite == null) {
                for (Method method : quad.getClass().getMethods()) {
                    if (method.getName().equals("sprite") && method.getParameterCount() == 1
                            && method.getParameterTypes()[0].isAssignableFrom(finder.getClass())) {
                        quadSprite = method;
                        break;
                    }
                }
                if (quadSprite == null) {
                    failed = true;
                    return false;
                }
            }
            Object sprite = quadSprite.invoke(quad, finder);
            if (!(sprite instanceof TextureAtlasSprite atlasSprite)) {
                return false;
            }
            ResourceLocation name = atlasSprite.contents().name();
            if (mode == 2 && beginTraced < 12) {
                beginTraced++;
                trace("jet quad sprite=" + name + " waterId=" + lastId);
            }
            if (!name.getNamespace().equals("minecraft") || !(name.getPath().equals("block/water_still") || name.getPath().equals("block/water_flow"))) {
                return false;
            }
            int id = waterId();
            if (id < 0 || (mode == 1 && lastWhole)) {
                return false;
            }
            if (overrideBlock == null) {
                overrideBlock = renderer.getClass().getMethod("overrideBlock", int.class);
                restoreBlock = renderer.getClass().getMethod("restoreBlock");
            }
            overrideBlock.invoke(renderer, id);
            if (mode == 2 && beginTraced < 24) {
                beginTraced++;
                trace("override applied mode=2 id=" + id + " sprite=" + name);
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            trace("begin failed, per-face disabled: " + error + " cause=" + error.getCause());
            failed = true;
            return false;
        }
    }

    public static void end(Object renderer) {
        if (failed || restoreBlock == null) {
            return;
        }
        try {
            restoreBlock.invoke(renderer);
        } catch (ReflectiveOperationException | RuntimeException error) {
            failed = true;
        }
    }

    public static boolean packUsesWholeBlock() {
        try {
            Object name = Class.forName("net.irisshaders.iris.Iris").getMethod("getCurrentPackName").invoke(null);
            return name instanceof String text && (text.contains("ComplementaryReimagined") || text.contains("Bliss"));
        } catch (ReflectiveOperationException | RuntimeException error) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static int waterId() throws ReflectiveOperationException {
        if (settingsInstance == null) {
            Class<?> settings = Class.forName("net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings");
            settingsInstance = settings.getField("INSTANCE");
            blockStateIds = settings.getMethod("getBlockStateIds");
        }
        Object map = blockStateIds.invoke(settingsInstance.get(null));
        if (map == null) {
            return -1;
        }
        if (map != lastMap) {
            Object2IntMap<BlockState> ids = (Object2IntMap<BlockState>) map;
            BlockState water = Blocks.WATER.defaultBlockState();
            lastId = ids.containsKey(water) ? ids.getInt(water) : -1;
            lastWhole = packUsesWholeBlock();
            lastMap = map;
        }
        return lastId;
    }
}
