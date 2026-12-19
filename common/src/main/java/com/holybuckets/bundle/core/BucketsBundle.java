package com.holybuckets.bundle.core;

import com.holybuckets.bundle.BundlesMain;
import com.holybuckets.bundle.Constants;
import com.holybuckets.bundle.config.ModConfig;
import com.holybuckets.bundle.item.BucketsBundleItem;
import com.holybuckets.bundle.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public enum BucketsBundle {

    TOOLS("tools", () -> Items.IRON_PICKAXE, () -> ModItems.toolsBundle),
    MAGIC("magic", () -> Items.ENCHANTED_BOOK, () -> ModItems.magicBundle),
    NATURE("nature", () -> Items.LEATHER, () -> ModItems.natureBundle),
    BLOCKS("blocks", () -> Items.STONE_BRICKS, () -> ModItems.blocksBundle),
    ORES("ores", () -> Items.RAW_IRON, () -> ModItems.oresBundle);

    public static final int ROWS = 3;
    public static final int COLUMNS = 9;
    public static final int SIZE = ROWS * COLUMNS;
    public static final int ENDER_CHEST_BUNDLE_START = 54;
    public static final int ENDER_CHEST_SIZE = ENDER_CHEST_BUNDLE_START + 5;

    private final String id;
    private final Supplier<Item> icon;
    private final Supplier<Item> bundleItem;

    BucketsBundle(String id, Supplier<Item> icon, Supplier<Item> bundleItem) {
        this.id = id;
        this.icon = icon;
        this.bundleItem = bundleItem;
    }

    public String getId() {
        return id;
    }

    public ItemStack getIcon() {
        return new ItemStack(icon.get());
    }

    public Item getBundleItem() {
        return bundleItem.get();
    }

    public int getEnderChestSlot() {
        return ENDER_CHEST_BUNDLE_START + ordinal();
    }

    public Component getTitle() {
        return Component.translatable("bundle." + Constants.MOD_ID + "." + id);
    }

    public boolean accepts(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof BucketsBundleItem) return false;
        ModConfig config = BundlesMain.MOD_CONFIG;
        if (config == null) return true;
        return config.isWhitelisted(this, stack);
    }

    @Nullable
    public static BucketsBundle fromId(@Nullable String id) {
        if (id == null) return null;
        for (BucketsBundle bundle : values()) {
            if (bundle.id.equals(id)) return bundle;
        }
        return null;
    }

    public static List<BucketsBundle> getAccepting(ItemStack stack) {
        List<BucketsBundle> accepting = new ArrayList<>();
        for (BucketsBundle bundle : values()) {
            if (bundle.accepts(stack)) accepting.add(bundle);
        }
        return accepting;
    }

}
