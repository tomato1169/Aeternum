package aeternum.ItemsGui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class PVEGuiItems
{

    public static ItemStack Createitem(Material material, String name, List<String> lore){
        ItemStack item = new ItemStack(material);
        ItemMeta im = item.getItemMeta();
        im.setDisplayName(name);
        lore.addAll(im.getLore());
        lore.add("§8Предмет в меню");
        im.setLore(lore);
        item.setItemMeta(im);
        return item;
    }

    public static ItemStack fireball(Player player){
        ItemStack item = new ItemStack(Material.FIRE_CHARGE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§6Огненный шар");
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add("§7");
        return item;
    }

    public static ItemStack raidForPlayers(String name, int amountPlayers){
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta im = item.getItemMeta();
        im.setDisplayName(name);
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add("Количество людей: " + amountPlayers + "/4");
        im.setLore(lore);
        item.setItemMeta(im);
        return item;
    }

}