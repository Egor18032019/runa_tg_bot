package org.example;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MessageForwardBot extends TelegramLongPollingBot {

    private final HttpClientService httpClient;
    private final EnvConfig config;
    private final String botUsername;
    private final String botToken;

    // Храним временные данные пользователей
    private final Map<Long, UserSession> userSessions = new HashMap<>();

    public MessageForwardBot() {
        this.config = EnvConfig.getInstance();
        this.config.validate();

        this.botUsername = config.getBotUsername();
        this.botToken = config.getBotToken();
        this.httpClient = new HttpClientService();

        registerCommands();

        System.out.println("Бот инициализирован");
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    /**
     * Регистрация команд /start и /help
     */
    private void registerCommands() {
        try {
            List<BotCommand> commands = new ArrayList<>();
            commands.add(new BotCommand("/start", "🚀 Запустить бота"));
            commands.add(new BotCommand("/help", "❓ Показать справку"));

            SetMyCommands setMyCommands = new SetMyCommands();
            setMyCommands.setCommands(commands);
            setMyCommands.setScope(new BotCommandScopeDefault());

            execute(setMyCommands);
            System.out.println("Команды /start и /help зарегистрированы");

        } catch (TelegramApiException e) {
            System.err.println("Ошибка регистрации команд: " + e.getMessage());
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasCallbackQuery()) {
            handleCallback(update);
            return;
        }

        if (update.hasMessage() && update.getMessage().hasText()) {
            handleMessage(update);
        }
    }

    private void handleMessage(Update update) {
        Long chatId = update.getMessage().getChatId();
        String messageText = update.getMessage().getText();
        String userName = getUserName(update);

        switch (messageText) {
            case "/start":
                sendStartMessage(chatId, userName);
                break;

            case "/help":
                sendHelpMessage(chatId);
                break;

            default:
                // Любое непустое сообщение считаем именем процесса
                if (!messageText.trim().isEmpty()) {
                    handleProcessName(chatId, messageText.trim(), userName);
                } else {
                    sendMessage(chatId,
                            "❌ Пожалуйста, введите имя процесса или используйте /start");
                }
                break;
        }
    }

    /**
     * Приветственное сообщение
     */
    private void sendStartMessage(Long chatId, String userName) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(String.format(
                "👋 **Привет, %s!**\n\n" +
                        "Я бот для запуска процессов.\n\n" +
                        "📝 **Как пользоваться:**\n" +
                        "• Просто введите **имя процесса**\n" +
                        "• Например: `daily_report` или `backup_job`\n" +
                        "• Я покажу кнопку для подтверждения\n\n" +
                        "❓ Используйте /help для подробной информации",
                userName
        ));
        message.setParseMode("Markdown");

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    /**
     * Справка
     */
    private void sendHelpMessage(Long chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(
                "❓ **Справка**\n\n" +
                        "**Команды:**\n" +
                        "/start - Начать работу\n" +
                        "/help - Показать эту справку\n\n" +

                        "**Как запустить процесс:**\n" +
                        "1. Введите имя процесса (любые символы)\n" +
                        "2. Нажмите кнопку подтверждения\n" +
                        "3. Получите результат\n\n" +

                        "**Примеры:**\n" +
                        "• `daily_report` - запустить ежедневный отчет\n" +
                        "• `backup_job` - запустить бэкап\n" +
                        "• `data_sync_1` - синхронизация данных\n\n" +

                        "**Требования:**\n" +
                        "• Сервер: " + config.getRestApiUrl() + "\n" +
                        "• Имя процесса передается в параметре name\n" +
                        "• Необходима авторизация"
        );
        message.setParseMode("Markdown");

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    /**
     * Обработка имени процесса
     */
    private void handleProcessName(Long chatId, String processName, String userName) {
        UserSession session = userSessions.computeIfAbsent(chatId, k -> new UserSession());
        session.setProcessName(processName);
        session.setUserName(userName);

        sendConfirmationMessage(chatId, processName);
    }

    /**
     * Отправка сообщения с кнопкой подтверждения
     */
    private void sendConfirmationMessage(Long chatId, String processName) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(String.format(
                "⚙️ **Процесс: `%s`**\n\n" +
                        "Запустить этот процесс?",
                processName
        ));
        message.setParseMode("Markdown");

        // Создаем инлайн клавиатуру с одной кнопкой
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();

        List<InlineKeyboardButton> row = new ArrayList<>();
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText("✅ Запустить процесс");
        // В callback данные кладем имя процесса (экранируем если нужно)
        button.setCallbackData("confirm_" + processName);
        row.add(button);

        keyboard.add(row);
        keyboardMarkup.setKeyboard(keyboard);
        message.setReplyMarkup(keyboardMarkup);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    /**
     * Обработка нажатия на кнопку
     */
    private void handleCallback(Update update) {
        String callbackData = update.getCallbackQuery().getData();
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        Integer messageId = update.getCallbackQuery().getMessage().getMessageId();

        if (callbackData.startsWith("confirm_")) {
            // Извлекаем имя процесса (все что после confirm_)
            String processName = callbackData.substring(8);
            UserSession session = userSessions.get(chatId);

            if (session != null && processName.equals(session.getProcessName())) {
//                Отправляем JSON на сервер
                boolean success = httpClient.sendMessage(
                        processName,
                        session.getUserName(),
                        "Запуск процесса #" + processName + " от " + session.getUserName()
                );

                String resultText;
                if (success) {
                    resultText = String.format(
                            "✅ **Процесс `%s` успешно запущен!**\n\n" +
                                    "📤 Отправлено:\n" +
                                    "• Пользователь: %s\n" +
                                    "• Время: %s\n" +
                                    "• Имя процесса: `%s`",
                            processName,
                            session.getUserName(),
                            java.time.LocalDateTime.now().format(
                                    java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss dd.MM.yyyy")
                            ),
                            processName
                    );
                } else {
                    resultText = String.format(
                            "❌ **Ошибка при запуске процесса `%s`**\n\n" +
                                    "Что нить ещё.",
                            processName
                    );
                }

                // Редактируем сообщение, убираем кнопку
                EditMessageText newMessage = new EditMessageText();
                newMessage.setChatId(chatId);
                newMessage.setMessageId(messageId);
                newMessage.setText(resultText);
                newMessage.setParseMode("Markdown");

                try {
                    execute(newMessage);
                } catch (TelegramApiException e) {
                    e.printStackTrace();
                }

                userSessions.remove(chatId);
            }
        }
    }

    private String getUserName(Update update) {
        String userName = update.getMessage().getFrom().getUserName();
        if (userName == null) {
            userName = update.getMessage().getFrom().getFirstName();
            if (update.getMessage().getFrom().getLastName() != null) {
                userName += " " + update.getMessage().getFrom().getLastName();
            }
        }
        return userName;
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    // Класс для хранения сессии пользователя
    private static class UserSession {
        private String processName;
        private String userName;

        public String getProcessName() { return processName; }
        public void setProcessName(String processName) { this.processName = processName; }

        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
    }
}