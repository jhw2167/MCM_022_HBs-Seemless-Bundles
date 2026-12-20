package com.holybuckets.bundle.mixin;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;

@Mixin(AbstractContainerMenu.class)
public interface AccessorAbstractContainerMenu {

    @Nullable
    @Accessor("menuType")
    MenuType<?> getMenuTypeRaw();

}
