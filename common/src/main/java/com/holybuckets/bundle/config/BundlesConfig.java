package com.holybuckets.bundle.config;

import com.holybuckets.bundle.Constants;
import com.holybuckets.bundle.config.json.BundleWhitelistJsonConfig;
import net.blay09.mods.balm.api.config.reflection.Comment;
import net.blay09.mods.balm.api.config.reflection.Config;
import net.blay09.mods.balm.api.config.reflection.NestedType;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Config(Constants.MOD_ID)
public class BundlesConfig {

    @Comment("File path to the .json file listing the items each bundle accepts. Each bundle has an array of item names, item tags are accepted with a leading #")
    public String bundleWhitelistConfig = BundleWhitelistJsonConfig.DEF_CONFIG_FILE_PATH;

    @Comment("Number of bundle inventory slots unlocked each time a player uses a bundle item")
    public int slotsPerBundleItem = 3;

    @Comment("Menus that show the bundle tabs, as menu=px. The menu is a menu type id such as minecraft:furnace, or the fully qualified menu class name for modded menus. px moves the tab row down from the top edge of that screen; 0 sits flush on top, negative values move it up. Synced from the server to clients on login")
    @NestedType(String.class)
    public Set<String> bundleTabMenus = new HashSet<>(Arrays.asList(
        "minecraft:generic_9x1=0",
        "minecraft:generic_9x2=0",
        "minecraft:generic_9x3=0",
        "minecraft:generic_9x4=0",
        "minecraft:generic_9x5=0",
        "minecraft:generic_9x6=0",
        "minecraft:generic_3x3=0",
        "minecraft:crafting=0",
        "minecraft:furnace=0",
        "minecraft:blast_furnace=0",
        "minecraft:smoker=0",
        "minecraft:anvil=0",
        "minecraft:smithing=0",
        "minecraft:grindstone=0",
        "minecraft:stonecutter=0",
        "minecraft:loom=0",
        "minecraft:cartography_table=0",
        "minecraft:enchantment=0",
        "minecraft:brewing_stand=0",
        "minecraft:beacon=0",
        "minecraft:hopper=0",
        "minecraft:merchant=0",
        "minecraft:shulker_box=0"
    ));

}
