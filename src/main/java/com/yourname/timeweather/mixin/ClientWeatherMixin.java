package com.yourname.timeweather.mixin;

import com.yourname.timeweather.client.ClientVisualState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWeatherMixin {

    @Inject(method = "isRaining", at = @At("HEAD"), cancellable = true)
    private void onIsRaining(CallbackInfoReturnable<Boolean> cir) {
        if (ClientVisualState.rainEnabled || ClientVisualState.snowEnabled) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isThundering", at = @At("HEAD"), cancellable = true)
    private void onIsThundering(CallbackInfoReturnable<Boolean> cir) {
        if (ClientVisualState.thunderEnabled) {
            cir.setReturnValue(true);
        }
    }
}
