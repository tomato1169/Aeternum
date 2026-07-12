package aeternum.enums;

import aeternum.items.RPGItem;
import aeternum.items.RPGItemContainer;
import lombok.Getter;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class DungeonDrop {
    @Getter
    private final int id;
    @Getter
    private final int maxAmount;
    private final double chanceEasy;

    private final double chanceMedium;

    private final double chanceHard;

    private static final Map<Integer, List<DungeonDrop>> DROPS = new HashMap<>();

    public DungeonDrop(int id, int maxAmount, double chance, double chanceMedium, double chanceHard) {
        this.id = id;
        this.maxAmount = maxAmount;
        this.chanceEasy = chance;
        this.chanceMedium = chanceMedium;
        this.chanceHard = chanceHard;
    }

    public double getChance(Difficulty difficulty) {
        switch (difficulty){
            case MEDIUM -> {
                return  chanceMedium;
            }
            case HARD -> {
                return this.chanceHard;
            }
            case EASY -> {
                return this.chanceEasy;
            }
        }
        return 0;
    }

    public int getRandomAmount() {

        if (maxAmount <= 1) {
            return 1;
        }
        return new Random().nextInt(1, maxAmount);
    }

    public boolean shouldDrop(Difficulty difficulty) {
        return Math.random() < getChance(difficulty);
    }

    public static List<DungeonDrop> getDrops(RaidType raid) {
        return DROPS.getOrDefault(raid.getId(), Collections.emptyList());
    }

    public static void registerDrop(RaidType raid, DungeonDrop drop) {
        DROPS.computeIfAbsent(raid.getId(), k -> new ArrayList<>()).add(drop);
    }

    public static void registerAllDrops(int id, List<DungeonDrop> drops) {
        DROPS.put(id, new ArrayList<>(drops));
    }

    static {
        registerAllDrops(1, Arrays.asList(
                new DungeonDrop(1, 5, 0.5, 0.7, 0.7),
                new DungeonDrop(6, 1, 0.1, 0.2, 0.2),
                new DungeonDrop(35, 1, 0.2, 0.3, 0.3),
                new DungeonDrop(36, 1, 0.2, 0.3, 0.3),
                new DungeonDrop(37, 1, 0.2, 0.3, 0.3),
                new DungeonDrop(38, 1, 0.2, 0.3, 0.3),
                new DungeonDrop(39, 1, 0.2, 0.3, 0.3),
                new DungeonDrop(40, 1, 0.2, 0.3, 0.3),
                new DungeonDrop(41, 1, 0.2, 0.3, 0.3),

                new DungeonDrop(42, 1, 0.1, 0.25, 0.4),
                new DungeonDrop(43, 1, 0.1, 0.25, 0.4),
                new DungeonDrop(44, 1, 0.1, 0.25, 0.4),

                new DungeonDrop(45, 1, 0.0, 0.03, 0.07),
                new DungeonDrop(46, 1, 0.0, 0.03, 0.07),
                new DungeonDrop(47, 1, 0.0, 0.03, 0.07),
                new DungeonDrop(48, 1, 0.0, 0.03, 0)


        ));
        registerAllDrops(2, Arrays.asList(
                new DungeonDrop(1, 10,0.3,0.6,0.6),
                new DungeonDrop(6, 1,0.15,0.25, 0.40),
                new DungeonDrop(10, 1,0.05,0.15,0.2),
                new DungeonDrop(14,1,0.05,0.15,0.2),
                new DungeonDrop(16,1,0.05,0.15,0.2),
                new DungeonDrop(19,1,0.05,0.15,0.2),
                new DungeonDrop(25,1,0.05,0.15,0.2),
                new DungeonDrop(28,1,0.05,0.15,0.2),
                new DungeonDrop(29,1,0.05,0.15,0.2),
                new DungeonDrop(31,1,0.05,0.15,0.2),
                new DungeonDrop(34,1,0,0.05,0.1),
                new DungeonDrop(49,1,0.15,0.25,0.3),
                new DungeonDrop(50,1,0.15,0.25,0.3),
                new DungeonDrop(51,1,0.15,0.25,0.3),
                new DungeonDrop(52,1,0.15,0.25,0.3),
                new DungeonDrop(53,1,0.15,0.25,0.3),
                new DungeonDrop(54,1,0.15,0.25,0.3),
                new DungeonDrop(61,1,0,0.1,0.15),
                new DungeonDrop(62,1,0,0.1,0.15),
                new DungeonDrop(63,1,0,0.1,0.15),
                new DungeonDrop(64,1,0,0.1,0.15),
                new DungeonDrop(65,1,0,0.1,0.15),
                new DungeonDrop(66,1,0,0.1,0.15),

                new DungeonDrop(69,1,0,0.01,0.05),
                new DungeonDrop(56,1,0,0.01,0.1),
                new DungeonDrop(57,1,0,0.01,0.1),
                new DungeonDrop(58,1,0,0.01,0.1),
                new DungeonDrop(59,1,0,0.01,0.1),
                new DungeonDrop(60,1,0,0.01,0.1)

        ));

        registerAllDrops(3, IntStream.rangeClosed(0, 98)
                .mapToObj(i -> new DungeonDrop(i, 2, 0.5, 0.5, 0.5))
                .collect(Collectors.toList()));

    }
}