package com.holybuckets.bundle.item;


import com.holybuckets.bundle.Constants;
import net.blay09.mods.balm.api.DeferredObject;
import net.blay09.mods.balm.api.item.BalmItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ModItems {
    public static DeferredObject<CreativeModeTab> creativeModeTab;
    public static Item emptyBlockItem;
    public static Item toolsBundle;
    public static Item magicBundle;
    public static Item natureBundle;
    public static Item blocksBundle;
    public static Item oresBundle;

    public static void initialize(BalmItems items) {
        creativeModeTab = items.registerCreativeModeTab(id(Constants.MOD_ID), () -> new ItemStack(toolsBundle));
        items.registerItem(() -> toolsBundle = new ToolsBundle(items.itemProperties()), id("tools_bundle"));
        items.registerItem(() -> magicBundle = new MagicBundle(items.itemProperties()), id("magic_bundle"));
        items.registerItem(() -> natureBundle = new NatureBundle(items.itemProperties()), id("nature_bundle"));
        items.registerItem(() -> blocksBundle = new BlocksBundle(items.itemProperties()), id("blocks_bundle"));
        items.registerItem(() -> oresBundle = new OresBundle(items.itemProperties()), id("ores_bundle"));
    }

    private static ResourceLocation id(String name) {
        return new ResourceLocation(Constants.MOD_ID, name);
    }

}
