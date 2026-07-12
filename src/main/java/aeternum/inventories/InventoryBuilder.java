package aeternum.inventories;

import aeternum.items.RPGItem;
import aeternum.players.PlayerManager;
import com.comphenix.protocol.PacketType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

public class InventoryBuilder {
    private int size = 27;
    private String title = "";
    private final Map<Integer, Supplier<ItemStack>> slotSuppliers = new HashMap<>();
    private Player currentPlayer;

    private static final ItemStack FILLER;
    static {
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = filler.getItemMeta();
        meta.setDisplayName(" ");
        filler.setItemMeta(meta);
        FILLER = filler;
    }

    public InventoryBuilder size(int size) {
        this.size = size;
        return this;
    }

    public InventoryBuilder title(String title) {
        this.title = title;
        return this;
    }

    public InventoryBuilder setPlayer(Player player) {
        this.currentPlayer = player;
        return this;
    }

    public InventoryBuilder item(int slot, ItemStack item) {
        slotSuppliers.put(slot, () -> item);
        return this;
    }

    public InventoryBuilder item(int slot, Material material, String name, String... lore) {
        slotSuppliers.put(slot, () -> createItem(material, name, lore));
        return this;
    }

    public InventoryBuilder dynamicItem(int slot, Function<Player, ItemStack> itemCreator) {
        slotSuppliers.put(slot, () -> {
            if (currentPlayer == null) {
                throw new IllegalStateException("Игрок не настроен на динамический элемент!");
            }
            return itemCreator.apply(currentPlayer);
        });
        return this;
    }

    public InventoryBuilder customItem(int slot, Material material, String name, List<String> lore, ItemStack rpgItem) {
        slotSuppliers.put(slot, () -> {
            if(rpgItem != null){
                return rpgItem;
            }else{
                ItemStack item = new ItemStack(material);
                ItemMeta im = item.getItemMeta();
                if(im != null){
                    im.setDisplayName(name);


                    List<String> finalLore = lore != null ? new ArrayList<>(lore) : new ArrayList<>();
                    finalLore.add("§8Предмет в меню");
                    im.setLore(finalLore);

                    item.setItemMeta(im);
                }
                return item;
            }
        });
        return this;
    }

    public Inventory buildForPlayer(Player player) {
        this.currentPlayer = player;
        Inventory inv = Bukkit.createInventory(null, size, title);

        for (int i = 0; i < size; i++) {
            if (inv.getItem(i) == null) {
                inv.setItem(i, FILLER);
            }
        }

        slotSuppliers.forEach((slot, supplier) -> {
            if (slot >= 0 && slot < size) {
                inv.setItem(slot, supplier.get());
            }
        });

        return inv;
    }

    private ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        if (lore.length > 0) {
            meta.setLore(Arrays.asList(lore));
        }
        item.setItemMeta(meta);
        return item;
    }
}