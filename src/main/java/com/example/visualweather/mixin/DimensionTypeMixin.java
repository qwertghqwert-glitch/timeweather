package com.example.visualweather.mixin;

import com.example.visualweather.VisualState;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DimensionType.class)
public class DimensionTypeMixin {

    @Inject(method = "timeOfDay", at = @At("HEAD"), cancellable = true)
    private void onTimeOfDay(long dayTime, CallbackInfoReturnable<Float> cir) {
        if (VisualState.customTimeEnabled) {
            double d0 = MathHelper.frac((double) VisualState.customTimeTicks / 24000.0D - 0.25D);
            double d1 = 0.5D - Math.cos(d0 * Math.PI) / 2.0D;
            cir.setReturnValue((float) (d0 * 2.0D + d1) / 3.0F);
        }
    }
}

