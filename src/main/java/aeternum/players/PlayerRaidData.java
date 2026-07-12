package aeternum.players;

import aeternum.enums.Difficulty;
import aeternum.enums.RaidType;
import com.google.gson.Gson;
import lombok.Data;
import org.bukkit.Bukkit;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Data
public class PlayerRaidData {

    private Map<RaidType, ActiveRaidProgress> activeRaids = new HashMap<>();

    @Data
    public static class ActiveRaidProgress {
        private Difficulty highestUnlocked = Difficulty.EASY;
        private String lastDailyDate;
        private int currentStreak = 0;
        private int totalCompletions = 0;
        private int seconds = 0;



        public ActiveRaidProgress() {}

        public ActiveRaidProgress(Difficulty startingDifficulty) {
            this.highestUnlocked = startingDifficulty;
        }
    }


    public ActiveRaidProgress getOrCreateProgress(RaidType raid) {

        return activeRaids.computeIfAbsent(raid, k ->
                new ActiveRaidProgress(Difficulty.EASY));

    }


    public boolean shouldStoreRaid(RaidType raid, playerInfo player) {
        ActiveRaidProgress progress = activeRaids.get(raid);
        if (progress == null) return false;

        boolean hasProgress = progress.getTotalCompletions() > 0 ||
                progress.getCurrentStreak() > 0 ;

        boolean isRelevantLevel = player.getLevel() >= raid.getMinRecommendedLevel() &&
                player.getLevel() <= raid.getMaxRecommendedLevel() + 5; // +5 запас

        return hasProgress || isRelevantLevel;
    }

    public void cleanupOldRaids(playerInfo player) {
        Iterator<Map.Entry<RaidType, ActiveRaidProgress>> iterator =
                activeRaids.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<RaidType, ActiveRaidProgress> entry = iterator.next();
            RaidType raid = entry.getKey();

            if (!shouldStoreRaid(raid, player)) {
                iterator.remove();
            }
        }
    }

    public void onRaidComplete(Raids raid,
                               boolean success, int second) {
        ActiveRaidProgress progress = getOrCreateProgress(raid.getType());
        Difficulty difficulty = raid.getType().getDifficulty();
        if (success) {
            if (difficulty.ordinal() > progress.getHighestUnlocked().ordinal()) {
                progress.setHighestUnlocked(difficulty);
            }

            progress.setTotalCompletions(progress.getTotalCompletions() + 1);
            progress.setSeconds(second);

            if (difficulty == progress.getHighestUnlocked()) {
                updateDailyStreak(progress);
            }
        }
    }


    private void updateDailyStreak(ActiveRaidProgress progress) {
        String today = DateUtils.getGameDay();
        String lastDate = progress.getLastDailyDate();

        if (lastDate == null) {
            progress.setCurrentStreak(1);
        } else if (DateUtils.isConsecutiveDay(lastDate, today)) {
            progress.setCurrentStreak(progress.getCurrentStreak() + 1);
        } else if (!lastDate.equals(today)) {
            progress.setCurrentStreak(1);
        }

        progress.setLastDailyDate(today);
    }

    public boolean canClaimDaily(RaidType raid, Difficulty difficulty) {
        ActiveRaidProgress progress = activeRaids.get(raid);
        if (progress == null) return true;

        if (difficulty != progress.getHighestUnlocked()) {
            return false;
        }

        String today = DateUtils.getGameDay();
        return !today.equals(progress.getLastDailyDate());
    }


    public double getStreakMultiplier(RaidType raid) {
        ActiveRaidProgress progress = activeRaids.get(raid);
        if (progress == null) return 1.0;

        int streak = progress.getCurrentStreak();
        double multiplier = 1.0;

        if (streak >= 7) multiplier = 2.0;      // Неделя подряд
        else if (streak >= 30) multiplier = 3.0; // Месяц подряд
        else multiplier = 1.0 + (streak * 0.05); // +5% за каждый день

        return multiplier;
    }

    public String toJson() {
        Map<String, Object> jsonMap = new HashMap<>();
        Map<String, Object> raidsJson = new HashMap<>();

        for (Map.Entry<RaidType, ActiveRaidProgress> entry : activeRaids.entrySet()) {
            ActiveRaidProgress progress = entry.getValue();

            Map<String, Object> progressJson = new HashMap<>();
            progressJson.put("difficulty", progress.getHighestUnlocked().name());
            progressJson.put("lastDaily", progress.getLastDailyDate());
            progressJson.put("streak", progress.getCurrentStreak());
            progressJson.put("total", progress.getTotalCompletions());
            progressJson.put("totalTime", progress.getSeconds());

            raidsJson.put(entry.getKey().name(), progressJson);
        }

        jsonMap.put("activeRaids", raidsJson);
        jsonMap.put("version", 1);
        jsonMap.put("lastCleanup", DateUtils.getGameDay());

        return new Gson().toJson(jsonMap);
    }

    public static PlayerRaidData fromJson(String json) {
        PlayerRaidData data = new PlayerRaidData();

        if (json == null || json.isEmpty() || json.equals("{}")) {
            return data;
        }

        try {
            Map<String, Object> jsonMap = new Gson().fromJson(json, Map.class);
            Map<String, Object> raidsJson = (Map<String, Object>) jsonMap.get("activeRaids");

            if (raidsJson != null) {
                for (Map.Entry<String, Object> entry : raidsJson.entrySet()) {
                    try {
                        RaidType raidType = RaidType.valueOf(entry.getKey());
                        Map<String, Object> progressJson = (Map<String, Object>) entry.getValue();

                        ActiveRaidProgress progress = new ActiveRaidProgress();
                        progress.setHighestUnlocked(Difficulty.valueOf(
                                (String) progressJson.getOrDefault("difficulty", "EASY")));
                        progress.setLastDailyDate((String) progressJson.get("lastDaily"));

                        progress.setCurrentStreak(getIntValue(progressJson, "streak"));
                        progress.setTotalCompletions(getIntValue(progressJson, "total"));


                        data.activeRaids.put(raidType, progress);
                    } catch (Exception e) {
                        Bukkit.getLogger().warning("Ошибка загрузки рейда " + entry.getKey() + ": " + e.getMessage());
                    }
                }
            }
        } catch (Exception ignored) {

        }

        return data;
    }

    private static int getIntValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return 0;
        if (value instanceof Double) return ((Double) value).intValue();
        if (value instanceof Integer) return (Integer) value;
        return 0;
    }


    public boolean isDifficultyUnlocked(RaidType raid, Difficulty difficulty) {
        ActiveRaidProgress progress = activeRaids.get(raid);
        if (progress == null) return difficulty == Difficulty.EASY;
        return difficulty.ordinal() <= progress.getHighestUnlocked().ordinal();
    }


    public Difficulty getNextLockedDifficulty(RaidType raid) {
        ActiveRaidProgress progress = activeRaids.get(raid);
        Difficulty current = progress != null ? progress.getHighestUnlocked() : Difficulty.EASY;

        Difficulty[] allDifficulties = Difficulty.values();
        int nextIndex = current.ordinal() + 1;

        return nextIndex < allDifficulties.length ? allDifficulties[nextIndex] : null;
    }
}