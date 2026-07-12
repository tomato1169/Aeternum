package aeternum.players;

import aeternum.Aeternum;
import aeternum.Events.rightClickEvents;
import com.google.gson.Gson;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager {
    private static PlayerManager instance;

    private static final Gson gson = new Gson();
    private final ConcurrentHashMap<String, playerInfo> players = new ConcurrentHashMap<>();

    public static PlayerManager getInstance() {
        if (instance == null) {
            instance = new PlayerManager();
        }
        return instance;
    }

    public void loadPlayer(Player p) {
        players.computeIfAbsent(p.getName(), k -> {
            try {
                return loadFromDatabase(p);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public playerInfo getPlayer(String name) {
        return players.get(name);
    }

    public void unloadPlayer(Player p) {
        playerInfo playerInfo = getPlayer(p.getName());
        if(playerInfo.getTrainingWorld() != null){
            p.teleport(Bukkit.getWorld("world").getSpawnLocation());
            Bukkit.unloadWorld(playerInfo.getTrainingWorld().getBukkitWorld(), false);
        }
        if(RaidManager.getRaidByPlayer(p) != null){
            RaidManager.deleteRaid(RaidManager.getRaidByPlayer(p));
        }
        String rune = gson.toJson(playerInfo.getActiveRunes());
        String settings = gson.toJson(playerInfo.getSettings());
        String quests = gson.toJson(playerInfo.getQuests());
        String mobs = gson.toJson(playerInfo.getKilledMobs());
        String raiddaily = playerInfo.getRaidDataCache().toJson();
        String collections = saveCollections(playerInfo).toString();
        try(Connection connection = Aeternum.dataBaseConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM players")) {
            ps.executeUpdate(String.format("UPDATE players SET level='%s', xp='%s', Money='%s', settings='%s', raiddaily='%s', collections='%s', training='%s', quests='%s', mobs='%s' WHERE name='%s' ",
                    playerInfo.getLevel(), playerInfo.getXp(), playerInfo.getMoney(), settings, raiddaily, collections, playerInfo.getTrainingStage(), quests, mobs, p.getName()));
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        players.remove(p.getName());
    }

    private String saveCollections(playerInfo playerInfo) {
        StringJoiner allRaidData = new StringJoiner(";");

        Map<Integer, BitSet> collectionsMap = playerInfo.getCollectionRaids();

        for (Map.Entry<Integer, BitSet> entry : collectionsMap.entrySet()) {
            int raidId = entry.getKey();
            BitSet dungeonCollection = entry.getValue();

            if (dungeonCollection == null || dungeonCollection.cardinality() == 0) {
                continue;
            }

            Integer maxCollectionSize = rightClickEvents.collectionsSize.get(raidId);


            StringJoiner raidBits = new StringJoiner(",");

            int setBitIndex = dungeonCollection.nextSetBit(0);


            while (setBitIndex >= 0) {
                if (setBitIndex < maxCollectionSize) {
                    raidBits.add(Integer.toString(setBitIndex));
                }

                setBitIndex = dungeonCollection.nextSetBit(setBitIndex + 1);
            }

            if (!raidBits.toString().isEmpty()) {
                allRaidData.add(raidId + ":" + raidBits);
            }
        }
        return allRaidData.toString();
    }

    private playerInfo loadFromDatabase(Player p) throws SQLException {
        return new playerInfo(p);
    }
}