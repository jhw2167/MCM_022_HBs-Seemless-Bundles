package com.holybuckets.bundle.core;

import com.holybuckets.bundle.item.BucketsBundleItem;
import com.holybuckets.foundation.event.EventRegistrar;
import net.blay09.mods.balm.api.event.LivingDeathEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.WeakHashMap;

public class PlayerBundles {

    private static final Map<Player, PlayerBundles> PLAYER_BUNDLES = Collections.synchronizedMap(new WeakHashMap<>());

    private final WeakReference<Player> player;
    private final Map<BucketsBundle, BucketsBundleInventory> inventories = new EnumMap<>(BucketsBundle.class);
    @Nullable
    private BucketsBundle activeTab;

    private PlayerBundles(Player player) {
        this.player = new WeakReference<>(player);
    }

    public static void init(EventRegistrar reg) {
        reg.registerOnPlayerDeath(PlayerBundles::onPlayerDeath);
    }

    private static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        PlayerBundles bundles = get(player);
        if (bundles != null) bundles.dropContents();
    }

    @Nullable
    public static PlayerBundles get(@Nullable Player player) {
        if (player == null) return null;
        return PLAYER_BUNDLES.computeIfAbsent(player, PlayerBundles::new);
    }

    @Nullable
    public Player getPlayer() {
        return player.get();
    }

    @Nullable
    public BucketsBundle getActiveTab() {
        return activeTab;
    }

    public void setActiveTab(@Nullable BucketsBundle tab) {
        this.activeTab = tab;
    }

    public BucketsBundleInventory getInventory(BucketsBundle bundle) {
        return inventories.computeIfAbsent(bundle, b -> new BucketsBundleInventory(b, resolveSource(b)));
    }

    private ItemStack resolveSource(BucketsBundle bundle) {
        Player player = getPlayer();
        if (player == null || player.level().isClientSide) return ItemStack.EMPTY;
        PlayerEnderChestContainer enderChest = player.getEnderChestInventory();
        int slot = bundle.getEnderChestSlot();
        if (slot >= enderChest.getContainerSize()) return ItemStack.EMPTY;

        ItemStack stack = enderChest.getItem(slot);
        if (stack.getItem() instanceof BucketsBundleItem) return stack;
        if (!stack.isEmpty()) return ItemStack.EMPTY;

        stack = new ItemStack(bundle.getBundleItem());
        enderChest.setItem(slot, stack);
        return stack;
    }

    public void dropContents() {
        Player player = getPlayer();
        if (player == null) return;
        for (BucketsBundle bundle : BucketsBundle.values()) {
            BucketsBundleInventory inventory = getInventory(bundle);
            if (inventory.isEmpty()) continue;
            ItemStack drop = new ItemStack(bundle.getBundleItem());
            BucketsBundleItem.writeContents(drop, inventory.copyItems());
            inventory.clearContent();
            player.drop(drop, true, false);
        }
    }

    public String encodeUnlockedSlots() {
        StringJoiner joiner = new StringJoiner(",");
        for (BucketsBundle bundle : BucketsBundle.values()) {
            joiner.add(bundle.getId() + "=" + getInventory(bundle).getUnlockedSlots());
        }
        return joiner.toString();
    }

    public void decodeUnlockedSlots(String content) {
        for (String entry : content.split(",")) {
            String[] parts = entry.split("=");
            if (parts.length != 2) continue;
            BucketsBundle bundle = BucketsBundle.fromId(parts[0]);
            if (bundle == null) continue;
            try {
                getInventory(bundle).setUnlockedSlots(Integer.parseInt(parts[1]));
            } catch (NumberFormatException ignored) {
            }
        }
    }

}
