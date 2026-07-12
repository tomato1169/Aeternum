package aeternum.Events;

import aeternum.inventories.PlayerInventories;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public class PlayerStastClick
{

    public static void onClickInventory(InventoryClickEvent event){
        Player p = (Player) event.getWhoClicked();
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());

        if(event.getView().getTitle().contains("§6Характеристики: ")){
            if(event.getClickedInventory() == event.getView().getTopInventory()){
                if(player.getSkillpoint() > 0){
                    switch (event.getSlot()){
                        case 0 -> player.setStrength(player.getStrength() + 1);
                        case 1 -> player.setAgility(player.getAgility()+ 1);
                        case 2 -> player.setIntelligence(player.getIntelligence() + 1);
                        case 3 -> player.setLuck(player.getLuck() + 1);
                    }
                    player.setSkillpoint(player.getSkillpoint() - 1);
                    p.openInventory(PlayerInventories.statsPlayer(p));
                }

            }
        }
    }
}
