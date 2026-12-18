package com.holybuckets.bundle.core;

import com.holybuckets.bundle.Constants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

public class PlayerBundles {

    public static final String TAG = Constants.MOD_ID;

    private final Player player;
    private final Map<BucketsBundle, ItemStack> bundleItems = new EnumMap<>(BucketsBundle.class);
    private final Map<BucketsBundle, BucketsBundleInventory> inventories = new EnumMap<>(BucketsBundle.class);
    @Nullable
    private BucketsBundle activeTab;

    public PlayerBundles(Player player) {
        this.player = player;
    }

    @Nullable
    public static PlayerBundles get(@Nullable Player player) {
        if (player instanceof IBundleHolder holder) return holder.hbs_bundles$getBundles();
        return null;
    }

    public Player getPlayer() {
        return player;
    }

    public ItemStack getBundleItem(BucketsBundle bundle) {
        return bundleItems.getOrDefault(bundle, ItemStack.EMPTY);
    }

    public boolean hasBundle(BucketsBundle bundle) {
        return !getBundleItem(bundle).isEmpty();
    }

    @Nullable
    public BucketsBundle getActiveTab() {
        return activeTab;
    }

    public void setActiveTab(@Nullable BucketsBundle tab) {
        this.activeTab = tab;
    }


    public void setBundleItem(BucketsBundle bundle, ItemStack stack) {

    }

    public ItemStack removeBundleItem(BucketsBundle bundle) {
        return ItemStack.EMPTY;
    }

    @Nullable
    public BucketsBundleInventory getInventory(BucketsBundle bundle) {
        return null;
    }

    public void flushAll() {

    }

    public void save(CompoundTag tag) {

    }

    public void load(CompoundTag tag) {

    }

    public void onDropEquipment() {

    }

    public void restoreFrom(PlayerBundles oldBundles, boolean keepEverything) {

    }

}
