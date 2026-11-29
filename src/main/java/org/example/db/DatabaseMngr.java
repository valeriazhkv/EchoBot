package org.example.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Класс, открывающий соединение с контейнером bot-postgres.
 */
public class DatabaseMngr {
    private static String URL;
    private static String USER;
    private static String PASSWORD;

    /**
     * Загружает параметры подключения к базе данных из файла {@code config.properties}.
     */
    public DatabaseMngr() {
        Properties props = new Properties();

        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("Файл config.properties не найден в resources!");
            }

            props.load(input);
            URL = props.getProperty("db.url");
            USER = props.getProperty("db.user");
            PASSWORD = props.getProperty("db.password");
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке настроек БД из properties", e);
        }
    }

    /**
     * @return активный объект {@link Connection} для взаимодействия с базой данных.
     * @throws SQLException если произошла ошибка доступа к базе данных,
     *                      неверно указаны учетные данные или сервер недоступен.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
