package com.pvphandswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Точка входа мода (клиентская сторона).
 * Регистрирует клавишу 'M' и каждый тик проверяет, не нажата ли она.
 */
public class PvpHandSwapMod implements ClientModInitializer {

    // Идентификатор мода (используется для конфига и логов)
    public static final String MOD_ID = "pvp_hand_swap";

    // Клавиша открытия GUI (по умолчанию M)
    public static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        // 1. Регистрируем клавишу в категории "Combat"
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pvp_hand_swap.open_gui",   // translation key
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,                // дефолтная клавиша: M
                "category.pvp_hand_swap.combat" // категория в настройках
        ));

        // 2. Регистрируем обработчик атак
        HandSwapEventHandler.register();

        // 3. Каждый тик клиента — проверяем нажатие клавиши
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                // Открываем GUI только если игрок в игре (не в другом меню)
                if (client.player != null) {
                    client.setScreen(new HandSwapScreen());
                }
            }
        });

        System.out.println("[PvpHandSwap] Мод загружен! Нажми M для настроек.");
    }
}
