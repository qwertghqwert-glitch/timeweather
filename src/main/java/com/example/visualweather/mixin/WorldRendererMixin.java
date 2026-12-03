package com.example.visualweather.mixin;

import com.example.visualweather.VisualState;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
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
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {

    @Shadow
    private void renderSnowAndRain(LightTexture lightTexture, float partialTicks, double x, double y, double z) {}

    private static int getArenaAwareGroundY(ClientWorld world, int x, int z, int playerY) {
        int vanillaY = world.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z);
        if (!VisualState.weatherIgnoreRoof || VisualState.weatherMode == VisualState.WeatherMode.SERVER || vanillaY <= playerY + 8) {
            return vanillaY;
        }
        int topScan = Math.min(255, playerY + 8);
        int bottomScan = Math.max(0, playerY - 16);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int cy = topScan; cy >= bottomScan; cy--) {
            mutable.set(x, cy, z);
            BlockState state = world.getBlockState(mutable);
            if (state.getBlock() != Blocks.BARRIER && (state.getMaterial().blocksMotion() || !state.getFluidState().isEmpty())) {
                return cy + 1;
            }
        }
        return bottomScan;
    }

    @Redirect(
            method = "renderSnowAndRain",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/world/ClientWorld;getHeight(Lnet/minecraft/world/gen/Heightmap$Type;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/BlockPos;"
            ),
            require = 0
    )
    private BlockPos redirectWeatherHeight(ClientWorld world, Heightmap.Type type, BlockPos pos) {
        if (!VisualState.weatherIgnoreRoof || VisualState.weatherMode == VisualState.WeatherMode.SERVER) {
            return world.getHeight(type, pos);
        }
        Minecraft mc = Minecraft.getInstance();
        int playerY = mc.player != null ? (int) mc.player.getY() : pos.getY();
        int groundY = getArenaAwareGroundY(world, pos.getX(), pos.getZ(), playerY);
        return new BlockPos(pos.getX(), groundY, pos.getZ());
    }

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
            int extraPasses = (int) Math.ceil(VisualState.weatherIntensity * 8.0F);

            for (int i = 1; i <= extraPasses; i++) {
                RenderSystem.pushMatrix();
                float tiltAngle = (4.0F + i * 2.2F) * VisualState.weatherIntensity;
                float dirZ = (i % 2 == 0) ? 0.55F : -0.45F;
                RenderSystem.rotatef(tiltAngle, 1.0F, 0.0F, dirZ);

                double offsetX = Math.sin(i * 1.7D) * 0.48D;
                double offsetZ = Math.cos(i * 1.7D) * 0.48D;
                double offsetY = (i % 4) * 0.25D;

                this.renderSnowAndRain(lightTexture, partialTicks, x + offsetX, y + offsetY, z + offsetZ);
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
            int count = (int) (VisualState.weatherIntensity * 65);
            double windX = 0.35D * VisualState.weatherIntensity;
            double windZ = 0.22D * VisualState.weatherIntensity;

            for (int i = 0; i < count; i++) {
                double px = center.getX() + (rand.nextDouble() - 0.5D) * 24.0D;
                double pz = center.getZ() + (rand.nextDouble() - 0.5D) * 24.0D;
                int groundY = getArenaAwareGroundY(world, (int) Math.floor(px), (int) Math.floor(pz), center.getY());

                if (VisualState.weatherMode == VisualState.WeatherMode.SNOW) {
                    double py = Math.max(groundY + 0.5D, center.getY() + (rand.nextDouble() - 0.3D) * 14.0D);
                    world.addParticle(ParticleTypes.FIREWORK, px, py, pz, windX, -0.14D, windZ);
                } else {
                    double py = Math.max(groundY + 1.0D, center.getY() + 2.0D + rand.nextDouble() * 12.0D);
                    world.addParticle(ParticleTypes.FIREWORK, px, py, pz, windX * 0.8D, -1.15D, windZ * 0.8D);
                    if (groundY <= center.getY() + 12) {
                        world.addParticle(ParticleTypes.SPLASH, px, groundY + 0.05D, pz, 0.0D, 0.0D, 0.0D);
                    }
                }
            }
        }

        VisualState.isRenderingWeather = false;
    }
}
