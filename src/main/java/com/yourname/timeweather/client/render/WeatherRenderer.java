package com.yourname.timeweather.client.render;

import com.yourname.timeweather.client.ClientVisualState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = "timeweather", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class WeatherRenderer {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // 真正的天气覆盖需要在这里通过 DimensionRenderInfo 替换 WeatherRenderHandler
        // 或者使用 Mixin 拦截 WorldRenderer.renderRainSnow
        // 当前只演示状态存储，实际渲染需复制原版 renderRainSnow 并修改纹理
    }
}
