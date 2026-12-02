package com.example.visualweather;

public class VisualState {
    public static boolean customTimeEnabled = false;
    public static long customTimeTicks = 6000L;
    public static boolean isRenderingWeather = false;

    // Настройки объёмной дымки (тумана)
    public static float fogIntensity = 0.0F; // 0.0 = выкл, 1.0 = максимум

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
        WHITE("Молочный");

        public final String displayName;
        FogStyle(String name) { this.displayName = name; }
    }

    public static WeatherMode weatherMode = WeatherMode.SERVER;
    public static FogStyle fogStyle = FogStyle.SKY;
}
