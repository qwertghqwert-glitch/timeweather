package com.example.visualweather.mixin;

import com.example.visualweather.VisualState;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightTexture.class)
public class LightTextureMixin {

    @Redirect(
            method = "updateLightTexture",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/player/ClientPlayerEntity;getWaterVision()F"
            ),
            require = 0
    )
    private float redirectWaterVision(ClientPlayerEntity player) {
        if (VisualState.antiBlindness) {
            return 1.0F;
        }
        return player.getWaterVision();
    }
}

