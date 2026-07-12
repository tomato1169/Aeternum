package aeternum.players.raidScript;

import aeternum.Aeternum;
import aeternum.Events.InventoryClickInRaids;
import aeternum.enums.RaidType;
import aeternum.mobs.MobManager;
import aeternum.players.Raids;
import net.minecraft.network.chat.LastSeenMessages;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ranchRaid
{

    private static final Map<String, Map<Integer, List<String>>> ALL_MOBS = new HashMap<>();
    static {
        Map<Integer, List<String>> forest = new HashMap<>();
        forest.put(1, List.of("5:41 43 22", "5:46 43 27", "5:46 43 38", "6:34 43 48", "6:30 43 65"));
        forest.put(2, List.of("7:4 43 25", "7:-2 43 19", "7:7 43 17", "8:-4 43 40", "8:4 43 45", "8:12 43 41"));
        forest.put(3, List.of("9:42 43 -29", "9:46 43 -41", "10:52 43 -16", "10:44 43 -17", "11:58 43 -38", "11:48 43 -39"));
        forest.put(4, List.of("12:11 43 -25", "12:8 43 -33", "12:10 43 -40", "12:17 43 -41", "13:-23 43 -33", "13:-29 43 -45", "14:-41 43 -11"));
        ALL_MOBS.put("FOREST", forest);

        Map<Integer, List<String>> cave = new HashMap<>();

        cave.put(1, List.of("31:8 55 27", "31:5 55 21", "31:-1 55 10", "31:6 55 2", "32:15 55 -2", "32:14 56 -10", "32:15 57 -18"));
        cave.put(2, List.of("30:28 55 6", "30:35 55 4", "30:37 55 -2", "30:31 55 -8", "30:25 55 -10", "30:34 55 10"));
        cave.put(3, List.of("33:42 66 30", "33:46 66 23", "33:53 72 23", "33:34 62 29", "34:51 73 5", "34:43 77 26", "34:51 79 22", "34:54 77 14"));//Красные вампиры нужно изменить айди их.
        cave.put(4, List.of("35:-8 55 11", "35:-17 55 15", "35:-22 55 17", "35:-26 55 12", "35:-22 55 0", "35:-12 55 -4")); //Слизь маленькие
        cave.put(5, List.of("36:-39 55 11", "36:-43 61 25", "36:-50 60 16", "36:-25 57 31", "36:-11 61 28")); //Красные слизни.
        cave.put(6, List.of("37:-71 60 16"));//Го
        ALL_MOBS.put("CAVE", cave);

        Map<Integer, List<String>> ranch = new HashMap<>();
        ranch.put(1, List.of("1:6 48 30", "1:9 48 27", "1:15 48 27", "1:18 48 32", "1:13 48 35"));
        ranch.put(2, List.of("2:4 48 -3", "2:11 48 -3", "2:5 48 -10", "2:15 48 -8", "2:12 48 -13", "2:16 48 -3"));
        ranch.put(3, List.of("4:-30 48 -9", "4:-29 48 10", "4:-27 48 3", "4:-27 50 19"));
        ranch.put(4, List.of("3:33 48 11", "3:37 48 16", "3:43 48 16", "3:45 48 10", "3:40 48 4"));
        ALL_MOBS.put("RANCH", ranch);
    }


    public static void nextStage(Raids raid){
        int stage = raid.getStage();
        String name = InventoryClickInRaids.nameRAID(raid.getType().getDisplayName());
        Map<Integer, List<String>> mobsMap = ALL_MOBS.get(name);
        onSpawn(raid, stage, mobsMap.get(stage));
    }
    private static void onSpawn(Raids raid, int stage, List<String> mobs){
        raid.setLoadStage(true);
        Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
            if(stage == 1){
                String[] loc = raid.getType().getLocNPC().split(" ");
                Location location = new Location(raid.getWorldInstance().getBukkitWorld(), Double.parseDouble(loc[0]),Double.parseDouble(loc[1]), Double.parseDouble(loc[2]));
                raid.setLocNPCAndLocChest(location);
                Entity ent = MobManager.spawnNPC(location, 2,false, raid);
                for(Player player : raid.getWorldInstance().getBukkitWorld().getPlayers()){
                    if(!raid.getPlayers().contains(player)){
                        player.hideEntity(Aeternum.getInstance(), ent);
                    }
                }
            }
            for(String str : mobs){
                String[] idMob = str.split(":");
                String[] loc = idMob[1].split(" ");
                Location location = new Location(raid.getWorldInstance().getBukkitWorld(), Double.parseDouble(loc[0]), Double.parseDouble(loc[1]), Double.parseDouble(loc[2]));
                if(location.getBlock().getType() != Material.AIR){
                    location = findAirLocation(location);
                }
                Entity ent = MobManager.spawnMob(Integer.parseInt(idMob[0]), location, raid.getType().getDifficulty().getChampion());
                for(Player player : raid.getWorldInstance().getBukkitWorld().getPlayers()){
                    if(!raid.getPlayers().contains(player)){
                        player.hideEntity(Aeternum.getInstance(), ent);
                    }
                }
            }
            raid.setLoadStage(false);
        }, 20L);
    }
    private static Location findAirLocation(Location startLocation) {
        double radius = 3.0;
        int steps = 5;

        Location upLocation = startLocation.clone().add(0, 2, 0);
        if (upLocation.getBlock().getType() == Material.AIR) {
            return upLocation;
        }

        for (double y = -radius; y <= radius; y += steps) {
            for (double x = -radius; x <= radius; x += steps) {
                for (double z = -radius; z <= radius; z += steps) {
                    Location checkLocation = startLocation.clone().add(x, y, z);
                    checkLocation.getBlock();
                    if (checkLocation.getBlock().getType() == Material.AIR) {
                        return checkLocation;
                    }
                }
            }
        }

        return null;
    }
}
