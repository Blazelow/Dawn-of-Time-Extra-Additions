package com.blazelow.dawnoftimeextras;

import net.minecraft.util.StringRepresentable;

public enum WaterEnd implements StringRepresentable {
    STRAIGHT("straight"),
    SPLASH("splash"),
    FADE("fade");

    private final String name;

    WaterEnd(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
