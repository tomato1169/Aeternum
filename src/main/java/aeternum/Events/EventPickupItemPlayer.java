package aeternum.Events;

import aeternum.Aeternum;
import aeternum.items.getItemStat;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import aeternum.players.questsPlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.persistence.PersistentDataType;

public class EventPickupItemPlayer implements Listener {

    @EventHandler
    public void onPickup(EntityPickupItemEvent e){
        if(e.getEntity().getType() == EntityType.PLAYER){
            playerInfo player = PlayerManager.getInstance().getPlayer(e.getEntity().getName());
            int id = getItemStat.getItemStat(e.getItem().getItemStack(), "id", PersistentDataType.INTEGER);
            if(player.getIdItemsForQuests() != null && player.getIdItemsForQuests().contains(id)){
                Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> questsPlayer.isCompleted(player), 5L);
            }
        }
    }
}
