package com.example.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("hoveredSlot")
    Slot shupopoMod$getHoveredSlot();

    @Accessor("leftPos")
    int shupopoMod$getLeftPos();

    @Accessor("topPos")
    int shupopoMod$getTopPos();
}
