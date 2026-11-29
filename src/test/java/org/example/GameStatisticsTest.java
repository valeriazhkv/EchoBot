package org.example;

import org.example.statistics.GameStatistics;
import org.example.statistics.InMemoryStatisticsRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Проверки модели и сценариев накопления статистики. */
class GameStatisticsTest {
    /** Проверяет нулевую статистику нового пользователя. */
    @Test
    void newUserHasZeroStatistics() {
        GameStatistics statistics = new InMemoryStatisticsRepository().getStatistics(100L);
        assertEquals(0, statistics.getGamesPlayed());
        assertEquals(0, statistics.getWins());
        assertEquals(0, statistics.getLosses());
        assertEquals(0, statistics.getWinPercentage());
    }

    /** Проверяет подсчёт побед, поражений и округление процента. */
    @Test
    void calculatesWinPercentage() {
        InMemoryStatisticsRepository repository = new InMemoryStatisticsRepository();
        for (int i = 0; i < 7; i++) repository.recordGame(1L, true);
        for (int i = 0; i < 4; i++) repository.recordGame(1L, false);
        GameStatistics statistics = repository.getStatistics(1L);
        assertEquals(11, statistics.getGamesPlayed());
        assertEquals(7, statistics.getWins());
        assertEquals(4, statistics.getLosses());
        assertEquals(64, statistics.getWinPercentage());
    }

    /** Проверяет изоляцию статистики разных пользователей. */
    @Test
    void usersHaveIndependentStatistics() {
        InMemoryStatisticsRepository repository = new InMemoryStatisticsRepository();
        repository.recordGame(10L, true);
        repository.recordGame(20L, false);
        assertEquals(1, repository.getStatistics(10L).getWins());
        assertEquals(0, repository.getStatistics(10L).getLosses());
        assertEquals(0, repository.getStatistics(20L).getWins());
        assertEquals(1, repository.getStatistics(20L).getLosses());
    }

    /** Проверяет запрет несогласованных счётчиков. */
    @Test
    void rejectsInvalidCounters() {
        assertThrows(IllegalArgumentException.class, () -> new GameStatistics(2, 1, 0));
    }
}