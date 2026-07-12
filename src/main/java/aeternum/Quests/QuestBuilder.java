package aeternum.Quests;

import aeternum.enums.RaidType;
import aeternum.inventories.raidInventory;
import aeternum.players.playerInfo;
import aeternum.players.questsPlayer;
import lombok.Getter;
import org.bukkit.Location;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Getter
public class QuestBuilder
{

    private int id;

    private int type;

    private int requiredLvl;

    private int questNext;


    private int requiredQuest;

    private Map<Integer, Integer> items = new HashMap<>();

    private Map<Integer, Integer> mobs = new HashMap<>();

    private int xp;

    private String lore;

    private Map<RaidType, Integer> raidCompleted = new HashMap<>();

    private String tp;

    private String name;

    private Map<Integer, Integer> reward = new HashMap<>();


    public static Map<Integer, QuestBuilder> quests = new HashMap<>();

    private int idCollection;

    private String scripttocomplete;


    public QuestBuilder(int id){
        QuestsContainer questsContainer = QuestsContainer.getTemplate(id);
        this.id = id;
        this.name = questsContainer.getName();
        this.type = questsContainer.getType();
        this.lore = questsContainer.getLore();
        this.requiredLvl = questsContainer.getRLevel();
        this.requiredQuest = questsContainer.getRQuest();
        this.mobs = give(questsContainer.getMobs());
        this.questNext = questsContainer.getNextQuest();
        this.items = give(questsContainer.getItems());
        this.raidCompleted = giveRaid(questsContainer.getRaid());
        this.idCollection = questsContainer.getIdCollection();
        this.xp = questsContainer.getXp();
        this.reward = give(questsContainer.getReward());
        quests.put(id, this);
    }

    private Map<RaidType, Integer> giveRaid(String value){
        if (value == null || value.isEmpty()) {
            return new HashMap<>();
        }
        return Arrays.stream(value.split(";"))
                .map(pair -> pair.split(" "))
                .filter(parts -> parts.length == 2)
                .collect(Collectors.toMap(
                        parts -> RaidType.valueOf(String.valueOf(parts[0])),
                        parts -> Integer.parseInt(parts[1]),
                        (existing, replacement) -> replacement
                ));
    }

    private Map<Integer, Integer> give(String input) {
        if (input == null || input.isEmpty()) {
            return new HashMap<>();
        }
        return Arrays.stream(input.split(";"))
                .map(pair -> pair.split(" "))
                .filter(parts -> parts.length == 2)
                .collect(Collectors.toMap(
                        parts -> Integer.parseInt(parts[0]),
                        parts -> Integer.parseInt(parts[1]),
                        (existing, replacement) -> replacement
                ));
    }

    public int getMobAmount(int id) {
        return this.mobs != null ?
                this.mobs.getOrDefault(id, 0) :
                0;
    }


    public boolean isLocked(playerInfo player) {
        if(player != null){
            boolean lockedByLevel = player.getLevel() < this.requiredLvl;
            boolean lockedByQuest = this.requiredQuest > 0 && !questsPlayer.isQuestCompleted(player, this.requiredQuest);
            return lockedByLevel || lockedByQuest;
        }
        return false;
    }

    public boolean checkMobs(playerInfo player){
        return this.mobs.entrySet().stream()
                .allMatch(questEntry -> {
                    int mobId = questEntry.getKey();
                    int requiredCount = questEntry.getValue();
                    int killedCount = player.getKilledMobs().get(mobId);
                    return killedCount >= requiredCount;
                });
    }

    public String getLockReason(playerInfo player) {
        if (player.getLevel() < this.requiredLvl) {
            return "§4§lТребуется уровень: " + this.requiredLvl;
        }

        if (this.requiredQuest > 0 && !questsPlayer.isQuestCompleted(player, this.requiredQuest)) {
            return "§4§lТребуется завершить квест: " + this.requiredQuest;
        }
        return "Доступно";
    }

}
