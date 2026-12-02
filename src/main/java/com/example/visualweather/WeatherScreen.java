package com.example.visualweather;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.AbstractSlider;
import net.minecraft.util.text.StringTextComponent;

public class WeatherScreen extends Screen {

    protected WeatherScreen() {
        super(new StringTextComponent("Визуальная кастомизация"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 70;

        // 1. Кнопка вкл/выкл кастомного времени
        this.addButton(new Button(centerX - 100, startY, 200, 20,
                new StringTextComponent("Своё время: " + (VisualState.customTimeEnabled ? "ВКЛ" : "ВЫКЛ")),
                button -> {
                    VisualState.customTimeEnabled = !VisualState.customTimeEnabled;
                    button.setMessage(new StringTextComponent("Своё время: " + (VisualState.customTimeEnabled ? "ВКЛ" : "ВЫКЛ")));
                }));

        // 2. Ползунок времени (24 часа)
        double initialSliderVal = VisualState.customTimeTicks / 24000.0;
        this.addButton(new AbstractSlider(centerX - 100, startY + 25, 200, 20, StringTextComponent.EMPTY, initialSliderVal) {
            {
                this.updateMessage();
            }

            @Override
            protected void updateMessage() {
                long ticks = (long) (this.value * 24000);
                // Перевод тиков в формат ЧЧ:ММ (0 тиков = 06:00 утра в Minecraft)
                int totalMinutes = (int) (((ticks + 6000) % 24000) * 1440 / 24000);
                int hours = totalMinutes / 60;
                int minutes = totalMinutes % 60;
                this.setMessage(new StringTextComponent(String.format("Время: %02d:%02d (%d тиков)", hours, minutes, ticks)));
            }

            @Override
            protected void applyValue() {
                VisualState.customTimeTicks = (long) (this.value * 24000);
                VisualState.customTimeEnabled = true;
            }
        });

        // 3. Кнопки выбора погоды
        VisualState.WeatherMode[] modes = VisualState.WeatherMode.values();
        for (int i = 0; i < modes.length; i++) {
            VisualState.WeatherMode mode = modes[i];
            this.addButton(new Button(centerX - 100, startY + 60 + (i * 22), 200, 20,
                    new StringTextComponent(getWeatherButtonText(mode)),
                    button -> {
                        VisualState.weatherMode = mode;
                        this.minecraft.setScreen(new WeatherScreen()); // Обновляем текст кнопок
                    }));
        }
    }

    private String getWeatherButtonText(VisualState.WeatherMode mode) {
        return (VisualState.weatherMode == mode ? "§a[Активно] §f" : "") + "Погода: " + mode.displayName;
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        drawCenteredString(matrixStack, this.font, this.title, this.width / 2, this.height / 2 - 90, 0xFFFFFF);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false; // Не ставит игру на паузу
    }
}

