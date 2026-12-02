package com.yourname.timeweather.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.yourname.timeweather.client.ClientVisualState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.fml.client.gui.widget.Slider;

public class TimeWeatherScreen extends Screen {

    private Slider timeSlider;

    public TimeWeatherScreen() {
        super(new StringTextComponent("Time & Weather (Client Visual)"));
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int startY = this.height / 2 - 60;

        // Ползунок времени
        timeSlider = new Slider(
                centerX - 100, startY, 200, 20,
                new StringTextComponent("Time: "),
                new StringTextComponent(" ticks"),
                0.0D, 24000.0D,
                ClientVisualState.customTimeEnabled ? (double) ClientVisualState.customTime : 6000.0D,
                true, true,
                b -> {
                    ClientVisualState.customTime = (long) timeSlider.getValue();
                    ClientVisualState.customTimeEnabled = true;
                    timeSlider.setMessage(new StringTextComponent("Time: " + (int) timeSlider.getValue() + " ticks"));
                }
        );
        this.addButton(timeSlider);

        // Кнопка дождя
        this.addButton(new Button(
                centerX - 100, startY + 40, 95, 20,
                new StringTextComponent(toggleText("Rain", ClientVisualState.rainEnabled)),
                b -> {
                    ClientVisualState.rainEnabled = !ClientVisualState.rainEnabled;
                    b.setMessage(new StringTextComponent(toggleText("Rain", ClientVisualState.rainEnabled)));
                }
        ));

        // Кнопка снега
        this.addButton(new Button(
                centerX + 5, startY + 40, 95, 20,
                new StringTextComponent(toggleText("Snow", ClientVisualState.snowEnabled)),
                b -> {
                    ClientVisualState.snowEnabled = !ClientVisualState.snowEnabled;
                    b.setMessage(new StringTextComponent(toggleText("Snow", ClientVisualState.snowEnabled)));
                }
        ));

        // Кнопка грозы
        this.addButton(new Button(
                centerX - 100, startY + 70, 95, 20,
                new StringTextComponent(toggleText("Thunder", ClientVisualState.thunderEnabled)),
                b -> {
                    ClientVisualState.thunderEnabled = !ClientVisualState.thunderEnabled;
                    b.setMessage(new StringTextComponent(toggleText("Thunder", ClientVisualState.thunderEnabled)));
                }
        ));

        // Сброс времени
        this.addButton(new Button(
                centerX + 5, startY + 70, 95, 20,
                new StringTextComponent("Reset Time"),
                b -> {
                    ClientVisualState.customTimeEnabled = false;
                    ClientVisualState.customTime = -1;
                    if (timeSlider != null) {
                        timeSlider.setValue(6000.0D);
                        timeSlider.setMessage(new StringTextComponent("Time: 6000 ticks"));
                    }
                }
        ));

        // Кнопка закрытия
        this.addButton(new Button(
                centerX - 50, startY + 110, 100, 20,
                new StringTextComponent("Done"),
                b -> this.onClose()
        ));
    }

    private static String toggleText(String name, boolean enabled) {
        return name + ": " + (enabled ? "ON" : "OFF");
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        drawCenteredString(matrixStack, this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
