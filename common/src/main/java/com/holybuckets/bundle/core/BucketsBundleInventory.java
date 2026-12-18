package com.holybuckets.bundle.core;

import com.holybuckets.bundle.item.BucketsBundleItem;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public class BucketsBundleInventory extends SimpleContainer {

    private final BucketsBundle bundle;
    private ItemStack source = ItemStack.EMPTY;
    private int unlockedSlots;
    private boolean loading;

    public BucketsBundleInventory(BucketsBundle bundle, ItemStack source) {
        super(BucketsBundle.SIZE);
        this.bundle = bundle;
        attach(source);
    }

    public BucketsBundle getBundle() {
        return bundle;
    }

    public ItemStack getSource() {
        return source;
    }

    public int getUnlockedSlots() {
        return unlockedSlots;
    }

    public void setUnlockedSlots(int count) {
        this.unlockedSlots = Mth.clamp(count, 0, BucketsBundle.SIZE);
        flush();
    }

    public boolean isLocked(int slot) {
        return slot >= unlockedSlots;
    }

    public void attach(ItemStack source) {
        this.source = source;
        load();
    }

    public void load() {
        loading = true;
        NonNullList<ItemStack> items = BucketsBundleItem.readContents(source);
        for (int i = 0; i < getContainerSize(); i++) {
            setItem(i, items.get(i));
        }
        unlockedSlots = BucketsBundleItem.readUnlockedSlots(source);
        loading = false;
    }

    public void flush() {
        if (loading || source.isEmpty()) return;
        BucketsBundleItem.writeContents(source, copyItems());
        BucketsBundleItem.writeUnlockedSlots(source, unlockedSlots);
    }

    public NonNullList<ItemStack> copyItems() {
        NonNullList<ItemStack> items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < getContainerSize(); i++) {
            items.set(i, getItem(i).copy());
        }
        return items;
    }

    public void insert(ItemStack stack) {
        for (int i = 0; i < getContainerSize() && !stack.isEmpty(); i++) {
            ItemStack existing = getItem(i);
            if (existing.isEmpty() || !canPlaceItem(i, stack) || !ItemStack.isSameItemSameTags(existing, stack)) continue;
            int space = Math.min(getMaxStackSize(), existing.getMaxStackSize()) - existing.getCount();
            int moved = Math.min(space, stack.getCount());
            if (moved <= 0) continue;
            existing.grow(moved);
            stack.shrink(moved);
        }
        for (int i = 0; i < getContainerSize() && !stack.isEmpty(); i++) {
            if (!getItem(i).isEmpty() || !canPlaceItem(i, stack)) continue;
            setItem(i, stack.split(Math.min(stack.getCount(), stack.getMaxStackSize())));
        }
        setChanged();
    }

    @Override
    public void setChanged() {
        super.setChanged();
        flush();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !isLocked(slot) && bundle.accepts(stack);
    }

}
