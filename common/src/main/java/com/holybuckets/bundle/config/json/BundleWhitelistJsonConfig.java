package com.holybuckets.bundle.config.json;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.holybuckets.bundle.LoggerProject;
import com.holybuckets.bundle.core.BucketsBundle;
import com.holybuckets.foundation.modelInterface.IStringSerializable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class BundleWhitelistJsonConfig implements IStringSerializable {

    public static final String CLASS_ID = "003";
    public static final String DEF_CONFIG_FILE_PATH = "config/HBBundleWhitelistConfig.json";

    public static final String COMMENT_KEY = "comment";
    public static final String COMMENT = "Each bundle lists the items it accepts. Use full item names like minecraft:iron_pickaxe or item tags with a leading # like #minecraft:pickaxes."
        + " An item may be listed under more than one bundle";

    private final Map<BucketsBundle, List<String>> whitelists = new EnumMap<>(BucketsBundle.class);

    public BundleWhitelistJsonConfig() {
        for (BucketsBundle bundle : BucketsBundle.values()) {
            whitelists.put(bundle, new ArrayList<>());
        }
    }

    public BundleWhitelistJsonConfig(String jsonString) {
        this();
        deserialize(jsonString);
    }

    public List<String> getWhitelist(BucketsBundle bundle) {
        return Collections.unmodifiableList(whitelists.get(bundle));
    }

    public void addEntries(BucketsBundle bundle, String... entries) {
        List<String> list = whitelists.get(bundle);
        for (String entry : entries) {
            if (entry == null || entry.isBlank()) continue;
            list.add(entry.trim());
        }
    }


    @Override
    public String serialize() {
        JsonObject root = new JsonObject();
        root.addProperty(COMMENT_KEY, COMMENT);
        for (BucketsBundle bundle : BucketsBundle.values()) {
            JsonArray entries = new JsonArray();
            whitelists.get(bundle).forEach(entries::add);
            root.add(bundle.getId(), entries);
        }
        return new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(root);
    }

    @Override
    public void deserialize(String jsonString) throws RuntimeException {
        if (jsonString == null || jsonString.isBlank()) return;

        JsonObject root;
        try {
            JsonElement parsed = JsonParser.parseString(jsonString);
            if (!parsed.isJsonObject())
                throw new JsonParseException("Expected a JSON object at the root of the config");
            root = parsed.getAsJsonObject();
        } catch (Exception e) {
            throw new RuntimeException("Invalid JSON format for BundleWhitelistJsonConfig", e);
        }
        parseWhitelists(root);
    }

    private void parseWhitelists(JsonObject root)
    {
        for (BucketsBundle bundle : BucketsBundle.values())
        {
            List<String> list = whitelists.get(bundle);
            list.clear();

            if (!root.has(bundle.getId()) || !root.get(bundle.getId()).isJsonArray()) {
                LoggerProject.logWarning(CLASS_ID + "001", "Bundle whitelist config has no '" + bundle.getId() + "' array, this bundle will accept nothing");
                continue;
            }

            for (JsonElement element : root.getAsJsonArray(bundle.getId())) {
                if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                    LoggerProject.logWarning(CLASS_ID + "002", "Non string entry '" + element + "' in bundle '" + bundle.getId() + "'; skipping");
                    continue;
                }
                String entry = element.getAsString().trim();
                if (!entry.isEmpty()) list.add(entry);
            }
        }
    }


    public static BundleWhitelistJsonConfig buildDefaultConfig()
    {
        BundleWhitelistJsonConfig config = new BundleWhitelistJsonConfig();

        config.addEntries(BucketsBundle.TOOLS,
            "#minecraft:tools",
            "#minecraft:swords",
            "#minecraft:axes",
            "#minecraft:pickaxes",
            "#minecraft:shovels",
            "#minecraft:hoes",
            "#minecraft:arrows",
            "#minecraft:trimmable_armor",
            "minecraft:shears",
            "minecraft:flint_and_steel",
            "minecraft:fishing_rod",
            "minecraft:carrot_on_a_stick",
            "minecraft:warped_fungus_on_a_stick",
            "minecraft:bow",
            "minecraft:crossbow",
            "minecraft:trident",
            "minecraft:shield",
            "minecraft:spyglass",
            "minecraft:brush",
            "minecraft:compass",
            "minecraft:recovery_compass",
            "minecraft:clock",
            "minecraft:lead",
            "minecraft:name_tag",
            "minecraft:saddle",
            "minecraft:elytra",
            "minecraft:turtle_helmet",
            "minecraft:bucket",
            "minecraft:water_bucket",
            "minecraft:lava_bucket",
            "minecraft:milk_bucket",
            "minecraft:powder_snow_bucket",
            "minecraft:map",
            "minecraft:filled_map",
            "minecraft:torch",
            "minecraft:soul_torch",
            "minecraft:lantern",
            "minecraft:soul_lantern"
        );

        config.addEntries(BucketsBundle.MAGIC,
            "minecraft:potion",
            "minecraft:splash_potion",
            "minecraft:lingering_potion",
            "minecraft:tipped_arrow",
            "minecraft:glass_bottle",
            "minecraft:experience_bottle",
            "minecraft:dragon_breath",
            "minecraft:enchanted_book",
            "minecraft:book",
            "minecraft:writable_book",
            "minecraft:written_book",
            "minecraft:ender_pearl",
            "minecraft:ender_eye",
            "minecraft:blaze_rod",
            "minecraft:blaze_powder",
            "minecraft:nether_wart",
            "minecraft:glowstone_dust",
            "minecraft:redstone",
            "minecraft:ghast_tear",
            "minecraft:magma_cream",
            "minecraft:fermented_spider_eye",
            "minecraft:spider_eye",
            "minecraft:glistering_melon_slice",
            "minecraft:golden_carrot",
            "minecraft:rabbit_foot",
            "minecraft:phantom_membrane",
            "minecraft:pufferfish",
            "minecraft:sugar",
            "minecraft:totem_of_undying",
            "minecraft:golden_apple",
            "minecraft:enchanted_golden_apple",
            "minecraft:echo_shard",
            "minecraft:nether_star",
            "minecraft:heart_of_the_sea",
            "minecraft:end_crystal",
            "minecraft:shulker_shell",
            "minecraft:chorus_fruit",
            "minecraft:popped_chorus_fruit"
        );

        config.addEntries(BucketsBundle.NATURE,
            "#minecraft:saplings",
            "#minecraft:flowers",
            "#minecraft:leaves",
            "#minecraft:fishes",
            "minecraft:wheat_seeds",
            "minecraft:beetroot_seeds",
            "minecraft:melon_seeds",
            "minecraft:pumpkin_seeds",
            "minecraft:torchflower_seeds",
            "minecraft:pitcher_pod",
            "minecraft:wheat",
            "minecraft:apple",
            "minecraft:bread",
            "minecraft:carrot",
            "minecraft:potato",
            "minecraft:baked_potato",
            "minecraft:poisonous_potato",
            "minecraft:beetroot",
            "minecraft:beetroot_soup",
            "minecraft:mushroom_stew",
            "minecraft:rabbit_stew",
            "minecraft:suspicious_stew",
            "minecraft:melon_slice",
            "minecraft:pumpkin",
            "minecraft:melon",
            "minecraft:pumpkin_pie",
            "minecraft:cookie",
            "minecraft:cake",
            "minecraft:sweet_berries",
            "minecraft:glow_berries",
            "minecraft:dried_kelp",
            "minecraft:honey_bottle",
            "minecraft:honeycomb",
            "minecraft:porkchop",
            "minecraft:cooked_porkchop",
            "minecraft:beef",
            "minecraft:cooked_beef",
            "minecraft:chicken",
            "minecraft:cooked_chicken",
            "minecraft:mutton",
            "minecraft:cooked_mutton",
            "minecraft:rabbit",
            "minecraft:cooked_rabbit",
            "minecraft:cooked_cod",
            "minecraft:cooked_salmon",
            "minecraft:rotten_flesh",
            "minecraft:egg",
            "minecraft:feather",
            "minecraft:leather",
            "minecraft:rabbit_hide",
            "minecraft:string",
            "minecraft:bone",
            "minecraft:bone_meal",
            "minecraft:ink_sac",
            "minecraft:glow_ink_sac",
            "minecraft:slime_ball",
            "minecraft:gunpowder",
            "minecraft:sugar_cane",
            "minecraft:cactus",
            "minecraft:kelp",
            "minecraft:seagrass",
            "minecraft:sea_pickle",
            "minecraft:bamboo",
            "minecraft:vine",
            "minecraft:lily_pad",
            "minecraft:cocoa_beans",
            "minecraft:brown_mushroom",
            "minecraft:red_mushroom",
            "minecraft:grass",
            "minecraft:fern",
            "minecraft:dead_bush"
        );

        config.addEntries(BucketsBundle.BLOCKS,
            "#minecraft:planks",
            "#minecraft:logs",
            "#minecraft:wool",
            "#minecraft:slabs",
            "#minecraft:stairs",
            "#minecraft:walls",
            "#minecraft:fences",
            "#minecraft:fence_gates",
            "#minecraft:doors",
            "#minecraft:trapdoors",
            "#minecraft:sand",
            "#minecraft:terracotta",
            "#minecraft:stone_bricks",
            "#minecraft:stone_crafting_materials",
            "minecraft:stone",
            "minecraft:cobblestone",
            "minecraft:mossy_cobblestone",
            "minecraft:smooth_stone",
            "minecraft:granite",
            "minecraft:diorite",
            "minecraft:andesite",
            "minecraft:polished_granite",
            "minecraft:polished_diorite",
            "minecraft:polished_andesite",
            "minecraft:deepslate",
            "minecraft:cobbled_deepslate",
            "minecraft:polished_deepslate",
            "minecraft:deepslate_bricks",
            "minecraft:deepslate_tiles",
            "minecraft:tuff",
            "minecraft:calcite",
            "minecraft:dripstone_block",
            "minecraft:dirt",
            "minecraft:coarse_dirt",
            "minecraft:rooted_dirt",
            "minecraft:mud",
            "minecraft:packed_mud",
            "minecraft:mud_bricks",
            "minecraft:clay",
            "minecraft:gravel",
            "minecraft:sandstone",
            "minecraft:red_sandstone",
            "minecraft:bricks",
            "minecraft:glass",
            "minecraft:glass_pane",
            "minecraft:netherrack",
            "minecraft:nether_bricks",
            "minecraft:blackstone",
            "minecraft:basalt",
            "minecraft:smooth_basalt",
            "minecraft:end_stone",
            "minecraft:end_stone_bricks",
            "minecraft:obsidian",
            "minecraft:snow_block",
            "minecraft:ice",
            "minecraft:packed_ice",
            "minecraft:prismarine",
            "minecraft:quartz_block",
            "minecraft:ladder",
            "minecraft:scaffolding"
        );

        config.addEntries(BucketsBundle.ORES,
            "#minecraft:coal_ores",
            "#minecraft:iron_ores",
            "#minecraft:copper_ores",
            "#minecraft:gold_ores",
            "#minecraft:redstone_ores",
            "#minecraft:lapis_ores",
            "#minecraft:diamond_ores",
            "#minecraft:emerald_ores",
            "#forge:ores",
            "#forge:raw_materials",
            "#forge:ingots",
            "#forge:nuggets",
            "#forge:gems",
            "minecraft:coal",
            "minecraft:charcoal",
            "minecraft:raw_iron",
            "minecraft:raw_copper",
            "minecraft:raw_gold",
            "minecraft:iron_ingot",
            "minecraft:copper_ingot",
            "minecraft:gold_ingot",
            "minecraft:netherite_ingot",
            "minecraft:netherite_scrap",
            "minecraft:ancient_debris",
            "minecraft:iron_nugget",
            "minecraft:gold_nugget",
            "minecraft:diamond",
            "minecraft:emerald",
            "minecraft:lapis_lazuli",
            "minecraft:quartz",
            "minecraft:amethyst_shard",
            "minecraft:flint",
            "minecraft:nether_quartz_ore",
            "minecraft:nether_gold_ore",
            "minecraft:raw_iron_block",
            "minecraft:raw_copper_block",
            "minecraft:raw_gold_block",
            "minecraft:coal_block",
            "minecraft:iron_block",
            "minecraft:copper_block",
            "minecraft:gold_block",
            "minecraft:diamond_block",
            "minecraft:emerald_block",
            "minecraft:lapis_block",
            "minecraft:redstone_block",
            "minecraft:netherite_block",
            "minecraft:amethyst_block"
        );

        return config;
    }

}
