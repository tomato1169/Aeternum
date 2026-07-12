package aeternum.enums;

import aeternum.items.RPGItemContainer;
import aeternum.items.RPGItemFORMobs;
import aeternum.mobs.RPGMobContainer;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public enum stages
{
    chickens(1, 1, Arrays.asList(RPGMobContainer.getTemplate(1).getName() + " x5"), Arrays.asList()),
    bulls(1,2, Arrays.asList("§4" + RPGMobContainer.getTemplate(2).getName() + " x5 ", RPGMobContainer.getTemplate(3).getName() + " x3"), Arrays.asList()),
    cock_boss(1,3,Arrays.asList(RPGMobContainer.getTemplate(4).getName() + " x2"), Arrays.asList());

    private int raid;
    private int stage;
    private List<String> mobs;
    private List<String> drop;
    stages(int raid, int stage, List<String> mobs, List<String> drop) {
        this.raid = raid;
        this.stage = stage;
        this.mobs = mobs;
        this.drop = drop;
    }

    public static List<String> fullInfo(int raid){
        List<String> lore = new ArrayList<>();
        List<stages> forestStages = getStagesForDungeon(raid);

        for (stages stage : forestStages){
            lore.add(stage.getMobs().toString());
            lore.add("");
        }
        return lore;
    }

    public static List<stages> getStagesForDungeon(int dungeonId) {
        return Arrays.stream(values())
                .filter(stage -> stage.raid == dungeonId)
                .sorted(Comparator.comparingInt(stages::getStage))
                .collect(Collectors.toList());
    }
}
