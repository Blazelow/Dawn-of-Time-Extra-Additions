package com.blazelow.dawnoftimeextras.removed;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RemovedBlocksScreen extends Screen {
    private static final int TEXT_WIDTH = 320;
    private static final int LINE_HEIGHT = 10;

    private final Screen parent;
    private final String version;
    private MultiLineLabel intro = MultiLineLabel.EMPTY;
    private MultiLineLabel warning = MultiLineLabel.EMPTY;

    public RemovedBlocksScreen(Screen parent, String version) {
        super(Component.translatable("dotea.removed.title", version));
        this.parent = parent;
        this.version = version;
    }

    @Override
    protected void init() {
        int wrap = Math.min(TEXT_WIDTH, width - 40);
        intro = MultiLineLabel.create(font, Component.translatable("dotea.removed.body"), wrap);
        warning = MultiLineLabel.create(font, Component.translatable("dotea.removed.body2")
                .withStyle(ChatFormatting.GOLD), wrap);
        addRenderableWidget(Button.builder(Component.translatable("dotea.removed.ok"), button -> {
            RemovedBlocksWarning.markHidden(version);
            onClose();
        }).bounds(width / 2 - 100, height - 40, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        int top = Math.max(20, height / 2 - 60);
        graphics.drawCenteredString(font, title, width / 2, top, 0xFFFFFF);
        intro.renderCentered(graphics, width / 2, top + 24, LINE_HEIGHT, 0xE0E0E0);
        warning.renderCentered(graphics, width / 2, top + 34 + intro.getLineCount() * LINE_HEIGHT, LINE_HEIGHT, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
