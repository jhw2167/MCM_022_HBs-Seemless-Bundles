package com.holybuckets.bundle.item;


import com.holybuckets.bundle.Constants;
import com.holybuckets.bundle.core.BucketsBundle;
import com.holybuckets.foundation.item.FoundationCreativeTab;
import net.blay09.mods.balm.api.item.BalmItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

public class ModItems {
    public static Item toolsBundle;
    public static Item magicBundle;
    public static Item natureBundle;
    public static Item blocksBundle;
    public static Item oresBundle;
    public static Item toolsBundleUpgrade;
    public static Item magicBundleUpgrade;
    public static Item natureBundleUpgrade;
    public static Item blocksBundleUpgrade;
    public static Item oresBundleUpgrade;

    public static void initialize(BalmItems items) {
        items.registerItem(() -> toolsBundle = new ToolsBundle(items.itemProperties()), id("tools_bundle"), null);
        items.registerItem(() -> magicBundle = new MagicBundle(items.itemProperties()), id("magic_bundle"), null);
        items.registerItem(() -> natureBundle = new NatureBundle(items.itemProperties()), id("nature_bundle"), null);
        items.registerItem(() -> blocksBundle = new BlocksBundle(items.itemProperties()), id("blocks_bundle"), null);
        items.registerItem(() -> oresBundle = new OresBundle(items.itemProperties()), id("ores_bundle"), null);
        items.registerItem(() -> toolsBundleUpgrade = new BundleUpgradeItem(items.itemProperties(), BucketsBundle.TOOLS), id("tools_bundle_upgrade"), null);
        items.registerItem(() -> magicBundleUpgrade = new BundleUpgradeItem(items.itemProperties(), BucketsBundle.MAGIC), id("magic_bundle_upgrade"), null);
        items.registerItem(() -> natureBundleUpgrade = new BundleUpgradeItem(items.itemProperties(), BucketsBundle.NATURE), id("nature_bundle_upgrade"), null);
        items.registerItem(() -> blocksBundleUpgrade = new BundleUpgradeItem(items.itemProperties(), BucketsBundle.BLOCKS), id("blocks_bundle_upgrade"), null);
        items.registerItem(() -> oresBundleUpgrade = new BundleUpgradeItem(items.itemProperties(), BucketsBundle.ORES), id("ores_bundle_upgrade"), null);

        FoundationCreativeTab.register(Constants.MOD_ID, Constants.MOD_NUM, () -> new ItemLike[] {
            toolsBundleUpgrade, magicBundleUpgrade, natureBundleUpgrade, blocksBundleUpgrade, oresBundleUpgrade,
            toolsBundle, magicBundle, natureBundle, blocksBundle, oresBundle
        });
    }

    private static ResourceLocation id(String name) {
        return new ResourceLocation(Constants.MOD_ID, name);
    }

}
