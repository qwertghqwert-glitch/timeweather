package com.example.visualweather;

import java.lang.reflect.Field;

public class VisualState {
    public static boolean customTimeEnabled = false;
    public static long customTimeTicks = 6000L;
    public static boolean isRenderingWeather = false;
    public static boolean isExtraWeatherPass = false;

    public static float weatherIntensity = 0.0F;
    public static boolean weatherIgnoreRoof = true;
    public static float fogIntensity = 0.0F;

    // Анти-слепота и прозрачная вода
    public static boolean antiBlindness = true;

    // Секретный FOV
    public static boolean customFovEnabled = false;
    public static float customFov = 110.0F;

    private static Field shaderInitField;
    private static boolean shaderFieldChecked = false;
    private static long lastShaderCheck = 0L;
    private static boolean cachedShadersActive = false;

    public static boolean isShadersActive() {
        long now = System.currentTimeMillis();
        if (now - lastShaderCheck < 500L) {
            return cachedShadersActive;
        }
        lastShaderCheck = now;
        try {
            if (!shaderFieldChecked) {
                shaderFieldChecked = true;
                Class<?> shadersClass = Class.forName("net.optifine.shaders.Shaders");
                shaderInitField = shadersClass.getField("isShaderPackInitialized");
            }
            if (shaderInitField != null) {
                cachedShadersActive = shaderInitField.getBoolean(null);
                return cachedShadersActive;
            }
        } catch (Throwable ignored) {
        }
        cachedShadersActive = false;
        return false;
    }

    public enum WeatherMode {
        SERVER("Как на сервере"),
        CLEAR("Ясно"),
        RAIN("Дождь"),
        SNOW("Снег"),
        THUNDER("Гроза");

        public final String displayName;
        WeatherMode(String name) { this.displayName = name; }
    }

    public enum FogStyle {
        SKY("Как небо"),
        COOL("Холодный"),
        WARM("Тёплый (закат)"),
        WHITE("Молочный"),
        PURPLE("Фиолетовый");

        public final String displayName;
        FogStyle(String name) { this.displayName = name; }
    }

    public static WeatherMode weatherMode = WeatherMode.SERVER;
    public static FogStyle fogStyle = FogStyle.SKY;
}
