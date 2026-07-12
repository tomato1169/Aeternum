package aeternum.players;

import aeternum.Aeternum;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class settingsPlayer {


    private BitSet settings = new BitSet();


    public static void setSettings(Player player) throws SQLException {
        try(Connection connection = Aeternum.dataBaseConnection.getConnection();
        PreparedStatement ps = connection.prepareStatement("SELECT * FROM players")) {
            ResultSet res = ps.executeQuery(String.format("SELECT * FROM players WHERE name='%s'", player.getName()));
            if (res.next()){
                String setting = res.getString("settings");
                if (setting == null || setting.trim().isEmpty()) {
                    setDefaultSettings(player);
                } else {
                    loadSettingsFromString(setting, player);
                }
            }
            res.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

    }

    private static void setDefaultSettings(Player player) {
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());
        playerInfo.getSettings().clear();
        for (PlayerSetting setting : PlayerSetting.values()) {
            if (setting.getDefaultValue()) {
                playerInfo.getSettings().set(setting.getBitIndex());
            }
        }
    }

    private static void loadSettingsFromString(String settingData, Player player) {
        try {
            playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());
            BitSet loaded = stringToBitSet(settingData);
            playerInfo.getSettings().clear();
            playerInfo.getSettings().or(loaded);
        } catch (Exception e) {
            Bukkit.getLogger().info(e.getMessage());
            setDefaultSettings(player);
        }
    }

    public String getSettingsForDatabase() {
        return bitSetToString(this.settings);
    }

    private String bitSetToString(BitSet bitSet) {
        if (bitSet.isEmpty()) return "";

        StringBuilder sb = new StringBuilder();
        for (int i = bitSet.nextSetBit(0); i >= 0; i = bitSet.nextSetBit(i + 1)) {
            if (sb.length() > 0) sb.append(",");
            sb.append(i);
        }
        return sb.toString();
    }

    public static Material createSettingItem(PlayerSetting setting, boolean enabled) {
        Material material = enabled ?
                Material.LIME_DYE : Material.GRAY_DYE;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        item.setItemMeta(meta);
        return item.getType();
    }

    public static int getDisplaySlot(int index) {

        int row = index / 7;
        int col = index % 7;
        return 10 + col + (row * 9);
    }

    public static String getDisplayName(PlayerSetting setting, Player player) {
        BitSet settings = PlayerManager.getInstance().getPlayer(player.getName()).getSettings();
        return switch (setting) {
            case TRADE -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Торговля";
            case BLOOD -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Кровь";
            case VIM_PLAYER -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "VIM игроков";
            case DROP_WHITE -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Белый дроп";
            case DROP_GREEN -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Зеленый дроп";
            case DROP_BLUE -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Синий дроп";
            case DROP_PURPLE -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Фиолетовый дроп";
            case AUTO_RC -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Авто RC";
            case OPEN_CASES -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Открытие кейсов";
            case LIFTING_WHITE -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Поднятие белого";
            case LIFTING_GREEN -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Поднятие зеленого";
            case LIFTING_BLUE -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Поднятие синего";
            case LIFTING_PURPLE -> (settings.get(setting.getBitIndex()) ? "§a" : "§c") + "Поднятие фиолетового";
        };
    }

    public static List<String> getLore(PlayerSetting setting, boolean enabled) {
        List<String> lore = new ArrayList<>();
        lore.add("");


        String description = getSettingDescription(setting);
        lore.addAll(Arrays.asList(description.split("\n")));

        lore.add("");
        lore.add(enabled ? "§a✔ Включено" : "§c✘ Выключено");
        lore.add("§7Кликните чтобы " + (enabled ? "выключить" : "включить"));

        return lore;
    }

    private static String getSettingDescription(PlayerSetting setting) {
        return switch (setting) {
            case TRADE -> "§7Разрешает другим игрокам\n§7предлагать вам обмен";
            case BLOOD -> "§7Отображает частицы крови\n§7при получении урона";
            case VIM_PLAYER -> "§7Показывает полоску VIM\n§7над головами игроков";
            case DROP_WHITE -> "§7Автоматически подбирает\n§fбелый§7 дроп";
            case DROP_GREEN -> "§7Автоматически подбирает\n§aзеленый§7 дроп";
            case DROP_BLUE -> "§7Автоматически подбирает\n§9синий§7 дроп";
            case DROP_PURPLE -> "§7Автоматически подбирает\n§5фиолетовый§7 дроп";
            case AUTO_RC -> "§7Автоматически использует\n§7Rage Crystal при получении урона";
            case OPEN_CASES -> "§7Автоматически открывает\n§7найденные кейсы";
            case LIFTING_WHITE -> "§7Разрешает поднимать\n§fбелый§7 дроп с земли";
            case LIFTING_GREEN -> "§7Разрешает поднимать\n§aзеленый§7 дроп с земли";
            case LIFTING_BLUE -> "§7Разрешает поднимать\n§9синий§7 дроп с земли";
            case LIFTING_PURPLE -> "§7Разрешает поднимать\n§5фиолетовый§7 дроп с земли";
        };
    }

    public static BitSet stringToBitSet(String data) {
        BitSet bitSet = new BitSet();
        if (data == null || data.trim().isEmpty()) {
            return bitSet;
        }
        String[] parts = data.split(",");

        for (String part : parts) {
            try {
                int index = Integer.parseInt(part.trim());
                bitSet.set(index);
            } catch (NumberFormatException e) {
                Bukkit.getLogger().info(e.getMessage());
            }
        }
        return bitSet;
    }

}
