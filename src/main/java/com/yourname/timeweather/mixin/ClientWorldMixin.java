package com.yourname.timeweather.mixin;

import com.yourname.timeweather.client.ClientVisualState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {

    // Перехватываем время суток (тики)
    @Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
    private void onGetDayTime(CallbackInfoReturnable<Long> cir) {
        if (ClientVisualState.customTimeEnabled && ClientVisualState.customTime >= 0) {
            cir.setReturnValue(ClientVisualState.customTime);
        }
    }

    // Перехватываем угол неба (отвечает за положение солнца и луны)
    @Inject(method = "getSkyAngle", at = @At("HEAD"), cancellable = true)
    private void onGetSkyAngle(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (ClientVisualState.customTimeEnabled && ClientVisualState.customTime >= 0) {
            // Превращаем тики в угол (от 0.0 до 1.0)
            double d0 = (double) ClientVisualState.customTime / 24000.0D;
            double d1 = ((d0 + 0.25D) % 1.0D) - 0.25D;
            cir.setReturnValue((float) d1);
        }
    }
}
