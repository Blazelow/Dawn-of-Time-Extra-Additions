package com.blazelow.dawnoftimeextras.removed;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Supplier;

public final class RemovedBlocksWarning {
    private static final String FILE_NAME = "dotea-seen-version.txt";
    private static final String HIDDEN = "|hidden";
    private static final int SETTLE_TICKS = 40;
    private static boolean checked;
    private static int settled;
    private static Path file;

    private RemovedBlocksWarning() {
    }

    public static void tick(Path configDir, Supplier<Optional<String>> installedVersion) {
        if (checked) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getOverlay() != null || !(minecraft.screen instanceof TitleScreen title)) {
            settled = 0;
            return;
        }
        if (++settled < SETTLE_TICKS) {
            return;
        }
        checked = true;
        file = configDir.resolve(FILE_NAME);
        Optional<String> version = installedVersion.get();
        if (version.isEmpty() || isHidden(version.get())) {
            return;
        }
        minecraft.setScreen(new RemovedBlocksScreen(title, version.get()));
    }

    private static boolean isHidden(String current) {
        try {
            if (!Files.exists(file)) {
                return false;
            }
            String saved = Files.readString(file, StandardCharsets.UTF_8).trim();
            return saved.equals(current + HIDDEN);
        } catch (IOException ignored) {
            return false;
        }
    }

    public static void markHidden(String current) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, current + HIDDEN, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }
}
