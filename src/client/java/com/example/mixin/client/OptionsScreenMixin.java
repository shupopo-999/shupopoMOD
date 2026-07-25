package com.example.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.ShupopoSettingsScreen;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    protected OptionsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void shupopoMod$addHudSettingsButton(CallbackInfo ci) {
        this.addRenderableWidget(
                Button.builder(
                                Component.translatable("screen.shupopo_mod.settings"),
                                button -> {
                                    if (this.minecraft != null) {
                                        this.minecraft.setScreen(new ShupopoSettingsScreen((Screen) (Object) this));
                                    }
                                }
                        )
                        .bounds(this.width / 2 - 100, this.height - 52, 200, 20)
                        .build()
        );
    }
}
