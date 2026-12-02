package com.example.visualweather.mixin;

import com.example.visualweather.VisualState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class ClientWorldMixin {

    @Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
    private void onGetDayTime(CallbackInfoReturnable<Long> cir) {
        if ((Object) this instanceof ClientWorld && VisualState.customTimeEnabled) {
            cir.setReturnValue(VisualState.customTimeTicks);
        }
    }

    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void onGetRainLevel(float delta, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof ClientWorld) {
            if (VisualState.isRenderingSky && VisualState.weatherMode != VisualState.WeatherMode.SERVER) {
                cir.setReturnValue(0.0F);
                return;
            }
            switch (VisualState.weatherMode) {
                case CLEAR:
                    cir.setReturnValue(0.0F);
                    break;
                case RAIN:
                case SNOW:
                case THUNDER:
                    cir.setReturnValue(1.0F);
                    break;
                default:
                    break;
            }
        }
    }

    @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
    private void onGetThunderLevel(float delta, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof ClientWorld) {
            if (VisualState.isRenderingSky && VisualState.weatherMode != VisualState.WeatherMode.SERVER) {
                cir.setReturnValue(0.0F);
                return;
            }
            if (VisualState.weatherMode == VisualState.WeatherMode.THUNDER) {
                cir.setReturnValue(1.0F);
            } else if (VisualState.weatherMode != VisualState.WeatherMode.SERVER) {
                cir.setReturnValue(0.0F);
            }
        }
    }
}
