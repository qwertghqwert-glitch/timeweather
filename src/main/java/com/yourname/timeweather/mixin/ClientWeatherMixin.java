package com.yourname.timeweather.mixin;

import com.yourname.timeweather.client.ClientVisualState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWeatherMixin {

    // 1. Дождь/Снег
    @Inject(method = "getRainStrength", at = @At("HEAD"), cancellable = true)
    private void onGetRainStrength(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (ClientVisualState.rainEnabled || ClientVisualState.snowEnabled) {
            cir.setReturnValue(1.0F); // 1.0F = максимальная сила дождя
        }
    }

    // 2. Гроза
    @Inject(method = "getThunderStrength", at = @At("HEAD"), cancellable = true)
    private void onGetThunderStrength(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (ClientVisualState.thunderEnabled) {
            cir.setReturnValue(1.0F); // 1.0F = максимальная сила грозы
        }
    }
}
