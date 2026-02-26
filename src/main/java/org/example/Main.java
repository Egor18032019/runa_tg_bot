package org.example;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;


public class Main {
    public static void main(String[] args) {
        try {
            // Проверяем наличие .env файла
            EnvConfig config = EnvConfig.getInstance();

            System.out.println("=== Запуск Telegram бота ===");
            System.out.println("Загрузка конфигурации из .env файла...");

            // Создаем и регистрируем бота
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(new MessageForwardBot());

            System.out.println("✅ Бот успешно запущен!");
            System.out.println("📝 Используйте .env файл для настройки");
            System.out.println("🔄 Бот готов к работе...");

        } catch (TelegramApiException e) {
            System.err.println("❌ Ошибка запуска бота: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalStateException e) {
            System.err.println("❌ Ошибка конфигурации: " + e.getMessage());
            System.err.println("Пожалуйста, проверьте файл .env");
        }
    }
}
