package com.yourname.timeweather.mixin;

import com.yourname.timeweather.client.ClientVisualState;
import net.minecraft.client.network.play.ClientPlayNetHandler;
import net.minecraft.network.play.server.SUpdateTimePacket;
import net.minecraft.network.play.server.SChangeGameStatePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetHandler.class)
public class ClientPacketMixin {

    @Inject(method = "handleTimeUpdate", at = @At("HEAD"), cancellable = true, require = 0)
    private void onHandleTimeUpdate(SUpdateTimePacket packetIn, CallbackInfo ci) {
        if (ClientVisualState.customTimeEnabled) {
            ci.cancel();
        }
    }

    @Inject(method = "handleChangeGameState", at = @At("HEAD"), cancellable = true, require = 0)
    private void onChangeGameState(SChangeGameStatePacket packetIn, CallbackInfo ci) {
        int type = packetIn.getGameState();
        if ((type == 1 || type == 2) && (ClientVisualState.rainEnabled || ClientVisualState.snowEnabled)) {
            ci.cancel();
        }
        if ((type == 7 || type == 8) && ClientVisualState.thunderEnabled) {
            ci.cancel();
        }
    }
}
