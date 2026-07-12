package aeternum.Events;

import aeternum.Events.clickInRaids.clickInForestRaid;
import aeternum.WorldUtils;
import aeternum.enums.RaidType;
import aeternum.enums.collectionsRaids;
import aeternum.items.RPGItemContainer;
import aeternum.items.recipesContainer;
import aeternum.players.PlayerManager;
import aeternum.players.RaidManager;
import aeternum.players.Raids;
import aeternum.players.playerInfo;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Raid;
import org.bukkit.block.BlockType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

import static aeternum.items.getItemStat.getItemStat;

public class rightClickEvents implements Listener {

    public static final Map<Integer, Integer> collectionsSize = Map.of(
            1, 4,
            2, 5,
            3, 5
    );


    @EventHandler
    public void blockInteract(PlayerInteractEvent e) {
        if (!e.getAction().equals(Action.RIGHT_CLICK_BLOCK))
            return;
        if (e.getPlayer().getGameMode() != GameMode.CREATIVE) {
            switch (e.getClickedBlock().getType()) {
                case TRAPPED_CHEST, DROPPER, DISPENSER, HOPPER, FURNACE, CHEST, BARREL-> {
                    e.setCancelled(true);
                    if (e.getClickedBlock().getType().asBlockType() == BlockType.CHEST) {
                        if (RaidManager.getRaidByPlayer(e.getPlayer()) != null) {
                            onClickChest(e);
                        }
                    }
                    if(e.getClickedBlock().getType().asBlockType() == BlockType.BARREL && RaidManager.getRaidByPlayer(e.getPlayer()) != null
                            && RaidManager.getRaidByPlayer(e.getPlayer()).getType().getDisplayName().equals("Лес")){
                        clickInForestRaid.onClick(e);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onClick(PlayerInteractEvent e){
        Player p = e.getPlayer();
        if (e.getPlayer().getGameMode() == GameMode.SPECTATOR)
            return;
        ItemStack hand = p.getInventory().getItemInMainHand();
        int handslot = p.getInventory().getHeldItemSlot();
        if (hand.getItemMeta() == null)
            return;
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());
        int id = getItemStat(hand, "id", PersistentDataType.INTEGER);
        RPGItemContainer RPGI = RPGItemContainer.getTemplate(id);
        if(RPGI.getRecipe() > 0){
            p.openInventory(recipesContainer.getTemplate(RPGI.getRecipe()).getInv());
        }
        collectionsRaids item = collectionsRaids.getItemById(id);
        if (item != null){
            addCollections(p, item);
        }
        e.setCancelled(true);
    }

    public static void addCollections(Player p, collectionsRaids item) {
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());
        if (player == null) return;

        int dungeonId = item.getType().getId();
        int position = item.getPosition();

        BitSet dungeonCollection = player.getCollectionRaids()
                .computeIfAbsent(dungeonId, k -> new BitSet());

        if(!onCollection(p,item)){
            p.sendMessage(WorldUtils.worldName() + " §4Данная коллекция вам еще не доступна!");
            return;
        }
        if (dungeonCollection.get(position)) {
            p.sendMessage(WorldUtils.worldName() + " §6Этот предмет коллекции уже собран!");
            return;
        }
        dungeonCollection.set(position);

        if (dungeonCollection.cardinality() == collectionsSize.get(dungeonId)) {
            p.sendMessage(WorldUtils.worldName() + " §aВы собрали всю коллекцию!");
            player.getBuffForCollections().set(dungeonId);
        } else {
            p.sendMessage(WorldUtils.worldName() + " §aПредмет добавлен в коллекцию!");
        }
        removeItemFromHand(p, 1);
    }

    private static boolean onCollection(Player p, collectionsRaids item){
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(p.getName());
        return playerInfo.getLevel() >= item.getType().getMinRecommendedLevel();
    }


    private void onClickChest(PlayerInteractEvent e){
        Raids raid = RaidManager.getRaidByPlayer(e.getPlayer());
        raid.getLocNPCAndLocChest().getBlock();
        if(e.getClickedBlock().getLocation().distanceSquared(raid.getLocNPCAndLocChest()) <= 2){
            e.setCancelled(true);
            e.getPlayer().openInventory(raid.getInv());
        }else {
            e.setCancelled(true);
        }
    }

    public static void removeItemFromHand(Player p, int count) {
        p.getInventory().getItem(p.getInventory().getHeldItemSlot()).setAmount(p.getInventory().getItem(p.getInventory().getHeldItemSlot()).getAmount() - count);
    }
}
