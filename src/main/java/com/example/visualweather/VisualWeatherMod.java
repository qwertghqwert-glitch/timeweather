package com.example.visualweather;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

@Mod("visualweather")
public class VisualWeatherMod {
    public static KeyBinding openGuiKey;

    public VisualWeatherMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setupClient);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void setupClient(final FMLClientSetupEvent event) {
        openGuiKey = new KeyBinding("Открыть меню погоды/времени", GLFW.GLFW_KEY_BACKSLASH, "Visual Weather");
        ClientRegistry.registerKeyBinding(openGuiKey);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (openGuiKey != null && openGuiKey.consumeClick()) {
            Minecraft.getInstance().setScreen(new WeatherScreen());
        }
    }

    @SubscribeEvent
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (VisualState.fogIntensity > 0.005F && event.getInfo().getFluidInCamera().isEmpty()) {
            RenderSystem.enableFog();
            RenderSystem.fogMode(GlStateManager.FogMode.EXP2);
            // Квадратичная кривая для плавной регулировки лёгкой шейдерной дымки
            float density = VisualState.fogIntensity * VisualState.fogIntensity * 0.045F;
            event.setDensity(density);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (VisualState.fogIntensity > 0.005F && VisualState.fogStyle != VisualState.FogStyle.SKY && event.getInfo().getFluidInCamera().isEmpty()) {
            // Учитываем текущую яркость суток, чтобы туман не светился ночью
            float brightness = Math.max(0.12F, (event.getRed() + event.getGreen() + event.getBlue()) / 3.0F);
            switch (VisualState.fogStyle) {
                case COOL:
                    event.setRed(0.55F * brightness);
                    event.setGreen(0.72F * brightness);
                    event.setBlue(0.95F * brightness);
                    break;
                case WARM:
                    event.setRed(0.98F * brightness);
                    event.setGreen(0.70F * brightness);
                    event.setBlue(0.48F * brightness);
                    break;
                case WHITE:
                    event.setRed(0.85F * brightness);
                    event.setGreen(0.88F * brightness);
                    event.setBlue(0.92F * brightness);
                    break;
                default:
                    break;
            }
        }
    }
}
