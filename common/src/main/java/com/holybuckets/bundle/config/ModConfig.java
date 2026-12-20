package com.holybuckets.bundle.config;

import com.holybuckets.bundle.LoggerProject;
import com.holybuckets.bundle.config.json.BundleWhitelistJsonConfig;
import com.holybuckets.bundle.core.BucketsBundle;
import com.holybuckets.bundle.core.BundleTabHosts;
import com.holybuckets.foundation.HBUtil;
import net.minecraft.ResourceLocationException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.io.File;
import java.util.*;

public class ModConfig {

    private static final String CLASS_ID = "002";
    private static ModConfig INSTANCE;

    private BundleWhitelistJsonConfig whitelistConfig = new BundleWhitelistJsonConfig();
    private final Map<BucketsBundle, Set<Item>> whitelistItems = new EnumMap<>(BucketsBundle.class);
    private final Map<BucketsBundle, Set<TagKey<Item>>> whitelistTags = new EnumMap<>(BucketsBundle.class);
    private final Map<String, Integer> bundleTabHeights = new HashMap<>();

    private ModConfig() {
        for (BucketsBundle bundle : BucketsBundle.values()) {
            whitelistItems.put(bundle, new HashSet<>());
            whitelistTags.put(bundle, new HashSet<>());
        }
    }

    public static ModConfig init() {
        if (INSTANCE == null) INSTANCE = new ModConfig();
        return INSTANCE;
    }

    public static ModConfig init(BundlesConfig config) {
        init().load(config);
        return INSTANCE;
    }

    public static void clear() {
        INSTANCE = null;
    }



    public BundleWhitelistJsonConfig getWhitelistConfig() {
        return whitelistConfig;
    }

    public Set<Item> getWhitelistItems(BucketsBundle bundle) {
        return Collections.unmodifiableSet(whitelistItems.get(bundle));
    }

    public Set<TagKey<Item>> getWhitelistTags(BucketsBundle bundle) {
        return Collections.unmodifiableSet(whitelistTags.get(bundle));
    }

    public Map<String, Integer> getBundleTabHeights() {
        return Collections.unmodifiableMap(bundleTabHeights);
    }

    public boolean isWhitelisted(BucketsBundle bundle, ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (whitelistItems.get(bundle).contains(stack.getItem())) return true;
        for (TagKey<Item> tag : whitelistTags.get(bundle)) {
            if (stack.is(tag)) return true;
        }
        return false;
    }

    @Nullable
    public BucketsBundle getBundleFor(ItemStack stack) {
        for (BucketsBundle bundle : BucketsBundle.values()) {
            if (isWhitelisted(bundle, stack)) return bundle;
        }
        return null;
    }



    public void load(BundlesConfig c)
    {
        whitelistConfig = loadWhitelistConfig(c.bundleWhitelistConfig);

        for (BucketsBundle bundle : BucketsBundle.values())
        {
            String configName = "bundle '" + bundle.getId() + "'";
            List<String> entries = whitelistConfig.getWhitelist(bundle);

            Set<Item> items = loadItems(entries, configName);
            Set<TagKey<Item>> tags = loadTags(entries, configName);
            whitelistItems.put(bundle, items);
            whitelistTags.put(bundle, tags);

            LoggerProject.logInfo(CLASS_ID + "001", "Bundle '" + bundle.getId() + "' accepts " + items.size() + " item(s) and " + tags.size() + " item tag(s)");
        }

        loadBundleTabHeights(c.bundleTabMenus);
    }

    private void loadBundleTabHeights(@Nullable Collection<String> entries)
    {
        bundleTabHeights.clear();
        if (entries == null) return;

        for (String entry : entries) {
            Map.Entry<String, Integer> decoded = BundleTabHosts.decode(entry);
            if (decoded == null) LoggerProject.logWarning(CLASS_ID + "007", "Invalid bundle tab menu entry '" + entry + "'; expected menu=px, skipping");
            else bundleTabHeights.put(decoded.getKey(), decoded.getValue());
        }
        LoggerProject.logInfo(CLASS_ID + "008", "Bundle tabs enabled for " + bundleTabHeights.size() + " menu(s)");
    }

    private BundleWhitelistJsonConfig loadWhitelistConfig(String configPath)
    {
        File configFile = new File(configPath);
        File defaultConfigFile = new File(BundleWhitelistJsonConfig.DEF_CONFIG_FILE_PATH);

        LoggerProject.logInfo(CLASS_ID + "002", "Loading bundle whitelist config from: " + configFile.getAbsolutePath());

        String json = HBUtil.FileIO.loadJsonConfigs(
            configFile,
            defaultConfigFile,
            BundleWhitelistJsonConfig.buildDefaultConfig()
        );

        try {
            return new BundleWhitelistJsonConfig(json);
        } catch (RuntimeException e) {
            String msg = String.format("Failed to parse bundle whitelist JSON: %s. Error:\n %s.\n\n Default configs will be applied",
                configFile.getAbsolutePath(), e.getCause());
            LoggerProject.logError(CLASS_ID + "003", msg);
            return BundleWhitelistJsonConfig.buildDefaultConfig();
        }
    }

    private static Set<Item> loadItems(Collection<String> names, String configName)
    {
        Set<Item> items = new HashSet<>();
        if (names == null) return items;

        for (String name : names) {
            if (isTagName(name)) continue;
            Item item = toItem(name);
            if (item == null) LoggerProject.logWarning(CLASS_ID + "004", "Unknown item '" + name + "' in " + configName + "; skipping");
            else items.add(item);
        }
        return items;
    }

    private static Set<TagKey<Item>> loadTags(Collection<String> names, String configName)
    {
        Set<TagKey<Item>> tags = new HashSet<>();
        if (names == null) return tags;

        for (String name : names) {
            if (!isTagName(name)) continue;
            TagKey<Item> tag = toItemTag(name);
            if (tag == null) {
                LoggerProject.logWarning(CLASS_ID + "005", "Invalid item tag '" + name + "' in " + configName + "; skipping");
                continue;
            }
            if (BuiltInRegistries.ITEM.getTag(tag).isEmpty())
                LoggerProject.logDebug(CLASS_ID + "006", "Item tag '" + name + "' in " + configName + " currently matches no items");
            tags.add(tag);
        }
        return tags;
    }

    private static boolean isTagName(@Nullable String name) {
        return name != null && name.trim().startsWith("#");
    }

    @Nullable
    private static Item toItem(@Nullable String name) {
        if (name == null || name.isBlank()) return null;
        Item item = HBUtil.ItemUtil.itemNameToItem(name.trim());
        return (item == null || item == Items.AIR) ? null : item;
    }

    @Nullable
    private static TagKey<Item> toItemTag(@Nullable String name) {
        if (name == null || name.isBlank()) return null;
        String raw = name.trim().substring(1).toLowerCase(Locale.ROOT);
        try {
            return TagKey.create(Registries.ITEM, new ResourceLocation(raw));
        } catch (ResourceLocationException e) {
            return null;
        }
    }

}
