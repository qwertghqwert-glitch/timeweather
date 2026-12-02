package com.example.visualweather.mixin;

import com.example.visualweather.VisualState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.ClientWorldInfo.class)
public class ClientWorldInfoMixin {

    @Shadow
    private long dayTime;

    @Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
    private void onGetDayTime(CallbackInfoReturnable<Long> cir) {
        if (VisualState.customTimeEnabled) {
            this.dayTime = VisualState.customTimeTicks;
            cir.setReturnValue(VisualState.customTimeTicks);
        }
    }

    @Inject(method = "setDayTime", at = @At("HEAD"), cancellable = true)
    private void onSetDayTime(long time, CallbackInfo ci) {
        if (VisualState.customTimeEnabled) {
            this.dayTime = VisualState.customTimeTicks;
            ci.cancel();
        }
    }
}

