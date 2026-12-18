package com.holybuckets.bundle.item;

import com.holybuckets.bundle.BundlesMain;
import com.holybuckets.bundle.Constants;
import com.holybuckets.bundle.core.BucketsBundle;
import com.holybuckets.bundle.core.BucketsBundleInventory;
import com.holybuckets.bundle.core.BundleViewSwitcher;
import com.holybuckets.bundle.core.PlayerBundles;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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

public class BucketsBundleItem extends Item {

    public static final String TAG_ITEMS = "BundleItems";
    public static final String TAG_SLOT = "Slot";
    public static final String TAG_UNLOCKED_SLOTS = "UnlockedSlots";

    private final BucketsBundle bundle;

    public BucketsBundleItem(Properties properties, BucketsBundle bundle) {
        super(properties.stacksTo(1));
        this.bundle = bundle;
    }

    public BucketsBundle getBundle() {
        return bundle;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.success(stack);

        PlayerBundles bundles = PlayerBundles.get(serverPlayer);
        if (bundles == null) return InteractionResultHolder.fail(stack);

        BucketsBundleInventory inventory = bundles.getInventory(bundle);
        if (hasContents(stack)) return recoverContents(serverPlayer, stack, inventory);
        return unlockSlots(serverPlayer, stack, inventory);
    }

    private InteractionResultHolder<ItemStack> recoverContents(ServerPlayer player, ItemStack stack, BucketsBundleInventory inventory) {
        int dropped = 0;
        for (ItemStack item : readContents(stack)) {
            if (item.isEmpty()) continue;
            inventory.insert(item);
            if (item.isEmpty()) continue;
            player.drop(item, false);
            dropped++;
        }
        stack.shrink(1);
        player.containerMenu.broadcastChanges();

        String key = dropped > 0 ? "bundle_recovered_overflow" : "bundle_recovered";
        player.displayClientMessage(Component.translatable("message." + Constants.MOD_ID + "." + key, bundle.getTitle(), dropped), true);
        return InteractionResultHolder.consume(stack);
    }

    private InteractionResultHolder<ItemStack> unlockSlots(ServerPlayer player, ItemStack stack, BucketsBundleInventory inventory) {
        if (BundlesMain.CONFIG == null) return InteractionResultHolder.fail(stack);
        if (inventory.getUnlockedSlots() >= BucketsBundle.SIZE) {
            player.displayClientMessage(Component.translatable("message." + Constants.MOD_ID + ".slots_maxed", bundle.getTitle()), true);
            return InteractionResultHolder.fail(stack);
        }

        inventory.setUnlockedSlots(inventory.getUnlockedSlots() + BundlesMain.CONFIG.slotsPerBundleItem);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        BundleViewSwitcher.syncSlots(player);
        player.displayClientMessage(Component.translatable("message." + Constants.MOD_ID + ".slots_unlocked",
            bundle.getTitle(), inventory.getUnlockedSlots()), true);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (!hasContents(stack)) return;
        tooltip.add(Component.translatable("tooltip." + Constants.MOD_ID + ".bundle_contents", countStacks(stack))
            .withStyle(ChatFormatting.GRAY));
    }


    public static NonNullList<ItemStack> readContents(ItemStack bundleStack) {
        NonNullList<ItemStack> items = NonNullList.withSize(BucketsBundle.SIZE, ItemStack.EMPTY);
        ListTag list = contentsTag(bundleStack);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.getByte(TAG_SLOT) & 255;
            if (slot < items.size()) items.set(slot, ItemStack.of(entry));
        }
        return items;
    }

    public static void writeContents(ItemStack bundleStack, NonNullList<ItemStack> items) {
        ListTag list = new ListTag();
        for (int i = 0; i < items.size(); i++) {
            ItemStack item = items.get(i);
            if (item.isEmpty()) continue;
            CompoundTag entry = new CompoundTag();
            entry.putByte(TAG_SLOT, (byte) i);
            item.save(entry);
            list.add(entry);
        }
        if (list.isEmpty()) bundleStack.removeTagKey(TAG_ITEMS);
        else bundleStack.getOrCreateTag().put(TAG_ITEMS, list);
    }

    public static boolean hasContents(ItemStack bundleStack) {
        return !contentsTag(bundleStack).isEmpty();
    }

    public static int countStacks(ItemStack bundleStack) {
        return contentsTag(bundleStack).size();
    }

    public static int readUnlockedSlots(ItemStack bundleStack) {
        CompoundTag tag = bundleStack.getTag();
        return tag == null ? 0 : tag.getInt(TAG_UNLOCKED_SLOTS);
    }

    public static void writeUnlockedSlots(ItemStack bundleStack, int count) {
        if (count <= 0) bundleStack.removeTagKey(TAG_UNLOCKED_SLOTS);
        else bundleStack.getOrCreateTag().putInt(TAG_UNLOCKED_SLOTS, count);
    }

    private static ListTag contentsTag(ItemStack bundleStack) {
        CompoundTag tag = bundleStack.getTag();
        if (tag == null) return new ListTag();
        return tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
    }

}
