package com.holybuckets.bundle.client;

import com.holybuckets.bundle.Constants;
import com.holybuckets.bundle.core.BucketsBundle;
import com.holybuckets.bundle.core.BucketsBundleInventory;
import com.holybuckets.bundle.core.BundleTabHosts;
import com.holybuckets.bundle.core.BundleTabLayout;
import com.holybuckets.bundle.core.BundleView;
import com.holybuckets.bundle.core.BundleViewSwitcher;
import com.holybuckets.bundle.core.PlayerBundles;
import com.holybuckets.bundle.mixin.AccessorAbstractContainerScreen;
import com.holybuckets.foundation.CommonClass;
import com.holybuckets.foundation.client.ClientEventRegistrar;
import com.holybuckets.foundation.event.custom.SimpleMessageEvent;
import com.holybuckets.foundation.networking.SimpleStringMessage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.blay09.mods.balm.api.event.client.DisconnectedFromServerEvent;
import net.blay09.mods.balm.api.event.client.screen.ContainerScreenDrawEvent;
import net.blay09.mods.balm.api.event.client.screen.ScreenDrawEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

public class BundleTabsClient {

    private static final String CLASS_ID = "006";

    private static final ResourceLocation TEXTURE = new ResourceLocation(Constants.MOD_ID, "textures/gui/bundle_inv.png");
    private static final Component MAIN_TITLE = Component.translatable("bundle." + Constants.MOD_ID + "." + BundleViewSwitcher.MAIN_TAB);

    private static final int TOP_TAB_WIDTH = 24;
    private static final int TOP_TAB_HEIGHT = 26;
    private static final int TOP_TAB_HOVER_V = 0;
    private static final int TOP_TAB_BASE_V = 26;
    private static final int TOP_TAB_HOME_U = 0;
    private static final int TOP_TAB_COLOR_U = 2 * TOP_TAB_WIDTH;
    private static final int TOP_TAB_GAP = 0;
    private static final int TOP_TAB_MARGIN = 0;
    private static final float TOP_TAB_ICON_SCALE = 0.75F;
    private static final int TOP_TAB_ICON_SIZE = 12;
    private static final int TOP_TAB_ICON_X = (TOP_TAB_WIDTH - TOP_TAB_ICON_SIZE) / 2;
    private static final int TOP_TAB_ICON_Y = 8;

    private static final int SLOT_V = 56;
    private static final int SLOT_SIZE = 18;
    private static final int SLOT_LOCKED_U = 5 * SLOT_SIZE;

    private static final int SIDE_V = 74;
    private static final int SIDE_WIDTH = 64;
    private static final int SIDE_TAB_HEIGHT = 32;
    private static final int SIDE_TAB_U = 0;
    private static final int SIDE_HOME_U = 128;
    private static final int SIDE_HOME_HEIGHT = 160;
    private static final int SIDE_Y = 3;
    private static final int SIDE_ICON_Y = 8;
    private static final float SIDE_BASE_ALPHA = 0.6F;

    private static final BucketsBundle[] TAB_ORDER = {
        BucketsBundle.ORES, BucketsBundle.BLOCKS, BucketsBundle.NATURE, BucketsBundle.MAGIC, BucketsBundle.TOOLS
    };

    private static Map<BucketsBundle, Integer> unlockedSlots = new EnumMap<>(BucketsBundle.class);
    private static boolean consumedClick = false;
    @Nullable
    private static BucketsBundle activeTab;
    @Nullable
    private static Screen trackedScreen;
    @Nullable
    private static Screen layoutScreen;
    @Nullable
    private static BundleTabLayout layoutCache;

    public static void init(ClientEventRegistrar reg) {
        reg.registerOnContainerScreenDrawBackground(BundleTabsClient::onContainerDrawBackground);
        reg.registerOnContainerScreenDrawForeground(BundleTabsClient::onContainerDrawForeground);
        reg.registerOnScreenDrawPost(BundleTabsClient::onScreenDrawPost);
        reg.registerOnSimpleMessage(BundleViewSwitcher.MSG_TAB_SELECTED, BundleTabsClient::onTabSelectedMessage);
        reg.registerOnSimpleMessage(BundleViewSwitcher.MSG_SYNC_SLOTS, BundleTabsClient::onSyncSlotsMessage);
        reg.registerOnSimpleMessage(BundleViewSwitcher.MSG_HEADS_UP, BundleTabsClient::onHeadsUpMessage);
        reg.registerOnSimpleMessage(BundleTabHosts.MSG_MENU_BUNDLES_HEIGHT, BundleTabsClient::onMenuHeightMessage);
        reg.registerOnDisconnectedFromServer(BundleTabsClient::onDisconnectedFromServer);
    }

    @Nullable
    public static BucketsBundle getActiveTab() {
        return activeTab;
    }

    public static boolean isServerOnlyMenu(AbstractContainerMenu menu, Player player) {
        return activeTab != null && menu == player.containerMenu && hasBundleView(menu);
    }

    private static boolean hasBundleView(AbstractContainerMenu menu) {
        for (Slot slot : menu.slots) {
            if (slot.container instanceof BundleView) return true;
        }
        return false;
    }


    @Nullable
    private static BucketsBundle tabBundle(int tab) {
        return tab == 0 ? null : TAB_ORDER[tab - 1];
    }

    private static int tabIndex(@Nullable BucketsBundle bundle) {
        for (int i = 0; i < TAB_ORDER.length; i++) {
            if (TAB_ORDER[i] == bundle) return i + 1;
        }
        return 0;
    }

    private static AccessorAbstractContainerScreen layout(AbstractContainerScreen<?> screen) {
        return (AccessorAbstractContainerScreen) screen;
    }

    @Nullable
    private static BundleTabLayout tabLayout(AbstractContainerScreen<?> screen) {
        if (screen == layoutScreen) return layoutCache;
        Player player = Minecraft.getInstance().player;
        layoutScreen = screen;
        layoutCache = player == null ? null : BundleTabHosts.getLayout(screen.getMenu(), player);
        return layoutCache;
    }

    private static int tabX(AccessorAbstractContainerScreen s, int tab) {
        if (tab == 0) return s.getLeftPos() + TOP_TAB_MARGIN;
        int right = s.getLeftPos() + s.getImageWidth() - TOP_TAB_MARGIN - TOP_TAB_WIDTH;
        return right - (TAB_ORDER.length - tab) * (TOP_TAB_WIDTH + TOP_TAB_GAP);
    }

    private static int tabY(AbstractContainerScreen<?> screen) {
        BundleTabLayout tabLayout = tabLayout(screen);
        int offset = tabLayout == null ? BundleTabLayout.PLAYER_INVENTORY_TAB_OFFSET_Y : tabLayout.tabOffsetY();
        return layout(screen).getTopPos() + offset - TOP_TAB_HEIGHT;
    }

    private static int sideX(AccessorAbstractContainerScreen s) {
        return s.getLeftPos() + s.getImageWidth();
    }

    private static int sideY(AccessorAbstractContainerScreen s, int tab) {
        return s.getTopPos() + SIDE_Y + Math.max(0, tab - 1) * SIDE_TAB_HEIGHT;
    }

    private static int hoveredTab(AbstractContainerScreen<?> screen, double mouseX, double mouseY) {
        AccessorAbstractContainerScreen s = layout(screen);
        int y = tabY(screen);
        if (mouseY < y || mouseY >= y + TOP_TAB_HEIGHT) return -1;
        for (int i = TAB_ORDER.length; i >= 0; i--) {
            int x = tabX(s, i);
            if (mouseX >= x && mouseX < x + TOP_TAB_WIDTH) return i;
        }
        return -1;
    }

    private static boolean showsSideTab(int tab, ItemStack carried) {
        if (carried.isEmpty()) return false;
        if (activeTab != null) return tab == 0;
        return tab > 0 && tabBundle(tab).accepts(carried);
    }

    private static int hoveredSide(AbstractContainerScreen<?> screen, double mouseX, double mouseY) {
        AccessorAbstractContainerScreen s = layout(screen);
        ItemStack carried = screen.getMenu().getCarried();
        int x = sideX(s);
        if (carried.isEmpty() || mouseX < x || mouseX >= x + SIDE_WIDTH) return -1;
        for (int i = 0; i <= TAB_ORDER.length; i++) {
            if (!showsSideTab(i, carried)) continue;
            int y = sideY(s, i);
            int height = i == 0 ? SIDE_HOME_HEIGHT : SIDE_TAB_HEIGHT;
            if (mouseY >= y && mouseY < y + height) return i;
        }
        return -1;
    }


    private static void trackScreen(Screen screen) {
        if (screen == trackedScreen) return;
        trackedScreen = screen;
        activeTab = null;
    }

    private static void onContainerDrawBackground(ContainerScreenDrawEvent.Background event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen) || !hasTabs(screen)) return;
        trackScreen(screen);
        if (activeTab == null) return;

        AccessorAbstractContainerScreen s = layout(screen);
        GuiGraphics gui = event.getGuiGraphics();
        int colorU = (tabIndex(activeTab) - 1) * SLOT_SIZE;
        for (Slot slot : screen.getMenu().slots) {
            if (!(slot.container instanceof BundleView view)) continue;
            int x = s.getLeftPos() + slot.x - 1;
            int y = s.getTopPos() + slot.y - 1;
            boolean locked = view.getDelegate().isLocked(slot.getContainerSlot() - BundleView.MAIN_START);
            gui.blit(TEXTURE, x, y, locked ? SLOT_LOCKED_U : colorU, SLOT_V, SLOT_SIZE, SLOT_SIZE);
        }
    }

    private static void onContainerDrawForeground(ContainerScreenDrawEvent.Foreground event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen) || !hasTabs(screen)) return;
        AccessorAbstractContainerScreen s = layout(screen);
        GuiGraphics gui = event.getGuiGraphics();
        int mouseX = event.getMouseX();
        int mouseY = event.getMouseY();

        gui.pose().pushPose();
        gui.pose().translate(-s.getLeftPos(), -s.getTopPos(), 0.0F);
        RenderSystem.enableBlend();
        renderSideTabs(gui, screen, mouseX, mouseY);
        renderTopTabs(gui, screen, mouseX, mouseY);
        RenderSystem.disableBlend();
        gui.pose().popPose();
    }

    private static void renderTopTabs(GuiGraphics gui, AbstractContainerScreen<?> screen, int mouseX, int mouseY) {
        int hovered = hoveredTab(screen, mouseX, mouseY);
        int selected = tabIndex(activeTab);
        for (int i = 0; i <= TAB_ORDER.length; i++) {
            if (i != hovered) renderTopTab(gui, screen, i, i == selected);
        }
        if (hovered >= 0) renderTopTab(gui, screen, hovered, true);
    }

    private static void renderTopTab(GuiGraphics gui, AbstractContainerScreen<?> screen, int tab, boolean outlined) {
        int x = tabX(layout(screen), tab);
        int y = tabY(screen);
        int u = tab == 0 ? TOP_TAB_HOME_U : TOP_TAB_COLOR_U + (tab - 1) * TOP_TAB_WIDTH;
        int v = outlined ? TOP_TAB_HOVER_V : TOP_TAB_BASE_V;
        gui.blit(TEXTURE, x, y, u, v, TOP_TAB_WIDTH, TOP_TAB_HEIGHT);

        BucketsBundle bundle = tabBundle(tab);
        if (bundle == null) return;
        gui.pose().pushPose();
        gui.pose().translate(x + TOP_TAB_ICON_X, y + TOP_TAB_ICON_Y, 0.0F);
        gui.pose().scale(TOP_TAB_ICON_SCALE, TOP_TAB_ICON_SCALE, 1.0F);
        gui.renderFakeItem(bundle.getIcon(), 0, 0);
        gui.pose().popPose();
    }

    private static void renderSideTabs(GuiGraphics gui, AbstractContainerScreen<?> screen, int mouseX, int mouseY) {
        ItemStack carried = screen.getMenu().getCarried();
        if (carried.isEmpty()) return;

        AccessorAbstractContainerScreen s = layout(screen);
        int hovered = hoveredSide(screen, mouseX, mouseY);
        int x = sideX(s);
        for (int i = 0; i <= TAB_ORDER.length; i++) {
            if (!showsSideTab(i, carried)) continue;
            int y = sideY(s, i);
            int u = i == 0 ? SIDE_HOME_U : SIDE_TAB_U;
            int v = i == 0 ? SIDE_V : SIDE_V + (i - 1) * SIDE_TAB_HEIGHT;
            int height = i == 0 ? SIDE_HOME_HEIGHT : SIDE_TAB_HEIGHT;
            renderSideTab(gui, x, y, u, v, height, i == hovered);

            BucketsBundle bundle = tabBundle(i);
            if (bundle != null) gui.renderFakeItem(bundle.getIcon(), x + (SIDE_WIDTH - 16) / 2, y + SIDE_ICON_Y);
        }
    }

    private static void renderSideTab(GuiGraphics gui, int x, int y, int u, int v, int height, boolean hover) {
        if (!hover) {
            gui.blit(TEXTURE, x, y, u, v, SIDE_WIDTH, height);
            return;
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, SIDE_BASE_ALPHA);
        gui.blit(TEXTURE, x, y, u + SIDE_WIDTH, v, SIDE_WIDTH, height);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void onScreenDrawPost(ScreenDrawEvent.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen) || !hasTabs(screen)) return;
        if (!screen.getMenu().getCarried().isEmpty()) return;
        int tab = hoveredTab(screen, event.getMouseX(), event.getMouseY());
        if (tab < 0) return;

        BucketsBundle bundle = tabBundle(tab);
        Component title = bundle == null ? MAIN_TITLE : bundle.getTitle();
        event.getGuiGraphics().renderTooltip(Minecraft.getInstance().font, title, event.getMouseX(), event.getMouseY());
    }


    private static void onTabSelectedMessage(SimpleMessageEvent event) {
        BucketsBundle bundle = BucketsBundle.fromId(event.getContent());
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            Player player = mc.player;
            if (player == null) return;
            activeTab = bundle;
            AbstractContainerMenu menu = player.containerMenu;
            BundleViewSwitcher.restoreMainView(menu, player);
            if (bundle == null) return;
            BucketsBundleInventory display = new BucketsBundleInventory(bundle, ItemStack.EMPTY);
            display.setUnlockedSlots(unlockedSlots.getOrDefault(bundle, 0));
            BundleViewSwitcher.swapMainSlots(menu, player, new BundleView(player, display));
        });
    }

    private static void onMenuHeightMessage(SimpleMessageEvent event) {
        String entry = event.getContent();
        Minecraft.getInstance().execute(() -> {
            BundleTabHosts.putClientHeight(entry);
            layoutScreen = null;
        });
    }

    private static void onDisconnectedFromServer(DisconnectedFromServerEvent event) {
        Minecraft.getInstance().execute(() -> {
            BundleTabHosts.clearClientHeights();
            layoutScreen = null;
            layoutCache = null;
        });
    }

    private static void onHeadsUpMessage(SimpleMessageEvent event) {
        String key = event.getContent();
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> CommonClass.MESSAGER.sendBottomHeadsUp(mc.player, Component.translatable(key).getString()));
    }

    private static void onSyncSlotsMessage(SimpleMessageEvent event) {
        Map<BucketsBundle, Integer> slots = PlayerBundles.decodeUnlockedSlots(event.getContent());
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            unlockedSlots = slots;
            Player player = mc.player;
            if (player == null) return;
            for (Slot slot : player.containerMenu.slots) {
                if (!(slot.container instanceof BundleView view)) continue;
                BucketsBundleInventory display = view.getDelegate();
                display.setUnlockedSlots(slots.getOrDefault(display.getBundle(), 0));
                return;
            }
        });
    }

    public static void requestTab(@Nullable BucketsBundle bundle) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        String id = bundle == null ? BundleViewSwitcher.MAIN_TAB : bundle.getId();
        SimpleStringMessage.createAndFire(player, BundleViewSwitcher.MSG_SELECT_TAB, id);
    }

    public static void requestDeposit(@Nullable BucketsBundle bundle) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        String id = bundle == null ? BundleViewSwitcher.MAIN_TAB : bundle.getId();
        SimpleStringMessage.createAndFire(player, BundleViewSwitcher.MSG_DEPOSIT_CARRIED, id);
    }


    public static boolean hasTabs(AbstractContainerScreen<?> screen) {
        return tabLayout(screen) != null;
    }

    public static boolean isOverBundleUi(AbstractContainerScreen<?> screen, double mouseX, double mouseY) {
        if (!hasTabs(screen)) return false;
        return hoveredTab(screen, mouseX, mouseY) >= 0 || hoveredSide(screen, mouseX, mouseY) >= 0;
    }

    public static boolean onMouseClicked(AbstractContainerScreen<?> screen, double mouseX, double mouseY, int button) {
        consumedClick = false;
        if (!hasTabs(screen)) return false;

        int side = hoveredSide(screen, mouseX, mouseY);
        if (side >= 0) {
            requestDeposit(tabBundle(side));
            consumedClick = true;
            return true;
        }

        int tab = hoveredTab(screen, mouseX, mouseY);
        if (tab >= 0) {
            BucketsBundle bundle = tabBundle(tab);
            if (bundle != activeTab) requestTab(bundle);
            consumedClick = true;
        }
        return consumedClick;
    }

    public static boolean onMouseReleased(AbstractContainerScreen<?> screen, double mouseX, double mouseY, int button) {
        boolean consumed = consumedClick;
        consumedClick = false;
        return consumed;
    }

}
