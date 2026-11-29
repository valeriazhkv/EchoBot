package org.example.statistics;

/** Неизменяемая статистика завершённых игр одного пользователя. */
public class GameStatistics {
    /** Общее количество завершённых игр. */
    private final int gamesPlayed;
    /** Количество выигранных игр. */
    private final int wins;
    /** Количество проигранных игр, включая сдачу. */
    private final int losses;

    /**
     * Создаёт статистику и проверяет согласованность счётчиков.
     * @param gamesPlayed число завершённых игр
     * @param wins число побед
     * @param losses число поражений
     */
    public GameStatistics(int gamesPlayed, int wins, int losses) {
        if (gamesPlayed < 0 || wins < 0 || losses < 0 || wins + losses != gamesPlayed) {
            throw new IllegalArgumentException("Некорректные значения статистики");
        }
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
        this.losses = losses;
    }

    /** @return количество завершённых игр */
    public int getGamesPlayed() { return gamesPlayed; }
    /** @return количество побед */
    public int getWins() { return wins; }
    /** @return количество поражений */
    public int getLosses() { return losses; }

    /** @return процент побед, округлённый до целого */
    public int getWinPercentage() {
        return gamesPlayed == 0 ? 0 : (int) Math.round(wins * 100.0 / gamesPlayed);
    }

    /** @return статистика с добавленной победой */
    public GameStatistics withWin() { return new GameStatistics(gamesPlayed + 1, wins + 1, losses); }
    /** @return статистика с добавленным поражением */
    public GameStatistics withLoss() { return new GameStatistics(gamesPlayed + 1, wins, losses + 1); }

    /** @return статистика в формате ответа Telegram */
    public String toDisplayText() {
        return "Игр: " + gamesPlayed + "\n\nПобед: " + wins
                + "\n\nПоражений: " + losses + "\n\nПроцент побед: " + getWinPercentage() + "%";
    }
}