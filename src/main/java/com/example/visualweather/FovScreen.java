package com.example.visualweather;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.AbstractSlider;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

public class FovScreen extends Screen {
    private final Screen parent;

    protected FovScreen(Screen parent) {
        super(new StringTextComponent("§dРасширение поля зрения (FOV)"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 60;

        // 1. Вкл/Выкл
        this.addButton(new Button(centerX - 100, startY, 200, 20,
                new StringTextComponent("Свой FOV: " + (VisualState.customFovEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                button -> {
                    VisualState.customFovEnabled = !VisualState.customFovEnabled;
                    button.setMessage(new StringTextComponent("Свой FOV: " + (VisualState.customFovEnabled ? "§aВКЛ" : "§cВЫКЛ")));
                }));

        // 2. Ползунок FOV от 30° до 240°
        double initialSlider = (VisualState.customFov - 30.0) / 210.0;
        this.addButton(new AbstractSlider(centerX - 100, startY + 25, 200, 20, StringTextComponent.EMPTY, initialSlider) {
            {
                this.updateMessage();
            }

            @Override
            protected void updateMessage() {
                int degrees = Math.round(30.0F + (float) (this.value * 210.0));
                String color = degrees > 140 ? "§d" : (degrees > 110 ? "§b" : "§f");
                this.setMessage(new StringTextComponent("Поле зрения: " + color + degrees + "°"));
            }

            @Override
            protected void applyValue() {
                VisualState.customFov = Math.round(30.0F + (float) (this.value * 210.0));
                VisualState.customFovEnabled = true;
            }
        });

        // 3. Быстрые пресеты
        this.addButton(new Button(centerX - 100, startY + 52, 98, 20,
                new StringTextComponent("110° (Quake)"),
                button -> setPreset(110.0F)));

        this.addButton(new Button(centerX + 2, startY + 52, 98, 20,
                new StringTextComponent("150° (Ультра)"),
                button -> setPreset(150.0F)));

        this.addButton(new Button(centerX - 100, startY + 75, 98, 20,
                new StringTextComponent("190° (Гипер)"),
                button -> setPreset(190.0F)));

        this.addButton(new Button(centerX + 2, startY + 75, 98, 20,
                new StringTextComponent("240° (Макс)"),
                button -> setPreset(240.0F)));

        // 4. Кнопка Назад
        this.addButton(new Button(centerX - 100, startY + 105, 200, 20,
                new StringTextComponent("Назад"),
                button -> this.minecraft.setScreen(this.parent)));
    }

    private void setPreset(float fov) {
        VisualState.customFov = fov;
        VisualState.customFovEnabled = true;
        this.minecraft.setScreen(new FovScreen(this.parent));
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        drawCenteredString(matrixStack, this.font, this.title, this.width / 2, this.height / 2 - 80, 0xFFFFFF);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
