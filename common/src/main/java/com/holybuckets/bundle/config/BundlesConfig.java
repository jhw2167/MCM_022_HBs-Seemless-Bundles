package com.holybuckets.bundle.config;

import com.holybuckets.bundle.Constants;
import com.holybuckets.bundle.config.json.BundleWhitelistJsonConfig;
import net.blay09.mods.balm.api.config.reflection.Comment;
import net.blay09.mods.balm.api.config.reflection.Config;

@Config(Constants.MOD_ID)
public class BundlesConfig {

    @Comment("File path to the .json file listing the items each bundle accepts. Each bundle has an array of item names, item tags are accepted with a leading #")
    public String bundleWhitelistConfig = BundleWhitelistJsonConfig.DEF_CONFIG_FILE_PATH;

    @Comment("Number of bundle inventory slots unlocked each time a player uses a bundle item")
    public int slotsPerBundleItem = 3;

}
