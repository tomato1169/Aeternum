package aeternum.mobs;


import aeternum.Aeternum;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.*;

public class amplifierCritBymob
{
    private static Map<UUID, Long> mobIceEffectExpire = new HashMap<>(); // Моб -> время окончания
    private static Map<UUID, Set<Player>> mobToPlayersToIce = new HashMap<>();

    public static void addIceEffectProjectile(Entity entity, double radius, int durationSeconds){
        Set<Player> players = new HashSet<>();
        mobIceEffectExpire.put(entity.getUniqueId(), System.currentTimeMillis() + 10000L);
        for(Entity nearby : entity.getNearbyEntities(radius,radius,radius)){
            if(nearby instanceof Player player && player.isValid()){
                players.add(player);
            }
        }
        if (players.isEmpty()) return;


        mobIceEffectExpire.put(entity.getUniqueId(), System.currentTimeMillis() + (durationSeconds * 1000L));
        mobToPlayersToIce.put(entity.getUniqueId(), players);


        Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
            mobIceEffectExpire.remove(entity.getUniqueId());
            mobToPlayersToIce.remove(entity.getUniqueId());
        }, durationSeconds * 20L);

    }

    public static boolean hasIceEffect(UUID mobUUID, Player player) {
        Long expireTime = mobIceEffectExpire.get(mobUUID);
        Set<Player> players = mobToPlayersToIce.get(mobUUID);


        if (expireTime == null || players == null || System.currentTimeMillis() > expireTime) {
            mobIceEffectExpire.remove(mobUUID);
            mobToPlayersToIce.remove(mobUUID);
            return false;
        }

        return players.contains(player);
    }


}
