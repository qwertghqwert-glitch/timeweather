package com.example.visualweather;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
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

    private float getTargetFogDensity() {
        // Плавная кривая: уже на 25-35% видна красивая объёмная дымка, на 100% — плотный туман
        return (float) Math.pow(VisualState.fogIntensity, 1.35) * 0.15F;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (VisualState.fogIntensity > 0.005F && event.getInfo().getFluidInCamera().isEmpty()) {
            float density = getTargetFogDensity();
            RenderSystem.enableFog();
            RenderSystem.fogMode(GlStateManager.FogMode.EXP2);
            RenderSystem.fogDensity(density);
            event.setDensity(density);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRenderFog(EntityViewRenderEvent.RenderFogEvent event) {
        if (VisualState.fogIntensity > 0.005F && event.getInfo().getFluidInCamera().isEmpty()) {
            float density = getTargetFogDensity();
            RenderSystem.enableFog();
            RenderSystem.fogMode(GlStateManager.FogMode.EXP2);
            RenderSystem.fogDensity(density);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (VisualState.fogIntensity > 0.005F && event.getInfo().getFluidInCamera().isEmpty()) {
            float brightness = Math.max(0.18F, (event.getRed() + event.getGreen() + event.getBlue()) / 3.0F);
            switch (VisualState.fogStyle) {
                case SKY:
                    // Лёгкое атмосферное рассеивание поверх цвета неба
                    event.setRed(Math.min(1.0F, event.getRed() * 1.12F + 0.04F));
                    event.setGreen(Math.min(1.0F, event.getGreen() * 1.12F + 0.04F));
                    event.setBlue(Math.min(1.0F, event.getBlue() * 1.15F + 0.06F));
                    break;
                case COOL:
                    event.setRed(0.52F * brightness);
                    event.setGreen(0.75F * brightness);
                    event.setBlue(1.0F * brightness);
                    break;
                case WARM:
                    event.setRed(1.0F * brightness);
                    event.setGreen(0.68F * brightness);
                    event.setBlue(0.42F * brightness);
                    break;
                case WHITE:
                    event.setRed(0.90F * brightness);
                    event.setGreen(0.92F * brightness);
                    event.setBlue(0.96F * brightness);
                    break;
                case PURPLE:
                    event.setRed(0.78F * brightness);
                    event.setGreen(0.45F * brightness);
                    event.setBlue(1.0F * brightness);
                    break;
            }
        }
    }
}
