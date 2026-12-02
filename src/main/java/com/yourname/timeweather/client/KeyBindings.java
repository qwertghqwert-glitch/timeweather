package com.yourname.timeweather.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static final KeyBinding OPEN_PANEL = new KeyBinding(
            "key.timeweather.open_panel",
            InputMappings.Type.KEYSYM,
            GLFW.GLFW_KEY_BACKSLASH, // Кнопка "\"
            "key.categories.timeweather"
    );

    public static void register() {
        ClientRegistry.registerKeyBinding(OPEN_PANEL);
    }
}
