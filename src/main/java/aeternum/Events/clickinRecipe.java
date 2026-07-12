package aeternum.Events;

import aeternum.Aeternum;
import aeternum.WorldUtils;
import aeternum.items.getItemStat;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class clickinRecipe implements Listener {

    public static void hahdleClick(InventoryClickEvent e){
        Player p = (Player) e.getWhoClicked();
            if(e.getSlot() == 43){
                p.sendMessage(WorldUtils.worldName() + " §eВы успешно создали предмет!");
                p.getInventory().addItem(e.getView().getItem(16));
                p.closeInventory();
            }
    }

    public static void clickSell(InventoryClickEvent e) {
            Player p = (Player) e.getWhoClicked();
            ItemStack item = e.getCurrentItem();
            if (item == null) return;

            e.setCancelled(true);

            if (e.isLeftClick()) {
                addForSale(e);
            } else if (e.isRightClick()) {
                removeFromSale(e, p, item);
            }

    }

    private static void addForSale(InventoryClickEvent e) {
        ItemStack modified = e.getCurrentItem().clone();
        ItemMeta meta = modified.getItemMeta();
        Player p = (Player) e.getWhoClicked();
        if (isForSale(meta)) {
            p.sendMessage("§cУже на продаже! ПКМ чтобы снять");
            return;
        }

        List<Component> lore = meta.hasLore() ?
                new ArrayList<>(meta.lore()) : new ArrayList<>();

        int price = getItemStat.getItemStat(modified, "price", PersistentDataType.INTEGER);

        lore.add(Component.text(""));
        lore.add(Component.text("§8[§6⚡§8] §eВ ПРОДАЖЕ"));
        lore.add(Component.text("§7Цена: §6" + price + " монет!"));
        lore.add(Component.text("§8ПКМ чтобы снять"));

        meta.lore(lore);

        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        modified.setItemMeta(meta);
        e.getInventory().setItem(e.getSlot(), modified);

        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 2);
    }

    private static void removeFromSale(InventoryClickEvent e, Player p, ItemStack item) {
        if (!isForSale(item.getItemMeta())) {
            p.sendMessage("§cЭтот предмет не на продаже");
            return;
        }

        ItemStack modified = item.clone();
        ItemMeta meta = modified.getItemMeta();

        List<Component> lore = meta.lore();
        if (lore != null) {
            List<Component> newLore = new ArrayList<>(lore);
            int size = newLore.size();
            if (size >= 4) {
                newLore.subList(size - 4, size).clear();
            }
            meta.lore(newLore);
        }

        meta.removeEnchant(Enchantment.LUCK_OF_THE_SEA);

        modified.setItemMeta(meta);
        e.getInventory().setItem(e.getSlot(), modified);

        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 0.5f);
    }

    private static boolean isForSale(ItemMeta meta) {
        return meta != null && meta.getPersistentDataContainer().has(
                new NamespacedKey(Aeternum.getInstance(), "sale_price"),
                PersistentDataType.INTEGER
        );
    }


}
