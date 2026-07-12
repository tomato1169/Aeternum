package aeternum.players;

import aeternum.Aeternum;
import aeternum.Quests.QuestBuilder;
import aeternum.WorldUtils;
import aeternum.enums.DungeonDrop;
import aeternum.enums.RaidType;
import aeternum.items.RPGItem;
import aeternum.mob.RPGHuman;
import aeternum.mobs.ActiveMob;
import aeternum.players.raidScript.ranchRaid;
import com.infernalsuite.asp.api.world.SlimeWorld;
import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import com.infernalsuite.asp.api.world.properties.SlimeProperties;
import com.infernalsuite.asp.api.world.properties.SlimePropertyMap;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;


import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class RaidManager {

    private static final Map<RaidType, BiConsumer<Raids, String>> raidScripts = new EnumMap<>(RaidType.class);


    private static final Map<Player, Raids> raids = new ConcurrentHashMap<>();

    private static final Map<RaidType, String> raidWorlds = new ConcurrentHashMap<>();

    static {
        Stream.of(RaidType.RANCH_EASY, RaidType.RANCH_MEDIUM, RaidType.RANCH_HARD, RaidType.FOREST_EASY, RaidType.FOREST_MEDIUM
        ,RaidType.FOREST_HARD,  RaidType.CAVE_EASY, RaidType.CAVE_MEDIUM, RaidType.CAVE_HARD).forEach(RaidManager::registerRaid);

    }


    private static void registerRaid(RaidType type) {
        String[] worldpart = type.name().split("_");
        String world = worldpart[0].toLowerCase(Locale.ROOT);
        raidWorlds.put(type, world);
        raidScripts.put(type, (raid, eventType) -> {
            if (eventType.equals("nextStage")) {
                ranchRaid.nextStage(raid);
            }
        });
    }

    public static boolean createRaid(Player creator, RaidType type) {
        if(isLock(creator, type)){
            creator.sendMessage("§4Вы не можете создать данный поход!");
            return false;
        }
        if (raids.containsKey(creator)){
            creator.sendMessage("§4§lУ вас уже есть созданный поход!");
            return false;
        }
        raids.put(creator, new Raids(creator, type));
        return true;
    }

    public static boolean isLock(Player creator, RaidType type){
        playerInfo info = PlayerManager.getInstance().getPlayer(creator.getName());
        int completedRaids = type.getCompletedRaidsForPreviousDifficulty(info, type);
        if (info.getLevel() < type.getMinRecommendedLevel()) {
            return true;
        }
        if (type.getDifficulty() == aeternum.enums.Difficulty.EASY) {
            return false;
        } else {
            return !(completedRaids >= 3);
        }
    }

    public static void startRaid(Raids raid){
        SlimePropertyMap properties = new SlimePropertyMap();

        try {
            SlimeWorld world = Aeternum.getInstance().getAsp().readWorld(Aeternum.getInstance().getLoader(), raidWorlds.get(raid.getType()), false, properties);
            String worldName = raid.getType() + "-" + raid.getLeader().getUniqueId();

            SlimeWorld newWorld = world.clone(worldName);
            SlimeWorldInstance worldInstance = Aeternum.getInstance().getAsp().loadWorld(newWorld, true);
            newWorld.isReadOnly();
            World bukkitWorld = worldInstance.getBukkitWorld();
            bukkitWorld.setDifficulty(Difficulty.NORMAL);
            bukkitWorld.setSpawnLocation(12, 48, 19);
            bukkitWorld.setSpawnFlags(false, false);
            bukkitWorld.setPVP(false);
            Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
                for(Entity entity : bukkitWorld.getLivingEntities()){
                    if(entity.getEntitySpawnReason() != CreatureSpawnEvent.SpawnReason.CUSTOM){
                        entity.remove();
                    }
                }
                for (Player member : raid.getPlayers()) {
                    String[] loc = raid.getType().getSpawnLoc().split(" ");
                    Location location = new Location(raid.getWorldInstance().getBukkitWorld(), Double.parseDouble(loc[0]),Double.parseDouble(loc[1]), Double.parseDouble(loc[2]));
                    member.teleport(location);
                    member.sendMessage(WorldUtils.worldName() + " §aПоход начался!");
                }
            }, 20L);
            raidScripts.get(raid.getType()).accept(raid, "nextStage");
            raid.setActive(true);
            raid.setWorldInstance(worldInstance);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static boolean isEnd(Raids raid){
        return raid.getStage() == raid.getType().getMaxstage();
    }

    public static void checkStageCompletion(Raids raid) {

        World dungeonWorld = raid.getWorldInstance().getBukkitWorld();
        if (dungeonWorld == null) return;

        boolean hasEnemies = dungeonWorld.getLivingEntities().stream()
                .anyMatch(entity -> entity.getType() != EntityType.PLAYER &&  entity.getUniqueId() != raid.getNpc().getUniqueId());
        if (!hasEnemies) {
            Bukkit.broadcastMessage("Врагов нет");
            if (isEnd(raid)) {
                Location npcLoc = raid.getLocNPCAndLocChest();
                raid.getNpc().remove();
                npcLoc.getBlock().setType(Material.CHEST);
            } else {
                nextStage(raid);
            }
        }
    }






    private static void nextStage(Raids raid) {
        raid.setStage(raid.getStage() + 1);
        raidScripts.get(raid.getType()).accept(raid, "nextStage");


        String message = String.format("§a=== Стадия %d/%d началась! ===",
                raid.getStage(), raid.getType().getMaxstage());

        for (Player player : raid.getPlayers()) {
            player.sendMessage(message);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
        }
    }

    public static void deleteRaid(Raids raid){
        if(raid.getWorldInstance() != null){
            Location spawn = Objects.requireNonNull(Bukkit.getWorld("world")).getSpawnLocation();
            for(Player p : raid.getPlayers()){
                p.teleport(spawn);
            }
            Bukkit.unloadWorld(raid.getWorldInstance().getBukkitWorld(), false);
        }
        raids.remove(raid.getLeader());
    }
    public static void raidEnd(Raids raid){
        int time = (int) (raid.getTimeEnd() - raid.getTimeStart()) / 1000;
        for (Player member : raid.getPlayers()) {
            member.sendMessage(WorldUtils.worldName() + " §6Поход завершён!");
            playerInfo playerInfo = PlayerManager.getInstance().getPlayer(member.getName());
            int xpAmount = raid.getType().getBaseXp();
            if (playerInfo.getRaidDataCache().canClaimDaily(raid.getType(), raid.getType().getDifficulty())) {
                xpAmount *= 2;
            }
            playerInfo.addXP(xpAmount);
            playerInfo.getRaidDataCache().onRaidComplete(raid, true, time);
            Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
                checkRaid(playerInfo, raid.getType());
            }, 10L);
        }
        RaidManager.deleteRaid(raid);
    }

    private static void checkRaid(playerInfo player, RaidType type){
        Map<Integer, Integer> playerActiveQuests = player.getQuests();

        for (Map.Entry<Integer, Integer> questEntry : playerActiveQuests.entrySet()) {
            int questId = questEntry.getKey();
            int questStatus = questEntry.getValue();
            if(questStatus != 1){
                continue;
            }

            QuestBuilder currentQuest = QuestBuilder.quests.get(questId);
            if (currentQuest == null) {
                continue;
            }

            Map<RaidType, Integer> requiredRaidForQuest = currentQuest.getRaidCompleted();
            if (requiredRaidForQuest != null) {
                int currentCompleteCount = player.getRaidDataCache().getActiveRaids().get(type).getTotalCompletions();
                int requiredCount = requiredRaidForQuest.get(type);

                String color = currentCompleteCount >= requiredCount ? "§a" : "§4";
                player.getPlayer().sendMessage("§7Прогресс квеста '" + currentQuest.getName());
                player.getPlayer().sendMessage("§7Пройдено: " + type.getDisplayName() + ": " + color + currentCompleteCount + "/" + requiredCount);
                if(currentCompleteCount >= requiredCount){
                    questsPlayer.isCompleted(player);
                }
            }
        }
    }

    public static Raids getRaidByPlayer(Player player) {
        return raids.values().stream()
                .filter(raid -> raid.getPlayers().contains(player))
                .findFirst()
                .orElse(null);
    }

    public static Map<Player, Raids> getAllRaids() {
        return raids;
    }

}
