package com.yourname.timeweather.client;

import com.yourname.timeweather.client.gui.TimeWeatherScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.lang.reflect.Field;

public class ClientSetup {

    private static Field rainLevelField;
    private static Field thunderLevelField;

    static {
        try {
            for (Field f : ClientWorld.class.getDeclaredFields()) {
                if (f.getType() == float.class) {
                    if (f.getName().equals("field_217429_h") || f.getName().equals("rainLevel")) {
                        rainLevelField = f;
                        rainLevelField.setAccessible(true);
                    } else if (f.getName().equals("field_217430_i") || f.getName().equals("thunderLevel")) {
                        thunderLevelField = f;
                        thunderLevelField.setAccessible(true);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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

                // Время
                if (ClientVisualState.customTimeEnabled && ClientVisualState.customTime >= 0) {
                    world.setDayTime(ClientVisualState.customTime);
                }

                // Визуальная погода (обход сервера через рефлексию)
                try {
                    if (rainLevelField != null) {
                        if (ClientVisualState.rainEnabled || ClientVisualState.snowEnabled) {
                            rainLevelField.setFloat(world, 1.0F);
                        } else {
                            rainLevelField.setFloat(world, 0.0F);
                        }
                    }
                    if (thunderLevelField != null) {
                        if (ClientVisualState.thunderEnabled) {
                            thunderLevelField.setFloat(world, 1.0F);
                        } else {
                            thunderLevelField.setFloat(world, 0.0F);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
