package aeternum.players;

import aeternum.Aeternum;
import org.bukkit.entity.Player;

import java.io.UnsupportedEncodingException;
import java.util.BitSet;

public class Levels
{

    public static long getXpToNextLevel(playerInfo p) {

        int level = p.getLevel();
        switch (Aeternum.getInstance().getPatch()){
            case 1:
                if (level > 19) return -1L;
                break;
            case 2:
                if (level > 29) return -1L;
                break;
            case 3:
                if (level > 39) return -1L;
                break;
            case 4:
                if (level > 49) return -1L;
                break;
        }
        return (long) (50 * Math.pow(level, 2) + 20L * level + 30);
    }


    public static int getHealthForLevel(int level) {
        int health = 0;
        int lvl = level;
        for (int lvlp = 2; lvlp <= level; lvlp++) {
            health += getHealthForLevelPlus(lvl);
            lvl--;
        }
        return health;
    }

    public static int getHealthForLevelPlus(int level) {
        if (level < 10)
            return 2;
        if (level < 15)
            return 4;
        if (level < 20)
            return 7;
        if (level < 25)
            return 10;
        if (level < 30)
            return 25;
        if (level < 35)
            return 40;
        if (level < 40)
            return 60;
        if (level < 45)
            return 75;
        return 100;
    }
}