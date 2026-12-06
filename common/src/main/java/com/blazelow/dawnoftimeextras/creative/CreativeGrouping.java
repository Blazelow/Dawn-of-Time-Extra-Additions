package com.blazelow.dawnoftimeextras.creative;

public final class CreativeGrouping {
    public static final int COLUMNS = 9;

    public record Header(int row, String title) {
    }

    private CreativeGrouping() {
    }
}
