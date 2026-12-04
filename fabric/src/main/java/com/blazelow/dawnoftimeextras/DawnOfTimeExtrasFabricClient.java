package com.blazelow.dawnoftimeextras;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.item.ItemProperties;
import com.blazelow.dawnoftimeextras.client.ClientContent;
import com.blazelow.dawnoftimeextras.client.ConnectedQuads;
import com.blazelow.dawnoftimeextras.removed.RemovedBlocksWarning;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.InvalidateRenderStateCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;

public class DawnOfTimeExtrasFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(DawnOfTimeExtras.SEAT, NoopRenderer::new);
        for (SignSet set : SignSet.ALL) {
            BlockEntityRenderers.register(set.signEntity, SignRenderer::new);
            BlockEntityRenderers.register(set.hangingSignEntity, HangingSignRenderer::new);
        }
        FabricRenderLayers.register();
        ClientContent.registerBlockColours((colour, blocks) -> ColorProviderRegistry.BLOCK.register(colour, blocks));
        ClientContent.registerItemColours((colour, items) -> ColorProviderRegistry.ITEM.register(colour, items));
        ClientContent.registerItemProperties((item, property) -> ItemProperties.register(item,
                ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, "unpainted"), property));
        ModelLoadingPlugin.register(FabricModels::onLoad);
        InvalidateRenderStateCallback.EVENT.register(ConnectedQuads::clearTiles);
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> ClientContent.tooltip(stack, lines));
        ClientTickEvents.END_CLIENT_TICK.register(client ->
                RemovedBlocksWarning.tick(FabricLoader.getInstance().getConfigDir(), () -> FabricLoader.getInstance()
                        .getModContainer(DawnOfTimeExtras.MOD_ID)
                        .map(container -> container.getMetadata().getVersion().getFriendlyString())));
    }
}
