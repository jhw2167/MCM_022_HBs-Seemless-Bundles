package com.holybuckets.bundle;


import com.holybuckets.bundle.command.CommandList;
import com.holybuckets.bundle.config.BundlesConfig;
import com.holybuckets.bundle.config.ModConfig;
import com.holybuckets.bundle.core.BundleTabHosts;
import com.holybuckets.bundle.core.BundleViewSwitcher;
import com.holybuckets.bundle.core.PlayerBundles;
import com.holybuckets.foundation.event.EventRegistrar;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.EventPriority;
import net.blay09.mods.balm.api.event.server.ServerStartingEvent;
import net.blay09.mods.balm.api.event.server.ServerStoppedEvent;

public class BundlesMain {
    private static boolean DEV_MODE = false;
    public static BundlesMain INSTANCE;

    public static BundlesConfig CONFIG;
    public static ModConfig MOD_CONFIG;

    public BundlesMain()
    {
        super();
        INSTANCE = this;
        init();
    }

    private void init()
    {
        EventRegistrar registrar = EventRegistrar.getInstance();
        BundleViewSwitcher.init(registrar);
        BundleTabHosts.init(registrar);
        PlayerBundles.init(registrar);
        CommandList.register();

        registrar.registerOnBeforeServerStarted(BundlesMain::onBeforeServerStarted, EventPriority.High);
        registrar.registerOnServerStopped(this::onServerStopped, EventPriority.Low);
    }

    private static void onBeforeServerStarted(ServerStartingEvent e) {
        CONFIG = Balm.getConfig().getActiveConfig(BundlesConfig.class);
        DEV_MODE = false;
        MOD_CONFIG = ModConfig.init(CONFIG);
    }

    private void onServerStopped(ServerStoppedEvent e) {
        MOD_CONFIG = null;
        CONFIG = null;
        ModConfig.clear();
    }


    public BundlesConfig getGeneralConfig() {
        return CONFIG;
    }

    public ModConfig getModConfig() {
        return MOD_CONFIG;
    }

}
