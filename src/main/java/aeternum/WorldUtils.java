package aeternum;

import aeternum.items.getItemStat;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import net.minecraft.server.level.ServerLevel;

import org.bukkit.*;

import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.util.stream.Collectors;

public class WorldUtils implements Listener
{

    public static String worldName() {
        return "§6Aeternum §7->";
    }


    public static void clearDrop() {
        for (World world : Bukkit.getServer().getWorlds()) {
            List<Entity> entList = world.getEntities();
            for (Entity current : entList) {
                if (current instanceof org.bukkit.entity.Item)
                    current.remove();
            }
        }
        Bukkit.broadcastMessage(worldName() + " §aПредметы с земли были удалены" );
    }

    public static int checkItems(playerInfo p, int id) {
        PlayerInventory playerInventory = p.getPlayer().getInventory();
        return Arrays.stream(playerInventory.getStorageContents())
                .filter(item -> item != null &&
                        getItemStat.getItemStat(item, "id", PersistentDataType.INTEGER) == id)
                .mapToInt(ItemStack::getAmount)
                .sum();
    }



    public static int getPercentByInts(double int1, double int2) {
        return (int)Math.round(int1 / int2 * 100.0D);
    }

    public static void damageParticle(Location loc) {
        loc.getWorld().playSound(loc, Sound.ENTITY_PLAYER_HURT, 1.0F, 1.0F);
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (PlayerManager.getInstance().getPlayer(player.getName()).getSettings().get(1)) {
                Location location = loc.clone();
                player.playEffect(location, Effect.STEP_SOUND, 152);
                location.setY(location.getY() + 1.0D);
                player.playEffect(location, Effect.STEP_SOUND, 152);
            }
        }
    }
    @EventHandler
    public void onChunkLoad(ChunkLoadEvent e) {

        Entity[] entities = e.getChunk().getEntities();

        for (Entity entity : entities) {
            if (entity instanceof org.bukkit.entity.Item) {
                entity.remove();
            }
            if (entity instanceof org.bukkit.entity.ArmorStand && entity.getVehicle() == null) {
                entity.remove();
            }
        }
    }
    public static void clearEntity() {
        for (World world : Bukkit.getServer().getWorlds()) {

            Collection<Entity> entities = world.getEntities();

            for (Entity entity : entities) {

                if (entity instanceof Player) {
                    continue;
                }

                if (entity.getType() == EntityType.ARMOR_STAND) {
                    if (entity.isCustomNameVisible()) {
                        entity.remove();
                    }
                    continue;
                }
                
                if (!entity.isCustomNameVisible() || entity instanceof LivingEntity) {
                    entity.remove();
                }
            }
        }
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent e) {
        boolean shouldSave = Arrays.stream(e.getChunk().getEntities())
                .anyMatch(entity -> entity instanceof LivingEntity && !(entity instanceof Player));

        if (shouldSave) {
            e.setSaveChunk(true);
        }
    }

}
