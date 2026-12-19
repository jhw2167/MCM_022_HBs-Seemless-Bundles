package com.holybuckets.bundle.mixin;

import com.holybuckets.bundle.client.BundleTabsClient;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Special mixin which handles client and server async item inventory handling
 * the client predicts which item will be moved from the player's inventory, then get's
 * feedback from the server. Since the bundles change the main inventory context, this causes
 * bad feedback, lost items and bugs. We stop the prediction from happening and rely on server
 * feedback only.
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MixinMultiPlayerGameMode {

    @Redirect(method = "handleInventoryMouseClick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;clicked(IILnet/minecraft/world/inventory/ClickType;Lnet/minecraft/world/entity/player/Player;)V"))
    private void skipBundlePrediction(AbstractContainerMenu menu, int slotId, int button, ClickType clickType, Player player) {
        if (BundleTabsClient.isServerOnlyMenu(menu, player)) return;
        menu.clicked(slotId, button, clickType, player);
    }

}
