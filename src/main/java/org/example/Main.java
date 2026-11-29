package org.example;

import org.example.db.DatabaseMngr;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Главный класс приложения для запуска Telegram-бота.
 */
public class Main {
    /**
     * Точка входа в приложение. Регистрирует и запускает бота.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        DatabaseMngr dbManager = new DatabaseMngr();
        try (Connection conn = dbManager.getConnection()) {
            System.out.println("Успешное подключение к PostgreSQL!");
        } catch (SQLException e) {
            System.err.println("Ошибка подключения к БД: " + e.getMessage());
        }

        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(new Emoji_bot());
            System.out.println("Бот успешно запущен!");
        } catch (TelegramApiException e) {
            System.err.println("Не удалось запустить бота: " + e.getMessage());
            e.printStackTrace();
        }
    }
}