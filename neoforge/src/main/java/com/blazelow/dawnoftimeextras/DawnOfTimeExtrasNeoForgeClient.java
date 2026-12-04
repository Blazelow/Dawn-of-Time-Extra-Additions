package com.blazelow.dawnoftimeextras;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.item.ItemProperties;
import com.blazelow.dawnoftimeextras.client.ClientContent;
import com.blazelow.dawnoftimeextras.client.Quads;
import com.blazelow.dawnoftimeextras.painted.PaintedStoneBakedModel;
import com.blazelow.dawnoftimeextras.removed.RemovedBlocksWarning;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class DawnOfTimeExtrasNeoForgeClient {

    private DawnOfTimeExtrasNeoForgeClient() {
    }

    static void init(IEventBus modBus) {
        Quads.setFactory((source, vertices, tint, direction, sprite) ->
                new BakedQuad(vertices, tint, direction, sprite, source.isShade(), source.hasAmbientOcclusion()));
        modBus.addListener(DawnOfTimeExtrasNeoForgeClient::onRenderers);
        modBus.addListener((RegisterColorHandlersEvent.Block event) ->
                ClientContent.registerBlockColours(event::register));
        modBus.addListener((RegisterColorHandlersEvent.Item event) ->
                ClientContent.registerItemColours(event::register));
        modBus.addListener(DawnOfTimeExtrasNeoForgeClient::onClientSetup);
        modBus.addListener(PaintedStoneBakedModel::onModifyBakingResult);
        modBus.addListener(DyeableTintedModel::onModifyBakingResult);
        modBus.addListener(DyeableLayeredModel::onModifyBakingResult);
        modBus.addListener(ConnectedModel::onModifyBakingResult);
        modBus.addListener(ConnectedModel::onStitched);
        modBus.addListener(PoolRims::onRegisterAdditional);
        modBus.addListener(PoolRims::onModifyBakingResult);
        modBus.addListener(JetWaterModel::onModifyBakingResult);
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) ->
                ClientContent.tooltip(event.getItemStack(), event.getToolTip()));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) ->
                RemovedBlocksWarning.tick(FMLPaths.CONFIGDIR.get(), () -> ModList.get()
                        .getModContainerById(DawnOfTimeExtras.MOD_ID)
                        .map(container -> container.getModInfo().getVersion().toString())));
    }

    private static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(DawnOfTimeExtras.SEAT, NoopRenderer::new);
        for (SignSet set : SignSet.ALL) {
            event.registerBlockEntityRenderer(set.signEntity, SignRenderer::new);
            event.registerBlockEntityRenderer(set.hangingSignEntity, HangingSignRenderer::new);
        }
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientContent.registerItemProperties((item, property) -> ItemProperties.register(item,
                    ResourceLocation.fromNamespaceAndPath(DawnOfTimeExtras.MOD_ID, "unpainted"), property));
            for (Block block : DawnOfTimeExtras.CUTOUT) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
            }
            for (Block block : DawnOfTimeExtras.DYEABLE_BLOCKS) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
            }
            for (Block block : DawnOfTimeExtras.DYED_BLOCKS) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
            }
        });
    }
}
