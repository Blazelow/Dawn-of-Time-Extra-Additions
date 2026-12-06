package com.blazelow.dawnoftimeextras.mixin;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingScreen.class)
public abstract class CraftingPreviewMixin extends AbstractContainerScreen<CraftingMenu> {
    private static final float TILT_DEGREES = 20.0F;
    private static final float YAW_DEGREES = 15.0F;

    protected CraftingPreviewMixin(CraftingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void dawnoftimeextras$renderPreview(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                                                CallbackInfo ci) {
        ItemStack result = this.menu.getSlot(this.menu.getResultSlotIndex()).getItem();
        if (result.isEmpty() || !(result.getItem() instanceof net.minecraft.world.item.BlockItem blockItem)
                || !com.blazelow.dawnoftimeextras.DawnOfTimeExtras.DYED_BLOCKS.contains(blockItem.getBlock())) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel model = minecraft.getItemRenderer().getModel(result, minecraft.level, minecraft.player, 0);
        float centreX = this.leftPos / 2.0F;
        float centreY = this.topPos + this.imageHeight / 2.0F;
        float minX = 1.0F;
        float maxX = 0.0F;
        float minY = 1.0F;
        float maxY = 0.0F;
        float minZ = 1.0F;
        float maxZ = 0.0F;
        boolean any = false;
        RandomSource random = RandomSource.create(42L);
        for (int side = -1; side < 6; side++) {
            Direction direction = side < 0 ? null : Direction.values()[side];
            for (BakedQuad quad : model.getQuads(null, direction, random)) {
                int[] vertices = quad.getVertices();
                for (int corner = 0; corner < 4; corner++) {
                    float x = Float.intBitsToFloat(vertices[corner * 8]);
                    float y = Float.intBitsToFloat(vertices[corner * 8 + 1]);
                    float z = Float.intBitsToFloat(vertices[corner * 8 + 2]);
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                    minZ = Math.min(minZ, z);
                    maxZ = Math.max(maxZ, z);
                    any = true;
                }
            }
        }
        float offsetX = any ? 0.5F - (minX + maxX) / 2.0F : 0.0F;
        float offsetY = any ? 0.5F - (minY + maxY) / 2.0F : 0.0F;
        float offsetZ = any ? 0.5F - (minZ + maxZ) / 2.0F : 0.0F;
        float size = Math.min(72.0F, Math.max(16.0F, this.leftPos * 0.75F));
        graphics.pose().pushPose();
        graphics.pose().translate(centreX, centreY, 200.0F);
        graphics.pose().scale(size, -size, size);
        graphics.pose().mulPose(Axis.XP.rotationDegrees(TILT_DEGREES));
        graphics.pose().mulPose(Axis.YP.rotationDegrees(180.0F));
        graphics.pose().mulPose(Axis.YP.rotationDegrees(YAW_DEGREES));
        graphics.pose().translate(offsetX, offsetY, offsetZ);
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        minecraft.getItemRenderer().render(result, ItemDisplayContext.NONE, false, graphics.pose(),
                graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, model);
        graphics.flush();
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        graphics.pose().popPose();
    }
}
