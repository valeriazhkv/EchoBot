package org.example;

import org.example.statistics.InMemoryStatisticsRepository;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Функциональные тесты учёта результатов в игровой логике. */
class BotLogicStatisticsTest {
    /** Проверяет, что победа записывается ровно один раз. */
    @Test
    void victoryIsRecorded() {
        List<String> secret = List.of("🍎", "🚀", "🐱", "🎸", "🌙");
        RandomProcess fixedRandom = new RandomProcess() {
            @Override
            public List<String> getShuffledArray() { return secret; }
        };
        InMemoryStatisticsRepository repository = new InMemoryStatisticsRepository();
        BotLogic logic = new BotLogic(fixedRandom, repository);
        logic.handleMessage(5L, 77L, "/play");
        assertTrue(logic.handleMessage(5L, 77L, String.join(" ", secret)).contains("Вы победили!"));
        assertEquals(1, repository.getStatistics(77L).getWins());
        assertEquals(1, repository.getStatistics(77L).getGamesPlayed());
    }

    /** Проверяет, что сдача считается поражением и сохраняет результат. */
    @Test
    void giveUpIsRecordedAsLoss() {
        InMemoryStatisticsRepository repository = new InMemoryStatisticsRepository();
        BotLogic logic = new BotLogic(new RandomProcess(), repository);
        logic.handleMessage(5L, 77L, "/play");
        assertTrue(logic.handleMessage(5L, 77L, "/giveup").contains("Вы сдались"));
        assertEquals(1, repository.getStatistics(77L).getLosses());
        assertEquals(1, repository.getStatistics(77L).getGamesPlayed());
    }

    /** Проверяет, что незавершённая игра не попадает в статистику. */
    @Test
    void unfinishedGameIsNotRecorded() {
        InMemoryStatisticsRepository repository = new InMemoryStatisticsRepository();
        BotLogic logic = new BotLogic(new RandomProcess(), repository);
        logic.handleMessage(5L, 77L, "/play");
        assertTrue(logic.handleMessage(5L, 77L, "/stats").contains("Игр: 0"));
    }

    /** Проверяет, что игры пользователей не влияют друг на друга. */
    @Test
    void gamesAreSeparatedByUserId() {
        List<String> secret = List.of("🍎", "🚀", "🐱", "🎸", "🌙");
        RandomProcess fixedRandom = new RandomProcess() {
            @Override
            public List<String> getShuffledArray() { return secret; }
        };
        InMemoryStatisticsRepository repository = new InMemoryStatisticsRepository();
        BotLogic logic = new BotLogic(fixedRandom, repository);
        logic.handleMessage(5L, 77L, "/play");
        logic.handleMessage(5L, 88L, "/play");
        logic.handleMessage(5L, 77L, "/giveup");
        assertTrue(logic.handleMessage(5L, 88L, "/stats").contains("Игр: 0"));
        assertTrue(logic.handleMessage(5L, 77L, "/stats").contains("Поражений: 1"));
    }
}
