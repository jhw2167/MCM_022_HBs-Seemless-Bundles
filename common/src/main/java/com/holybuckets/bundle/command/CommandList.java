package com.holybuckets.bundle.command;

import com.holybuckets.bundle.core.BucketsBundle;
import com.holybuckets.bundle.core.BundleViewSwitcher;
import com.holybuckets.bundle.core.PlayerBundles;
import com.holybuckets.foundation.event.CommandRegistry;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public class CommandList {

    public static final String CLASS_ID = "033";
    private static final String PREFIX = "hbBundle";

    public static void register() {
        CommandRegistry.register(SetInventorySlots::register);
    }

    private static class SetInventorySlots {

        private static final String ALL = "all";
        private static final String NATURAL = "natural";

        private static LiteralArgumentBuilder<CommandSourceStack> register() {
            return Commands.literal(PREFIX)
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("setInventorySlots")
                    .then(Commands.argument("bundle", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(bundleNames(), builder))
                        .then(Commands.argument("count", IntegerArgumentType.integer(0, BucketsBundle.SIZE))
                            .executes(context -> execute(context.getSource(),
                                StringArgumentType.getString(context, "bundle"),
                                IntegerArgumentType.getInteger(context, "count")))
                        )
                    )
                );
        }

        private static List<String> bundleNames() {
            List<String> names = new ArrayList<>();
            for (BucketsBundle bundle : BucketsBundle.values()) names.add(bundle.getId());
            names.add(NATURAL);
            names.add(ALL);
            return names;
        }

        private static List<BucketsBundle> parseBundles(String name) {
            if (ALL.equals(name)) return List.of(BucketsBundle.values());
            BucketsBundle bundle = NATURAL.equals(name) ? BucketsBundle.NATURE : BucketsBundle.fromId(name);
            return bundle == null ? List.of() : List.of(bundle);
        }

        private static int execute(CommandSourceStack source, String name, int count) throws CommandSyntaxException {
            ServerPlayer player = source.getPlayerOrException();
            PlayerBundles bundles = PlayerBundles.get(player);
            List<BucketsBundle> targets = parseBundles(name);
            if (bundles == null || targets.isEmpty()) {
                source.sendFailure(Component.literal("Unknown bundle: " + name));
                return 0;
            }

            for (BucketsBundle bundle : targets) {
                bundles.getInventory(bundle).setUnlockedSlots(count);
            }
            BundleViewSwitcher.syncSlots(player);
            source.sendSuccess(() -> Component.literal("Set " + name + " bundle slots to " + count), true);
            return targets.size();
        }

    }

}
