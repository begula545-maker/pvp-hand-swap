package com.pvphandswap;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.arm.Arm;

/**
 * Слушает событие атаки и свапает руку при каждом попадании.
 * Логика: RIGHT → LEFT, LEFT → RIGHT.
 */
public class HandSwapEventHandler {

    // Тик последнего свапа — для кулдауна, чтобы не было "двойного" свапа
    private static long lastSwapTick = 0;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {

            // Только клиентская сторона + только если фича включена
            if (world.isClient && HandSwapConfig.getInstance().isEnabled()) {

                MinecraftClient client = MinecraftClient.getInstance();

                // Не свапаем если открыто какое-то меню
                if (client.currentScreen != null) {
                    return ActionResult.PASS;
                }

                // Кулдаун: минимум 100мс между свапами (2 тика при 20tps)
                long currentTick = client.world != null ? client.world.getTime() : 0;
                int cooldownTicks = HandSwapConfig.getInstance().getCooldownTicks();
                if (currentTick - lastSwapTick < cooldownTicks) {
                    return ActionResult.PASS;
                }
                lastSwapTick = currentTick;

                // Читаем текущую главную руку
                Arm currentArm = client.options.getMainArm().getValue();

                // Свапаем
                if (currentArm == Arm.RIGHT) {
                    client.options.getMainArm().setValue(Arm.LEFT);
                } else {
                    client.options.getMainArm().setValue(Arm.RIGHT);
                }

                // Сохраняем изменение в настройки игры
                client.options.write();

                // Показываем сообщение в action bar (над хотбаром)
                if (client.player != null) {
                    String newArm = (client.options.getMainArm().getValue() == Arm.RIGHT) ? "→ Правая" : "→ Левая";
                    client.player.sendMessage(
                            net.minecraft.text.Text.literal("§b[HandSwap] §fРука: " + newArm),
                            true // true = action bar, не чат
                    );
                }
            }

            // PASS = не отменяем атаку, просто добавляем свой эффект
            return ActionResult.PASS;
        });
    }
}
