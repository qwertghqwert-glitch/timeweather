package com.example.visualweather.mixin;

import com.example.visualweather.VisualState;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    @Inject(method = "renderSnowAndRain", at = @At("HEAD"))
    private void onRenderWeatherHead(LightTexture lightTexture, float partialTicks, double x, double y, double z, CallbackInfo ci) {
        VisualState.isRenderingWeather = true;
    }

    @Inject(method = "renderSnowAndRain", at = @At("RETURN"))
    private void onRenderWeatherReturn(LightTexture lightTexture, float partialTicks, double x, double y, double z, CallbackInfo ci) {
        VisualState.isRenderingWeather = false;
    }

    @Inject(method = "tickRain", at = @At("HEAD"))
    private void onTickRainHead(ActiveRenderInfo info, CallbackInfo ci) {
        VisualState.isRenderingWeather = true;
    }

    @Inject(method = "tickRain", at = @At("RETURN"))
    private void onTickRainReturn(ActiveRenderInfo info, CallbackInfo ci) {
        VisualState.isRenderingWeather = false;
    }
}
