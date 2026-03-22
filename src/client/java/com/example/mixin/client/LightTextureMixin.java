package com.example.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.example.GammaToggleHooks;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @Redirect(
            method = "updateLightTexture(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z"
            )
    )
    private boolean shupopoMod$allowNightVisionBranch(LocalPlayer player, Holder<MobEffect> effect) {
        return player.hasEffect(effect) || (GammaToggleHooks.isEnabled() && effect == MobEffects.NIGHT_VISION);
    }

    @Redirect(
            method = "updateLightTexture(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"
            )
    )
    private float shupopoMod$useNightVisionScale(LivingEntity entity, float partialTick) {
        if (GammaToggleHooks.isEnabled() && !entity.hasEffect(MobEffects.NIGHT_VISION)) {
            return 1.0F;
        }

        return GameRenderer.getNightVisionScale(entity, partialTick);
    }
}
