
package org.example;

import org.example.statistics.GameStatistics;
import org.example.statistics.InMemoryStatisticsRepository;
import org.example.statistics.StatisticsRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Логика бота с игрой.
 * Класс обрабатывает входящие сообщения, хранит состояние активных игр
 * для каждого чата и взаимодействует с RandomProcess для генерации
 * и проверки загаданного порядка эмодзи.
 * Также класс отвечает за учёт статистики завершённых игр.
 */
public class BotLogic {

    /**
     * Генератор случайного порядка эмодзи.
     */
    private final RandomProcess randomProcess;

    /**
     * Хранилище статистики игр.
     */
    private final StatisticsRepository statisticsRepository;

    /**
     * Активные игры по идентификатору чата.
     * Ключ — chatId, значение — загаданный порядок эмодзи.
     */
    private final Map<Long, List<String>> activeGames = new HashMap<>();

    /**
     * Создаёт логику бота со стандартным генератором
     * и хранилищем статистики в памяти.
     */
    public BotLogic() {
        this(new RandomProcess(), new InMemoryStatisticsRepository());
    }

    /**
     * Создаёт логику бота с указанным генератором
     * и хранилищем статистики в памяти.
     *
     * @param randomProcess генератор эмодзи
     */
    public BotLogic(RandomProcess randomProcess) {
        this(randomProcess, new InMemoryStatisticsRepository());
    }

    /**
     * Создаёт логику бота с указанным генератором
     * и хранилищем статистики.
     *
     * @param randomProcess генератор эмодзи
     * @param statisticsRepository хранилище статистики
     */
    public BotLogic(RandomProcess randomProcess,
                    StatisticsRepository statisticsRepository) {
        this.randomProcess = randomProcess;
        this.statisticsRepository = statisticsRepository;
    }

    /**
     * Обрабатывает входящее сообщение и возвращает текстовый ответ.
     *
     * @param chatId идентификатор чата
     * @param text входящее сообщение
     * @return ответ бота
     */
    public String handleMessage(long chatId, String text) {

        if (text == null || text.isBlank()) {
            return "Получено пустое сообщение. Пожалуйста, введите текст.";
        }

        String trimmed = text.trim();

        if (trimmed.equals("/start")) {
            return "Здравствуйте! Это эмодзи бот. Вам нужно угадать правильный порядок эмодзи. Используйте /help чтобы увидеть список команд.";
        }

        if (trimmed.equals("/help")) {
            return "Доступные команды:\n"
                    + "/start — Запустить бота\n"
                    + "/help — Показать список команд\n"
                    + "/play — Начать игру\n"
                    + "/giveup — Сдаться и увидеть правильный порядок\n"
                    + "/stats — Показать статистику игр";
        }

        if (trimmed.equals("/stats")) {
            GameStatistics statistics =
                    statisticsRepository.getStatistics(chatId);

            int gamesPlayed = statistics.getGamesPlayed();
            int wins = statistics.getWins();
            int losses = statistics.getLosses();

            double winRate = gamesPlayed == 0
                    ? 0.0
                    : (double) wins / gamesPlayed * 100;

            return "Игр сыграно: " + gamesPlayed + "\n"
                    + "Выиграно: " + wins + "\n"
                    + "Проиграно: " + losses + "\n"
                    + "Процент побед: "
                    + String.format(java.util.Locale.US, "%.2f", winRate)
                    + "%";
        }

        if (trimmed.equals("/play")) {

            if (activeGames.containsKey(chatId)) {
                return "Игра уже идёт. Присылайте ответ или сдавайтесь: /giveup";
            }

            List<String> emojiSecret = randomProcess.getShuffledArray();
            activeGames.put(chatId, emojiSecret);

            return "Набор: 🍎 🚀 🐱 🎸 🌙"
                    + "\nЯ загадал их порядок. Пришлите все пять эмодзи "
                    + "в том порядке, который считаете верным.";
        }

        if (trimmed.equals("/giveup")) {

            if (!activeGames.containsKey(chatId)) {
                return "Игра не начата. Начните новую: /play";
            }

            List<String> emojiSecret = activeGames.remove(chatId);

            String formattedEmoji = String.join(" ", emojiSecret);

            statisticsRepository.recordGame(chatId, false);

            return "Вы сдались. Загаданный порядок: "
                    + formattedEmoji + "\nНовая игра: /play";
        }

        if (!activeGames.containsKey(chatId)) {
            return "Игра не начата. Начните новую: /play";
        }

        List<String> emojiSecret = activeGames.get(chatId);

        String validationResult =
                randomProcess.validateOrder(trimmed, emojiSecret);

        if (validationResult.contains("Вы победили!")) {
            activeGames.remove(chatId);
            statisticsRepository.recordGame(chatId, true);
        }

        return validationResult;
    }
}
