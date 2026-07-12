package aeternum.Events;

import aeternum.Aeternum;
import aeternum.WorldUtils;
import aeternum.enums.RaidType;
import aeternum.inventories.raidInventory;
import aeternum.players.*;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;

public class InventoryClickInRaids implements Listener {


    public static void hahdleClick(InventoryClickEvent e){
        Player p = (Player) e.getWhoClicked();
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());
        if(e.getView().getTitle().equals("§6Рейды")){
            Bukkit.broadcastMessage("Кликает в классе InventoryClickInRaids");
            switch (e.getSlot()){
                case 1 -> p.openInventory(raidInventory.raidsMenu(p, 1));
                case 2 -> p.openInventory(raidInventory.raidsMenu(p, 2));
                case 3 -> p.openInventory(raidInventory.raidsMenu(p, 3));
                case 49 -> p.openInventory(raidInventory.raidsALL(p));
            }
        }
        if(e.getView().getTitle().endsWith("Выбор сложности.")){
            try{
                e.setCancelled(true);
                if(e.getSlot() == 1 || e.getSlot() == 4 || e.getSlot() == 7){
                    String raidname = e.getView().getTitle().replace(": Выбор сложности.", "").replace("§6", "");

                    createRaidInventory(p, raidname, e.getSlot(), e.getClick());
                }
            }catch (Exception exception){
                exception.printStackTrace();
            }
        }
        if(e.getView().getTitle().equals("§6Все походы")){
           if(e.getSlot() <= 44 && e.getSlot() >= 0){
               if(e.getCurrentItem() != null){
                   Raids raids = RaidManager.getRaidByPlayer(Bukkit.getPlayer(e.getCurrentItem().getItemMeta().getDisplayName()));
                   if(raids.getPlayers().size() < 4){
                       if(RaidManager.getRaidByPlayer(p) != null){
                           p.sendMessage(WorldUtils.worldName() + " §4Вы уже состоите в походе");
                           e.setCancelled(true);
                       }
                       if(!raids.getPlayers().contains(p)){
                           raids.getPlayers().add(p);
                           p.closeInventory();
                           for (Player player1 : raids.getPlayers())
                               player1.sendMessage("§e" + p.getName() + " присоединился к походу!");
                       }else{
                           p.sendMessage(WorldUtils.worldName() + " §4Вы уже состоите в этом походе!");
                           e.setCancelled(true);
                       }
                   }else{
                       p.sendMessage(WorldUtils.worldName() + " §4Поход уже переполнен!");
                   }
               }
           }
        }
    }

    public static void createRaidInventory(Player p, String name, int slot, ClickType typeClick) {
        try {
            Bukkit.broadcastMessage("§e=== createRaidInventory ===");
            Bukkit.broadcastMessage("§7name: " + name);
            Bukkit.broadcastMessage("§7slot: " + slot);

            String raidPart = nameRAID(name);
            Bukkit.broadcastMessage("§7raidPart: " + raidPart);

            String difficultyPart = switch (slot) {
                case 1 -> "EASY";
                case 4 -> "MEDIUM";
                case 7 -> "HARD";
                default -> throw new IllegalArgumentException("Неизвестная сложность");
            };
            Bukkit.broadcastMessage("§7difficultyPart: " + difficultyPart);

            RaidType type = RaidType.valueOf(raidPart + "_" + difficultyPart);
            Bukkit.broadcastMessage("§7type: " + type);
            if(typeClick.isShiftClick()){
                p.openInventory(Aeternum.getInstance().getInventorys().get(raidPart + "_" + difficultyPart));
            }else{
                if (RaidManager.createRaid(p, type)) {
                    Bukkit.broadcastMessage("§aРейд создан успешно");
                    p.sendMessage(Component.text(""));
                    p.closeInventory();
                } else {
                    Bukkit.broadcastMessage("§cРейд НЕ создан");
                }
            }

        } catch (Exception e) {
            Bukkit.broadcastMessage("§cОшибка в createRaidInventory:");
            e.printStackTrace();
        }
    }

    public static String nameRAID(String name){
        String raidPart = switch (name) {
            case "Курятник" -> "RANCH";
            case "Лес" -> "FOREST";
            case "Пещера" -> "CAVE";
            default -> throw new IllegalStateException("Unexpected value: " + name);
        };
        return raidPart;
    }
}
