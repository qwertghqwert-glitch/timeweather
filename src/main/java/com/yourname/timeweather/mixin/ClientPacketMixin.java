package com.yourname.timeweather.mixin;

import com.yourname.timeweather.client.ClientVisualState;
import net.minecraft.client.network.play.ClientPlayNetHandler;
import net.minecraft.network.play.server.SChangeGameStatePacket;
import net.minecraft.network.play.server.SUpdateTimePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetHandler.class)
public class ClientPacketMixin {

    // Блокируем серверное время (чтобы не мигало)
    @Inject(method = "handleTimeUpdate", at = @At("HEAD"), cancellable = true, require = 0)
    private void onHandleTimeUpdate(SUpdateTimePacket packetIn, CallbackInfo ci) {
        if (ClientVisualState.customTimeEnabled) {
            ci.cancel();
        }
    }

    // Блокируем серверную погоду
    @Inject(method = "handleChangeGameState", at = @At("HEAD"), cancellable = true, require = 0)
    private void onChangeGameState(SChangeGameStatePacket packetIn, CallbackInfo ci) {
        // Если мы включили свои осадки, не даем серверу их выключить
        if (ClientVisualState.rainEnabled || ClientVisualState.snowEnabled || ClientVisualState.thunderEnabled) {
            ci.cancel();
        }
    }
}
