package aeternum.inventories;

import aeternum.Quests.QuestBuilder;
import aeternum.Quests.QuestsContainer;
import aeternum.enums.RaidType;
import aeternum.items.RPGItemContainer;
import aeternum.mobs.MobManager;
import aeternum.mobs.RPGMobContainer;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.List;

public class questsInventory {

    public static Inventory allQuestsInventory(Player p){
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());
        int slot = 0;
        InventoryBuilder builder = new InventoryBuilder().size(54).title("Задания");
        for(int i = 1; i <= player.getQuests().size(); i++){
            if(player.getQuests().get(i) == 2){
                builder.customItem(slot, Material.ENCHANTED_BOOK, "§e" + QuestsContainer.getTemplate(i).getName(), List.of("", "§6Задание выполнено!"), null);
                slot++;
            }
            if(player.getQuests().get(i) == 1){
                List<String> lore = new ArrayList<>();
                if(!QuestBuilder.quests.get(i).getMobs().isEmpty()){
                    lore.add("");
                    QuestBuilder.quests.get(i).getMobs().forEach((key, value) -> lore.add("§7- Необходимо убить: §4" + RPGMobContainer.getTemplate(key).getName() + " x" + value));
                }
                if(!QuestBuilder.quests.get(i).getItems().isEmpty()){
                    lore.add("");
                    QuestBuilder.quests.get(i).getItems().forEach((key, value) -> lore.add("§7- Необходимо собрать: §e" + RPGItemContainer.getTemplate(key).getName() + " x" + value));
                }
                if(!QuestBuilder.quests.get(i).getRaidCompleted().isEmpty()){
                    lore.add("");
                    QuestBuilder.quests.get(i).getRaidCompleted().forEach((key, value) -> lore.add("§7- Необходимо пройти: §6" + key.getDisplayName() + " x" + value));
                }
                builder.customItem(slot, Material.WRITTEN_BOOK, "§b" + QuestsContainer.getTemplate(i).getName(), lore, null);
                slot++;
            }
            if(player.getQuests().get(i) == 0){
                builder.customItem(slot, Material.BOOK, "§6" + QuestsContainer.getTemplate(i).getName(), List.of("", "§eЭто квест можно получить, выполняя действия в мире"), null);
                slot++;
            }
            if(player.getQuests().get(i) == 3){
                builder.customItem(slot, Material.BOOK, "§4" + QuestsContainer.getTemplate(i).getName(), List.of("", "§4Данный квест недоступен! " + QuestBuilder.quests.get(i).getLockReason(player)), null);
                slot++;
            }
        }
        return builder.buildForPlayer(p);
    }
}
