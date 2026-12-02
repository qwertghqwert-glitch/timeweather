package com.yourname.timeweather.mixin;

import com.yourname.timeweather.client.ClientVisualState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Измените целевой класс на внутренний класс ClientWorldInfo
@Mixin(ClientWorld.ClientWorldInfo.class)
public class ClientWorldMixin {

    // В 1.16.5 официальные маппинги часто используют имя getDayTime, 
    // но если не работает, попробуйте "getTimeOfDay" (как в некоторых версиях)
    @Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
    private void onGetDayTime(CallbackInfoReturnable<Long> cir) {
        if (ClientVisualState.customTimeEnabled && ClientVisualState.customTime >= 0) {
            cir.setReturnValue(ClientVisualState.customTime);
        }
    }
}
