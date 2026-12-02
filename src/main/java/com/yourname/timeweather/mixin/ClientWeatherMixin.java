package com.yourname.timeweather.mixin;

import com.yourname.timeweather.client.ClientVisualState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// ВАЖНО: Целимся во внутренний класс ClientWorldInfo, а не в ClientWorld!
@Mixin(ClientWorld.ClientWorldInfo.class)
public class ClientWeatherMixin {

    // 1. Дождь/Снег (возвращает boolean)
    @Inject(method = "isRaining", at = @At("HEAD"), cancellable = true)
    private void onIsRaining(CallbackInfoReturnable<Boolean> cir) {
        if (ClientVisualState.rainEnabled || ClientVisualState.snowEnabled) {
            cir.setReturnValue(true);
        }
    }

    // 2. Гроза (возвращает boolean)
    @Inject(method = "isThundering", at = @At("HEAD"), cancellable = true)
    private void onIsThundering(CallbackInfoReturnable<Boolean> cir) {
        if (ClientVisualState.thunderEnabled) {
            cir.setReturnValue(true);
        }
    }
}
