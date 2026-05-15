package com.pvphandswap;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * GUI-меню настроек мода.
 * Открывается клавишей M.
 * Содержит: Toggle ON/OFF, настройку кулдауна, сброс, закрытие.
 */
public class HandSwapScreen extends Screen {

    // Ссылка на конфиг (синглтон)
    private final HandSwapConfig config = HandSwapConfig.getInstance();

    // Кнопки (сохраняем ссылки для обновления текста)
    private ButtonWidget toggleButton;
    private ButtonWidget cooldownButton;

    public HandSwapScreen() {
        super(Text.literal("PvP Hand Swapper"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // --- Кнопка Toggle (включить/выключить) ---
        toggleButton = ButtonWidget.builder(
                        getToggleText(),
                        btn -> {
                            config.setEnabled(!config.isEnabled());
                            config.save();
                            btn.setMessage(getToggleText());
                        })
                .dimensions(centerX - 100, centerY - 50, 200, 20)
                .build();

        // --- Кнопка кулдауна (переключает 1/2/4 тика) ---
        cooldownButton = ButtonWidget.builder(
                        getCooldownText(),
                        btn -> {
                            // Циклически: 1 → 2 → 4 → 1
                            int[] steps = {1, 2, 4};
                            int cur = config.getCooldownTicks();
                            int next = steps[0];
                            for (int i = 0; i < steps.length - 1; i++) {
                                if (steps[i] == cur) {
                                    next = steps[i + 1];
                                    break;
                                }
                            }
                            config.setCooldownTicks(next);
                            config.save();
                            btn.setMessage(getCooldownText());
                        })
                .dimensions(centerX - 100, centerY - 20, 200, 20)
                .build();

        // --- Кнопка сброса настроек ---
        ButtonWidget resetButton = ButtonWidget.builder(
                        Text.literal("§cСбросить настройки"),
                        btn -> {
                            config.reset();
                            config.save();
                            // Обновляем текст кнопок
                            toggleButton.setMessage(getToggleText());
                            cooldownButton.setMessage(getCooldownText());
                        })
                .dimensions(centerX - 100, centerY + 10, 200, 20)
                .build();

        // --- Кнопка закрытия ---
        ButtonWidget closeButton = ButtonWidget.builder(
                        Text.literal("§aSохранить и закрыть"),
                        btn -> this.close())
                .dimensions(centerX - 100, centerY + 40, 200, 20)
                .build();

        // Добавляем все кнопки на экран
        this.addDrawableChild(toggleButton);
        this.addDrawableChild(cooldownButton);
        this.addDrawableChild(resetButton);
        this.addDrawableChild(closeButton);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Тёмный полупрозрачный фон
        this.renderBackground(context, mouseX, mouseY, delta);

        // Заголовок — белый, по центру сверху
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "§b§lPvP Hand Swapper §r§7v1.0",
                this.width / 2,
                this.height / 2 - 80,
                0xFFFFFF
        );

        // Подсказка под заголовком
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "§7Нажми §fM §7чтобы открыть это меню",
                this.width / 2,
                this.height / 2 - 65,
                0xAAAAAA
        );

        // Отрисовываем кнопки
        super.render(context, mouseX, mouseY, delta);
    }

    // Текст кнопки Toggle в зависимости от состояния
    private Text getToggleText() {
        if (config.isEnabled()) {
            return Text.literal("Статус: §aВКЛЮЧЕН §r(нажми чтобы выключить)");
        } else {
            return Text.literal("Статус: §cВЫКЛЮЧЕН §r(нажми чтобы включить)");
        }
    }

    // Текст кнопки кулдауна
    private Text getCooldownText() {
        return Text.literal("Кулдаун: §e" + config.getCooldownTicks() + " тик(а) §7(нажми для смены)");
    }

    // При закрытии экрана — возвращаемся в игру (не в главное меню)
    @Override
    public boolean shouldPause() {
        return false; // Игра не паузится при открытом меню
    }
}
