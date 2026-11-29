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
    private final String url;
    private final String user;
    private final String password;

    /**
     * Загружает параметры подключения к базе данных из файла {@code config.properties}.
     */
    public DatabaseMngr() {
        Properties props = new Properties();

        try (InputStream input = DatabaseMngr.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("Файл config.properties не найден в resources!");
            }

            props.load(input);
            url = requireProperty(props, "db.url");
            user = requireProperty(props, "db.user");
            password = requireProperty(props, "db.password");
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке настроек БД из properties", e);
        }
    }

    public DatabaseMngr(Properties props) {
        this.url = requireProperty(props, "db.url");
        this.user = requireProperty(props, "db.user");
        this.password = requireProperty(props, "db.password");
    }

    private String requireProperty(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new RuntimeException("В config.properties отсутствует ключ: " + key);
        }
        return value;
    }

    /**
     * @return активный объект {@link Connection} для взаимодействия с базой данных.
     * @throws SQLException если произошла ошибка доступа к базе данных,
     *                      неверно указаны учетные данные или сервер недоступен.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
