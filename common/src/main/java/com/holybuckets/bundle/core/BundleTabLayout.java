package com.holybuckets.bundle.core;

public record BundleTabLayout(int tabOffsetY) {

    public static final int PLAYER_INVENTORY_TAB_OFFSET_Y = 0;

    public static final BundleTabLayout PLAYER_INVENTORY = new BundleTabLayout(PLAYER_INVENTORY_TAB_OFFSET_Y);

}
