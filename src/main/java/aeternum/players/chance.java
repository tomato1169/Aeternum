package aeternum.players;

import org.bukkit.Bukkit;

public class chance {
    private static final int[][] SUCCESS_CHANCES = new int[][] { { 40, 55, 100, 100 }, { 25, 35, 85, 100 }, { 20, 35, 70, 100 }, { 15, 30, 55, 95 }, { 10, 25, 40, 90 }, { 5, 20, 35, 80 }, { 1, 10, 30, 65 }, { 0, 1, 20, 50 }, { 0, 0, 15, 35 }, { 0, 0, 5, 20 } };

    public static int calculateSuccessChance(int enchantmentLevel, int[] usedStones) {
        int i = 0;
        Bukkit.broadcastMessage("Шанс: " + i);
        for (int stone : usedStones) {
            if(stone != -1){
                i += SUCCESS_CHANCES[enchantmentLevel][stone];
            }
        }
        if (i > 100)
            i = 100;
        return i;
    }
}