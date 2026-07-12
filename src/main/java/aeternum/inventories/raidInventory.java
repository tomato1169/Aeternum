package aeternum.inventories;

import aeternum.ItemsGui.PVEGuiItems;
import aeternum.enums.RaidType;
import aeternum.players.RaidManager;
import aeternum.players.Raids;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.function.Supplier;

public class raidInventory
{
    private record RaidMenuConfig(String title, RaidType easy, RaidType medium, RaidType hard) {}

    public static final Map<Integer, RaidMenuConfig> RAID_MENUS = new HashMap<>();

    static {
        RAID_MENUS.put(1, new RaidMenuConfig("§6Курятник: Выбор сложности.",
                RaidType.RANCH_EASY, RaidType.RANCH_MEDIUM, RaidType.RANCH_HARD));

        RAID_MENUS.put(2, new RaidMenuConfig("§6Лес: Выбор сложности.",
                RaidType.FOREST_EASY, RaidType.FOREST_MEDIUM, RaidType.FOREST_HARD));

        RAID_MENUS.put(3, new RaidMenuConfig("§6Пещера: Выбор сложности.",
                RaidType.CAVE_EASY, RaidType.CAVE_MEDIUM, RaidType.CAVE_HARD));

    }

    public static Inventory raidsMenu(Player player, int raidId) {
        RaidMenuConfig config = RAID_MENUS.get(raidId);

        if (config == null) {
            player.sendMessage("§cРейд не найден!");
            return null;
        }
        InventoryBuilder builder = new InventoryBuilder()
                .size(9)
                .title(config.title())
                .setPlayer(player)
                .dynamicItem(1, config.easy()::createRaidItem)
                .dynamicItem(4, config.medium()::createRaidItem)
                .dynamicItem(7, config.hard()::createRaidItem);

        return builder.buildForPlayer(player);
    }

    public static Inventory raids(Player player) {
        InventoryBuilder builder = new InventoryBuilder().size(54).setPlayer(player).title("§6Рейды").dynamicItem(1, RaidType.RANCH::createCommonRaid).
        dynamicItem(2, RaidType.FOREST::createCommonRaid).dynamicItem(3, RaidType.CAVE::createCommonRaid).
        dynamicItem(49, RaidType.RANCH_EASY::raidsALL);
        return builder.buildForPlayer(player);
    }

    public static Inventory raidsALL(Player player){
        Inventory inventory = Bukkit.createInventory(null, 54, "§6Все походы");
        int i = 0;
        if(!RaidManager.getAllRaids().isEmpty()){
            for(Raids raid : RaidManager.getAllRaids().values()){
                if(i <= 44){
                    if(!raid.isActive() && !raid.getPlayers().contains(player)){
                        inventory.setItem(i, PVEGuiItems.raidForPlayers(raid.getLeader().getName(), raid.getPlayers().size()));
                        i++;
                    }
                }
            }
        }
        return inventory;
    }


    public static Inventory raid(Player player) {
        InventoryBuilder builder = new InventoryBuilder().size(player.getInventory().getSize()).title("§6Продажа");
        return builder.buildForPlayer(player);
    }

    public static Inventory inventory(Player player) {
        Inventory inv = player.getInventory();
        Inventory inventory = Bukkit.createInventory(null, 36, "продажа");
        for(int i = 0; i < 36 ; i++){
            assert inv.getItem(i) != null;
            if(i <= 8){
                inventory.setItem(i + 27, inv.getItem(i));
            }else{
                inventory.setItem(i - 9, inv.getItem(i));
            }
        }
        return inventory;
    }
}
