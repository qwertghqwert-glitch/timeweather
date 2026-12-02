package com.yourname.timeweather.client;

import com.yourname.timeweather.client.gui.TimeWeatherScreen;
import com.yourname.timeweather.mixin.ClientWorldAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class ClientSetup {

    @Mod.EventBusSubscriber(modid = "timeweather", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            KeyBindings.register();
        }
    }

    @Mod.EventBusSubscriber(modid = "timeweather", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;

            Minecraft mc = Minecraft.getInstance();

            while (KeyBindings.OPEN_PANEL.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new TimeWeatherScreen());
                }
            }

            if (mc.level instanceof ClientWorld) {
                ClientWorld world = (ClientWorld) mc.level;
                ClientWorldAccessor accessor = (ClientWorldAccessor) world;

                // Время (локально)
                if (ClientVisualState.customTimeEnabled && ClientVisualState.customTime >= 0) {
                    accessor.setDayTime(ClientVisualState.customTime);
                }

                // Дождь / Снег
                if (ClientVisualState.rainEnabled || ClientVisualState.snowEnabled) {
                    accessor.setRainLevel(1.0F);
                } else {
                    accessor.setRainLevel(0.0F);
                }

                // Гроза
                if (ClientVisualState.thunderEnabled) {
                    accessor.setThunderLevel(1.0F);
                } else {
                    accessor.setThunderLevel(0.0F);
                }
            }
        }
    }
}
