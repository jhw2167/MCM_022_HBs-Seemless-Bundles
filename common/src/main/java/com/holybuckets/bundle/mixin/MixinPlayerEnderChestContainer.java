package com.holybuckets.bundle.mixin;

import com.holybuckets.bundle.core.BucketsBundle;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PlayerEnderChestContainer.class)
public abstract class MixinPlayerEnderChestContainer {

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/SimpleContainer;<init>(I)V"))
    private static int enlarge(int size) {
        return Math.max(size, BucketsBundle.ENDER_CHEST_SIZE);
    }

}
