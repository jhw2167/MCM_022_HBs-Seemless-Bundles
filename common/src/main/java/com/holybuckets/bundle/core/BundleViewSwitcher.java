package com.holybuckets.bundle.core;

import com.holybuckets.bundle.Constants;
import com.holybuckets.bundle.mixin.AccessorSlot;
import com.holybuckets.foundation.event.EventRegistrar;
import com.holybuckets.foundation.event.custom.SimpleMessageEvent;
import com.holybuckets.foundation.networking.SimpleStringMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class BundleViewSwitcher {

    private static final String CLASS_ID = "005";

    public static final String MSG_SELECT_TAB = Constants.MOD_ID + ":select_tab";
    public static final String MSG_TAB_SELECTED = Constants.MOD_ID + ":tab_selected";
    public static final String MSG_DEPOSIT_CARRIED = Constants.MOD_ID + ":deposit_carried";
    public static final String MSG_SYNC_SLOTS = Constants.MOD_ID + ":sync_slots";
    public static final String MSG_HEADS_UP = Constants.MOD_ID + ":heads_up";
    public static final String MAIN_TAB = "main";

    public static void init(EventRegistrar reg) {
        reg.registerOnSimpleMessage(MSG_SELECT_TAB, BundleViewSwitcher::onSelectTabMessage);
        reg.registerOnSimpleMessage(MSG_DEPOSIT_CARRIED, BundleViewSwitcher::onDepositCarriedMessage);
    }

    private static void onSelectTabMessage(SimpleMessageEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        BucketsBundle bundle = BucketsBundle.fromId(event.getContent());
        player.server.execute(() -> selectTab(player, bundle));
    }

    private static void onDepositCarriedMessage(SimpleMessageEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        BucketsBundle bundle = BucketsBundle.fromId(event.getContent());
        player.server.execute(() -> depositCarried(player, bundle));
    }


    public static void selectTab(ServerPlayer player, @Nullable BucketsBundle bundle) {
        PlayerBundles bundles = PlayerBundles.get(player);
        AbstractContainerMenu menu = player.containerMenu;
        if (bundles == null || !BundleTabHosts.isSupported(menu, player)) return;

        syncSlots(player);
        SimpleStringMessage.createAndFire(player, MSG_TAB_SELECTED, bundle == null ? MAIN_TAB : bundle.getId());
        if (bundle == null) restoreMainView(menu, player);
        else applyView(menu, player, bundle);
        menu.broadcastFullState();
    }

    public static void syncSlots(ServerPlayer player) {
        PlayerBundles bundles = PlayerBundles.get(player);
        if (bundles == null) return;
        SimpleStringMessage.createAndFire(player, MSG_SYNC_SLOTS, bundles.encodeUnlockedSlots());
    }

    public static void applyView(AbstractContainerMenu menu, Player player, BucketsBundle bundle) {
        PlayerBundles bundles = PlayerBundles.get(player);
        if (bundles == null) return;
        swapMainSlots(menu, player, new BundleView(player, bundles.getInventory(bundle)));
        bundles.setActiveTab(bundle);
    }

    public static void swapMainSlots(AbstractContainerMenu menu, Player player, Container container) {
        for (Slot slot : menu.slots) {
            if (isPlayerMainSlot(slot, player)) setSlotContainer(slot, container);
        }
    }

    public static void restoreMainView(AbstractContainerMenu menu, Player player) {
        for (Slot slot : menu.slots) {
            if (slot.container instanceof BundleView) setSlotContainer(slot, player.getInventory());
        }
        PlayerBundles bundles = PlayerBundles.get(player);
        if (bundles != null) bundles.setActiveTab(null);
    }

    public static void onMenuRemoved(AbstractContainerMenu menu, Player player) {
        restoreMainView(menu, player);
    }

    public static void depositCarried(ServerPlayer player, @Nullable BucketsBundle bundle) {
        AbstractContainerMenu menu = player.containerMenu;
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) return;

        if (bundle == null) {
            player.getInventory().add(carried);
        } else {
            PlayerBundles bundles = PlayerBundles.get(player);
            if (bundles == null || !bundle.accepts(carried)) return;
            bundles.getInventory(bundle).insert(carried);
            if (!carried.isEmpty()) {
                SimpleStringMessage.createAndFire(player, MSG_HEADS_UP, "message." + Constants.MOD_ID + ".bundle_full");
            }
        }

        menu.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
        menu.broadcastChanges();
    }

    public static boolean isPlayerMainSlot(Slot slot, Player player) {
        if (!BundleView.isViewIndex(slot.getContainerSlot())) return false;
        return slot.container == player.getInventory() || slot.container instanceof BundleView;
    }

    static void setSlotContainer(Slot slot, Container container) {
        ((AccessorSlot) slot).setContainer(container);
    }

}
