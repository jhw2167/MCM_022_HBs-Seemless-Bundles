package com.holybuckets.bundle.core;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class BundleView implements Container {

    public static final int MAIN_START = Inventory.getSelectionSize();
    public static final int MAIN_END = Inventory.INVENTORY_SIZE;

    private final Player player;
    private final BucketsBundleInventory delegate;

    public BundleView(Player player, BucketsBundleInventory delegate) {
        this.player = player;
        this.delegate = delegate;
    }

    public Player getPlayer() {
        return player;
    }

    public BucketsBundleInventory getDelegate() {
        return delegate;
    }

    public BucketsBundle getBundle() {
        return delegate.getBundle();
    }

    public static boolean isViewIndex(int containerSlot) {
        return containerSlot >= MAIN_START && containerSlot < MAIN_END;
    }

    private static int toBundleIndex(int containerSlot) {
        return containerSlot - MAIN_START;
    }

    public boolean canPlace(ItemStack stack) {
        return delegate.getBundle().accepts(stack);
    }


    @Override
    public int getContainerSize() {
        return MAIN_END;
    }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        if (!isViewIndex(slot)) return ItemStack.EMPTY;
        return delegate.getItem(toBundleIndex(slot));
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        if (!isViewIndex(slot)) return ItemStack.EMPTY;
        return delegate.removeItem(toBundleIndex(slot), count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (!isViewIndex(slot)) return ItemStack.EMPTY;
        return delegate.removeItemNoUpdate(toBundleIndex(slot));
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!isViewIndex(slot)) return;
        delegate.setItem(toBundleIndex(slot), stack);
    }

    @Override
    public void setChanged() {
        delegate.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return delegate.stillValid(player);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return isViewIndex(slot) && delegate.canPlaceItem(toBundleIndex(slot), stack);
    }

    @Override
    public void clearContent() {

    }

}
