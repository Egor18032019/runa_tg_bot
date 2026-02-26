cp .env.example .env

# Сборка проекта
mvn clean package

# Запуск
java -jar target/telegram-bot-1.0.0-jar-with-dependencies.jar

# Или прямо из IDEA - запустить main метод в BotApplication