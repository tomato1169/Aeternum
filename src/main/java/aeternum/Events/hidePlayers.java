package aeternum.Events;

import aeternum.Aeternum;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class hidePlayers {

    public static void hide(Player player){
        for(Player p : Bukkit.getOnlinePlayers()){
            if(!player.getUniqueId().equals(p.getUniqueId()))
                player.hidePlayer(Aeternum.getInstance(), p);
        }
    }

    public static void hideEntity(Player player, Entity entity){
       for(Player p : Bukkit.getOnlinePlayers()){
           if(p != player){
               p.hideEntity(Aeternum.getInstance(), entity);
           }
       }
    }
}
