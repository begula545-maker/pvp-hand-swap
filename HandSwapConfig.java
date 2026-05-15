package com.pvphandswap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.Path;

/**
 * Менеджер конфигурации.
 * Сохраняет настройки в файл config/pvp_hand_swap.json
 * Использует Gson (уже включён в Minecraft).
 */
public class HandSwapConfig {

    // --- Поля конфига (сохраняются в JSON) ---
    private boolean enabled = true;       // Включён ли свап
    private int cooldownTicks = 2;        // Кулдаун между свапами в тиках

    // --- Синглтон ---
    private static HandSwapConfig INSTANCE;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // Путь к файлу: .minecraft/config/pvp_hand_swap.json
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("pvp_hand_swap.json");

    private HandSwapConfig() {}

    /**
     * Получить экземпляр конфига.
     * При первом вызове — загружает из файла (или создаёт дефолтный).
     */
    public static HandSwapConfig getInstance() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }

    // --- Загрузка из файла ---
    private static HandSwapConfig load() {
        File file = CONFIG_PATH.toFile();
        if (file.exists()) {
            try (Reader reader = new FileReader(file)) {
                HandSwapConfig loaded = GSON.fromJson(reader, HandSwapConfig.class);
                if (loaded != null) {
                    System.out.println("[PvpHandSwap] Конфиг загружен из " + CONFIG_PATH);
                    return loaded;
                }
            } catch (IOException e) {
                System.err.println("[PvpHandSwap] Ошибка чтения конфига: " + e.getMessage());
            }
        }
        // Файл не найден — создаём дефолтный и сохраняем
        HandSwapConfig defaults = new HandSwapConfig();
        defaults.save();
        return defaults;
    }

    // --- Сохранение в файл ---
    public void save() {
        try (Writer writer = new FileWriter(CONFIG_PATH.toFile())) {
            GSON.toJson(this, writer);
            System.out.println("[PvpHandSwap] Конфиг сохранён.");
        } catch (IOException e) {
            System.err.println("[PvpHandSwap] Ошибка сохранения конфига: " + e.getMessage());
        }
    }

    // --- Сброс к дефолтным значениям ---
    public void reset() {
        this.enabled = true;
        this.cooldownTicks = 2;
    }

    // --- Геттеры и сеттеры ---
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public int getCooldownTicks() { return cooldownTicks; }
    public void setCooldownTicks(int cooldownTicks) { this.cooldownTicks = cooldownTicks; }
}
