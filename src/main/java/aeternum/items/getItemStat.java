package aeternum.items;

import aeternum.Aeternum;
import aeternum.players.playerInfo;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.util.stream.Collectors;

public class getItemStat
{
    public static HashMap<String, NamespacedKey> keys = new HashMap<>();

    static {
        keys.put("id", new NamespacedKey(Aeternum.getInstance(), "id"));
        keys.put("type", new NamespacedKey(Aeternum.getInstance(), "type"));
        keys.put("enchant", new NamespacedKey(Aeternum.getInstance(), "enchant"));
        keys.put("damage", new NamespacedKey(Aeternum.getInstance(), "damage"));
        keys.put("maxdamage", new NamespacedKey(Aeternum.getInstance(), "maxdamage"));
        keys.put("attack", new NamespacedKey(Aeternum.getInstance(), "attack"));
        keys.put("maxattack", new NamespacedKey(Aeternum.getInstance(), "maxattack"));
        keys.put("focusburn", new NamespacedKey(Aeternum.getInstance(), "focusburn"));
        keys.put("critchance", new NamespacedKey(Aeternum.getInstance(), "critchance"));
        keys.put("vampiric", new NamespacedKey(Aeternum.getInstance(), "vampiric"));
        keys.put("ignorarmor", new NamespacedKey(Aeternum.getInstance(), "ignorarmor"));
        keys.put("attackspeed", new NamespacedKey(Aeternum.getInstance(), "attackspeed"));
        keys.put("itemprice", new NamespacedKey(Aeternum.getInstance(), "itemprice"));
        keys.put("scalestrength", new NamespacedKey(Aeternum.getInstance(), "scalestrength"));
        keys.put("scaleagility", new NamespacedKey(Aeternum.getInstance(), "scaleagility"));
        keys.put("scaleintelligence", new NamespacedKey(Aeternum.getInstance(), "scaleintelligence"));
        
        keys.put("health", new NamespacedKey(Aeternum.getInstance(), "health"));
        keys.put("focus", new NamespacedKey(Aeternum.getInstance(), "focus"));
        keys.put("regen", new NamespacedKey(Aeternum.getInstance(), "regen"));
        keys.put("armor", new NamespacedKey(Aeternum.getInstance(), "armor"));
        keys.put("shield", new NamespacedKey(Aeternum.getInstance(), "shield"));
        keys.put("strength", new NamespacedKey(Aeternum.getInstance(), "strength"));
        keys.put("agility", new NamespacedKey(Aeternum.getInstance(), "agility"));
        keys.put("intelligence", new NamespacedKey(Aeternum.getInstance(), "intelligence"));
        keys.put("price", new NamespacedKey(Aeternum.getInstance(), "price"));
    }


    public static <T> T getItemStat(ItemStack item, String key, PersistentDataType<T, T> type) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        return pdc.get(keys.get(key), type);
    }

    public static boolean canuseitem(playerInfo p, ItemStack item) {
        if (item == null || item.getType().equals(Material.AIR))
            return true;
        int id = getItemStat(item, "id", PersistentDataType.INTEGER);
        RPGItemContainer RPGI = RPGItemContainer.getTemplate(id);
        if (p.getPlayer().getGameMode() == GameMode.CREATIVE)
            return true;
        return p.getLevel() >= RPGI.getLevel();
    }

    public static ItemStack GUIItem(ItemStack item) {
        ItemMeta im = item.getItemMeta();
        List<String> lore = new ArrayList<>();
        lore.addAll(im.getLore());
        lore.add("§8Предмет в меню");
                im.setLore(lore);
        item.setItemMeta(im);
        return item;
    }

}
