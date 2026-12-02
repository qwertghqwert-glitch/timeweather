package com.example.visualweather;

public class VisualState {
    public static boolean customTimeEnabled = false;
    public static long customTimeTicks = 6000L;
    public static boolean isRenderingSky = false;

    public enum WeatherMode {
        SERVER("Как на сервере"),
        CLEAR("Ясно"),
        RAIN("Дождь"),
        SNOW("Снег"),
        THUNDER("Гроза");

        public final String displayName;
        WeatherMode(String name) { this.displayName = name; }
    }

    public static WeatherMode weatherMode = WeatherMode.SERVER;
}
