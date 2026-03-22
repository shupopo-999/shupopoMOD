package com.example.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.ShulkerPreviewHooks;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenRenderMixin {
    @Inject(method = "renderTooltip", at = @At("HEAD"), cancellable = true)
    private void shupopoMod$renderCustomTooltip(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (ShulkerPreviewHooks.renderPreviewIfPresent((AbstractContainerScreen<?>) (Object) this, graphics, mouseX, mouseY)) {
            ci.cancel();
        }
    }
}
