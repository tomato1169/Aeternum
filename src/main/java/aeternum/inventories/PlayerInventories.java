package aeternum.inventories;

import aeternum.ItemsGui.PVEGuiItems;
import aeternum.enums.RaidType;
import aeternum.enums.collectionsRaids;
import aeternum.players.PlayerManager;
import aeternum.players.PlayerSetting;
import aeternum.players.playerInfo;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;

import static aeternum.players.settingsPlayer.*;

public class PlayerInventories
{



    public static Inventory playerInfoInventory(Player player){
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());
        InventoryBuilder builder = new InventoryBuilder().size(27).title("§6Информация о персонаже");
        builder.customItem(17, Material.ENDER_PEARL, "§6Настройки", List.of("", "§7Позволяет изменить настройки"), null);
        builder.customItem(22, Material.BOOK, "§6Способности", List.of("", "§7Открывает меню способностей"), null);
        builder.customItem(9, Material.BOOK, "§6Коллекции", List.of("", "§7Позволяет просмотреть собранные коллекции"), null);
        builder.customItem(13, Material.PLAYER_HEAD, "§6Информация о персонаже", List.of("", "§7Уровень: " + playerInfo.getLevel(),
                "Здоровье: " + playerInfo.getMaxHealth(), "Базовая удача: " + playerInfo.getBaseLuck()), null);
        builder.customItem(4, Material.BOOK, "§6Задания", List.of("", "§7Позволяет просмотреть задания"), null);
        builder.customItem(0, Material.BOOK, "§6Характеристики", List.of("", "§7Позволяет прокачать характеристики персонажа"), null);
        return builder.buildForPlayer(player);
    }

    public static Inventory collectionsInventory(Player player){
        InventoryBuilder builder = new InventoryBuilder().size(27).title("§6Коллекции");
        builder.customItem(1, Material.WHEAT, "§6Коллекция: Ранчо", List.of("", "§7При сборке коллекции вы получите +5% к здоровью"), null);
        builder.customItem(3, Material.DARK_OAK_WOOD, "§6Коллекция: Лес", List.of("", "§7При сборке коллекции вы получите +10% к исходящему урону"), null);
        builder.customItem(5, Material.COBBLESTONE, "§6Коллекция: Пещера", List.of("", "§7При сборке коллекции вы получите -10% к расходу концентрации"), null);
        return builder.buildForPlayer(player);
    }

    public static Inventory statsPlayer(Player p){
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(p.getName());
        InventoryBuilder builder = new InventoryBuilder().size(9).title("§6Характеристики: " + playerInfo.getSkillpoint() + " очков!");
        builder.customItem(0, Material.REDSTONE_BLOCK, "Сила", List.of("", "Количество силы: " + playerInfo.getStrength(), playerInfo.getSkillpoint() > 0 ? "Можно прокачать" : "Нельзя прокачать"), null);
        builder.customItem(1, Material.EMERALD_BLOCK, "Ловкость", List.of("", "Количество ловкости: " + playerInfo.getAgility(), playerInfo.getSkillpoint() > 0 ? "Можно прокачать" : "Нельзя прокачать"), null);
        builder.customItem(2, Material.LAPIS_BLOCK, "Интеллект", List.of("", "Количество интеллекта: " + playerInfo.getIntelligence(), playerInfo.getSkillpoint() > 0 ? "Можно прокачать" : "Нельзя прокачать"), null);
        builder.customItem(3, Material.GOLD_BLOCK, "Удача", List.of("", "Количество удачи: " + playerInfo.getLuck(), playerInfo.getSkillpoint() > 0 ? "Можно прокачать" : "Нельзя прокачать"), null);
        return builder.buildForPlayer(p);
    }

    public static Inventory enchantInv(Player p){
        InventoryBuilder builder = new InventoryBuilder().size(27).title("§6Улучшение");

        builder.customItem(11, Material.AIR, null, null, null);
        builder.customItem(22, Material.AIR, null, null, null);
        builder.customItem(15, Material.AIR, null, null, null);
        builder.customItem(4, Material.AIR, null, null, null);
        builder.customItem(9, Material.AIR, null, null, null);

        builder.customItem(17, Material.EMERALD_BLOCK, "§aПодтверждение", List.of("", "Если вы уверены, нажмите"), null);
        return builder.buildForPlayer(p);
    }

    public static Inventory collectionInventory(Player player, RaidType type){
        InventoryBuilder builder = new InventoryBuilder().size(9).title("§6Коллекция: " + type.getDisplayName());

        List<collectionsRaids> collraid = collectionsRaids.getFullItems(type.getId());
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());
        for (collectionsRaids raids : collraid) {
            if(playerInfo.getCollectionRaids().get(type.getId()).get(raids.getPosition())){
                builder.item(raids.getPosition(), raids.getItem());
            }else{
                builder.customItem(raids.getPosition(), Material.REDSTONE_BLOCK, raids.getName(), List.of("", "§7Данный предмет не был собран!"), null);
            }
        }
        return builder.buildForPlayer(player);
    }

    public static Inventory sell(Player p){
        Inventory inv = Bukkit.createInventory(null, 36, "§6Продажа");
        Inventory playerInv = p.getInventory();
        for(int i = 0; i < 36 ; i++){
            ItemStack item = playerInv.getItem(i);
            if (item == null || item.getType() == Material.AIR) {
                continue;
            }
            if(i <= 8) {
                inv.setItem(i + 27, item.clone());
            }else{
                inv.setItem(i - 9, item.clone());
            }
        }
        return inv;
    }

    public static Inventory playerSettings(Player player) {
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());

        InventoryBuilder builder = new InventoryBuilder()
                .size(36)
                .title("§6Настройки");

        BitSet settings = playerInfo.getSettings();

        builder.customItem(10, Material.HOPPER, "§e§lАвтоподбор",
                Arrays.asList("", "§7Настройки автоматического", "§7подбора предметов"), null);

        int dropSlot = 11;
        for (PlayerSetting setting : Arrays.asList(
                PlayerSetting.DROP_WHITE, PlayerSetting.DROP_GREEN,
                PlayerSetting.DROP_BLUE, PlayerSetting.DROP_PURPLE,
                PlayerSetting.LIFTING_WHITE, PlayerSetting.LIFTING_GREEN,
                PlayerSetting.LIFTING_BLUE, PlayerSetting.LIFTING_PURPLE
        )) {
            boolean enabled = settings.get(setting.getBitIndex());
            builder.customItem(dropSlot++, createSettingItem(setting, enabled),
                    getDisplayName(setting, player), getLore(setting, enabled), null);
        }


        builder.customItem(19, Material.PAINTING, "§b§lИнтерфейс",
                Arrays.asList("", "§7Настройки отображения", "§7и интерфейса"), null);

        int uiSlot = 20;
        for (PlayerSetting setting : Arrays.asList(
                PlayerSetting.BLOOD, PlayerSetting.VIM_PLAYER
        )) {
            boolean enabled = settings.get(setting.getBitIndex());
            builder.customItem(uiSlot++, createSettingItem(setting, enabled),
                    getDisplayName(setting, player), getLore(setting, enabled), null);
        }


        builder.customItem(28, Material.REDSTONE_TORCH, "§c§lМеханики",
                Arrays.asList("", "§7Настройки игровых", "§7механик и автоматизации"), null);

        int mechanicSlot = 29;
        for (PlayerSetting setting : Arrays.asList(
                PlayerSetting.TRADE, PlayerSetting.AUTO_RC, PlayerSetting.OPEN_CASES
        )) {
            boolean enabled = settings.get(setting.getBitIndex());
            builder.customItem(mechanicSlot++, createSettingItem(setting, enabled),
                    getDisplayName(setting, player), getLore(setting, enabled), null);
        }


        builder.customItem(31, Material.BARRIER, "§cСбросить всё",
                Arrays.asList("", "§7Восстановить настройки", "§7по умолчанию"), null);

        builder.customItem(33, Material.BOOK, "§eОписания",
                Arrays.asList("", "§7Подробное описание", "§7всех настроек"), null);

        builder.customItem(35, Material.LIME_WOOL, "§aСохранить",
                Arrays.asList("", "§7Сохранить изменения"), null);

        return builder.buildForPlayer(player);
    }




    public static Inventory сhoiceElements(Player player){
        InventoryBuilder builder = new InventoryBuilder().size(9).title("§6Выбор стихии: ").setPlayer(player).
                customItem(1, Material.BLAZE_POWDER, "§6Огненная стихия", List.of("", "§7§lПри выборе данной стихии, вы получите следующие способности: ", "    §7§l-Огненный шар", "    §7§l-Огненная область"), null)
                .customItem(3, Material.SNOWBALL, "§6Ледяная стихия", List.of("", "§7§lПри выборе данной стихии, вы получите следующие способности: ", "    §7§l-Ледяной шар", "    §7§l-Ледяная область"), null);

        return builder.buildForPlayer(player);
    }
}
