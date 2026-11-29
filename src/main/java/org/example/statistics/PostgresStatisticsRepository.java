package org.example.statistics;

import org.example.db.DatabaseMngr;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Реализация хранилища статистики на PostgreSQL. */
public class PostgresStatisticsRepository implements StatisticsRepository {
    /** Менеджер подключений к базе данных. */
    private final DatabaseMngr databaseMngr;

    /**
     * Создаёт репозиторий и гарантирует наличие таблицы статистики.
     * @param databaseMngr менеджер подключений
     */
    public PostgresStatisticsRepository(DatabaseMngr databaseMngr) {
        this.databaseMngr = databaseMngr;
        createTableIfNeeded();
    }

    /** Создаёт таблицу при первом запуске. */
    private void createTableIfNeeded() {
        String sql = "CREATE TABLE IF NOT EXISTS game_statistics ("
                + "chat_id BIGINT PRIMARY KEY, games_played INTEGER NOT NULL DEFAULT 0, "
                + "wins INTEGER NOT NULL DEFAULT 0, losses INTEGER NOT NULL DEFAULT 0, "
                + "CHECK (games_played = wins + losses))";
        try (Connection connection = databaseMngr.getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException exception) {
            throw new IllegalStateException("Не удалось создать таблицу статистики", exception);
        }
    }

    /** {@inheritDoc} */
    @Override
    public GameStatistics getStatistics(long chatId) {
        String sql = "SELECT games_played, wins, losses FROM game_statistics WHERE chat_id = ?";
        try (Connection connection = databaseMngr.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, chatId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new GameStatistics(result.getInt("games_played"), result.getInt("wins"), result.getInt("losses"));
                }
                return new GameStatistics(0, 0, 0);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Не удалось получить статистику пользователя", exception);
        }
    }

    /** {@inheritDoc} */
    @Override
    public void recordGame(long chatId, boolean won) {
        String sql = "INSERT INTO game_statistics (chat_id, games_played, wins, losses) VALUES (?, 1, ?, ?) "
                + "ON CONFLICT (chat_id) DO UPDATE SET games_played = game_statistics.games_played + 1, "
                + "wins = game_statistics.wins + EXCLUDED.wins, "
                + "losses = game_statistics.losses + EXCLUDED.losses";
        try (Connection connection = databaseMngr.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, chatId);
            statement.setInt(2, won ? 1 : 0);
            statement.setInt(3, won ? 0 : 1);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Не удалось сохранить результат игры", exception);
        }
    }
}
