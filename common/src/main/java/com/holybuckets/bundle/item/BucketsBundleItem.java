package com.holybuckets.bundle.item;

import com.holybuckets.bundle.core.BucketsBundle;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class BucketsBundleItem extends Item {

    public static final String TAG_ITEMS = "BundleItems";
    public static final String TAG_SLOT = "Slot";

    private final BucketsBundle bundle;

    public BucketsBundleItem(Properties properties, BucketsBundle bundle) {
        super(properties.stacksTo(1));
        this.bundle = bundle;
    }

    public BucketsBundle getBundle() {
        return bundle;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
    }


    public static NonNullList<ItemStack> readContents(ItemStack bundleStack) {
        return NonNullList.withSize(BucketsBundle.SIZE, ItemStack.EMPTY);
    }

    public static void writeContents(ItemStack bundleStack, NonNullList<ItemStack> items) {

    }

    public static boolean hasContents(ItemStack bundleStack) {
        return false;
    }

    public static int countStacks(ItemStack bundleStack) {
        return 0;
    }

}
