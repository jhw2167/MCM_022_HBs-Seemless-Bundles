package com.holybuckets.bundle.core;

import com.holybuckets.bundle.BundlesMain;
import com.holybuckets.bundle.Constants;
import com.holybuckets.bundle.config.ModConfig;
import com.holybuckets.bundle.mixin.AccessorAbstractContainerMenu;
import com.holybuckets.foundation.event.EventRegistrar;
import com.holybuckets.foundation.networking.SimpleStringMessage;
import net.blay09.mods.balm.api.event.PlayerLoginEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BundleTabHosts {

    public static final String MSG_MENU_BUNDLES_HEIGHT = Constants.MOD_ID + ":menu_bundles_height";
    public static final String ENTRY_SEPARATOR = "=";

    private static final Map<String, Integer> CLIENT_HEIGHTS = new ConcurrentHashMap<>();

    public static void init(EventRegistrar reg) {
        reg.registerOnPlayerLogin(BundleTabHosts::onPlayerLogin);
    }

    private static void onPlayerLogin(PlayerLoginEvent event) {
        for (Map.Entry<String, Integer> entry : serverHeights().entrySet()) {
            SimpleStringMessage.createAndFire(event.getPlayer(), MSG_MENU_BUNDLES_HEIGHT, encode(entry.getKey(), entry.getValue()));
        }
    }

    public static String encode(String menuKey, int px) {
        return menuKey + ENTRY_SEPARATOR + px;
    }

    @Nullable
    public static Map.Entry<String, Integer> decode(@Nullable String entry) {
        if (entry == null) return null;
        int split = entry.lastIndexOf(ENTRY_SEPARATOR);
        if (split <= 0) return null;
        String key = entry.substring(0, split).trim();
        if (key.isEmpty()) return null;
        try {
            return Map.entry(key, Integer.parseInt(entry.substring(split + 1).trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static void putClientHeight(String entry) {
        Map.Entry<String, Integer> decoded = decode(entry);
        if (decoded != null) CLIENT_HEIGHTS.put(decoded.getKey(), decoded.getValue());
    }

    public static void clearClientHeights() {
        CLIENT_HEIGHTS.clear();
    }

    public static boolean isSupported(AbstractContainerMenu menu, Player player) {
        return getLayout(menu, player) != null;
    }

    @Nullable
    public static BundleTabLayout getLayout(AbstractContainerMenu menu, Player player) {
        if (menu == player.inventoryMenu) return BundleTabLayout.PLAYER_INVENTORY;
        if (!hasPlayerMainSlots(menu, player)) return null;

        Map<String, Integer> heights = player.level().isClientSide ? CLIENT_HEIGHTS : serverHeights();
        Integer px = height(heights, menuTypeKey(menu));
        if (px == null) px = height(heights, menu.getClass().getName());
        return px == null ? null : new BundleTabLayout(px);
    }

    @Nullable
    public static String menuTypeKey(AbstractContainerMenu menu) {
        MenuType<?> type = ((AccessorAbstractContainerMenu) menu).getMenuTypeRaw();
        if (type == null) return null;
        ResourceLocation id = BuiltInRegistries.MENU.getKey(type);
        return id == null ? null : id.toString();
    }

    public static boolean hasPlayerMainSlots(AbstractContainerMenu menu, Player player) {
        for (Slot slot : menu.slots) {
            if (BundleViewSwitcher.isPlayerMainSlot(slot, player)) return true;
        }
        return false;
    }

    private static Map<String, Integer> serverHeights() {
        ModConfig config = BundlesMain.MOD_CONFIG;
        return config == null ? Map.of() : config.getBundleTabHeights();
    }

    @Nullable
    private static Integer height(Map<String, Integer> heights, @Nullable String menuKey) {
        return menuKey == null ? null : heights.get(menuKey);
    }

}
