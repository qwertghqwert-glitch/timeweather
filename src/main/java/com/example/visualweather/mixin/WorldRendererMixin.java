package com.example.visualweather.mixin;

import com.example.visualweather.VisualState;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    @Inject(method = "renderSky(Lcom/mojang/blaze3d/matrix/MatrixStack;F)V", at = @At("HEAD"))
    private void onRenderSkyHead(MatrixStack matrixStackIn, float partialTicks, CallbackInfo ci) {
        VisualState.isRenderingSky = true;
    }

    @Inject(method = "renderSky(Lcom/mojang/blaze3d/matrix/MatrixStack;F)V", at = @At("RETURN"))
    private void onRenderSkyReturn(MatrixStack matrixStackIn, float partialTicks, CallbackInfo ci) {
        VisualState.isRenderingSky = false;
    }
}

