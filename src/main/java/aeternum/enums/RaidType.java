package aeternum.enums;

import aeternum.items.RPGItemContainer;
import aeternum.players.DateUtils;
import aeternum.players.PlayerManager;
import aeternum.players.PlayerRaidData;
import aeternum.players.playerInfo;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
public enum RaidType {
    RANCH("Ранчо", Material.EGG, 1, Difficulty.START, 0, 1,5, 4, null,null),
    RANCH_EASY("Курятник", Material.EGG, 1,Difficulty.EASY,
            200,
           1 , 2, 4, "5 48 14", "5 48 14"),
    RANCH_MEDIUM("Курятник", Material.EGG, 1,Difficulty.MEDIUM,
            250,
            3, 5, 4,"5 48 14", "5 48 14"),
    RANCH_HARD("Курятник", Material.EGG, 1,Difficulty.HARD,
            300,
            4, 5, 4, "5 48 14", "5 48 14"),

    FOREST("Лес", Material.DARK_OAK_WOOD, 2, Difficulty.START, 0,5,15, 4, null, null),

    FOREST_EASY("Лес", Material.DARK_OAK_WOOD,2, Difficulty.EASY,
            5000,
            5, 8, 5, "3 43 17", "24 43 30"),
    FOREST_MEDIUM("Лес", Material.DARK_OAK_WOOD,2, Difficulty.MEDIUM,
            5000,
            8, 13, 5, "3 43 17", "24 43 30"),
    FOREST_HARD("Лес", Material.DARK_OAK_WOOD, 2, Difficulty.HARD,
            5000,
            13, 15, 5, "3 43 17", "24 43 30"),

    CAVE("Пещера", Material.COBBLESTONE, 3, Difficulty.START, 0, 15,20, 4, null, null),

    CAVE_EASY("Пещера", Material.COBBLESTONE,3, Difficulty.EASY,
            5000,
            15, 17, 5, "8 55 10", "6 55 6"),

    CAVE_MEDIUM("Пещера", Material.COBBLESTONE,3, Difficulty.MEDIUM,
            5000,
            17, 19, 5, "8 55 10", "6 55 6"),

    CAVE_HARD("Пещера", Material.COBBLESTONE, 3,Difficulty.HARD,
            5000,
            19, 20, 5, "8 55 10", "6 55 6");


    private final String displayName;
    private final int id;
    private final Material icon;
    private final Difficulty difficulty;
    private final int maxstage;
    private final int baseXp;
    private final int minRecommendedLevel;
    private final int maxRecommendedLevel;
    private final String locNPC;
    private final String spawnLoc;

    RaidType(String displayName, Material icon, int id, Difficulty difficulty,
             int baseXp,
             int minRecommendedLevel, int maxRecommendedLevel, int maxstage, String locNPC, String spawnLoc) {
        this.displayName = displayName;
        this.icon = icon;
        this.id = id;
        this.difficulty = difficulty;
        this.baseXp = baseXp;
        this.maxstage = maxstage;
        this.minRecommendedLevel = minRecommendedLevel;
        this.maxRecommendedLevel = maxRecommendedLevel;
        this.locNPC = locNPC;

        this.spawnLoc = spawnLoc;
    }
    public ItemStack raidsALL(Player player){
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§6Открытые походы");
        meta.setLore(Arrays.asList("", "§6§lЗдесь вы можете присоединится к открытым походам"));
        return item;
    }

    public ItemStack createCommonRaid(Player creator) {
        ItemStack item = new ItemStack(icon);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§6" + displayName);
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add("Опыт: ");
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createRaidItem(Player creator) {
        ItemStack item = new ItemStack(icon);
        ItemMeta meta = item.getItemMeta();
        playerInfo info = PlayerManager.getInstance().getPlayer(creator.getName());

        int completedRaids = getCompletedRaidsForPreviousDifficulty(info, this);

        meta.setDisplayName(difficulty.getColor() + displayName);


        List<String> lore = new ArrayList<>();

        String hasAccess = checkRaidAccess(info);

        lore.add("");
        switch (hasAccess) {
            case "access" -> {
                lore.add("§6Сложность: " + difficulty.getDisplayName());
                lore.add(getLevelRecommendation());
                lore.add("§aОпыт за прохождение: " + baseXp + " XP");
                lore.add("");
                lore.add("§eДроп:");
                for(int i = 0; i < DungeonDrop.getDrops(this).size(); i++){
                    if(i < 10){
                        DungeonDrop drop = DungeonDrop.getDrops(this).get(i);
                        double chance = drop.getChance(difficulty);
                        if(chance != 0){
                            String itemInfo = RPGItemContainer.getTemplate(drop.getId()).getName() + " x" + drop.getMaxAmount() + " шанс - " + (chance * 100);
                            lore.add(itemInfo);
                        }
                    }
                }
                lore.add("");
                if(info.getRaidDataCache().canClaimDaily(this, difficulty)){
                    lore.add("Доступно ежедневное испытание!");
                }else {
                    lore.add("Ежедневное испытание не доступно!");
                    lore.add("Следующее обновление через: " + DateUtils.getTimeUntilReset());
                }
            }
            case "level" -> {
                lore.add("§4§lДанная сложность недоступна!");
                lore.add("§cТребуется уровень: " + minRecommendedLevel + " (Ваш уровень: " + info.getLevel() + ")");
            }
            case "countRaid" -> {
                lore.add("§4§lДанная сложность недоступна!");
                lore.add("§cТребуется: 3 прохождения более низкой сложности (У вас: " + completedRaids + ")");
            }
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }
    private String checkRaidAccess(playerInfo info) {
        int completedRaids = getCompletedRaidsForPreviousDifficulty(info, this);


        if (info.getLevel() < minRecommendedLevel) {
            return "level";
        }

        if (difficulty == Difficulty.EASY) {
            return "access";
        } else {
            return completedRaids >= 3 ? "access" : "countRaid";
        }
    }

    public int getCompletedRaidsForPreviousDifficulty(playerInfo info, RaidType currentRaid) {
        RaidType prevRaid = getPreviousRaid(currentRaid);
        if (prevRaid == null) return 3;

        PlayerRaidData.ActiveRaidProgress progress =
                info.getRaidDataCache().getActiveRaids().get(prevRaid);

        return progress != null ? progress.getTotalCompletions() : 0;
    }

    private RaidType getPreviousRaid(RaidType current) {
        String name = current.name();
        if (name.endsWith("_MEDIUM")) {
            return RaidType.valueOf(name.replace("_MEDIUM", "_EASY"));
        } else if (name.endsWith("_HARD")) {
            return RaidType.valueOf(name.replace("_HARD", "_MEDIUM"));
        }
        return null;
    }

    private String getLevelRecommendation() {
        return "§6Рекомендуемый уровень: " + minRecommendedLevel + "-" + maxRecommendedLevel;
    }

}