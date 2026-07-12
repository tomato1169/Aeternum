package aeternum.Events;

import aeternum.Aeternum;
import aeternum.inventories.raidInventory;
import aeternum.mob.RPGHuman;
import aeternum.mobs.MobManager;
import aeternum.players.PlayerManager;
import aeternum.players.RaidManager;
import aeternum.players.Raids;
import aeternum.players.trainingstage;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.persistence.PersistentDataType;

public class rightClickNPCSEvent implements Listener {

    @EventHandler
    public void onClick(PlayerInteractEntityEvent e){
        Player p = e.getPlayer();
        if(RaidManager.getRaidByPlayer(p) != null){
            Raids raids = RaidManager.getRaidByPlayer(p);
            if(raids.getNpc() != null && e.getRightClicked().getUniqueId() == raids.getNpc().getUniqueId()){
                if(!raids.isLoadStage()){
                    RaidManager.checkStageCompletion(raids);
                    return;
                }
            }
        }
            switch (e.getRightClicked().getPersistentDataContainer().get(new NamespacedKey(Aeternum.getInstance(), "name"), PersistentDataType.STRING)){
                case "§6Тренер" -> e.getPlayer().openInventory(trainingstage.talkNPC(p));
                case "§6Провожатый"-> {
                    return;
                }
                default -> throw new IllegalStateException("Unexpected value: " + e.getRightClicked().getCustomName());
            }

    }
}
