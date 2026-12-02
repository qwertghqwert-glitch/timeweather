package com.example.visualweather.mixin;

import com.example.visualweather.VisualState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public class BiomeMixin {

    @Inject(method = "getTemperature(Lnet/minecraft/util/math/BlockPos;)F", at = @At("HEAD"), cancellable = true)
    private void onGetTemperature(BlockPos pos, CallbackInfoReturnable<Float> cir) {
        if (VisualState.weatherMode == VisualState.WeatherMode.SNOW) {
            // Температура ниже 0.15F заставляет клиент рендерить снег вместо дождя
            cir.setReturnValue(0.0F);
        } else if (VisualState.weatherMode == VisualState.WeatherMode.RAIN || VisualState.weatherMode == VisualState.WeatherMode.THUNDER) {
            // В зимних биомах тоже пойдет дождь, если выбран именно дождь
            cir.setReturnValue(0.5F);
        }
    }
}

