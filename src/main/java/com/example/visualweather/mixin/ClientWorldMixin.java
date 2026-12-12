package com.example.visualweather.mixin;

import com.example.visualweather.VisualState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.Heightmap;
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
        if ((Object) this instanceof ClientWorld && VisualState.weatherMode != VisualState.WeatherMode.SERVER) {
            boolean allowWeather = VisualState.isRenderingWeather || VisualState.isShadersActive();
            if (allowWeather && VisualState.weatherMode != VisualState.WeatherMode.CLEAR) {
                cir.setReturnValue(1.0F);
            } else {
                cir.setReturnValue(0.0F);
            }
        }
    }

    @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
    private void onGetThunderLevel(float delta, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof ClientWorld && VisualState.weatherMode != VisualState.WeatherMode.SERVER) {
            boolean allowWeather = VisualState.isRenderingWeather || VisualState.isShadersActive();
            if (allowWeather && VisualState.weatherMode == VisualState.WeatherMode.THUNDER) {
                cir.setReturnValue(1.0F);
            } else {
                cir.setReturnValue(0.0F);
            }
        }
    }

    @Inject(method = "getHeight(Lnet/minecraft/world/gen/Heightmap$Type;II)I", at = @At("RETURN"), cancellable = true)
    private void onGetHeight(Heightmap.Type heightmapType, int x, int z, CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof ClientWorld
                && heightmapType == Heightmap.Type.MOTION_BLOCKING
                && VisualState.weatherIgnoreRoof
                && VisualState.weatherMode != VisualState.WeatherMode.SERVER) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                int playerY = (int) mc.player.getY();
                int vanillaY = cir.getReturnValueI();
                if (vanillaY > playerY + 4) {
                    cir.setReturnValue(WorldRendererMixin.getArenaAwareGroundY((World) (Object) this, x, z, playerY, vanillaY));
                }
            }
        }
    }

    @Inject(method = "getHeightmapPos", at = @At("RETURN"), cancellable = true)
    private void onGetHeightmapPos(Heightmap.Type heightmapType, BlockPos pos, CallbackInfoReturnable<BlockPos> cir) {
        if ((Object) this instanceof ClientWorld
                && heightmapType == Heightmap.Type.MOTION_BLOCKING
                && VisualState.weatherIgnoreRoof
                && VisualState.weatherMode != VisualState.WeatherMode.SERVER) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                int playerY = (int) mc.player.getY();
                BlockPos vanillaPos = cir.getReturnValue();
                if (vanillaPos.getY() > playerY + 4) {
                    int newY = WorldRendererMixin.getArenaAwareGroundY((World) (Object) this, pos.getX(), pos.getZ(), playerY, vanillaPos.getY());
                    cir.setReturnValue(new BlockPos(pos.getX(), newY, pos.getZ()));
                }
            }
        }
    }
}
