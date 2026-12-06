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
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

public final class DawnOfTimeExtrasNeoForgeClient {

    private DawnOfTimeExtrasNeoForgeClient() {
    }

    static void init(IEventBus modBus) {
        Quads.setFactory((source, vertices, tint, direction, sprite) ->
                new BakedQuad(vertices, tint, direction, sprite, source.isShade()));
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
        MinecraftForge.EVENT_BUS.addListener((ItemTooltipEvent event) ->
                ClientContent.tooltip(event.getItemStack(), event.getToolTip()));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) RemovedBlocksWarning.tick(FMLPaths.CONFIGDIR.get(), () -> ModList.get()
                        .getModContainerById(DawnOfTimeExtras.MOD_ID)
                        .map(container -> container.getModInfo().getVersion().toString()));
        });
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
                    new ResourceLocation(DawnOfTimeExtras.MOD_ID, "unpainted"), property));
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
