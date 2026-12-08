package com.example.visualweather;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.AbstractSlider;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;
import org.lwjgl.glfw.GLFW;

public class WeatherScreen extends Screen {

    private static final int[] SECRET_CODE = {
            GLFW.GLFW_KEY_Q,
            GLFW.GLFW_KEY_W,
            GLFW.GLFW_KEY_E,
            GLFW.GLFW_KEY_R,
            GLFW.GLFW_KEY_T
    };
    private int secretStep = 0;

    protected WeatherScreen() {
        super(new StringTextComponent("Визуальная кастомизация"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 115;

        // 1. Вкл/выкл своего времени
        this.addButton(new Button(centerX - 100, startY, 200, 20,
                new StringTextComponent("Своё время: " + (VisualState.customTimeEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                button -> {
                    VisualState.customTimeEnabled = !VisualState.customTimeEnabled;
                    button.setMessage(new StringTextComponent("Своё время: " + (VisualState.customTimeEnabled ? "§aВКЛ" : "§cВЫКЛ")));
                }));

        // 2. Ползунок времени
        double initialTime = VisualState.customTimeTicks / 24000.0;
        this.addButton(new AbstractSlider(centerX - 100, startY + 22, 200, 20, StringTextComponent.EMPTY, initialTime) {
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

        // 3. Кнопки выбора погоды
        VisualState.WeatherMode[] modes = VisualState.WeatherMode.values();
        for (int i = 0; i < modes.length; i++) {
            VisualState.WeatherMode mode = modes[i];
            int col = i % 2;
            int row = i / 2;
            int btnWidth = (i == modes.length - 1 && modes.length % 2 != 0) ? 200 : 98;
            int btnX = centerX - 100 + (col * 102);
            int btnY = startY + 46 + (row * 21);

            this.addButton(new Button(btnX, btnY, btnWidth, 20,
                    new StringTextComponent(getWeatherButtonText(mode)),
                    button -> {
                        VisualState.weatherMode = mode;
                        this.minecraft.setScreen(new WeatherScreen());
                    }));
        }

        // 4. Ползунок усиления погоды
        this.addButton(new AbstractSlider(centerX - 100, startY + 112, 200, 20, StringTextComponent.EMPTY, VisualState.weatherIntensity) {
            {
                this.updateMessage();
            }

            @Override
            protected void updateMessage() {
                int percent = (int) Math.round(this.value * 100);
                String label;
                if (percent <= 5) {
                    label = "§7Ваниль";
                } else if (VisualState.weatherMode == VisualState.WeatherMode.SNOW) {
                    label = "§bМетель " + percent + "%";
                } else {
                    label = "§9Ливень/Град " + percent + "%";
                }
                this.setMessage(new StringTextComponent("Сила осадков: " + label));
            }

            @Override
            protected void applyValue() {
                VisualState.weatherIntensity = (float) this.value;
            }
        });

        // 5. Переключатель прохождения осадков сквозь блоки
        this.addButton(new Button(centerX - 100, startY + 134, 200, 20,
                new StringTextComponent("Осадки сквозь блоки: " + (VisualState.weatherIgnoreRoof ? "§aВКЛ" : "§cВЫКЛ")),
                button -> {
                    VisualState.weatherIgnoreRoof = !VisualState.weatherIgnoreRoof;
                    button.setMessage(new StringTextComponent("Осадки сквозь блоки: " + (VisualState.weatherIgnoreRoof ? "§aВКЛ" : "§cВЫКЛ")));
                }));

        // 6. Ползунок объёмной дымки
        this.addButton(new AbstractSlider(centerX - 100, startY + 158, 200, 20, StringTextComponent.EMPTY, VisualState.fogIntensity) {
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

        // 7. Оттенок дымки
        this.addButton(new Button(centerX - 100, startY + 180, 200, 20,
                new StringTextComponent("Оттенок дымки: §e" + VisualState.fogStyle.displayName),
                button -> {
                    VisualState.FogStyle[] styles = VisualState.FogStyle.values();
                    int next = (VisualState.fogStyle.ordinal() + 1) % styles.length;
                    VisualState.fogStyle = styles[next];
                    button.setMessage(new StringTextComponent("Оттенок дымки: §e" + VisualState.fogStyle.displayName));
                }));

        // 8. Анти-слепота и прозрачная вода
        this.addButton(new Button(centerX - 100, startY + 204, 200, 20,
                new StringTextComponent("Анти-слепота / Вода: " + (VisualState.antiBlindness ? "§aВКЛ" : "§cВЫКЛ")),
                button -> {
                    VisualState.antiBlindness = !VisualState.antiBlindness;
                    button.setMessage(new StringTextComponent("Анти-слепота / Вода: " + (VisualState.antiBlindness ? "§aВКЛ" : "§cВЫКЛ")));
                }));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == SECRET_CODE[secretStep]) {
            secretStep++;
            if (secretStep == SECRET_CODE.length) {
                secretStep = 0;
                this.minecraft.setScreen(new FovScreen(this));
                return true;
            }
        } else {
            secretStep = (keyCode == SECRET_CODE[0]) ? 1 : 0;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private String getWeatherButtonText(VisualState.WeatherMode mode) {
        return (VisualState.weatherMode == mode ? "§a• " : "") + mode.displayName;
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        drawCenteredString(matrixStack, this.font, this.title, this.width / 2, this.height / 2 - 128, 0xFFFFFF);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
