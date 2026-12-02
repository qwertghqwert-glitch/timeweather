package com.example.visualweather;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.AbstractSlider;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

public class WeatherScreen extends Screen {

    protected WeatherScreen() {
        super(new StringTextComponent("Визуальная кастомизация"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 90;

        // 1. Вкл/выкл своего времени
        this.addButton(new Button(centerX - 100, startY, 200, 20,
                new StringTextComponent("Своё время: " + (VisualState.customTimeEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                button -> {
                    VisualState.customTimeEnabled = !VisualState.customTimeEnabled;
                    button.setMessage(new StringTextComponent("Своё время: " + (VisualState.customTimeEnabled ? "§aВКЛ" : "§cВЫКЛ")));
                }));

        // 2. Ползунок времени (24 часа)
        double initialTime = VisualState.customTimeTicks / 24000.0;
        this.addButton(new AbstractSlider(centerX - 100, startY + 23, 200, 20, StringTextComponent.EMPTY, initialTime) {
            {
                this.updateMessage();
            }

            @Override
            protected void updateMessage() {
                long ticks = (long) (this.value * 24000);
                int totalMinutes = (int) (((ticks + 6000) % 24000) * 1440 / 24000);
                int hours = totalMinutes / 60;
                int minutes = totalMinutes % 60;
                this.setMessage(new StringTextComponent(String.format("Время: %02d:%02d", hours, minutes)));
            }

            @Override
            protected void applyValue() {
                VisualState.customTimeTicks = (long) (this.value * 24000);
                VisualState.customTimeEnabled = true;
            }
        });

        // 3. Кнопки выбора погоды (в 2 колонки)
        VisualState.WeatherMode[] modes = VisualState.WeatherMode.values();
        for (int i = 0; i < modes.length; i++) {
            VisualState.WeatherMode mode = modes[i];
            int col = i % 2;
            int row = i / 2;
            int btnWidth = (i == modes.length - 1 && modes.length % 2 != 0) ? 200 : 98;
            int btnX = centerX - 100 + (col * 102);
            int btnY = startY + 50 + (row * 22);

            this.addButton(new Button(btnX, btnY, btnWidth, 20,
                    new StringTextComponent(getWeatherButtonText(mode)),
                    button -> {
                        VisualState.weatherMode = mode;
                        this.minecraft.setScreen(new WeatherScreen());
                    }));
        }

        // 4. Ползунок объёмной дымки (тумана)
        this.addButton(new AbstractSlider(centerX - 100, startY + 122, 200, 20, StringTextComponent.EMPTY, VisualState.fogIntensity) {
            {
                this.updateMessage();
            }

            @Override
            protected void updateMessage() {
                int percent = (int) Math.round(this.value * 100);
                String status = percent == 0 ? "§cВЫКЛ" : "§b" + percent + "%";
                this.setMessage(new StringTextComponent("Объёмная дымка: " + status));
            }

            @Override
            protected void applyValue() {
                VisualState.fogIntensity = (float) this.value;
            }
        });

        // 5. Кнопка выбора оттенка дымки
        this.addButton(new Button(centerX - 100, startY + 145, 200, 20,
                new StringTextComponent("Оттенок дымки: §e" + VisualState.fogStyle.displayName),
                button -> {
                    VisualState.FogStyle[] styles = VisualState.FogStyle.values();
                    int next = (VisualState.fogStyle.ordinal() + 1) % styles.length;
                    VisualState.fogStyle = styles[next];
                    button.setMessage(new StringTextComponent("Оттенок дымки: §e" + VisualState.fogStyle.displayName));
                }));
    }

    private String getWeatherButtonText(VisualState.WeatherMode mode) {
        return (VisualState.weatherMode == mode ? "§a• " : "") + mode.displayName;
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        drawCenteredString(matrixStack, this.font, this.title, this.width / 2, this.height / 2 - 108, 0xFFFFFF);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
