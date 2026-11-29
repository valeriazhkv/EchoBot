package org.example.statistics;

/** Абстракция постоянного хранения статистики пользователей. */
public interface StatisticsRepository {
    /** @param chatId идентификатор пользователя Telegram @return статистика пользователя */
    GameStatistics getStatistics(long chatId);
    /** @param chatId идентификатор пользователя Telegram @param won true, если игра выиграна */
    void recordGame(long chatId, boolean won);
}
