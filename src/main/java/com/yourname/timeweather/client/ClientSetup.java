package com.yourname.timeweather.client;

import com.yourname.timeweather.client.gui.TimeWeatherScreen;
import net.minecraft.client.Minecraft;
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

            // Открытие меню по кнопке "\"
            while (KeyBindings.OPEN_PANEL.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new TimeWeatherScreen());
                }
            }

            // Включение погоды (визуально для клиента)
            if (mc.level != null) {
                // Дождь и снег
                if (ClientVisualState.rainEnabled || ClientVisualState.snowEnabled) {
                    mc.level.setRainLevel(1.0F); 
                } else {
                    mc.level.setRainLevel(0.0F);
                }

                // Гроза
                if (ClientVisualState.thunderEnabled) {
                    mc.level.setThunderLevel(1.0F);
                } else {
                    mc.level.setThunderLevel(0.0F);
                }
            }
        }
    }
