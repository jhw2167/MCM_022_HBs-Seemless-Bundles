package com.holybuckets.bundle.item;

import com.holybuckets.bundle.BundlesMain;
import com.holybuckets.bundle.Constants;
import com.holybuckets.bundle.core.BucketsBundle;
import com.holybuckets.bundle.core.BucketsBundleInventory;
import com.holybuckets.bundle.core.BundleViewSwitcher;
import com.holybuckets.bundle.core.PlayerBundles;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class BundleUpgradeItem extends Item {

    private final BucketsBundle bundle;

    public BundleUpgradeItem(Properties properties, BucketsBundle bundle) {
        super(properties);
        this.bundle = bundle;
    }

    public BucketsBundle getBundle() {
        return bundle;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.success(stack);

        PlayerBundles bundles = PlayerBundles.get(serverPlayer);
        if (bundles == null || BundlesMain.CONFIG == null) return InteractionResultHolder.fail(stack);

        BucketsBundleInventory inventory = bundles.getInventory(bundle);
        if (inventory.getUnlockedSlots() >= BucketsBundle.SIZE) return InteractionResultHolder.fail(stack);

        inventory.setUnlockedSlots(inventory.getUnlockedSlots() + BundlesMain.CONFIG.slotsPerBundleItem);

        if (!player.getAbilities().instabuild) stack.shrink(1);
        BundleViewSwitcher.syncSlots(serverPlayer);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip." + Constants.MOD_ID + ".bundle_upgrade", bundle.getTitle())
            .withStyle(ChatFormatting.GRAY));
    }

}
