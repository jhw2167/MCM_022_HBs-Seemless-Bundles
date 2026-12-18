package com.holybuckets.bundle.core;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class BucketsBundleInventory implements Container {

    private final BucketsBundle bundle;
    private final NonNullList<ItemStack> items = NonNullList.withSize(BucketsBundle.SIZE, ItemStack.EMPTY);
    private ItemStack source;
    private boolean dirty;

    public BucketsBundleInventory(BucketsBundle bundle, ItemStack source) {
        this.bundle = bundle;
        this.source = source;
        this.dirty = false;
        load();
    }

    public BucketsBundle getBundle() {
        return bundle;
    }

    public ItemStack getSource() {
        return source;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void attach(ItemStack source) {

    }

    public void load() {

    }

    public void flush() {

    }


    @Override
    public int getContainerSize() {
        return BucketsBundle.SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, count);
        if (!removed.isEmpty()) setChanged();
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }

    @Override
    public void setChanged() {
        dirty = true;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return bundle.accepts(stack);
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }

}
