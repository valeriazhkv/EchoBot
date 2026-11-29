package org.example.statistics;

import java.util.HashMap;
import java.util.Map;

/** Хранилище статистики в памяти, предназначенное для модульных тестов. */
public class InMemoryStatisticsRepository implements StatisticsRepository {
    /** Статистика по идентификаторам пользователей. */
    private final Map<Long, GameStatistics> statisticsByUser = new HashMap<>();

    /** {@inheritDoc} */
    @Override
    public GameStatistics getStatistics(long chatId) {
        return statisticsByUser.getOrDefault(chatId, new GameStatistics(0, 0, 0));
    }

    /** {@inheritDoc} */
    @Override
    public void recordGame(long chatId, boolean won) {
        GameStatistics current = getStatistics(chatId);
        statisticsByUser.put(chatId, won ? current.withWin() : current.withLoss());
    }
}
