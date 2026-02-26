package org.example;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotEnvException;

public class EnvConfig {
    private static EnvConfig instance;
    private final Dotenv dotenv;

    private EnvConfig() {
        // Пытаемся загрузить .env файл
        dotenv = Dotenv.configure()
                .ignoreIfMissing() // Не падать, если файла нет
                .load();
    }

    public static synchronized EnvConfig getInstance() {
        if (instance == null) {
            instance = new EnvConfig();
        }
        return instance;
    }

    public String getBotUsername() {
        return dotenv.get("BOT_USERNAME");
    }

    public String getBotToken() {
        return dotenv.get("BOT_TOKEN");
    }

    public String getRestApiUrl() {
        return dotenv.get("REST_API_URL", "http://localhost:8080/restapi/process/start");
    }

    public String getServerPort() {
        return dotenv.get("SERVER_PORT", "8080");
    }

    // Проверка наличия обязательных переменных
    public void validate() {
        if (getBotUsername() == null || getBotUsername().isEmpty()) {
            throw new IllegalStateException("BOT_USERNAME не указан в .env файле");
        }
        if (getBotToken() == null || getBotToken().isEmpty()) {
            throw new IllegalStateException("BOT_TOKEN не указан в .env файле");
        }
    }

    public String getServerRunaUrl() {
        return dotenv.get("SERVER_RUNA_URL", "http://localhost:8080");
    }

    public String getAuthBasicURL() {
        return dotenv.get("AUTH_BASIC_URL", "/restapi/auth/basic");
    }

    public String getLogin() {
        return dotenv.get("LOGIN", "Administrator");
    }

    public String getPassword() {
        return dotenv.get("PASSWORD", "wf");
    }
}