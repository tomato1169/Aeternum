package aeternum.players;


import aeternum.Aeternum;
import aeternum.enums.ItemType;
import aeternum.items.RPGItem;
import aeternum.items.RPGItemContainer;
import aeternum.items.getItemStat;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPOutputStream;

public class InventoryStringDeSerializer {

    public static String inventoryToCompactString(Inventory inv) {
        // Формат: slot:id:type:amount:stats;
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack == null) continue;

            int typeId = getItemStat.getItemStat(stack, "type", PersistentDataType.INTEGER);
            ItemType type = ItemType.getById(typeId);

            sb.append(i).append(":")
                    .append(getItemStat.getItemStat(stack, "id", PersistentDataType.INTEGER)).append(":")
                    .append(typeId).append(":")
                    .append(stack.getAmount());

            switch (type) {
                case WEAPON:
                    appendStats(sb, stack, "enchant", "damage", "maxdamage", "crithance", "vampiric", "ignorarmor");
                    break;
                case ARMOR:
                    appendStats(sb, stack, "health", "armor", "resistance", "enchant");
                    break;
                case CONSUMABLE:
                    appendStats(sb, stack, "duration", "power");
                    break;
            }
            sb.append(";");
        }

        return sb.toString();
    }

    private static void appendStats(StringBuilder sb, ItemStack stack, String... statNames) {
        for (String stat : statNames) {
            sb.append(":").append(getItemStat.getItemStat(stack, stat, PersistentDataType.INTEGER));
        }
    }

}