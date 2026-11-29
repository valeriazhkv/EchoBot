package org.example;

import org.example.statistics.InMemoryStatisticsRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.util.List;

/**
 * Функциональные тесты учёта результатов в игровой логике.
 */
class BotLogicStatisticsTest {

    /**
     * Проверяет, что победа записывается ровно один раз.
     */
    @Test
    void victoryIsRecorded() {
        List<String> secret =
                List.of("🍎", "🚀", "🐱", "🎸", "🌙");

        RandomProcess fixedRandom = new RandomProcess() {
            @Override
            public List<String> getShuffledArray() {return secret;}
        };

        InMemoryStatisticsRepository repository = new InMemoryStatisticsRepository();
        BotLogic logic = new BotLogic(fixedRandom, repository);
        logic.handleMessage(77L, "/play");

        String response = logic.handleMessage(77L, String.join(" ", secret));

        Assertions.assertTrue(response.contains("Вы победили!"));
        Assertions.assertEquals(1,
                repository.getStatistics(77L).getWins());
        Assertions.assertEquals(1,
                repository.getStatistics(77L).getGamesPlayed());
    }

    /**
     * Проверяет, что сдача считается поражением.
     */
    @Test
    void giveUpIsRecordedAsLoss() {
        InMemoryStatisticsRepository repository =
                new InMemoryStatisticsRepository();

        BotLogic logic =
                new BotLogic(new RandomProcess(), repository);

        logic.handleMessage(77L, "/play");

        String response =
                logic.handleMessage(77L, "/giveup");

        Assertions.assertTrue(response.contains("Вы сдались"));
        Assertions.assertEquals(1,
                repository.getStatistics(77L).getLosses());
        Assertions.assertEquals(1,
                repository.getStatistics(77L).getGamesPlayed());
    }

    /**
     * Проверяет, что незавершённая игра не попадает в статистику.
     */
    @Test
    void unfinishedGameIsNotRecorded() {
        InMemoryStatisticsRepository repository =
                new InMemoryStatisticsRepository();

        BotLogic logic =
                new BotLogic(new RandomProcess(), repository);

        logic.handleMessage(77L, "/play");

        String response = logic.handleMessage(77L, "/stats");

        Assertions.assertTrue(response.contains("Игр сыграно: 0"));
        Assertions.assertTrue(response.contains("Выиграно: 0"));
        Assertions.assertTrue(response.contains("Проиграно: 0"));
        Assertions.assertTrue(response.contains("Процент побед: 0.00%"));

        Assertions.assertEquals(0,
                repository.getStatistics(77L).getGamesPlayed());
    }

    /**
     * Проверяет, что статистика разных чатов не смешивается.
     */
    @Test
    void gamesAreSeparatedByChatId() {
        List<String> secret =
                List.of("🍎", "🚀", "🐱", "🎸", "🌙");

        RandomProcess fixedRandom = new RandomProcess() {
            @Override
            public List<String> getShuffledArray() {
                return secret;
            }
        };

        InMemoryStatisticsRepository repository =
                new InMemoryStatisticsRepository();

        BotLogic logic = new BotLogic(fixedRandom, repository);

        logic.handleMessage(77L, "/play");
        logic.handleMessage(88L, "/play");

        logic.handleMessage(77L, "/giveup");

        String firstChatStats = logic.handleMessage(77L, "/stats");
        String secondChatStats = logic.handleMessage(88L, "/stats");

        Assertions.assertTrue(firstChatStats.contains("Проиграно: 1"));
        Assertions.assertTrue(firstChatStats.contains("Игр сыграно: 1"));

        Assertions.assertTrue(secondChatStats.contains("Проиграно: 0"));
        Assertions.assertTrue(secondChatStats.contains("Игр сыграно: 0"));
    }
}
