package com.yourname.timeweather.mixin;

import com.yourname.timeweather.client.ClientVisualState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {

    @Inject(method = "getDayTime()J", at = @At("HEAD"), cancellable = true)
    private void onGetDayTime(CallbackInfoReturnable<Long> cir) {
        if (ClientVisualState.customTimeEnabled && ClientVisualState.customTime >= 0) {
            cir.setReturnValue(ClientVisualState.customTime);
        }
    }
}
