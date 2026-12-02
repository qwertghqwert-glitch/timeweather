package com.example.visualweather.mixin;

import com.example.visualweather.VisualState;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {

    @Shadow
    private void renderSnowAndRain(LightTexture lightTexture, float partialTicks, double x, double y, double z) {}

    @Inject(method = "renderSnowAndRain", at = @At("HEAD"))
    private void onRenderWeatherHead(LightTexture lightTexture, float partialTicks, double x, double y, double z, CallbackInfo ci) {
        VisualState.isRenderingWeather = true;
    }

    @Inject(method = "renderSnowAndRain", at = @At("RETURN"))
    private void onRenderWeatherReturn(LightTexture lightTexture, float partialTicks, double x, double y, double z, CallbackInfo ci) {
        if (!VisualState.isExtraWeatherPass
                && VisualState.weatherIntensity > 0.05F
                && VisualState.weatherMode != VisualState.WeatherMode.SERVER
                && VisualState.weatherMode != VisualState.WeatherMode.CLEAR) {

            VisualState.isExtraWeatherPass = true;
            int extraPasses = (int) Math.ceil(VisualState.weatherIntensity * 3.0F);

            for (int i = 1; i <= extraPasses; i++) {
                RenderSystem.pushMatrix();
                // Наклон полос осадков для эффекта сильного бокового ветра
                float tiltAngle = (7.0F + i * 5.5F) * VisualState.weatherIntensity;
                float dirZ = (i % 2 == 0) ? 0.65F : -0.45F;
                RenderSystem.rotatef(tiltAngle, 1.0F, 0.0F, dirZ);

                double offset = i * 0.41D;
                this.renderSnowAndRain(lightTexture, partialTicks, x + offset, y, z - offset);
                RenderSystem.popMatrix();
            }

            VisualState.isExtraWeatherPass = false;
        }
        VisualState.isRenderingWeather = false;
    }

    @Inject(method = "tickRain", at = @At("HEAD"))
    private void onTickRainHead(ActiveRenderInfo info, CallbackInfo ci) {
        VisualState.isRenderingWeather = true;
    }

    @Inject(method = "tickRain", at = @At("RETURN"))
    private void onTickRainReturn(ActiveRenderInfo info, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        ClientWorld world = mc.level;

        if (world != null
                && !mc.isPaused()
                && VisualState.weatherIntensity > 0.05F
                && VisualState.weatherMode != VisualState.WeatherMode.SERVER
                && VisualState.weatherMode != VisualState.WeatherMode.CLEAR) {

            Random rand = world.random;
            BlockPos center = new BlockPos(info.getPosition());
            int count = (int) (VisualState.weatherIntensity * 35);
            double windX = 0.28D * VisualState.weatherIntensity;
            double windZ = 0.18D * VisualState.weatherIntensity;

            for (int i = 0; i < count; i++) {
                double px = center.getX() + (rand.nextDouble() - 0.5D) * 26.0D;
                double pz = center.getZ() + (rand.nextDouble() - 0.5D) * 26.0D;
                int groundY = world.getHeight(Heightmap.Type.MOTION_BLOCKING, new BlockPos(px, 0, pz)).getY();

                if (VisualState.weatherMode == VisualState.WeatherMode.SNOW) {
                    // Вихревые снежинки метели в воздухе
                    double py = Math.max(groundY + 0.5D, center.getY() + (rand.nextDouble() - 0.3D) * 14.0D);
                    world.addParticle(ParticleTypes.WHITE_ASH, px, py, pz, windX, -0.12D, windZ);
                } else {
                    // Градины в воздухе и плотные брызги на земле при ливне/грозе
                    double py = Math.max(groundY + 1.0D, center.getY() + 3.0D + rand.nextDouble() * 12.0D);
                    world.addParticle(ParticleTypes.SPIT, px, py, pz, windX * 0.7D, -0.95D, windZ * 0.7D);
                    if (groundY <= center.getY() + 12) {
                        world.addParticle(ParticleTypes.RAIN, px, groundY + 0.05D, pz, 0.0D, 0.0D, 0.0D);
                    }
                }
            }
        }

        VisualState.isRenderingWeather = false;
    }
}
 
