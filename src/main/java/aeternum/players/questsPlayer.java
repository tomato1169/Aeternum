package aeternum.players;

import aeternum.Aeternum;
import aeternum.Quests.QuestBuilder;
import aeternum.WorldUtils;
import aeternum.enums.RaidType;
import aeternum.enums.collectionsRaids;
import aeternum.mobs.MobManager;
import aeternum.mobs.RPGMobContainer;
import com.comphenix.protocol.PacketType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.util.Ticks;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.naming.NamingEnumeration;
import java.time.Duration;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class questsPlayer
{

    public static void startQuests(playerInfo player, int id){
        if(player.getQuests().get(id) != null && player.getQuests().get(id) == 0){
            player.getQuests().put(id, 1);
            QuestBuilder builder = QuestBuilder.quests.get(id);
            if(builder.getMobs() != null){
                builder.getMobs().forEach((key1, value) -> player.getKilledMobs().put(key1, 0));
            }
            if(builder.getItems() != null){
                builder.getItems().forEach((key, value) -> player.getIdItemsForQuests().add(key));
            }
            if(builder.getRaidCompleted() != null && builder.getRaidCompleted().keySet().stream().anyMatch(key -> player.getRaidDataCache().getActiveRaids().get(key) != null)){
                builder.getRaidCompleted().keySet().forEach(key -> player.getRaidDataCache().getActiveRaids().put(key, new PlayerRaidData.ActiveRaidProgress()));
            }
            player.getPlayer().showTitle(Title.title(Component.text("Вы взяли квест!!"), Component.text(QuestBuilder.quests.get(id).getName()), Title.Times.times(Duration.ofSeconds(1),Duration.ofSeconds(10),Duration.ofSeconds(1))));
        }
    }


    public boolean not_Started(playerInfo player, int id){
        return player.getQuests().get(id) == 0; //Разблокирован, но не начат
    }

    private static boolean lockQuests(playerInfo player, int id){
        return QuestBuilder.quests.get(id).isLocked(player); //3 заблочен квест
    }

    public static boolean isQuestCompleted(playerInfo player, int id) {
        return player.getQuests().get(id) == 2; //2 Завершен квест
    }

    public static void setCompleted(playerInfo player, int id){
        player.getQuests().put(id, 2);
        updateStatus(player);
        Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () ->{
            if(QuestBuilder.quests.get(id).getQuestNext() != 0 && !lockQuests(player, QuestBuilder.quests.get(id).getQuestNext())){
                startQuests(player, QuestBuilder.quests.get(id).getQuestNext());
            }
        }, 10L);
    }

    private static boolean checkColletion(playerInfo playerInfo, QuestBuilder builder){
        if(builder.getIdCollection() == 0){
            return true;
        }
        return playerInfo.getCollectionRaids().get(builder.getIdCollection()) != null && playerInfo.getCollectionRaids().get(builder.getIdCollection()).cardinality() == collectionsRaids.getFullItems(builder.getIdCollection()).size();
    }


    private static boolean checkMobs(playerInfo player, Map<Integer, Integer> requiredMobs) {
        if (requiredMobs == null) {
            return true;
        }

        Map<Integer, Integer> playerKilledMobs = player.getKilledMobs();

        return requiredMobs.entrySet().stream()
                .allMatch(entry -> {
                    int mobId = entry.getKey();
                    int requiredCount = entry.getValue();
                    int killedCount = playerKilledMobs.getOrDefault(mobId, 0);
                     return killedCount >= requiredCount;
                });
    }

    private static boolean checkItems(playerInfo player, Map<Integer, Integer> requiredItems) {
        if (requiredItems == null) {
            return true;
        }

        return requiredItems.entrySet().stream()
                .allMatch(entry -> {
                    int itemId = entry.getKey();
                    int requiredCount = entry.getValue();
                    int collectedCount = WorldUtils.checkItems(player, itemId);
                    return collectedCount >= requiredCount;
                });
    }

    private static boolean checkRaids(playerInfo player, Map<RaidType, Integer> requiredRaids) {
        if (requiredRaids == null) {
            return true;
        }
        return requiredRaids.entrySet().stream()
                .allMatch(entry -> {
                    RaidType raidId = entry.getKey();
                    int requiredCount = entry.getValue();
                    int completedCount = player.getRaidDataCache().getActiveRaids().get(raidId) == null ? 0 : player.getRaidDataCache().getActiveRaids().get(raidId).getTotalCompletions();
                    return completedCount >= requiredCount;
                });
    }


    public static boolean canCompleteQuest(playerInfo player, QuestBuilder questBuilder) {
        if (!checkMobs(player, questBuilder.getMobs())) {
            return false;
        }


        if (!checkItems(player, questBuilder.getItems())) {
            return false;
        }
        if (!checkRaids(player, questBuilder.getRaidCompleted())) {
            return false;
        }

        if (!checkColletion(player, questBuilder)){
            return false;
        }

        return true;
    }

    public static void isCompleted(playerInfo player){
        for(int i = 1; i <= player.getQuests().size(); i++){
            if(QuestBuilder.quests.get(i).getType() == 5)
                continue;
            if(isProgress(player, i) && canCompleteQuest(player, QuestBuilder.quests.get(i))){
                setCompleted(player, i);
            }
        }
    }

    public static void updateStatus(playerInfo player){
        for(int i = 1; i< player.getQuests().size(); i++){
            if(player.getQuests().get(i) == 3){
                if(!lockQuests(player, i)){
                    int finalI = i;
                    Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
                        player.getQuests().put(finalI, 0);
                        startQuests(player, finalI);
                    }, 10L);
                }
            }
        }
    }

    private static boolean isProgress(playerInfo player, int id){
        return player.getQuests().get(id) == 1;
    }

}
