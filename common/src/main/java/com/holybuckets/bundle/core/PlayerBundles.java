package com.holybuckets.bundle.core;

import com.holybuckets.bundle.item.BucketsBundleItem;
import com.holybuckets.foundation.HBUtil;
import com.holybuckets.foundation.event.EventRegistrar;
import net.blay09.mods.balm.api.event.EventPriority;
import net.blay09.mods.balm.api.event.LivingDeathEvent;
import net.blay09.mods.balm.api.event.PlayerLogoutEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerBundles {

    private static final BucketsBundle[] STOW_ORDER = {
        BucketsBundle.BLOCKS, BucketsBundle.NATURE, BucketsBundle.ORES, BucketsBundle.MAGIC, BucketsBundle.TOOLS
    };

    private static final Map<String, PlayerBundles> PLAYER_BUNDLES = new ConcurrentHashMap<>();

    private Player player;
    private final Map<BucketsBundle, BucketsBundleInventory> inventories = new EnumMap<>(BucketsBundle.class);
    @Nullable
    private BucketsBundle activeTab;

    private PlayerBundles(Player player) {
        this.player = player;
    }

    public static void init(EventRegistrar reg) {
        reg.registerOnPlayerDeath(PlayerBundles::onPlayerDeath, EventPriority.High);
        reg.registerOnPlayerLogout(PlayerBundles::onPlayerLogout);
    }

    private static void onPlayerLogout(PlayerLogoutEvent event) {
        String id = HBUtil.PlayerUtil.getId(event.getPlayer());
        if (id != null) PLAYER_BUNDLES.remove(id);
    }

    private static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        PlayerBundles bundles = get(player);
        if (bundles != null) bundles.packContents();
    }

    @Nullable
    public static PlayerBundles get(@Nullable Player player) {
        if (player == null || player.level().isClientSide) return null;
        String id = HBUtil.PlayerUtil.getId(player);
        if (id == null) return null;
        PlayerBundles bundles = PLAYER_BUNDLES.computeIfAbsent(id, k -> new PlayerBundles(player));
        if (bundles.player != player) bundles.attach(player);
        return bundles;
    }

    private void attach(Player player) {
        this.player = player;
        this.inventories.clear();
        this.activeTab = null;
    }

    public Player getPlayer() {
        return player;
    }

    @Nullable
    public BucketsBundle getActiveTab() {
        return activeTab;
    }

    public void setActiveTab(@Nullable BucketsBundle tab) {
        this.activeTab = tab;
    }

    public BucketsBundleInventory getInventory(BucketsBundle bundle) {
        return inventories.computeIfAbsent(bundle, b -> new BucketsBundleInventory(b, retrievBundledItem(b)));
    }

    private ItemStack retrievBundledItem(BucketsBundle bundle)
    {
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

    public void packContents()
    {
        Player player = getPlayer();
        if (player == null) return;

        reallyTryToAddToInventory(player);

        for (BucketsBundle bundle : BucketsBundle.values()) {

            BucketsBundleInventory inventory = getInventory(bundle);
            if (inventory.isEmpty()) continue;
            ItemStack drop = new ItemStack(bundle.getBundleItem());
            BucketsBundleItem.writeContents(drop, inventory.copyItems());
            inventory.clearContent();
            if (!player.getInventory().add(drop)) player.drop(drop, true, false);
        }
    }

    /**
     * In order to support gravestone mods and other mods that mess with player's inventory
     * on death, we will try hard to add the bundle wrapping (for the backpack slots) into the player's
     * inventory.
     *
     * If there are not enough empty inventory slots, we will try to add building blocks
     * and then natural items into the bag for the player to clear up slots.
     *
     * @param player
     */
    private void reallyTryToAddToInventory(Player player)
    {
        Inventory playerInventory = player.getInventory();
        for (BucketsBundle bundle : STOW_ORDER) {
            long freeSlots = playerInventory.items.stream().filter(ItemStack::isEmpty).count();
            if (freeSlots >= BucketsBundle.values().length) break;
            stowMatching(playerInventory, getInventory(bundle));
        }

        for (BucketsBundle bundle : BucketsBundle.values()) {
            BucketsBundleInventory inventory = getInventory(bundle);
            if (inventory.isEmpty()) continue;
            ItemStack drop = new ItemStack(bundle.getBundleItem());
            BucketsBundleItem.writeContents(drop, inventory.copyItems());
            inventory.clearContent();
            if (!playerInventory.add(drop)) player.drop(drop, true, false);
        }
    }

        private void stowMatching(Inventory playerInventory, BucketsBundleInventory inventory)
        {
            for (int i = 0; i < playerInventory.items.size(); i++) {
                ItemStack stack = playerInventory.items.get(i);
                if (stack.isEmpty() || !inventory.getBundle().accepts(stack)) continue;
                inventory.insert(stack);
                if (stack.isEmpty()) playerInventory.items.set(i, ItemStack.EMPTY);
            }
        }

    public String encodeUnlockedSlots() {
        StringJoiner joiner = new StringJoiner(",");
        for (BucketsBundle bundle : BucketsBundle.values()) {
            joiner.add(bundle.getId() + "=" + getInventory(bundle).getUnlockedSlots());
        }
        return joiner.toString();
    }

    public static Map<BucketsBundle, Integer> decodeUnlockedSlots(String content) {
        Map<BucketsBundle, Integer> slots = new EnumMap<>(BucketsBundle.class);
        for (String entry : content.split(",")) {
            String[] parts = entry.split("=");
            if (parts.length != 2) continue;
            BucketsBundle bundle = BucketsBundle.fromId(parts[0]);
            if (bundle == null) continue;
            try {
                slots.put(bundle, Integer.parseInt(parts[1]));
            } catch (NumberFormatException ignored) {
            }
        }
        return slots;
    }

}
