package aeternum.Events;

import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import aeternum.players.questsPlayer;
import aeternum.players.trainingstage;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;

import javax.swing.plaf.basic.BasicButtonUI;
import java.util.Arrays;

public class inventoryClosePlayer implements Listener {

    @EventHandler
    public void onClose(InventoryCloseEvent e){
        Player p = (Player) e.getPlayer();
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());
        if(player == null){
            return;
        }
        if (PlainTextComponentSerializer.plainText().serialize(e.getView().title()).equals("Улучшение")){
           Arrays.stream(e.getView().getTopInventory().getContents())
                    .filter(item -> item != null &&
                            item.getType() != Material.AIR &&
                            (item.getType() != Material.EMERALD_BLOCK && item.getType() != Material.GRAY_STAINED_GLASS_PANE))
                    .forEach(item -> p.getInventory().addItem(item).values().forEach(drop ->
                            p.getWorld().dropItem(p.getLocation(), drop)));
            player.setStoneSlot(0);
            Arrays.fill(player.getStones(), -1);
        }
        if(e.getReason() == InventoryCloseEvent.Reason.PLAYER){
            if(PlainTextComponentSerializer.plainText().serialize(e.getView().title()).equals("Обучение")){
                switch (player.getTrainingStage()){
                    case 1 -> trainingstage.stageTwo(p);
                    case 2 -> {
                        player.getNpcForTrainig().remove();
                        player.setTrainingStage(3);
                        trainingstage.spawnNPC(player, 3);
                    }
                    case 3 -> player.setTrainingStage(4);
                    case 4 -> player.setTrainingStage(5);
                    case 5 -> {
                        player.setTrainingStage(6);
                        questsPlayer.setCompleted(player, 1);
                    }
                }
            }
        }
        player.resetArmor();
    }
}
