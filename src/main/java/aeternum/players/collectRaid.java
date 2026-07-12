package aeternum.players;

import aeternum.enums.collectionsRaids;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.PrimitiveIterator;

public class collectRaid {

    private static final List<String> nameRaid = Arrays.asList("Ранчо", "Лес");

    public static Inventory raidsCollection(int raid, Player player){
        Inventory inventory = Bukkit.createInventory(null, 9 , "§6Коллекция: " + nameRaid.get(raid - 1));
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());
        List<collectionsRaids> collraid = collectionsRaids.getFullItems(raid);
        ItemStack item = new ItemStack(Material.REDSTONE_BLOCK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§4Неизвестно...");
        meta.setLore(Arrays.asList("", "§7Данный предмет не был собран!"));
        item.setItemMeta(meta);
        for (collectionsRaids raids : collraid) {
            if(playerInfo.getCollectionRaids().get(raid).get(raids.getPosition())){
                inventory.setItem(raids.getPosition(), raids.getItem());
            }else {
                inventory.setItem(raids.getPosition(), item);
            }
        }
        return inventory;
    }

}
