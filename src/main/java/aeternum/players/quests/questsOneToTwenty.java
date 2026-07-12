package aeternum.players.quests;

import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import org.bukkit.entity.Player;

public class questsOneToTwenty
{
    public static void onQuestes(Player p, int quest){
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());

        switch (quest){
            case 1 -> {

            }
            case 2 -> {

            }
        }
    }
}
